#include "zhelpers.hpp"
#include <conio.h>
#include <iostream>
#include <Windows.h>
#include <sstream>
#include "PMS1_Controller.h"
#include "RecognitionUtils.h"
#include "FileReadUtils.h"
#include "FlowControlConfig.h"
#include "CommandBuilder.h"
#include "FindRectEndPoint.h"
#include "log_init.h"
#include "ConfigManager.h"
#include "UIManager.h"
#include "StructureDumper.h"
#include "MenuItem.h"
#include "FindContourAlgo.h"
#include "FindLicensePlate.h"
#include "TrackerAlgo.h"
#include "QRCodeLandmarkDetectAlgo.h"
#include "GoldenSearch.h"
#include "SequentialSearch.h"
#include "ThreadSafeQueue.h"
#include "AdaptiveStepSizeSearch.h"
#include "ZMQClient.h"
#include "PMS1_CommController.h"
#include "InitShutdownListener.h"
#include "KeepAliveSender.h"
#include "SpringPropertyReader.h"
#include "ResultRecorder30150.h"
#include "AutoFocusLowLight.h"
#include "TimeUtils.h"
#include "MenuManager.h"
#include "BaseExample.h"
#include "SystemBroadcaster.h"
#include "VimbaCameraListener.h"
#include "PMS1_WellCenterDet.h"
#include "PMS1_BetterId.h"
#include "PMS1_AutoFocus.h"

using namespace std;

//#define READ_FOLDER "../../ImageTestFolder/OpenCVTestFolder/"
#define READ_FOLDER "D:/experiment/PMS1/NRAS_RAW_20170706_1/"
#define RECORD_FOLDER READ_FOLDER
#define REPORT_FOLDER "../../ImageTestFolder/OpenCVReporter/"

class MainExecutor : public InitShutdownListener, public IReceiver, public ISystemBroadcasterListener {
public:
	MainExecutor(){
		SystemBroadcaster* broadcaster = SystemBroadcaster::getInstance();
		broadcaster->registerEvent("CAMERA_UNPLUG", this);
		broadcaster->registerEvent("CAMERA_PLUGIN", this);
	}

	int init(ConfigProfile profile, std::string algoName, std::string cameraType){
		m_algoName = algoName;
		m_cameraType = cameraType;

		int ret = initController( profile, algoName, cameraType );
		if (ret){
			vimbaCameraListener = new AVT::VmbAPI::Examples::VimbaCameraListener();
			return ret;
		}

		installFunctions();
		setMyControllerOption();

		executeTask("help");
		executeTask("dumpStructure");
		return 0;
	}

	int initZMQ(string java_pub_port, string java_pull_port){
		//加入ZMQ
		ZMQClient* zmqClient = ZMQClient::getInstance();
		zmqClient->setReceiveUrl("tcp://localhost:" + java_pub_port);//5555
		zmqClient->setSendUrl("tcp://localhost:" + java_pull_port);//5554
		zmqClient->setReceiveCmdPrefix("CAMERA");
		//zmqClient->setEnableAutoReset(true);//設成true的話是為了解 zmq ver4.0.4 兩小時會當掉的問題；2017/5/2測5小時左右沒掛，似乎已經解了
		zmqClient->showKeepAliveLog(false);
		zmqClient->open();
		commDispatcher = zmqClient;

		//物件化命令架構 (可能速度會比較慢，暫不採用)
		//register command
		//ShutDownCmd::doRegister(ZMQ);
		//SetCameraShootFolderCmd::doRegister(ZMQ);
		//create connection
		//zmqCodec = new ZMQCodec();
		//zmqClient->setCmdCodec(zmqCodec);
		//zmqCodec->setCommDispatcher(zmqClient);
		//zmqCodec->setCommCmdReceiver(&zmqController);
		//zmqController.setCmdCodec(zmqCodec);
		//zmqCodec->setCodecUtils(commController.getCodecUtils());

		//二代目，僅註冊method
		commController.doRegister(ZMQ);
		commDispatcher->setCmdReceiver(&commController);
		commController.setInitShutdownListener(this);
		zmqClient->setCodecUtils(commController.getCodecUtils());
		//keepAliveSender
		keepAliveSender.setCommController(&commController);
		keepAliveSender.open(3000);
		//ZMQController;
		commDispatcher->setKeepAliveListener(&keepAliveSender);
		commController.setCommDispatcher(commDispatcher);
		return 0;
	}

