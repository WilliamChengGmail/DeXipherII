#include "PMS1_Controller.h"
#if _WIN64
#include "ImageCapturerTimerX64.h"
#endif
#include "ICapturerFactory.h"
#include "AlgorithmFactory.h"
#include "MyAlgorithm.h"
#include "PMS1_AutoFocus.h"
#include "PMS1_BetterId.h"
#include "PMS1_WellCenterDet.h"
#include "PMS1_CameraPreviewer.h"

MyController::MyController()
{
	class_name = "MyController";
	m_reporter = NULL;
	m_saver = new PMS1_ImageSaveReporter();
	LOG_TRACE(class_name, "Constructor");
	installCamera();
	installAlgorithm();
}

MyController::~MyController()
{
	if (m_cp->algo_enable){
		if (m_reporter){
			delete m_reporter;
			m_reporter = NULL;
		}
		if (m_bufferedReceiver){
			delete m_bufferedReceiver;
			m_bufferedReceiver = NULL;
		}
	}
	delete m_saver;
	LOG_TRACE(class_name, "Destroyed");
}

void MyController::installCamera(){
	LOG_TRACE(class_name, "================ Register ICapturer ==================");
#if _WIN64
	ICapturerRegister<ImageCapturerX64>::doRegister(CameraTypeOpenCV);
	ICapturerRegister<ImageCapturerTimerX64>::doRegister(CameraTypeOpenCVTimer);
#endif
	ICapturerRegister<VimbaCamCapturer>::doRegister(CameraTypeVimba);
	LOG_TRACE(class_name, "======================================================");
}

void MyController::installAlgorithm(){
	LOG_TRACE(class_name, "================ Register Algorithm ==================");
	AlgorithmRegister<MyAlgorithm>::doRegister(AlgoMyAlgorithm);
	AlgorithmRegister<PMS1_AutoFocus>::doRegister(AlgoPMS1_AutoFocus);
	AlgorithmRegister<PMS1_BetterId>::doRegister(AlgoPMS1_BetterId);
	AlgorithmRegister<PMS1_WellCenterDet>::doRegister(AlgoPMS1_WellCenterDet);
	LOG_TRACE(class_name, "======================================================");
}

int MyController::init(FlowControlConfig* cp){

	//VimbaCamCapturer::enableGevSCPSPacketSize(true, "1500");

	int ret = GeneralCamController::init(cp);
	VimbaCamCapturer* capturer = checkIsVimbaCamera();
	if (capturer != NULL){
		previewer = new PMS1_CameraPreviewer();
		vimbaCapture = capturer;
		capturer->setCameraPreviewer(previewer);
	}
	return ret;
}

void MyController::setVimbaCameraListener(AVT::VmbAPI::Examples::VimbaCameraListener* vimbaCameraListener){
	if (vimbaCapture != NULL){
		vimbaCapture->setVimbaCameraListener(vimbaCameraListener);
	}
}

void MyController::ignoreSomeCloseProcedure(){
	if (vimbaCapture != NULL) {
		vimbaCapture->ignoreSomeCloseProcedure();
	}
}

void MyController::setupPreview(bool b_show_preview, bool b_send_preview){
	if (previewer != NULL){
		previewer->setShowPreview(b_show_preview);
		previewer->setEnableStream(b_send_preview);
	}
}

IReceiver* MyController::getAlgorithmReceiver(){
	if (m_reporter == NULL){
		m_reporter = new MyReporter();//輸出者		
		//將儲存放到另一個thread中
		m_bufferedReceiver = new BufferedReceiver();
		m_bufferedReceiver->setDelayConsume(0);
		m_reporter->setReceiver(m_bufferedReceiver);
		m_bufferedReceiver->setReceiver(m_saver);
	}
	return m_reporter;
}

void MyController::setAutoStopCapture(boolean b)
{
	if (m_reporter != NULL){
		if (b)
			m_reporter->setICapturer(iCapturer);//不備份的話再執行中斷機制，不然會存不到全部的圖
		else
			m_reporter->setICapturer(NULL);
	}
}


