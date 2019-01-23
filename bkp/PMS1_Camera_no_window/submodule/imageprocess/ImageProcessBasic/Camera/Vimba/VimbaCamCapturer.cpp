#include "VimbaCamCapturer.h"
#include "CommandBuilder.h"
#include "UIManager.h"

using namespace std;

VimbaCamCapturer::VimbaCamCapturer() {
	m_class_name = "VimbaCamCapturer";
	LOG_TRACE(m_class_name, "Constructor");
	LOG_TRACE(m_class_name, "Vimba version V%s", apiController.GetVersion());
	m_receiver = NULL;

	InitializeConditionVariable(&cv);
	InitializeCriticalSection(&csLock);
	//起始命令接受機制
	DWORD dwThreadID;
	m_cmd_thread = CreateThread(
		NULL,              // default security
		0,                 // default stack size
		(LPTHREAD_START_ROUTINE)this->camControlThreadFunc,        // name of the thread function
		(LPVOID)this,              // no thread parameters
		0,                 // default startup flags
		&dwThreadID);
	//end of 起始命令接受機制

	////註冊接受power manage機制
	//WindowPowerMonitor* windowPowerMonitor = WindowPowerMonitor::getInstance();
	//windowPowerMonitor->registerPowerEventListener(this);

	InitializeCriticalSection(&toggleLock);

	m_camera_previewer = new CameraPreviewer();
}

VimbaCamCapturer::~VimbaCamCapturer() {
	
	while(b_suspending){
		LOG_TRACE(m_class_name, "destroying -> wait for suspending...");
		Sleep(100);
	}

	/*WindowPowerMonitor* windowPowerMonitor = WindowPowerMonitor::getInstance();
	windowPowerMonitor->unregisterPowerEventListener(this);*/

	b_destroying = true;

	closeCamera();	
	bExit = true;
	WakeAllConditionVariable(&cv);
	WaitForSingleObject(m_cmd_thread, INFINITE);
	CloseHandle(m_cmd_thread);
	DeleteCriticalSection(&csLock);

	DeleteCriticalSection(&toggleLock);

	if (m_camera_previewer)
		delete m_camera_previewer;
	LOG_TRACE(m_class_name, "Destroyed");
}

void VimbaCamCapturer::setCameraSettingFolder(std::string setting_folder){ 
	m_setting_folder = setting_folder; 
	apiController.setCameraSettingFolder(this->m_setting_folder);
};

void VimbaCamCapturer::camControlFunc() {
	while (!bExit){
		EnterCriticalSection(&csLock);
		SleepConditionVariableCS(&cv, &csLock, INFINITE);
		if (b_doStop){
			b_doStop = false;
			stopFrameCaptureWithoutOnStop();
		}
		if (b_detecting_black_frame){
			resetBuffer();
			b_detecting_black_frame = false;
		}
		LeaveCriticalSection(&csLock);
	}
}

CaptureErrorType VimbaCamCapturer::openCamera(int cameraNumber) {
	LOG_TRACE(m_class_name, "openCamera");
	EnterCriticalSection(&toggleLock);
	m_cameraNumber = cameraNumber;

	/*VmbErrorType err = apiController.StartUp();
	if (VmbErrorSuccess != err){
		std::string strError = apiController.ErrorCodeToMessage(err);
		LOG_ERROR(m_class_name, "An error occurred: %s", strError);
	}

	err = apiController.registerCameraObserver();
	if (VmbErrorSuccess != err){
		std::string strError = apiController.ErrorCodeToMessage(err);
		LOG_ERROR(m_class_name,"RegisterCameraListObserver Failed, Error: %s", strError);
	}*/

	Sleep(m_wait_for_suspend);//only for power suspend 

	AVT::VmbAPI::CameraPtrVector cameras = apiController.GetCameraList();
	if (cameras.empty()){
		LOG_ERROR(m_class_name, "An error occurred: %s", "VmbErrorNotFound");
	} else {
		std::string strCameraID;
		if (VmbErrorSuccess == cameras[cameraNumber]->GetID(strCameraID)) {
			Config.setCameraID(strCameraID);
			
			LOG_TRACE(m_class_name, "Opening camera with ID: %s", Config.getCameraID().c_str());
			if (VmbErrorSuccess == apiController.OpenCamera(Config.getCameraID().c_str(), Config, this))
				LeaveCriticalSection(&toggleLock);
				return Success;
		}
	}
	LeaveCriticalSection(&toggleLock);
	return OpenFail;
}