	int initController(ConfigProfile profile, std::string algoName, std::string cameraType){
		quickProfile = profile;

		int ret = 0;
		ret = createConfigProfile(algoName, cameraType);
		if (ret) return ret;

		ret = initController();
		return ret;
	}

	void doReinit(string newConfig){
		LOG_ERROR(m_class_name, "[doReinit to %s]", newConfig.c_str());
		int ret = FlowControlConfig::str2ConfigProfile(newConfig);
		if (ret != Not_support_config_Profile){ //代表沒有這個類別
			//quickProfile = static_cast<ConfigProfile>(ret);
			//std::fill_n(searchFolderNoStar, 2048, 0);
			//ret = createConfigProfile(_AutoFocusAlgo, ImageCapture);
			//ret = initController();

			initController(static_cast<ConfigProfile>(ret), m_algoName, m_cameraType);
			installFunctions();
			
			executeTask("help");
			executeTask("dumpStructure");
		}
		else{
			LOG_ERROR(m_class_name, "Not Support ConfigProfile name!");
		}
	}

	void help(){
		menuManager.printAll();
	}

	~MainExecutor(){
		releaseResources();

	}

	virtual void onDestroy() override{
		executeTask("q");
		releaseResources();
	}

	int createConfigProfile(std::string algoName, std::string captureCameraType){
		setupReadOrBackupFolder();

		if (configProfile)
			delete configProfile;
		int ret = 0;
		configProfile = new FlowControlConfig();
		//設定相機參數檔資料夾
		configProfile->camera_setting_folder = this->camera_setting_folder;
		//設定檔案讀寫的資料夾
		ret = configProfile->setBaseFolderPath(searchFolderNoStar); //此設定必需在init之前
		// ============ 分開單一設定 =============
		//設定圖片是否為彩色
		//configProfile->image_channel = Color;
		//設定演算法延遲張數，預設為0
		//configProfile->algo_delay_num = 0;
		//設定是否開啟演算法，預設為開啟
		//configProfile->algo_enable = false;
		//設定這個，代表需要備份。 //跟C連動
		//ret = configProfile->setImageBackupEnable(true);
		//設定這個，代表是讀取備份檔案的版本	 //跟F連動	
		//ret = configProfile->setCapturerType(Type_FileReader);
		// ============ 快速設定四種模式 =============
		configProfile->algorithm_class_name = algoName;
		configProfile->captureCameraType = captureCameraType;
		if (quickProfile == FileReader_algorithm)
			configProfile->captureCameraType = CameraTypeFileReader;
		ret = configProfile->setConfigProfile(quickProfile);

		if (ret){
			LOG_ERROR(m_class_name, "set config failed, ErrorCode is %d", ret);
			delete configProfile;
			configProfile = NULL;
			if (commDispatcher)
				commDispatcher->setErrorCode(OpenFail);
		}

		return ret;
	}

	int initController(){
		int ret = 0;
		if (!myController){
			myController = new MyController();
		}
		ret = myController->init(configProfile);
		if (ret){
			LOG_ERROR(m_class_name, "init failed, ErrorCode is %d", ret);
			delete myController;
			myController = NULL;
			if (commDispatcher){
				commDispatcher->setErrorCode(OpenFail);
			}
		}
		return ret;
	}

	void setupReadOrBackupFolder(){
		if (quickProfile == FileReader_algorithm){//選擇讀取的資料夾
			_tcscpy(searchFolderNoStar, _T(READ_FOLDER));
		}
		else {//選擇寫入的資料夾
			_tcscpy(searchFolderNoStar, _T(RECORD_FOLDER));
		}
	}