CaptureErrorType MyController::setReportFolderPath(LPCTSTR folderPath)
{
	if (!m_saver->setCaptureFolder(folderPath))
		return CreateFolderFail;
	if (m_cp->algo_enable){
		if (!m_reporter->setReportDataPath(folderPath))
			return CreateFolderFail;
	}
	return Success;
}

CaptureErrorType MyController::initToAutoFocusMode(){
	if (vimbaCapture != NULL) {
		if (Success != vimbaCapture->prepareToSetFeatureValue())
				return CaptureFail;
		//if (Success != capturer->setPixelFormat("Mono8"))
		//	return CaptureFail;
		if (Success != vimbaCapture->setFeatureValue("PixelFormat", "17301505"))
			return CaptureFail;
		if (Success != vimbaCapture->setFeatureValue("Gain", "20"))
			return CaptureFail;
		if (Success != vimbaCapture->afterSetFeatureValueDone())
			return CaptureFail;
	}
	return Success;
}

CaptureErrorType MyController::doCameraShoot(){
	ImageChannel originChannel = iCapturer->getImageChannel();
	this->m_reporter->setOriginChannel(originChannel);
	iCapturer->cameraShootCmd(1);

	//VimbaCamCapturer* capturer = checkIsVimbaCamera();
	//if (capturer != NULL){
	//	if (Success != capturer->setCameraBestResolution())
	//		return CaptureFail;
	//}

	return this->checkPicture(1);	
}

CaptureErrorType MyController::doColorCameraShoot(){
	ImageChannel originChannel = iCapturer->getImageChannel();
	this->m_reporter->setOriginChannel(originChannel);

	if (originChannel != Color)
		this->setCaptureChannel(Color);

	iCapturer->cameraShootCmd(1);
	return this->checkPicture(1);
}

void MyController::setAlgoShow(bool b){
	if (IAlgorithm* iAlgo = dynamic_cast<IAlgorithm*>(m_algorithm)){
		iAlgo->showAlgoView(b);
	}
	else{
		LOG_WARN(class_name, "ICapturer is not a IAlgorithm");
	}
}

CaptureErrorType MyController::abortShoot(){
	CaptureErrorType ret = Success;
	ret = this->stopFrameCapture();
	if (ret != Success)return ret;
	ret = this->prepareToSetFeatureValue();
	if (ret != Success)return ret;
	ret = this->afterSetFeatureValueDone();
	return ret;
}

CaptureErrorType MyController::reloadCameraSetting(){
	if (vimbaCapture != NULL) {
		return vimbaCapture->reloadCameraSetting();
	}
	return OpenFail;
}

CaptureErrorType MyController::resetSystem(){
	LOG_INFO(class_name, "== ResetSystem start ==");
	closeCamera();
	//if (ensureResetVimba() != Success)
	//	return OpenFail;
	int retry_time = 0;
	while (openCamera() != Success){
		retry_time++;
		LOG_ERROR(class_name, "openCamera fail! while resetSystem! %d", retry_time);
		closeCamera();
		//if (ensureResetVimba() != Success)
		//	return OpenFail;
		Sleep(1000);
		if (retry_time > 1000)
			return OpenFail;
	}
	//setVimbaCameraListener(vimbaCameraListener);
	LOG_INFO(class_name, "== ResetSystem end ==");
	return Success;
}

CaptureErrorType MyController::ensureResetVimba(){
	int retry_time = 0;
	while (!m_holder->resetVimbaCameraLitener()){
		LOG_ERROR(class_name, "reset vimba fail! retry %d", retry_time);
		Sleep(1000);
		if (retry_time > 1000)
			return OpenFail;
	}
	return Success;
}

CaptureErrorType MyController::reopenCamera(){
	this->setCameraBusy(true);
	this->closeCamera();
	this->openCamera();
	this->setCameraBusy(false);
	return Success;
}

// DISCamera 特有功能
// 初始化
//			if (DISCamCapturer* capturer = dynamic_cast<DISCamCapturer*>(iCapturer)){
//				//DISCamCapturer init
//				//初始化相機參數
//				//this->setAutoFocus(false);
//				//this->setFocus(120); //設為最近焦 //舊相機 120 //新相機 100(112)
//				this->setAutoFocusArea(49, 106, 163, 60); //自動設定為試管的位置
//				//this->focusOnce();
//				int focusValue = LiquidAlgo::get_param_int(KEY_DEFAULT_FOCUS_VALUE);
//				this->setFocus(focusValue);
//				//設定roi
//				int imageWidth = 1280;
//				int imageHeight = 720;
//				int roi_w = 1280;
//				int roi_h = 280;
//				this->setROI(0, (imageHeight - roi_h) / 2, roi_w, roi_h);
//			}

