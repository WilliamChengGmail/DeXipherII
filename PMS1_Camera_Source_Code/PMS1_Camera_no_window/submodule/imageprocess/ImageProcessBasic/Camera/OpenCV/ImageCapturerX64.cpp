#if _WIN64
#include "ImageCapturerX64.h"
#include <Windows.h>
#include "CommandBuilder.h"

using namespace std;

void ImageCapturerX64::doPreview(Mat* frame) {
	if (m_previewState == preview_start){
		string empty;
		m_imagePreviewer->imgInput(frame, &empty);
	}
	else if (m_previewState == preview_stopping){
		m_imagePreviewer->onStop();
		m_previewState = preview_stopped;
	}
}

bool ImageCapturerX64::isStopSignalTriggered() {
	if ( m_capturerState == capturer_stopping || m_capturerState == capturer_stopped)
		return true;
	else
		return false;
}

void ImageCapturerX64::sendOneImageToReceiver(Mat* frame) {
	if (!b_nonStopMode)
		counter++;
	if (m_receiver){
		string command;
		CommandBuilder::buildOutputCommand(command, m_imageSubFolder, camera_shoot_num);
		m_receiver->imgInput(frame, &command);
	}
	if (counter == captureNum || captureNum == 0){
		m_capturerState = capturer_stopping;
		if (m_receiver)
			m_receiver->onStop();
	}
}

void ImageCapturerX64::doCapture() {
	if (isPreviewAndCaptureStopped())
		return;
	static bool b_inProcess = false;
	if (b_inProcess) return;
	b_inProcess = true;
	
	// get the image	
	Mat frameCopy;
	captureImage(&frameCopy);

	// preview part
	doPreview(&frameCopy);

	if (!isStopSignalTriggered()){ //需要照片傳給後方
		sendOneImageToReceiver(&frameCopy);
	} else if (m_previewState != preview_start) { //不需照片傳給後方，也不需要preview	
		stopDoCapture();
	}

	frameCopy.release();
	b_inProcess = false;
}

void ImageCapturerX64::stopDoCapture() {
	LOG_TRACE(m_class_name, "stopDoCapture");
	if (!b_exitDoCaptureProcedure){
		b_exitDoCaptureProcedure = true;
		m_capturerState = capturer_stopped;
	}
}

void ImageCapturerX64::setImageSubFolder(string folderPath) {
	m_imageSubFolder = folderPath;
}

bool ImageCapturerX64::checkCameraOpenAndOutputError() {
	if (!this->isCameraOpend()){
		LOG_ERROR(m_class_name, "Camera is not opened!");
		return false;
	}
	else return true;
}

CaptureErrorType ImageCapturerX64::startFrameCapture(int num) {
	if (!this->checkCameraOpenAndOutputError())
		return CaptureFail;

	captureNum = num;
	counter = 0;
	m_capturerState = capturer_start;
	if (m_receiver)
		m_receiver->onStart();
	if (!b_capturing)
		SetEvent(m_threadWakeEvent);
	return Success;
}

void ImageCapturerX64::stopFrameCapture() {
	captureNum = 0;
}

void ImageCapturerX64::preview(int cameraIdx) {
	LOG_TRACE(m_class_name, "startPreview %d", cameraIdx);
	this->setDefaultCamera(cameraIdx);

	if (!this->checkCameraOpenAndOutputError())
		return;

	m_previewState = preview_start;
	m_imagePreviewer->onStart();
	if (!b_capturing)
		SetEvent(m_threadWakeEvent);
}

void ImageCapturerX64::stopPreview() {
	if (m_previewState == preview_start)
		m_previewState = preview_stopping;
}

void ImageCapturerX64::waitNextTrigger(DWORD* dwWaitResult){
	b_capturing = false;
	//printf("Thread %d waiting for event...\n", GetCurrentThreadId());
	*dwWaitResult = WaitForSingleObject(
		m_threadWakeEvent, // event handle
		INFINITE);
	// indefinite wait	
	b_capturing = true;
}

void ImageCapturerX64::captureImageThreadFunc(void *arg) {
	ImageCapturerX64* me = (ImageCapturerX64*)arg;
	DWORD dwWaitResult;

	while (!me->b_exitThread){

		me->waitNextTrigger(&dwWaitResult);

		if (me->b_exitThread)
			break;		

		switch (dwWaitResult){
		case WAIT_OBJECT_0: // Event object was signaled
			me->doCaptureProcedure();
			break;
		
		default: // An error occurred
			LOG_ERROR(me->m_class_name, "Wait error %d", GetLastError());
			return;
		}
	}
	LOG_TRACE(me->m_class_name, "Thread %d exiting", GetCurrentThreadId());
	return;
}

void ImageCapturerX64::doCaptureProcedure(){
	LOG_TRACE(m_class_name, "doCreateProcedure");
	//呼叫Timer起始
	static bool b_triggerLock = false;
	
	if (!b_triggerLock && isNeedOutput()){
		b_triggerLock = true;

		//pop one image to prevent from buffer cache
		skipOneImage();
		b_exitDoCaptureProcedure = false;

		while (!b_exitDoCaptureProcedure){
			//LOG_TRACE(m_class_name, "doCapture");
			doCapture();
		}
		
		b_triggerLock = false;
	}
}