	void setMyControllerOption(){
		//若有儲存某些關鍵影格的需求，可設定這個，沒設則不會儲存
		myController->setReportFolderPath(_T(REPORT_FOLDER));
		//set type
		//myController->setImageType("*.bmp");
		//set save type
		if (myController->getReporter() != NULL)
			myController->getReporter()->setReportDataExt(".tiff");
		//set to color
		//myController->setCaptureChannel(Color);
		//set flip
		myController->setFlip(b_vertical_flip, b_horizontal_flip);
		if (AutoFocusLowLight* autoFocusLowLight = dynamic_cast<AutoFocusLowLight*>(myController->getAlgorithm())){
			if (configProfile->captureCameraType.compare(CameraTypeIDS) == 0
				|| configProfile->captureCameraType.compare(CameraTypeOpenCV) == 0
				|| configProfile->captureCameraType.compare(CameraTypeOpenCVTimer) == 0)
				autoFocusLowLight->setDownwardScale(2);
			else if (configProfile->captureCameraType.compare(CameraTypeVimba) == 0)
				autoFocusLowLight->setDownwardScale(11);
		}

		if (commDispatcher){
			//link myController to commController;
			commController.setController(myController);
			myController->setCommController(&commController);
		}
	}

	void doMainThread(){
		this->installPreinitFunction();
		executeTask("help");
		//start listen vimba camera
		vimbaCameraListener = new AVT::VmbAPI::Examples::VimbaCameraListener();

		string command;
		while (cin >> command) {
			executeTask(command);
			if (command == "q"){
				break;
			}
		}
	}

	void waitForCommDispatcherShutDown(){
		if (commDispatcher){			
			LOG_TRACE(m_class_name, "Init fail wait for Communication Dispather shutDown");
			string command;
			while (cin >> command) {
				executeTask(command);
				if (command == "q"){
					break;
				}
			}
		}
	}

	void releaseResources(){
		menuManager.clear();

		keepAliveSender.close();

		if (commDispatcher){
			delete commDispatcher;
			commDispatcher = NULL;
		}
		if (myController){
			delete myController;
			myController = NULL;
		}
		if (configProfile){
			delete configProfile;
			configProfile = NULL;
		}
		if (vimbaCameraListener){
			delete vimbaCameraListener;
			vimbaCameraListener = NULL;
		}
		//if (zmqCodec)
		//	delete zmqCodec;

		UIManager* uiManager = UIManager::getInstance();
		delete uiManager;
		SystemBroadcaster* broadcaster = SystemBroadcaster::getInstance();
		broadcaster->unregisterEvent("CAMERA_UNPLUG", this);
		delete broadcaster;
		LOG_TRACE(m_class_name, "Release all resources done!");
	}

	void add(string category, string name, string desc, MenuItem::task exe){
		menuManager.add(category, name, desc, exe);
	}

	void executeTask(String keyword){
		map<string, MenuItem*>::iterator iter;
		if (menuManager.findItems(keyword, iter) == MENU_MANGER_SUCCESS)
			iter->second->execution(this);
		else
			cout << " Not support command: " << keyword << endl;
	}

	string camera_setting_folder;
	bool b_vertical_flip = false;
	bool b_horizontal_flip = false;

private:
	string m_class_name = "MainExecutor";

	MenuManager menuManager;

	AVT::VmbAPI::Examples::VimbaCameraListener* vimbaCameraListener;

	KeepAliveSender keepAliveSender;
	CommController commController;
	//ZMQCodec* zmqCodec;
	MyController* myController = NULL;
	FlowControlConfig* configProfile = NULL;
	ICommDispatcher* commDispatcher = NULL;
	ConfigProfile quickProfile;
	TCHAR searchFolderNoStar[2048];

	boolean b_startNonStopCapture = false;
	boolean b_startPreview = false;

	std::string m_algoName;
	std::string m_cameraType;

	void installFunctions(){
		menuManager.clear();
		//以下為default功能
		installBasicFunction("Basic");		

		if (VimbaCamCapturer* capturer = dynamic_cast<VimbaCamCapturer*>(myController->getCapturer())){
			//以下為Vimba Camera特有功能
			installVimbaFunction("Vimba Camera");
			installVimbaTestFunction("Vimba Camera Test");
		}

		if (FileReader* capturer = dynamic_cast<FileReader*>(myController->getCapturer())){
			installFileReaderFunction("File Reader");
		} else {
			installGeneralCameraFunction("General Camera");
			installGeneralCameraTest("General Camera Test");
		}

		// 以下為測項
		installTestFunction("General Test");
	}