CaptureErrorType VimbaCamCapturer::closeCamera() {
	if(b_closing){
		LOG_TRACE(m_class_name, "closeCamera return, reason: isClosing!");
		return Success;
	}
	CaptureErrorType ret = Success;
	EnterCriticalSection(&toggleLock);
	b_closing = true;
	if (apiController.isCameraOpen()){
		stopAll();
		if (apiController.CloseCamera() != VmbErrorSuccess){
			LOG_ERROR(m_class_name, "closeCamera fail!");
			ret = CloseFail;
		}
	}
	/*if (apiController.ShutDown() != VmbErrorSuccess){
		LOG_TRACE(m_class_name, "Vimbasystem shutdown fail!");
		ret = CloseFail;
		}*/
	b_closing = false;
	LeaveCriticalSection(&toggleLock);
	return ret;
}

CaptureErrorType VimbaCamCapturer::startFrameCapture(int num){
	b_prevent_preview_leak_flag = true;
	m_bNeedStop = true;
	m_numOfCapture = num;
	if (m_receiver)
		m_receiver->onStart();	
	if (chrono::duration_cast<chrono::milliseconds>(chrono::steady_clock::now() - m_capture_startTime).count() > 5000){
		resetRememberFirstFrameTime();
	}
	m_capture_startTime = chrono::steady_clock::now();
	if (Success != toggleCapture(true)){
		if (m_receiver)
			m_receiver->onStop();
		return CaptureFail;
	}
	return Success;
}

void VimbaCamCapturer::stopFrameCapture(){
	m_bNeedStop = false;
	m_numOfCapture = 0;
	toggleCapture(false);
	if (m_receiver)
		m_receiver->onStop();
}

void VimbaCamCapturer::stopFrameCaptureWithoutOnStop(){
	m_bNeedStop = false;
	m_numOfCapture = 0;
	toggleCapture(false);
}

void VimbaCamCapturer::doStop(){
	if (m_bNeedStop && m_numOfCapture == 0) {
		b_doStop = true;
		b_do_onStop = true;
		WakeConditionVariable(&cv);
	}
}

static void showFPS(cv::Mat& smallMat, double fps){
	//LOG_TRACE(m_class_name, "fps:%f", fps);
	std::ostringstream strs;
	strs.precision(2);
	strs << "fps:" << fps;
	std::string text = strs.str();
	int fontFace = FONT_HERSHEY_PLAIN;
	double fontScale = 1;
	int thickness = 1;
	int scaleValue = 255;
	if (smallMat.type() == CV_16UC1)
		scaleValue = 65536;

	putText(smallMat, text, Point(5, 15), fontFace, fontScale,
		Scalar::all(scaleValue), thickness, 8);
}

void VimbaCamCapturer::setCameraPreviewer(CameraPreviewer* new_previewer){
	if (m_camera_previewer)
		delete m_camera_previewer;
	m_camera_previewer = new_previewer;
}

void VimbaCamCapturer::showPreview(cv::Mat& mat){
	if (m_isPreview){
		int displayReduceRatio = 4;
		if (mat.cols / displayReduceRatio < 500)
			displayReduceRatio = 2;
		cv::Mat smallMat;
		cv::resize(mat, smallMat,
			cv::Size(mat.cols / displayReduceRatio, mat.rows / displayReduceRatio), 0, 0, cv::INTER_LINEAR);
		m_camera_previewer->openPreviewWindow();
		
		if (b_adjust_preview_brightness){
			if (apiController.getCachedPixelFormat() == AVT::VmbAPI::Examples::PixelFormat_Mono14){
				smallMat.convertTo(smallMat, CV_16UC1, 4);
			}else if (apiController.getCachedPixelFormat() == AVT::VmbAPI::Examples::PixelFormat_Mono12){
				smallMat.convertTo(smallMat, CV_16UC1, 16);
			}
		}

		if (b_show_fps){
			double fps;
			apiController.GetStatFrameRate(fps);
			showFPS(smallMat, fps);
		}

		m_camera_previewer->showPreview(smallMat);
		
		smallMat.release();
	}
}

void VimbaCamCapturer::flipImage(cv::Mat& mat){
	if (!b_vertical_flip && !b_horizontal_flip) return;

	cv::Mat dst = cv::Mat(mat.rows, mat.cols, mat.type());
	if ( b_vertical_flip && b_horizontal_flip ){
		cv::flip(mat, dst, -1);
		mat.release();
		mat = dst;
	} else if ( b_vertical_flip && !b_horizontal_flip ){
		cv::flip(mat, dst, 0);
		mat.release();
		mat = dst;
	} else if ( !b_vertical_flip && b_horizontal_flip ){
		cv::flip(mat, dst, 1);
		mat.release();
		mat = dst;
	} 
}