VimbaCamCapturer* MyController::checkIsVimbaCamera(){
	ICapturer* iCapturer = getCapturer();
	if (VimbaCamCapturer* capturer = dynamic_cast<VimbaCamCapturer*>(iCapturer)){
		return capturer;
	}
	else{
		LOG_WARN(class_name, "ICapturer is not a Vimba Camera");
		return NULL;
	}
}

void MyController::setImageSize(int width, int height)
{
	//OpenCV是切換拍照模式
	//IDS是切換拍照模式	
	//Vimba是縮減拍照的範圍	
	iCapturer->setImageSize(width, height);
}

void MyController::setROI(int x, int y, int width, int height)
{
	ICapturer* iCapturer = getCapturer();
	iCapturer->setROI(x, y, width, height);
}

bool MyController::captureCanChangeFocus(){
	return iCapturer->canChangeFocus();
}

int MyController::getWidthMax(){
	return iCapturer->getWidthMax();;
}

int MyController::getHeightMax(){
	return iCapturer->getHeightMax();
}

CaptureErrorType MyController::setImgOffsetAndSize(int x, int y, int width, int height){
	if (vimbaCapture != NULL) {
		return vimbaCapture->setImgOffsetSize(x, y, width, height);
	}
	return CaptureFail;
}

void MyController::setPixelFormat(string name){
	if (vimbaCapture != NULL) {
		vimbaCapture->setPixelFormat(name);
	}
}

void MyController::printPixelFormat(){
	if (vimbaCapture != NULL) {
		vimbaCapture->printPixelFormat();
	}
}

void MyController::showDeviceTemperature(){
	if (vimbaCapture != NULL) {
		double temp = vimbaCapture->getDeviceTemperature();
		LOG_TRACE(class_name, "Camera temperature is %.2f", temp);
	}
}

CaptureErrorType MyController::prepareToSetFeatureValue(){
	if (vimbaCapture != NULL) {
		return vimbaCapture->prepareToSetFeatureValue();
	}
	return OpenFail;
}

CaptureErrorType MyController::afterSetFeatureValueDone(){
	if (vimbaCapture != NULL) {
		return vimbaCapture->afterSetFeatureValueDone();
	}
	return OpenFail;
}

CaptureErrorType MyController::setFeatureValue(string name, string value){
	if (vimbaCapture != NULL) {
		return vimbaCapture->setFeatureValue(name, value);
	}
	return OpenFail;
}

void MyController::setFlip(bool vertical_flip, bool horizontal_flip){
	ICapturer* iCapturer = getCapturer();
	iCapturer->setFlip(vertical_flip, horizontal_flip);
}

void MyController::setReportDataExt(string type){
	m_saver->setImageType(type);
	if (m_reporter != NULL)
		m_reporter->setReportDataExt(type);
}

//==================== zmq =======================
void MyController::setCommController(ICommController* sender) {
	if (m_reporter != NULL)
		m_reporter->setCommController(sender);
	if (previewer != NULL)
		previewer->setCommDispatcher(sender);
}

bool MyController::isCameraBusy(){
	return b_camera_busy;
}

void MyController::setCameraBusy(bool b){
	b_camera_busy = b;
}

void MyController::onSuspend(){
	if (vimbaCapture != NULL){
		vimbaCapture->onSuspend();
	}
}

void MyController::onResume(){
	if (vimbaCapture != NULL){
		vimbaCapture->onResume();
	}
}

string MyController::getCameraId(){
	if (vimbaCapture != NULL){
		return vimbaCapture->getCameraId();
	}
	LOG_TRACE(class_name, "This is not a vimbaCapture or open fail! return null");
	return "";
}

void MyController::setVimbaCameraListenerHolder(IVimbaCameraListenerHolder* holder){
	m_holder = holder;
}