	void installBasicFunction(string category){
		add(category, "help", 
			"[help]..................: 印出使用說明!",
			&MainExecutor::help);
		add(category, "log", 
			"[log level].............: 設定log等級，共有all, fatal, ..., none。",
			&MainExecutor::logLevel);
		add(category, "q", 
			"[q].....................: Quit program",
			&MainExecutor::q);
		add(category, "dumpStructure", 
			"[dumpStructure].........: Dump the structure of entire processing line",
			&MainExecutor::dumpStructure);
		add(category, "reinit", 
			"[reinit]................: Reinit structure [Capturer_algorithm]",
			&MainExecutor::reinit);
		add(category, "setColor", 
			"[setColor]..............: 設定成為讀取彩色模式",
			&MainExecutor::setColor);
		add(category, "setBinary", 
			"[setBinary].............: 設定成為讀取黑白模式",
			&MainExecutor::setBinary);
		add(category, "algo", 
			"[algo className]........: 設定演算法，參數為類別名稱。",
			&MainExecutor::algo);
	}

	void installGeneralCameraFunction(string category){
		add(category, "c",
			"[c 10]..................: 啟動辨識 n 張影像",
			&MainExecutor::c);
		add(category, "stop",
			"[stop]..................: 停止拍攝",
			&MainExecutor::stop);
		add(category, "abort",
			"[abort]..................: 停止拍攝(長曝中止使用，避免圖還是跑出來)",
			&MainExecutor::abort);
		add(category, "startPreview",
			"[startPreview]..........: 開始預覽。",
			&MainExecutor::startPreview);
		add(category, "stopPreview",
			"[stopPreview]...........: 結束預覽。",
			&MainExecutor::stopPreview);
		add(category, "openCamera",
			"[openCamera]............: 開相機。",
			&MainExecutor::open);
		add(category, "closeCamera",
			"[closeCamera]...........: 關相機。",
			&MainExecutor::close);
		add(category, "startNonStop",
			"[startNonStop]..........: 開始持續錄影",
			&MainExecutor::startNonStopCapture);
		add(category, "stop",
			"[stop]..................: 停止持續錄影",
			&MainExecutor::stopNonStopCapture);
		add(category, "setImageSize",
			"[setImageSize]..........: 設定畫面大小",
			&MainExecutor::setImageSize);
	}

	void installVimbaFunction(string category){
		add(category, "setRange",
			"[setRange]..............: 設定畫面大小和位移",
			&MainExecutor::setRange);
		add(category, "setPixelFormat",
			"[setPixelFormat]........: 設定畫面深度",
			&MainExecutor::setPixelFormat);
		add(category, "showTemp",
			"[showTemp]..............: 顯示裝置溫度",
			&MainExecutor::showTemp);
		add(category, "setFeature",
			"[setFeature name value].: 設定feature",
			&MainExecutor::setFeature);
		add(category, "setExposure",
			"[setExposure time]......: 設定ExposureTimeAbs",
			&MainExecutor::setExposure);
		add(category, "setGain",
			"[setGain value].........: 設定Gain value",
			&MainExecutor::setGain);
		add(category, "printPixelFormat",
			"[printPixelFormat]......: printPixelFormat",
			&MainExecutor::printPixelFormat);
	}

	void installVimbaTestFunction(string category){
		add(category, "testInitAutoFocusMode",
			"[testInitAutoFocusMode].: 測試對焦前置處理",
			&MainExecutor::testInitAutoFocusMode);
		add(category, "testSetFeature",
			"[testSetFeature]........: 參數設定測試",
			&MainExecutor::testSetFeature);
		add(category, "testCaptureStability",
			"[testCaptureStability]..: 照相穩定性分析",
			&MainExecutor::testCaptureStability);
		add(category, "testVimba",
			"[testVimba].............: testVimba",
			&MainExecutor::testVimba);
	}

	void installFileReaderFunction(string category){
		add(category, "s",
			"[s folder file].........: 指定FileReader單張圖片讀取模式，若是all則代表全部",
			&MainExecutor::s);		
	}

	void installGeneralCameraTest(string category){
		add(category, "testCamera",
			"[testCamera]............: 測試相機類別正確性",
			&MainExecutor::testCamera);
		add(category, "testCameraShoot",
			"[testCameraShoot].......: 測試設定拍攝資料夾並拍攝一張相片。",
			&MainExecutor::testCameraShoot);
	}

