#ifndef PMS1_MAIN_EXECUTOR_H_
#define PMS1_MAIN_EXECUTOR_H_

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
#include "GoldenSearch.h"
#include "SequentialSearch.h"
#include "ThreadSafeQueue.h"
#include "ZMQClient.h"
#include "PMS1_CommController.h"
#include "InitShutdownListener.h"
#include "KeepAliveSender.h"
#include "PMS1_PropertyReader.h"
#include "TimeUtils.h"
#include "MenuManager.h"
#include "BaseExample.h"
#include "SystemBroadcaster.h"
#include "VimbaCameraListener.h"
#include "PMS1_WellCenterDet.h"
#include "PMS1_BetterId.h"
#include "PMS1_AutoFocus.h"
#include "BetterIDController.h"
#include "version.h"
#include "WindowPowerMonitor.h"
#include "IVimbaCameraListenerHolder.h"
#include "MainExecutor.h"
#include "SystemSettings.h"

using namespace std;

//#define READ_FOLDER "../../ImageTestFolder/OpenCVTestFolder/"
#define READ_FOLDER "D:/experiment/PMS1/NRAS_RAW_20170706_1/"
#define RECORD_FOLDER READ_FOLDER
#define REPORT_FOLDER "../../ImageTestFolder/OpenCVReporter/"

class PMS1_MainExecutor : public MainExecutor, public InitShutdownListener, public IReceiver, public ISystemBroadcasterListener, public IPowerEventListener, public IVimbaCameraListenerHolder {
public:
	PMS1_MainExecutor(){
		LOG_INFO(m_class_name, "%s application (version: %s)", VER_PRODUCTNAME_STR, VER_FILE_VERSION_STR);

		SystemBroadcaster* broadcaster = SystemBroadcaster::getInstance();
		broadcaster->registerEvent("CAMERA_UNPLUG", this);
		broadcaster->registerEvent("CAMERA_PLUGIN", this);
		broadcaster->registerEvent("WINDOWS_SUSPEND", this);
		broadcaster->registerEvent("WINDOWS_RESUME", this);
		broadcaster->registerEvent("REOPEN_CAMERA", this);

		////註冊接受power manage機制
		WindowPowerMonitor* windowPowerMonitor = WindowPowerMonitor::getInstance();
		windowPowerMonitor->registerPowerEventListener(this);

		betterIDController = new BetterIDController();
		commController.setBetterIDController(betterIDController);
		commController.setImageShareWriter(&imageShareWriter);
		/*if (SystemSettings::getInstance()->isEnableMemoryShare()){
			imageShareWriter.init(1388 / 2, 1038 / 2, "pms1_preview_mem");
			imageShareWriter.setImageBitOver8Bit(12);
			commController.setImageShareWriter(&imageShareWriter);
		}*/
	}

	int init(ConfigProfile profile, std::string algoName, std::string cameraType){
		m_algoName = algoName;
		m_cameraType = cameraType;

		int ret = initController(profile, algoName, cameraType);
		if (ret){
			LOG_TRACE(m_class_name, "initController fail!");
			//vimbaCameraListener = new AVT::VmbAPI::Examples::VimbaCameraListener();
			return ret;
		}

		myController->setVimbaCameraListener(vimbaCameraListener);
		myController->setVimbaCameraListenerHolder(this);

		installFunctions();
		setMyControllerOption();

		executeTask("help");
		executeTask("dumpStructure");
		return 0;
	}