void VimbaCamCapturer::doPassImg(cv::Mat& mat){
	doCount();
	doStop();
	string command = getMetaData();
	m_receiver->imgInput(&mat, &command);
	if (b_do_onStop){
		m_receiver->onStop();
		b_do_onStop = false;
	}
}

void VimbaCamCapturer::onFrame(cv::Mat& mat){
	//LOG_DEBUG(m_class_name, "debug_black_frame_count %d", debub_black_frame_count);
	if (detect_black_frame(mat))
		return;
	flipImage(mat);
	showPreview(mat);

	if (isNeedImg()){
		if (m_isPreview){ // preview 時防止第一張照片漏出
			if (!b_prevent_preview_leak_flag){
				doPassImg(mat);
			}
			if (b_prevent_preview_leak_flag){
				LOG_DEBUG(m_class_name, "drop one image");
				b_prevent_preview_leak_flag = false;
			}
		} else {
			if (b_enable_prevent_img_leak)
				preventImgLeak(mat);
			else
				doPassImg(mat);
		}
	}
	b_skip_remember_first_frame = false;
}

void VimbaCamCapturer::preventImgLeak(cv::Mat& mat){
	long long first_frameTime = chrono::duration_cast<chrono::milliseconds>(chrono::steady_clock::now() - m_capture_startTime).count();

	if (first_frameTime < m_remember_first_frame_time){
		LOG_DEBUG(m_class_name, "drop one image %lld", first_frameTime);
	}
	else {
		if (m_remember_first_frame_time == 0 && !b_skip_remember_first_frame){
			m_remember_first_frame_time = first_frameTime - 20;
			LOG_DEBUG(m_class_name, "update m_remember_first_frame_time: %d", m_remember_first_frame_time);
		}
		doPassImg(mat);
	}
}

bool VimbaCamCapturer::detect_black_frame(cv::Mat& frame){
	if (cv::countNonZero(frame) < 1){
		LOG_ERROR(m_class_name, "found black frame!");
		debub_black_frame_count++;
		if (!b_detecting_black_frame){
			b_detecting_black_frame = true;
			LOG_ERROR(m_class_name, "start to reset frame!");
			WakeConditionVariable(&cv);
		}
		return true;
	}
	return false;
}

CaptureErrorType VimbaCamCapturer::toggleCapture(boolean isOpen){
	EnterCriticalSection(&toggleLock);	
	
	LOG_TRACE(m_class_name, "toggleCapture %d m_isLive %d", isOpen, m_isLive);
	if (isOpen){ // 要開的情況，有人要開而在沒開的情況下就開
		if (m_isLive == false){
			m_isLive = true;
			//VmbErrorType err = apiController.StartContinuousImageAcquisition(Config, m_receiver, this);
			VmbErrorType err = apiController.StartCapture();
			if (VmbErrorSuccess != err){
				LOG_ERROR(m_class_name, "StartCapture fail: %s\n Execute StopCapture cmd!", apiController.ErrorCodeToMessage(err).c_str());
				apiController.StopCapture(); // 20171012 解決傳輸過慢時問題，中止傳輸
				m_isLive = false;
				LeaveCriticalSection(&toggleLock);
				return CaptureFail;
			}
		}
	}
	else{ // 要關的情況，兩者都關的情況下再關
		if (m_numOfCapture == 0 && m_isPreview == false && m_isLive){
			m_isLive = false;
			//apiController.StopContinuousImageAcquisition();
			VmbErrorType err = apiController.StopCapture();
		}
	}

	LeaveCriticalSection(&toggleLock);
	return Success;
}

void VimbaCamCapturer::preview(int cameraIdx){
	if (!m_isPreview){
		m_isPreview = true;
		toggleCapture(true);
	}
}

void VimbaCamCapturer::stopPreview(){
	if (m_isPreview){
		m_isPreview = false;
		closePreviewWindow();
		toggleCapture(false);
	}
}

void VimbaCamCapturer::closePreviewWindow(){
	m_camera_previewer->closePreviewWindow();	
}

void VimbaCamCapturer::setImageSubFolder(string folderPath){
	m_imgSubFolder = folderPath;
}

bool VimbaCamCapturer::isCameraOpend(){ 
	return apiController.isCameraOpen(); 
}

void VimbaCamCapturer::startNonStopMode(){
	b_nonStopMode = true;
	startFrameCapture(10);
}
void VimbaCamCapturer::stopNonStopMode(){
	b_nonStopMode = false;
	stopFrameCapture();
}