	void installTestFunction(string category){
		add(category, "testReinit", 
			"[testReinit]............: 測試切換架構正確性",
			&MainExecutor::testReinit);		
		add(category, "testGetSameLevelFolder", 
			"[testGetSameLevelFolder]: 取出同層的另一個名稱的資料夾",
			&MainExecutor::testGetSameLevelFolder);
		add(category, "testBroadcast",
			"[testBroadcast].........: 測試系統廣播",
			&MainExecutor::testBroadcast);
		add(category, "simulateCoverOpen",
			"[simulateCoverOpen].....: 模擬開蓋訊號傳送",
			&MainExecutor::simulateCoverOpen);
		add(category, "testWellCenterDet",
			"[testWellCenterDet].....: testWellCenterDet",
			&MainExecutor::testWellCenterDet);
		add(category, "testBetterId",
			"[testBetterId].....: testBetterId",
			&MainExecutor::testBetterId);
		add(category, "testAutoFocusProc",
			"[testAutoFocusProc].....: testAutoFocusProc",
			&MainExecutor::testAutoFocusProc);
	}

	void c(){
		if (configProfile->getCapturerType() == Type_ImageCapturer){
			int num = 0;
			cin >> num; //如果輸入的非數字，則會導致跳出迴圈直接結束。
			myController->checkPicture(num);
		}
		else{
			string empty;
			myController->processFolder(empty);
		}
	}

	void stop(){
		myController->stopFrameCapture();
	}

	void abort(){
		myController->abortShoot();
	}

	void s(){
		string not_specified_folder, not_specfied_img;
		myController->processFolderSingleImg(not_specified_folder, not_specfied_img);
	}

	void testWellCenterDet(){
		string targetFolder = "A1";
		if (PMS1_WellCenterDet* algo = dynamic_cast<PMS1_WellCenterDet*>(myController->getAlgorithm())){
			algo->setMotorPosition(0, 0, 0);
			myController->processFolderSingleImg(targetFolder, "2.JPG");
			algo->setMotorPosition(1, 0, 0);
			myController->processFolderSingleImg(targetFolder, "3.JPG");
			algo->setMotorPosition(2, 0, 0);
			myController->processFolderSingleImg(targetFolder, "4.JPG");
			algo->setMotorPosition(3, 0, 0);
			myController->processFolderSingleImg(targetFolder, "8.JPG");
			algo->setMotorPosition(4, 0, 0);
			myController->processFolderSingleImg(targetFolder, "9.JPG");
			algo->setMotorPosition(5, 0, 0);
			myController->processFolderSingleImg(targetFolder, "10.JPG");
			algo->setMotorPosition(6, 0, 0);
			myController->processFolderSingleImg(targetFolder, "11.JPG");
			algo->setMotorPosition(7, 0, 0);
			myController->processFolderSingleImg(targetFolder, "12.JPG");
			algo->setMotorPosition(8, 0, 0);
			myController->processFolderSingleImg(targetFolder, "15.JPG");
			algo->setMotorPosition(9, 0, 0);
			myController->processFolderSingleImg(targetFolder, "16.JPG");
			algo->setMotorPosition(10, 0, 0);
			myController->processFolderSingleImg(targetFolder, "17.JPG");
			algo->setMotorPosition(11, 0, 0);
			myController->processFolderSingleImg(targetFolder, "18.JPG");
			algo->setMotorPosition(12, 0, 0);
			myController->processFolderSingleImg(targetFolder, "19.JPG");
			algo->setMotorPosition(13, 0, 0);
			myController->processFolderSingleImg(targetFolder, "22.JPG");
			algo->setMotorPosition(14, 0, 0);
			myController->processFolderSingleImg(targetFolder, "23.JPG");
			algo->setMotorPosition(15, 0, 0);
			myController->processFolderSingleImg(targetFolder, "24.JPG");
			algo->setMotorPosition(16, 0, 0);
			myController->processFolderSingleImg(targetFolder, "25.JPG");
			algo->setMotorPosition(17, 0, 0);
			myController->processFolderSingleImg(targetFolder, "26.JPG");
			algo->setMotorPosition(18, 0, 0);
			myController->processFolderSingleImg(targetFolder, "30.JPG");
			algo->setMotorPosition(19, 0, 0);
			myController->processFolderSingleImg(targetFolder, "31.JPG");
			algo->setMotorPosition(20, 0, 0);
			myController->processFolderSingleImg(targetFolder, "32.JPG");
			algo->setMotorPosition(21, 0, 0);
			float offsetX, offsetY;
			algo->outputWellCenterOffset(offsetX, offsetY);
			printf("%f, %f\n", offsetX, offsetY);
		}
	}