void ImageCapturerX64::skipOneImage(){
#if _WIN64
	Mat frame;
	m_capture >> frame;
#elif _WIN32
	cvQueryFrame(m_capture);
#endif
}

void ImageCapturerX64::captureImage(cv::Mat* frameCopy) {
	Mat frame, gray/*, smallImage*/;

	m_camera_mtx.lock();
	if (!this->checkCameraOpenAndOutputError())
		return;

#if _WIN64
	m_capture >> frame;
#elif _WIN32
	IplImage* src = cvQueryFrame(m_capture);
	frame = src;
#endif

	m_camera_mtx.unlock();

	if (frame.empty()) return;

	//small the image size
	//CvSize smallSize = Size(src->width / 2, src->height / 2);
	//resize(frame, smallImage, smallSize);

	//灰階化圖片
	bool b_needGrey = false;
	if (m_output_channel == Binary) { //如果需要輸出的是彩色的，則不用經過檢查是否需要轉灰階的程序
		if (uchar chans = 1 + (frame.type() >> CV_CN_SHIFT) == 3){
			b_needGrey = true;
		}
	}

	if (b_needGrey)
		cv::cvtColor(frame, *frameCopy, CV_BGR2GRAY);
	else
		frame.copyTo(*frameCopy);	

	frame.release();
	//smallImage.release();
}

void ImageCapturerX64::readMaxResolution(){
	if ( m_width_max != 0 ) return;
	m_capture.set(CV_CAP_PROP_FRAME_WIDTH, 10000);
	m_capture.set(CV_CAP_PROP_FRAME_HEIGHT, 10000);

	m_width_max = m_capture.get(CV_CAP_PROP_FRAME_WIDTH);
	m_height_max = m_capture.get(CV_CAP_PROP_FRAME_HEIGHT);
	
	setImageSize(m_curr_img_width, m_curr_img_height);
	LOG_ERROR(m_class_name, "MaxWidth: %d, MaxHeight: %d", m_width_max, m_height_max);
}

void ImageCapturerX64::setImageSize(int w, int h){
	m_capture.set(CV_CAP_PROP_FRAME_WIDTH, w);
	m_capture.set(CV_CAP_PROP_FRAME_HEIGHT, h);
	m_curr_img_width = w;
	m_curr_img_height = h;
}

CaptureErrorType ImageCapturerX64::openCamera(int cameraNumber) {
	if (this->isCameraOpend()){
		readMaxResolution();
		return Success;
	}
	else {
#if _WIN64
		m_capture.open(cameraNumber);		
#elif _WIN32
		m_capture = cvCaptureFromCAM(cameraNumber);
#endif
		if (!this->checkCameraOpenAndOutputError())
			return OpenFail;
		else
			LOG_TRACE(m_class_name, "Camera opened");
		
		readMaxResolution();
		return Success;
	}
}

bool ImageCapturerX64::isCameraOpend() {
#if _WIN64
	return m_capture.isOpened();
#elif _WIN32
	if (m_capture)
		return true;
	else
		return false;
#endif
}

CaptureErrorType ImageCapturerX64::closeCamera() {
	this->stopPreview();
	this->stopFrameCapture();
	if (this->isCameraOpend()){
		m_camera_mtx.lock();
#if _WIN64
		m_capture.release();
#elif _WIN32
		cvReleaseCapture(&m_capture);
		m_capture = NULL;
#endif
		m_camera_mtx.unlock();
	}
	return Success;
}

void ImageCapturerX64::setDefaultCamera(int cameraIdx) {
	m_cameraIdx = cameraIdx;
}

void ImageCapturerX64::startNonStopMode(){
	b_nonStopMode = true;
	startFrameCapture(10);
}

void ImageCapturerX64::stopNonStopMode(){
	b_nonStopMode = false;
	stopFrameCapture();
}

bool ImageCapturerX64::isNeedOutput() {
	if (m_previewState == preview_start || m_capturerState == capturer_start)
		return true;
	else
		return false;
}


bool ImageCapturerX64::isPreviewAndCaptureStopped() {
	if (m_capturerState == capturer_stopped && m_previewState == preview_stopped)
		return true;
	else
		return false;
}

ImageCapturerX64::ImageCapturerX64() {
	m_class_name = "ImgCapturerX64";
	LOG_TRACE(m_class_name, "Constructor");
	m_receiver = NULL;
	m_capture = NULL;	
	m_threadWakeEvent = CreateEvent(
		NULL,               // default security attributes
		FALSE,               // manual-reset event, FALSE-> event 自動重置為down
		FALSE,              // initial state is nonsignaled
		NULL  // object name
		);
	DWORD dwThreadID;
	m_thread = CreateThread(
		NULL,              // default security
		0,                 // default stack size
		(LPTHREAD_START_ROUTINE)captureImageThreadFunc,        // name of the thread function
		(LPVOID)this,              // no thread parameters
		0,                 // default startup flags
		&dwThreadID);
}

ImageCapturerX64::~ImageCapturerX64() {
	
	closeCamera();

	b_exitThread = true;
	SetEvent(m_threadWakeEvent);
	WaitForSingleObject(m_thread, INFINITE);
	CloseHandle(m_thread);
	CloseHandle(m_threadWakeEvent);
	delete m_imagePreviewer;
	LOG_TRACE(m_class_name, "Destroyed");
}
#endif