void VimbaCamCapturer::stopAll(){
	b_nonStopMode = false;
	m_numOfCapture = 0;
	m_isPreview = false;
	closePreviewWindow();
	toggleCapture(false);
}

string VimbaCamCapturer::getMetaData() {
	string command;
	CommandBuilder::buildOutputCommand(command, m_imgSubFolder, camera_shoot_num); 
	return command;
}

void VimbaCamCapturer::resetRememberFirstFrameTime(){
	m_remember_first_frame_time = 0;
	LOG_DEBUG(m_class_name, "reset m_remember_first_frame_time: %lld", m_remember_first_frame_time);
}

void VimbaCamCapturer::setImageSize(int width, int height){
	EnterCriticalSection(&toggleLock);
	apiController.setImageSize(width, height);
	LeaveCriticalSection(&toggleLock);

	resetRememberFirstFrameTime();
}

void VimbaCamCapturer::setOffset(int x, int y){
	EnterCriticalSection(&toggleLock);
	apiController.setOffset(x, y);
	LeaveCriticalSection(&toggleLock);

	resetRememberFirstFrameTime();
}
CaptureErrorType VimbaCamCapturer::setImgOffsetSize(int x, int y, int w, int h){
	if (x < 0 || y < 0 || w == 0 || h == 0) return BadParameter;
	int width_max = getWidthMax();
	int height_max = getHeightMax();
	if (x + w > width_max || y + h > height_max) return BadParameter;
	EnterCriticalSection(&toggleLock);
	apiController.setImgOffsetSize(x, y, w, h);
	LeaveCriticalSection(&toggleLock);

	resetRememberFirstFrameTime();
	return Success;
}
int VimbaCamCapturer::getWidthMax(){
	if (m_width_max != 0) return m_width_max;
	EnterCriticalSection(&toggleLock);
	apiController.GetWidthMax(m_width_max);
	LeaveCriticalSection(&toggleLock);
	return m_width_max;
}
int VimbaCamCapturer::getHeightMax(){
	if (m_height_max != 0) return m_height_max;
	EnterCriticalSection(&toggleLock);
	apiController.GetHeightMax(m_height_max);
	LeaveCriticalSection(&toggleLock);
	return m_height_max;
}

CaptureErrorType VimbaCamCapturer::setPixelFormat(string name){
	EnterCriticalSection(&toggleLock);
	VmbErrorType ret = apiController.setPixelFormat(name);
	LeaveCriticalSection(&toggleLock);
	resetRememberFirstFrameTime();
	if (VmbErrorSuccess == ret)
		return Success;
	else
		return CaptureFail;
}

CaptureErrorType VimbaCamCapturer::getPixelFormat(int& outputFormat){
	EnterCriticalSection(&toggleLock);
	AVT::VmbAPI::Examples::PixelFormatEnum pixelFormat;
	VmbErrorType ret = apiController.GetPixelFormat(pixelFormat);
	LeaveCriticalSection(&toggleLock);
	if (VmbErrorSuccess == ret){
		switch (pixelFormat){
		case AVT::VmbAPI::Examples::PixelFormat_Mono8:
			outputFormat = 8;
			break;
		case AVT::VmbAPI::Examples::PixelFormat_Mono12:
			outputFormat = 12;
			break;
		case AVT::VmbAPI::Examples::PixelFormat_Mono14:
			outputFormat = 14;
			break;
		}
		return Success;
	} else
		return CaptureFail;
}

CaptureErrorType VimbaCamCapturer::setCameraBestResolution(){
	EnterCriticalSection(&toggleLock);
	VmbErrorType ret = apiController.setCameraBestResolution();
	LeaveCriticalSection(&toggleLock);
	resetRememberFirstFrameTime();
	if (VmbErrorSuccess == ret)
		return Success;
	else
		return CaptureFail;
}

double VimbaCamCapturer::getDeviceTemperature(){
	double temp = 0;
	EnterCriticalSection(&toggleLock);
	VmbErrorType ret = apiController.GetDeviceTemperature(temp);
	LeaveCriticalSection(&toggleLock);
	if (VmbErrorSuccess == ret)
		return temp;
	else
		return 0;
}