	void testBetterId(){
		string targetFolder = "A1";
		if (PMS1_BetterId* algo = dynamic_cast<PMS1_BetterId*>(myController->getAlgorithm())){
			algo->setDo(false);
			myController->processFolderSingleImg(targetFolder, "16.JPG");
			algo->setDo(true);
			myController->processFolderSingleImg(targetFolder, "16_1_FL.JPG");
		}
	}

	void testAutoFocusProc(){
		string targetFolder = "A1";
		if (PMS1_AutoFocus* algo = dynamic_cast<PMS1_AutoFocus*>(myController->getAlgorithm())){
			myController->processFolderSingleImg(targetFolder, "16.JPG");
		}
	}

	void startPreview(){
		if (configProfile->getCapturerType() == Type_ImageCapturer){
			myController->startPreview(0);
		}
		else{
			cout << "Current Capturer not support Preview!";
		}
	}

	void stopPreview(){
		if (configProfile->getCapturerType() == Type_ImageCapturer){
			myController->stopPreview();
		}
		else{
			cout << "Current Capturer not support Preview!";
		}
	}

	void startNonStopCapture(){
		if (configProfile->getCapturerType() == Type_ImageCapturer){
			myController->startNonStopCapture();
			b_startNonStopCapture = true;
		}
		else{
			cout << "Current Capturer not support Preview!";
		}
	}

	void stopNonStopCapture(){
		if (b_startNonStopCapture){
			if (configProfile->getCapturerType() == Type_ImageCapturer){
				myController->stopNonStopCapture();
				b_startNonStopCapture = false;
			}
			else{
				cout << "Current Capturer not support Preview!";
			}
		}
	}


	void q(){
		if (b_startNonStopCapture){
			stopNonStopCapture();
			Sleep(1000);
		}
		if (b_startPreview){
			stopPreview();
			Sleep(1000);
		}
		LOG_TRACE(m_class_name, "quit");
	}

	void logLevel(){
		string level;
		cin >> level;
		LogConfig::setLogLevel(level);
	}

	

	void dumpStructure(){
		StructureDumper::dump(myController->getCapturer());
	}

	void algo(){
		string newAlgo;
		cin >> newAlgo;
		myController->changeAlgoAndReconnect(newAlgo);
		executeTask("dumpStructure");
	}

	void setColor(){
		myController->setCaptureChannel(Color);
	}

	void setBinary(){
		myController->setCaptureChannel(Binary);
	}

	void open(){
		myController->openCamera();
	}

	void close(){
		myController->closeCamera();
	}

	void setImageSize(){
		int w;
		int h;
		cin >> w;
		cin >> h;
		myController->setImageSize(w,h);
	}

	void setRange(){
		LOG_TRACE(m_class_name, "Max w:%d, Max h:%d", myController->getWidthMax(), myController->getHeightMax());
		int x, y, w, h;
		cin >> x; cin >> y;
		cin >> w; cin >> h;
		myController->setImgOffsetAndSize(x, y, w, h);
	}

	void setPixelFormat(){
		string name;
		cin >> name;
		myController->setPixelFormat(name);
	}

	void printPixelFormat(){
		myController->printPixelFormat();
	}

	void reinit(){
		string newConfig;
		cin >> newConfig;
		doReinit(newConfig);
	}

	void showTemp(){
		myController->showDeviceTemperature();
	}

	void setFeature(){
		string name, value;
		cin >> name;
		cin >> value;
		setFeature(name, value);
	}

	bool setFeature(string name, string value){
		CaptureErrorType ret = Success;
		//只有width height offsetx offsety pixelformat 需要重開
		ret = myController->prepareToSetFeatureValue();
		if (ret != Success) {
			LOG_TRACE(m_class_name, "prepareToSetFeatureValue fail! error code: %s", ICapturer::errorCodeToString(ret));
			return false;
		}
		ret = myController->setFeatureValue(name, value);
		if (ret != Success) {
			LOG_TRACE(m_class_name, "SetFeature fail! error code: %s", ICapturer::errorCodeToString(ret));
			ret = myController->afterSetFeatureValueDone();
			if (ret != Success) 
				LOG_TRACE(m_class_name, "afterSetFeatureValueDone fail! error code: %s", ICapturer::errorCodeToString(ret));
			return false;
		}
		ret = myController->afterSetFeatureValueDone();
		if (ret != Success) {
			LOG_TRACE(m_class_name, "afterSetFeatureValueDone fail! error code: %s", ICapturer::errorCodeToString(ret));
			return false;
		}

		if (ret == Success){
			LOG_TRACE(m_class_name, "SetFeature %s %s success", name, value);
			return true;
		}
	}