	int initZMQ(string java_pub_port, string java_pull_port, string java_stream_port){
		//加入ZMQ
		ZMQClient* zmqClient = ZMQClient::getInstance();
		zmqClient->setReceiveUrl("tcp://127.0.0.1:" + java_pub_port);
		zmqClient->setSendUrl("tcp://*:" + java_pull_port);
		zmqClient->setStreamUrl("tcp://*:" + java_stream_port);
		//zmqClient->setReceiveUrl("tcp://localhost:" + java_pub_port);//5555
		//zmqClient->setSendUrl("tcp://localhost:" + java_pull_port);//5554
		zmqClient->setReceiveCmdPrefix("CAMERA");
		//zmqClient->setEnableAutoReset(true);//設成true的話是為了解 zmq ver4.0.4 兩小時會當掉的問題；2017/5/2測5小時左右沒掛，似乎已經解了
		//zmqClient->showKeepAliveLog(true);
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

	~PMS1_MainExecutor(){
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
		myController->setReportDataExt(".tiff");
		//Jim: 2017/8/8 old version start
		/*if (myController->getReporter() != NULL)
			myController->getReporter()->setReportDataExt(".tiff");*/
		//Jim: 2017/8/8 old version end
		//set to color
		//myController->setCaptureChannel(Color);
		//set flip
		myController->setFlip(b_vertical_flip, b_horizontal_flip);

		if (commDispatcher){
			//link myController to commController;
			commController.setController(myController);
			myController->setCommController(&commController);
		}
	}

	void doMainThread(BOOL b_with_console){
		this->installPreinitFunction();
		//start listen vimba camera
		vimbaCameraListener = new AVT::VmbAPI::Examples::VimbaCameraListener();
		vimbaCameraListener->init();

		if (b_with_console){
			MainExecutor::doMainThread();
		}
		else {
			while (true){
				Sleep(100);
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
		LOG_TRACE(m_class_name, "Release all resources start");
		commController.askForShutdownController();

		keepAliveSender.close();

		if (commDispatcher){
			delete commDispatcher;
			commDispatcher = NULL;
		}
		//Jim: 20190730 為了改code，將其重新啟動，先前測試在某些壓力測試情況下，將myController的deinit取消，才能夠正確的關閉程式。
		if (myController){
			delete myController;
			myController = NULL;
		}
		if (configProfile){
			delete configProfile;
			configProfile = NULL;
		}
		if (vimbaCameraListener){
			vimbaCameraListener->deinit();
			delete vimbaCameraListener;
			vimbaCameraListener = NULL;
		}

		if (betterIDController){
			delete betterIDController;
			betterIDController = NULL;
		}
		//if (zmqCodec)
		//	delete zmqCodec;


		WindowPowerMonitor* windowPowerMonitor = WindowPowerMonitor::getInstance();
		windowPowerMonitor->unregisterPowerEventListener(this);

		UIManager* uiManager = UIManager::getInstance();
		delete uiManager;
		SystemBroadcaster* broadcaster = SystemBroadcaster::getInstance();
		broadcaster->unregisterEvent("CAMERA_UNPLUG", this);
		broadcaster->unregisterEvent("CAMERA_PLUGIN", this);
		broadcaster->unregisterEvent("WINDOWS_SUSPEND", this);
		broadcaster->unregisterEvent("WINDOWS_RESUME", this);
		broadcaster->unregisterEvent("REOPEN_CAMERA", this);
		delete broadcaster;

		imageShareWriter.deinit();
		LOG_TRACE(m_class_name, "Release all resources done!");
	}

	string camera_setting_folder;
	bool b_vertical_flip = false;
	bool b_horizontal_flip = false;

	bool resetVimbaCameraLitener(){
		bool ret = false;
		ret = vimbaCameraListener->deinit();
		if (!ret){
			LOG_ERROR(m_class_name, "Vimba system deinit fail!");
			return false;
		}
		ret = vimbaCameraListener->init();
		if (!ret){
			LOG_ERROR(m_class_name, "Vimba system init fail!");
			return false;
		}
		return true;
		//delete vimbaCameraListener;
		//vimbaCameraListener = new AVT::VmbAPI::Examples::VimbaCameraListener();
		//return vimbaCameraListener;
	}

private:
	string m_class_name = "PMS1_ME";

	AVT::VmbAPI::Examples::VimbaCameraListener* vimbaCameraListener;

	KeepAliveSender keepAliveSender;
	CommController commController;
	//ZMQCodec* zmqCodec;
	MyController* myController = NULL;
	FlowControlConfig* configProfile = NULL;
	ICommDispatcher* commDispatcher = NULL;
	ConfigProfile quickProfile;
	TCHAR searchFolderNoStar[2048];

	BetterIDController* betterIDController;

	boolean b_startNonStopCapture = false;
	boolean b_startPreview = false;

	ImageShareWriter imageShareWriter;

	std::string m_algoName;
	std::string m_cameraType;

	bool b_exit_pressure_test = false;

	void installFunctions(){
		clearMenu();
		//以下為default功能
		installSystemFunction();
		installBasicFunction("Basic");

		if (VimbaCamCapturer* capturer = dynamic_cast<VimbaCamCapturer*>(myController->getCapturer())){
			//以下為Vimba Camera特有功能
			installVimbaFunction("Vimba Camera");
			installVimbaTestFunction("Vimba Camera Test");
		}

		if (FileReader* capturer = dynamic_cast<FileReader*>(myController->getCapturer())){
			installFileReaderFunction("File Reader");
		}
		else {
			installGeneralCameraFunction("General Camera");
			installGeneralCameraTest("General Camera Test");
		}

		// 以下為測項
		installTestFunction("General Test");
	}

	void installBasicFunction(string category){
		add(category, "log","設定log等級，共有all, fatal, ..., none。( level )",
			[&]() -> void {logLevel(); });
		add(category, "dumpStructure","Dump the structure of entire processing line",
			[&]() -> void {dumpStructure(); });
		add(category, "reinit","Reinit structure [Capturer_algorithm]",
			[&]() -> void {reinit(); });
		add(category, "setColor","設定成為讀取彩色模式",
			[&]() -> void {setColor(); });
		add(category, "setBinary","設定成為讀取黑白模式",
			[&]() -> void {setBinary(); });
		add(category, "algo","設定演算法，參數為類別名稱。( className )",
			[&]() -> void {algo(); });
	}

	void installGeneralCameraFunction(string category){
		add(category, "c","啟動辨識 n 張影像。( n )",
			[&]() -> void {c(); });
		add(category, "stop","停止拍攝",
			[&]() -> void {stop(); });
		add(category, "abort","停止拍攝(長曝中止使用，避免圖還是跑出來)",
			[&]() -> void { abort(); });
		add(category, "startPreview","開始預覽。",
			[&]() -> void {startPreview(); });
		add(category, "stopPreview","結束預覽。",
			[&]() -> void {stopPreview(); });
		add(category, "openCamera","開相機。",
			[&]() -> void {open(); });
		add(category, "closeCamera","關相機。",
			[&]() -> void {close(); });
		add(category, "startNonStop","開始持續錄影",
			[&]() -> void {startNonStopCapture(); });
		add(category, "stop","停止持續錄影",
			[&]() -> void {stopNonStopCapture(); });
		add(category, "setImageSize","設定畫面大小",
			[&]() -> void {setImageSize(); });
	}

	void installVimbaFunction(string category){
		add(category, "setRange","設定畫面大小和位移",
			[&]() -> void {setRange(); });
		add(category, "setPixelFormat","設定畫面深度",
			[&]() -> void {setPixelFormat(); });
		add(category, "showTemp","顯示裝置溫度",
			[&]() -> void {showTemp(); });
		add(category, "setFeature","設定feature。( name value )",
			[&]() -> void {setFeature(); });
		add(category, "setExposure","設定ExposureTimeAbs。( time )",
			[&]() -> void {setExposure(); });
		add(category, "setGain","設定Gain value。( value )",
			[&]() -> void {setGain(); });
		add(category, "printPixelFormat","printPixelFormat",
			[&]() -> void {printPixelFormat(); });
	}

	void installVimbaTestFunction(string category){
		add(category, "testInitAutoFocusMode","測試對焦前置處理",
			[&]() -> void {testInitAutoFocusMode(); });
		add(category, "testSetFeature","參數設定測試",
			[&]() -> void {testSetFeature(); });
		add(category, "testCaptureStability","照相穩定性分析",
			[&]() -> void {testCaptureStability(); });
		add(category, "testVimba","testVimba",
			[&]() -> void {testVimba(); });
		add(category, "testReset","testReset",
			[&]() -> void {testReset(); });
		add("Pressure Test", "PTTC001", "Camera system reset pressure test",
			[&]() -> void {PTTC001(); });
		add("Pressure Test", "vimbaPressureTest", "vimbaPressureTest",
			[&]() -> void { vimbaPressureTest(); });
		add("Pressure Test", "exitVimbaTest", "exitVimbaTest",
			[&]() -> void { exitVimbaTest(); });
	}

	void installFileReaderFunction(string category){
		add(category, "s","指定FileReader單張圖片讀取模式，若是all則代表全部。( folder file )",
			[&]() -> void {s(); });
	}

	void installGeneralCameraTest(string category){
		add(category, "testCamera","測試相機類別正確性",
			[&]{ testCamera(); });
		add(category, "testCameraShoot","測試設定拍攝資料夾並拍攝一張相片。",
			[&]() -> void {testCameraShoot(); });
	}

	void installTestFunction(string category){
		add(category, "testReinit","測試切換架構正確性",
			[&]() -> void {testReinit(); });
		add(category, "testGetSameLevelFolder","取出同層的另一個名稱的資料夾",
			[&]() -> void {testGetSameLevelFolder(); });
		add(category, "testBroadcast","測試系統廣播",
			[&]() -> void {testBroadcast(); });
		add(category, "simulateCoverOpen","模擬開蓋訊號傳送",
			[&]() -> void {simulateCoverOpen(); });
		add(category, "testWellCenterDet","testWellCenterDet",
			[&]() -> void {testWellCenterDet(); });
		add(category, "testBetterId","testBetterId",
			[&]() -> void {testBetterId(); });
		add(category, "testAutoFocusProc","testAutoFocusProc",
			[&]() -> void {testAutoFocusProc(); });
		add(category, "testSetFolder","testSetFolder。( folder )",
			[&]() -> void {testSetFolder(); });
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
			algo->initial(1038, 1388, 8, 6000, 1.058820f, 0.312500f);
			algo->setInitialCenterPos(0, 0);
			algo->setMotorPosition(0, 0, 0, false);
			myController->processFolderSingleImg(targetFolder, "2.JPG");
			algo->setMotorPosition(1, 0, 0, false);
			myController->processFolderSingleImg(targetFolder, "3.JPG");
			algo->setMotorPosition(2, 0, 0, false);
			myController->processFolderSingleImg(targetFolder, "4.JPG");
			algo->setMotorPosition(3, 0, 0, false);
			myController->processFolderSingleImg(targetFolder, "8.JPG");
			algo->setMotorPosition(4, 0, 0, false);
			myController->processFolderSingleImg(targetFolder, "9.JPG");
			algo->setMotorPosition(5, 0, 0, false);
			myController->processFolderSingleImg(targetFolder, "10.JPG");
			algo->setMotorPosition(6, 0, 0, false);
			myController->processFolderSingleImg(targetFolder, "11.JPG");
			algo->setMotorPosition(7, 0, 0, false);
			myController->processFolderSingleImg(targetFolder, "12.JPG");
			algo->setMotorPosition(8, 0, 0, false);
			myController->processFolderSingleImg(targetFolder, "15.JPG");
			algo->setMotorPosition(9, 0, 0, false);
			myController->processFolderSingleImg(targetFolder, "16.JPG");
			algo->setMotorPosition(10, 0, 0, false);
			myController->processFolderSingleImg(targetFolder, "17.JPG");
			algo->setMotorPosition(11, 0, 0, false);
			myController->processFolderSingleImg(targetFolder, "18.JPG");
			algo->setMotorPosition(12, 0, 0, false);
			myController->processFolderSingleImg(targetFolder, "19.JPG");
			algo->setMotorPosition(13, 0, 0, false);
			myController->processFolderSingleImg(targetFolder, "22.JPG");
			algo->setMotorPosition(14, 0, 0, false);
			myController->processFolderSingleImg(targetFolder, "23.JPG");
			algo->setMotorPosition(15, 0, 0, false);
			myController->processFolderSingleImg(targetFolder, "24.JPG");
			algo->setMotorPosition(16, 0, 0, false);
			myController->processFolderSingleImg(targetFolder, "25.JPG");
			algo->setMotorPosition(17, 0, 0, false);
			myController->processFolderSingleImg(targetFolder, "26.JPG");
			algo->setMotorPosition(18, 0, 0, false);
			myController->processFolderSingleImg(targetFolder, "30.JPG");
			algo->setMotorPosition(19, 0, 0, false);
			myController->processFolderSingleImg(targetFolder, "31.JPG");
			algo->setMotorPosition(20, 0, 0, false);
			myController->processFolderSingleImg(targetFolder, "32.JPG");
			algo->setMotorPosition(21, 0, 0, false);
			float offsetX, offsetY;
			algo->outputWellCenterOffset(offsetX, offsetY);
			printf("%f, %f\n", offsetX, offsetY);
			algo->release();
		}
	}

	void testBetterId(){
		string targetFolder = "A1";
		if (PMS1_BetterId* algo = dynamic_cast<PMS1_BetterId*>(myController->getAlgorithm())){
			algo->setCommController(&commController);
			algo->setImageSaver(myController->getImageSaver());
			algo->initial(1038, 1388);
			algo->setPictureFlag(0);
			algo->setFastIdParams(0, 1, 1, 27, 0.95);
			myController->processFolderSingleImg(targetFolder, "16.JPG");
			algo->setPictureFlag(1);
			myController->processFolderSingleImg(targetFolder, "16_1_FL.JPG");
			algo->setPictureFlag(2);
			myController->processFolderSingleImg(targetFolder, "16_1_FL.JPG");
			algo->sendResult();
			algo->release();
		}
	}

	void testBetterId2(){
		if (PMS1_BetterId* algo = dynamic_cast<PMS1_BetterId*>(betterIDController->getAlgorithm())){
			algo->setCommController(&commController);
			algo->initial(1038, 1388);
			algo->setPictureFlag(0);
			algo->setFastIdParams(0, 1, 1, 27, 0.95);
			algo->setImageBits(12);
			//betterIDController->doRecog("D:/experiment/PMS1/NRAS_RAW_20170706_1/TEST1/16.JPG");
			betterIDController->doRecog("D:/experiment/PMS1/NRAS_RAW_20170706_1/TEST1/debug1.tiff");
			Sleep(2000);
			algo->setPictureFlag(1);
			//betterIDController->doRecog("D:/experiment/PMS1/NRAS_RAW_20170706_1/TEST1/16_1_FL.JPG");
			betterIDController->doRecog("D:/experiment/PMS1/NRAS_RAW_20170706_1/TEST1/debug2.tiff");
			Sleep(2000);
			algo->setPictureFlag(2);
			//betterIDController->doRecog("D:/experiment/PMS1/NRAS_RAW_20170706_1/TEST1/16_2_FL.JPG");
			betterIDController->doRecog("D:/experiment/PMS1/NRAS_RAW_20170706_1/TEST1/debug3.tiff");
			Sleep(2000);
			algo->sendResult();
			algo->release();
		}
	}

	void testBetterId3(){
		if (PMS1_BetterId* algo = dynamic_cast<PMS1_BetterId*>(betterIDController->getAlgorithm())){
			algo->setCommController(&commController);
			int example = 0;
			cin >> example;
			if (example == 0){ // 12bit mono
				algo->initial(1388, 1038);
				algo->setPictureFlag(0);
				algo->setFastIdParams(0, 1, 1, 27, 0.95);
				algo->setImageBits(12);
				betterIDController->doRecog("D:/experiment/PMS1/NRAS_RAW_20170706_1/TEST1/debug1.tiff");
			}
			else if (example == 1){ // 8bit rgb
				algo->initial(1038, 1388);
				algo->setPictureFlag(0);
				algo->setFastIdParams(0, 1, 1, 27, 0.95);
				algo->setImageBits(8);
				betterIDController->doRecog("D:/experiment/PMS1/NRAS_RAW_20170706_1/TEST1/16.JPG");
			}
			else if (example == 2){ // 8bit mono
				algo->initial(1388, 1038);
				algo->setFastIdParams(0, 1, 1, 27, 0.95);
				algo->setImageBits(8);
				//algo->setMode(6);
				// 8bit mono image, v7 will crash
				betterIDController->doRecog("D:\\sync\\PROJECT\\PMS1\\Dexipher2\\submodule\\plexbio-p1000-camera\\target\\test-classes\\18.jpg");
			}
			Sleep(3000);
			algo->sendResult();
			algo->release();
		}
	}

	void testBetterIdParam(){
		if (PMS1_BetterId* algo = dynamic_cast<PMS1_BetterId*>(betterIDController->getAlgorithm())){
			algo->setCommController(&commController);
			int bits = 0;
			cin >> bits;
			int mode = 0;
			cin >> mode;
			int flu = 0;
			cin >> flu;
			string path;
			cin >> path;
			cout << "-- start recog --" << endl;
			algo->initial(1388, 1038);
			algo->setPictureFlag(flu);
			algo->setFastIdParams(0, 1, 1, 27, 0.95);
			algo->setImageBits(bits);
			algo->setMode(mode);
			betterIDController->doRecog(path);
			algo->sendResult();
			algo->release();
			cout << "-- finish recog --" << endl;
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
		myController->setImageSize(w, h);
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
		myController->changeAlgoAndReconnect("MyAlgorithm");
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

	void testReset(){
		myController->resetSystem();
	}

	void PTTC001(){
		for (int i = 0; i < 100000; i++){
			myController->resetSystem();
			LOG_INFO(m_class_name, "------ TestTime: %d ------", i);
		}
		LOG_INFO(m_class_name, "Finish test");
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
			LOG_DEBUG(m_class_name, "%s", inside.c_str());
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
				LOG_DEBUG(m_class_name, "失敗 超時 %d", passTime);
			}
		}

		reporter->setReceiver(NULL);

		LOG_DEBUG(m_class_name, "共拍攝 %d 次，未在時間內到達 %d 次", totalCount, failCount);
	}

	static void pressureTestThread(PMS1_MainExecutor* me){
		int total = 100000;
		int i = 0;
		CaptureErrorType err = Success;

		while (i < total && !me->b_exit_pressure_test){
			err = me->myController->prepareToSetFeatureValue();
			if (err != Success){
				LOG_ERROR(me->m_class_name, "fail to do prepareToSetFeatureValue()");
				break;
			}
			if (i % 2 == 0){
				me->myController->setFeatureValue("PixelFormat", "17301505");
				me->myController->setFeatureValue("ExposureTimeAbs", "250");
				me->myController->setFeatureValue("Gain", "0");
			}
			else {
				me->myController->setFeatureValue("PixelFormat", "17825797");
				me->myController->setFeatureValue("ExposureTimeAbs", "500000");
				me->myController->setFeatureValue("Gain", "0");
			}
			err = me->myController->afterSetFeatureValueDone();
			if (err != Success){
				LOG_ERROR(me->m_class_name, "fail to do afterSetFeatureValueDone()");
				break;
			}
			int captureTimes = rand() % 10;
			int captured = 0;
			while (captured <= captureTimes){
				err = me->myController->checkPicture(1);
				if (err != Success){
					LOG_ERROR(me->m_class_name, "fail to do checkPicture()");
					break;
				}
				if (i % 2 == 0)
					Sleep(250);
				else
					Sleep(1200);
				captured++;
			}
			if (err != Success)
				break;
			i++;
			LOG_TRACE(me->m_class_name, "test %d captureTimes: %d", i, captureTimes);
		}

		me->stopPreview();

		LOG_TRACE(me->m_class_name, "==================================");
		if (me->b_exit_pressure_test){
			LOG_TRACE(me->m_class_name, "user cancel! executed %d times", i);
		}
		else {
			if (i == 100000){
				LOG_TRACE(me->m_class_name, "pass! executed %d times", i);
			}
			else {
				LOG_ERROR(me->m_class_name, "fail! executed %d times, err:%s", i, ICapturer::errorCodeToString(err).c_str());
			}
		}
		LOG_TRACE(me->m_class_name, "==================================");
	}

	void vimbaPressureTest(){
		b_exit_pressure_test = false;

		std::thread t(pressureTestThread, this);
		t.detach();
	}

	void exitVimbaTest(){
		b_exit_pressure_test = true;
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

	void testSetFolder(){
		string folder;
		cin >> folder;
		myController->setReportFolderPath(folder.c_str());
	}

	virtual void onEvent(string const& eventID, std::string const& extra) override {
		LOG_TRACE(m_class_name, "onEvent: %s %s", eventID.c_str(), extra.c_str());		
		if (eventID.compare("CAMERA_UNPLUG") == 0){
			commController.askForShutdownController();
			LOG_TRACE(m_class_name, "myController %p", myController);
			if (myController){
				LOG_TRACE(m_class_name, "myController->getCameraId() %s", myController->getCameraId().c_str());
				if (extra.empty() || extra.compare(myController->getCameraId()) == 0 || myController->getCameraId().empty()){
					LOG_TRACE(m_class_name, "start deleteMyController");
					//myController->ignoreSomeCloseProcedure();
					delete myController;
					myController = NULL;
				}
			}
			b_startNonStopCapture = false;
			b_startPreview = false;
			installPreinitFunction();
			executeTask("help");
			//LOG_TRACE(m_class_name, "CAMERA_UNPLUG, restart VimbaCameraListener()");
			//vimbaCameraListener = new AVT::VmbAPI::Examples::VimbaCameraListener();
		} else if (eventID.compare("CAMERA_PLUGIN") == 0){
			if (myController == NULL)
				onInit();
			else
				LOG_TRACE(m_class_name, "camera is already plugin, ignore this signal!");
		} else if (eventID.compare("WINDOWS_SUSPEND") == 0){
			if (myController)
				myController->onSuspend();
		} else if (eventID.compare("WINDOWS_RESUME") == 0){
			if (myController)
				myController->onResume();
		} else if (eventID.compare("REOPEN_CAMERA") == 0){
			if (myController)
				myController->reopenCamera();
		}
	}

	virtual void onStart() override {};
	virtual void onStop() override { b_got_img = true; };
	virtual void imgInput(cv::Mat* img, std::string* metadata) override {};

	void installPreinitFunction(){
		clearMenu();
		installSystemFunction();

		add("Init", "init","Initialize the main controller.",
			[&]{ onInit(); });
		add("Init", "testBetterId2","testBetterId2",
			[&]{ testBetterId2(); });
		add("Init", "testBetterId3","testBetterId3 ( case )",
			[&]{ testBetterId3(); });
		add("Init", "testBetterIdParam", "testBetterIdParam ( bits, mode(0,6,7), flu(0,1), path )",
			[&]{ testBetterIdParam(); });
	}

	virtual void onInit() override{
		this->setIgnoreCmd(true);
		/*if (vimbaCameraListener){
			delete vimbaCameraListener;
			vimbaCameraListener = NULL;
		}*/
		//reset the error code cause by previous init.
		commDispatcher->resetErrorCode();

		int ret = init(Capturer_algorithm, //Capturer_algorithm, //FileReader_algorithm, //Capturer_algorithm_no_buffer,
			AlgoPMS1_AutoFocus, //AlgoPMS1_AutoFocus, //_AutoFocusLowLight, //_AutoFocusAlgo,
			CameraTypeVimba);//CameraTypeVimba);
		this->setIgnoreCmd(false);
	}

	//IPowerEventListener
	virtual void onSuspend() override{
		SystemBroadcaster* broadcaster = SystemBroadcaster::getInstance();
		broadcaster->broadcast("WINDOWS_SUSPEND");
	}

	virtual void onResume() override{
		SystemBroadcaster* broadcaster = SystemBroadcaster::getInstance();
		broadcaster->broadcast("WINDOWS_RESUME");
	}
};

#endif // end of PMS1_MAIN_EXECUTOR_H_