CaptureErrorType VimbaCamCapturer::resetBuffer(){
	LOG_TRACE(m_class_name, "resetBuffer in");
	EnterCriticalSection(&toggleLock);
	VmbErrorType ret = apiController.prepareToSetFeatureValue();
	if (ret != VmbErrorSuccess){
		LeaveCriticalSection(&toggleLock);
		LOG_ERROR(m_class_name, "resetBuffer out prepareToSetFeatureValue fail! errorcode:%d", ret);
		return FatalError;
	}
	ret = apiController.afterSetFeatureValueDone();	
	LeaveCriticalSection(&toggleLock);
	resetRememberFirstFrameTime();
	if (ret == VmbErrorSuccess){
		LOG_TRACE(m_class_name, "resetBuffer out", ret);
		return Success;
	} else {
		LOG_ERROR(m_class_name, "resetBuffer out afterSetFeatureValueDone fail! errorcode:%d", ret);
		return CaptureFail;
	}
}

CaptureErrorType VimbaCamCapturer::prepareToSetFeatureValue(){
	EnterCriticalSection(&toggleLock);
	VmbErrorType ret = apiController.prepareToSetFeatureValue();
	LeaveCriticalSection(&toggleLock);
	if (ret == VmbErrorSuccess)
		return Success;
	else
		return FatalError;
}

CaptureErrorType VimbaCamCapturer::afterSetFeatureValueDone(){
	EnterCriticalSection(&toggleLock);
	VmbErrorType ret = apiController.afterSetFeatureValueDone();
	LeaveCriticalSection(&toggleLock);
	if (ret == VmbErrorSuccess)
		return Success;
	else
		return CaptureFail;
}

CaptureErrorType VimbaCamCapturer::setFeatureValue(string name, string value){
	EnterCriticalSection(&toggleLock);
	VmbErrorType ret = apiController.setFeatureValue(name, value);
	LeaveCriticalSection(&toggleLock);
	resetRememberFirstFrameTime();
	if (ret == VmbErrorSuccess)
		return Success;
	else
		return BadParameter;
}

CaptureErrorType VimbaCamCapturer::reloadCameraSetting(){
	EnterCriticalSection(&toggleLock);
	if (m_isPreview){
		this->stopPreview();
		if (this->prepareToSetFeatureValue() != VmbErrorSuccess){
			LOG_TRACE(m_class_name, "prepareToSetFeatureValue fail!");
			LeaveCriticalSection(&toggleLock);
			return OpenFail;
		}
		if (this->afterSetFeatureValueDone() != VmbErrorSuccess){
			LOG_TRACE(m_class_name, "afterSetFeatureValueDone fail!");
			LeaveCriticalSection(&toggleLock);
			return OpenFail;
		}
	}

	if (apiController.reloadCameraSetting() != VmbErrorSuccess){
		LOG_TRACE(m_class_name, "reloadCameraSetting fail!");
		LeaveCriticalSection(&toggleLock);
		return OpenFail;
	}

	if (this->prepareToSetFeatureValue() != VmbErrorSuccess){
		LOG_TRACE(m_class_name, "prepareToSetFeatureValue fail!");
		LeaveCriticalSection(&toggleLock);
		return OpenFail;
	}
	if (this->afterSetFeatureValueDone() != VmbErrorSuccess){
		LOG_TRACE(m_class_name, "afterSetFeatureValueDone fail!");
		LeaveCriticalSection(&toggleLock);
		return OpenFail;
	}
	LeaveCriticalSection(&toggleLock);
	resetRememberFirstFrameTime();
	return Success;
}

void VimbaCamCapturer::printPixelFormat(){
	EnterCriticalSection(&toggleLock);
	apiController.getAndPrintPixelFormat();
	LeaveCriticalSection(&toggleLock);
}

void VimbaCamCapturer::setEnablePreventCameraBug(bool b){
	apiController.setEnablePreventCameraBug(b);
}

void VimbaCamCapturer::enableGevSCPSPacketSize(bool b, string value){
	AVT::VmbAPI::Examples::ApiController::enableGevSCPSPacketSize(b, value);
}

// IPowerEventListener
void VimbaCamCapturer::onSuspend()
{
	if(b_destroying){
		LOG_DEBUG(m_class_name, "class is destroying! ignore onSuspend!");
		return;
	}
	b_suspending = true;
	LOG_DEBUG(m_class_name, "onSuspend");
	closeCamera();
	LOG_DEBUG(m_class_name, "onSuspend exit");
	b_suspending = false;
}

void VimbaCamCapturer::onResume()
{
	LOG_DEBUG(m_class_name, "onResume");
	m_wait_for_suspend = 3000;
	try{
	if (openCamera(m_cameraNumber) != Success){
		LOG_DEBUG(m_class_name, "openCamera fail, call Unplug");
		apiController.doUnplug();
	}
	} catch (exception& e){
		LOG_ERROR(m_class_name, "onResume Exception! err:%s", e.what());		
	}
	m_wait_for_suspend = 0;
	LOG_DEBUG(m_class_name, "onResume exit");
}