	void setExposure(){
		string exposureTimeAbs;
		cin >> exposureTimeAbs;
		setFeature("ExposureTimeAbs", exposureTimeAbs);
	}

	void setGain(){
		string gainValue;
		cin >> gainValue;
		setFeature("Gain", gainValue);
	}

	//================== 演算法測試 ===============================

	void testCamera(){
		//cout << "測項零: 拍攝一張並儲存" << endl;
		//myController->setReportFolderPath("d:\\experiment\\");
		//myController->doCameraShoot();
		//Sleep(3000);
		cout << "測項一: 拍攝三張" << endl;
		myController->checkPicture(3);
		Sleep(1000);
		cout << "測項二: 拍攝一張" << endl;
		myController->checkPicture(1);
		Sleep(1000);
		cout << "測項三: 執行預覽再停止" << endl;
		startPreview();
		Sleep(3000);
		stopPreview();
		Sleep(1000);
		cout << "測項四: 執行預覽後拍三張再停止" << endl;
		startPreview();
		Sleep(3000);
		myController->checkPicture(3);
		Sleep(3000);
		stopPreview();
		Sleep(1000);
		cout << "測項五: 執行不停止模式再停止" << endl;
		startNonStopCapture();
		Sleep(3000);
		stopNonStopCapture();
		Sleep(1000);
		cout << "測試完成，請檢查記錄是否正常。" << endl;
	}

	void testVimba()
	{	
		int correct_count = 0;
		int err_count = 0;
		cout << "測試Vimba相機" << endl;
		startPreview();
		Sleep(1000);
		if (setFeature("PixelFormat", "17301505"))
			correct_count++;
		else
			err_count++;
		Sleep(1000);
		if (setFeature("Gain", "5"))
			correct_count++;
		else
			err_count++;
		Sleep(1000);
		if (setFeature("ExposureTimeAbs", "25000"))
			correct_count++;
		else
			err_count++;
		Sleep(1000);
		if (setFeature("ExposureTimeAbs", "3000000"))
			correct_count++;
		else
			err_count++;
		Sleep(5000);
		if (setFeature("Gain", "0"))
			correct_count++;
		else
			err_count++;
		Sleep(1000);
		if (setFeature("ExposureTimeAbs", "15000"))
			correct_count++;
		else
			err_count++;
		Sleep(1000);
		if (setFeature("PixelFormat", "17825829"))
			correct_count++;
		else
			err_count++;
		Sleep(1000);
		stopPreview();
		Sleep(1000);
		cout << "測試完成，請檢查記錄是否正常。正確：" << correct_count << " 錯誤：" << err_count << endl;
	}

	void testReinit(){
		doReinit("Capturer_algorithm");
		Sleep(1000);
		doReinit("Capturer_backup");
		Sleep(1000);
		doReinit("Capturer_algorithm_backup");
		Sleep(1000);
		doReinit("FileReader_algorithm");
		Sleep(1000);
		doReinit("Capturer_algorithm_no_buffer");
		cout << "測試完成，請檢查記錄是否正常。" << endl;
	}

	void testSetFeature(){
		int target = 50;
		int i = 0;
		for (; i < target; i++){
			if (!setFeature("ExposureTimeAbs", "25000"))
				break;
			Sleep(1000);
		}
		cout << "測試完成，請檢查記錄是否正常。正確：" << i << " 應正確：" << target << endl;
	}

	static double getEdgeValue(int x) {
		while (true){

		}
		return pow(x - 35, 2);
	}	

	void testInitAutoFocusMode(){
		myController->initToAutoFocusMode();
		myController->checkPicture(1);
	}

	void testGetSameLevelFolder(){
		//測試取上層資料夾
		TCHAR forTest[2048];
		LOG_DEBUG("main", "origin: %s", searchFolderNoStar);
		FlowControlConfig::getSameLevelFolder(searchFolderNoStar, forTest, "IADTReporter/");
		LOG_DEBUG("main", "after: %s", forTest);
	}

	void testCameraShoot(){
		//string path;
		//cin >> path;
		//myController->setReportFolderPath(path.c_str());
		myController->setReportFolderPath("d:\\experiment\\");
		myController->doCameraShoot();
	}

	void getLineTest(string class_name){
		stringstream ss("a b c # e d d #");
		string inside = "";
		while (getline(ss, inside, '#')){
			LOG_DEBUG(class_name, "%s", inside.c_str());
		}
		ss.clear();
		ss.str("");
		system("pause");

	}

	bool b_got_img = false;

	void testCaptureStability(){
		MyReporter* reporter = myController->getReporter();
		reporter->setReceiver(this);

		int totalCount = 100;
		int failCount = 0;
		setFeature("ExposureTimeAbs", "10000000");
		for (int i = 0; i < totalCount; i++){
			b_got_img = false;
			UINT64 startTime = TimeUtils::getSystime();
			myController->checkPicture(1);
			while (!b_got_img){
				Sleep(10);
			}
			UINT64 passTime = TimeUtils::getSystime() - startTime;
			if (passTime > 13000){
				failCount++;
				LOG_DEBUG(class_name, "失敗 超時 %d", passTime);
			}
		}

		reporter->setReceiver(NULL);

		LOG_DEBUG(class_name, "共拍攝 %d 次，未在時間內到達 %d 次", totalCount, failCount);
	}

	void testBroadcast(){
		SystemBroadcaster* broadcaster = SystemBroadcaster::getInstance();
		broadcaster->registerEvent("TEST", this);
		broadcaster->broadcast("TEST");
		Sleep(500);
		broadcaster->broadcast("ABC");
		broadcaster->unregisterEvent("TEST", this);
		broadcaster->broadcast("TEST");
	}

	void simulateCoverOpen(){
		ICodecUtils* codecUtils = commController.getCodecUtils();
		codecUtils->sendCmdIDWithErrorCode(commController.getCommDispatcher(), "CAMERA.simulateCoverOpen", Success);
	}

	virtual void onEvent(string const& eventID) override {
		cout << "onEvent: " << eventID << endl;
		if (eventID.compare("CAMERA_UNPLUG") == 0){
			if (myController){
				delete myController;
				myController = NULL;
				commController.setController(NULL);
			}
			installPreinitFunction();
			executeTask("help");
			vimbaCameraListener = new AVT::VmbAPI::Examples::VimbaCameraListener();
		} else if (eventID.compare("CAMERA_PLUGIN") == 0){
			onInit();
		}
		
	}

	virtual void onStart() override {};
	virtual void onStop() override { b_got_img = true; };
	virtual void imgInput(cv::Mat* img, std::string* metadata) override {};

	void installPreinitFunction(){
		menuManager.clear();

		this->add("Init", "init",
			"[init]..................: init main controller",
			&MainExecutor::onInit);
		this->add("Init", "help",
			"[help]..................: 印出使用說明!",
			&MainExecutor::help);		
	}

	virtual void onInit() override{
		if (vimbaCameraListener){
			delete vimbaCameraListener;
			vimbaCameraListener = NULL;
		}
		//reset the error code cause by previous init.
		commDispatcher->resetErrorCode();

		int ret = init(Capturer_algorithm, //Capturer_algorithm, //FileReader_algorithm, //Capturer_algorithm_no_buffer,
			AlgoMyAlgorithm, //AlgoPMS1_AutoFocus, //_AutoFocusLowLight, //_AutoFocusAlgo,
			CameraTypeVimba);//CameraTypeVimba);
	}
};

int main(int argc, char** argv)
{
	LOG_INIT();
	
	MainExecutor* mainExecutor = new MainExecutor();

	string java_pub_port, java_pull_port;
	
	SpringPropertyReader::read_camera_port("kernel/application.properties",
		java_pub_port,
		java_pull_port,
		mainExecutor->camera_setting_folder,
		mainExecutor->b_vertical_flip,
		mainExecutor->b_horizontal_flip);

	mainExecutor->initZMQ(java_pub_port, java_pull_port);
	
	mainExecutor->doMainThread();
	
	delete mainExecutor;
	system("pause");
	return 0;
}