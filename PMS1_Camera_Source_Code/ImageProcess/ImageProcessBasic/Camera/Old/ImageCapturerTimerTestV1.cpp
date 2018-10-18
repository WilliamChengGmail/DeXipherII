#include "ImageCapturerTimerTestV1.h"
#include "RecognitionUtils.h"
#include <Windows.h>
#include "CommandBuilder.h"

using namespace std;

void ImageCapturerTimerTestV1::stopPreview(){
	m_previewState = preview_stopping;
}

VOID CALLBACK ImageCapturerTimerTestV1::TimerRoutine(PVOID arg, BOOLEAN TimerOrWaitFired)
{
	
	ImageCapturerTimerTestV1* me = (ImageCapturerTimerTestV1*)arg;
	static bool b_inProcess = false;
	if ( b_inProcess ) return;
	b_inProcess = true;

	// get the image	
	Mat frameCopy;
	me->captureImage(&frameCopy);
	// end of get image

	// preview part
	if (me->m_previewState == preview_start){
		string empty;
		me->m_imagePreviewer->imgInput(&frameCopy, &empty);
	} else if (me->m_previewState == preview_stopping){
		me->m_imagePreviewer->onStop();
		me->m_previewState = preview_stopped;
	}

	// end of preview 

	if (me->counter < me->captureNum){
		if (!me->b_nonStopMode)
			me->counter++;

		
		//記錄時間
		SYSTEMTIME sys;
		GetLocalTime(&sys);
		string numString;
		RecognitionUtils::getCurrentTimeString(&numString, &sys);

		if (me->m_receiver){
			//傳送檔案位置命令
			stringstream outputCommand;
			if (me->m_imageSubFolder.length() != 0)
				CommandBuilder::build(&outputCommand, SaveImageFolder, &(me->m_imageSubFolder));
			CommandBuilder::build(&outputCommand, SaveImageName, &numString);
			string command = outputCommand.str();
			outputCommand.clear();
			outputCommand.str("");
			me->m_receiver->imgInput(&frameCopy, &command);
		}

		
		if (me->counter == me->captureNum || me->m_capturerState == capturer_stopping){
			if (me->m_receiver)
				me->m_receiver->onStop();
			me->m_capturerState = capturer_stopped;
		}
	} else {
		me->stopTimer();
	}

	frameCopy.release();
	b_inProcess = false;
}

void ImageCapturerTimerTestV1::setImageChannel(ImageChannel channel)
{
	m_outputChannel = channel;
}

void ImageCapturerTimerTestV1::stopTimer()
{
	if (m_previewState == preview_start)
		return;
	if (!b_timeQueueStoping){
		b_timeQueueStoping = true;
		SetEvent(m_timerDoneEvent);
	}
}

void ImageCapturerTimerTestV1::setImageSubFolder(string folderPath)
{
	m_imageSubFolder = folderPath;
}

CaptureErrorType ImageCapturerTimerTestV1::startFrameCapture(int num)
{
	if (!this->isCameraOpend()){
		LOG_ERROR(m_class_name, "No camera detected");
		return CaptureFail;
	}
	captureNum = num;
	counter = 0;
	m_capturerState = capturer_start;
	if (m_receiver)
		m_receiver->onStart();
	SetEvent(m_threadWakeEvent);
	return Success;
}

void ImageCapturerTimerTestV1::preview(int cameraIdx){
	LOG_TRACE(m_class_name, "startPreview %d", cameraIdx);
	this->setDefaultCamera(cameraIdx);
	if (!this->isCameraOpend()){
		LOG_ERROR(m_class_name, "No camera detected");
		return;
	}
	m_previewState = preview_start;
	m_imagePreviewer->onStart();
	SetEvent(m_threadWakeEvent);
}

void ImageCapturerTimerTestV1::stopFrameCapture()
{
	captureNum = 0;
	m_capturerState = capturer_stopping;
}

void ImageCapturerTimerTestV1::captureImageThreadFunc(void *arg) {
	// lpParam not used in this example.	

	ImageCapturerTimerTestV1* me = (ImageCapturerTimerTestV1*)arg;
	DWORD dwWaitResult;

	while (!me->b_exitThread){

		//printf("Thread %d waiting for event...\n", GetCurrentThreadId());

		dwWaitResult = WaitForSingleObject(
			me->m_threadWakeEvent, // event handle
			INFINITE);
		// indefinite wait
#ifdef DEBUG_TIME_SPEND
		LOG_TRACE(me->m_class_name, "switch to img capture thread");
#endif

		if (me->b_exitThread)
			break;	


		switch (dwWaitResult){
			// Event object was signaled
		case WAIT_OBJECT_0:
		{
			//呼叫Timer起始
			static bool b_triggerLock = false;
			//if (me->captureNum != 0)
			if (!b_triggerLock && me->isNeedOutput()){
				b_triggerLock = true;

				//pop one image to prevent from buffer cache
				me->skipOneImage();
				me->b_timeQueueStoping = false;

				// Create the timer queue.
				LOG_TRACE(me->m_class_name, "CreateTimerQueue");
				me->hTimerQueue = CreateTimerQueue();
				if (NULL == me->hTimerQueue){
					LOG_ERROR(me->m_class_name, "CreateTimerQueue failed (%d)\n", GetLastError());
					return;
				}

				// Set a timer to call the timer routine in 10 seconds.
				if (!CreateTimerQueueTimer(&me->hTimer, me->hTimerQueue, (WAITORTIMERCALLBACK)TimerRoutine, arg, 0, TIMER_PERIOD, WT_EXECUTEDEFAULT))	{
					LOG_ERROR(me->m_class_name, "CreateTimerQueueTimer failed (%d)\n", GetLastError());
					return;
				}

				// Wait for the timer-queue thread to complete using an event 
				// object. The thread will signal the event at that time.
				if (WaitForSingleObject(me->m_timerDoneEvent, INFINITE) != WAIT_OBJECT_0)
					LOG_ERROR(me->m_class_name, "WaitForSingleObject failed (%d)\n", GetLastError());
				
				Sleep(50);
				// Delete all timers in the timer queue.
				if (!DeleteTimerQueueEx(me->hTimerQueue, NULL)){
					DWORD lastError = GetLastError();
					if (lastError != ERROR_IO_PENDING){
						LOG_ERROR(me->m_class_name, "DeleteTimerQueue failed (%d)\n", lastError);
					} else {
						LOG_ERROR(me->m_class_name, "ERROR_IO_PENDING (%d), it is not necessary to call this function again\n", lastError);
					}
				}
				b_triggerLock = false;
			}
			//呼叫Timer結束	
			break;
		}
			// An error occurred
		default:
			LOG_ERROR(me->m_class_name, "Wait error %d", GetLastError());
			return;
		}
	}
	LOG_TRACE(me->m_class_name, "Thread %d exiting",GetCurrentThreadId());
	return;
}

void ImageCapturerTimerTestV1::skipOneImage(){
	cvQueryFrame(m_capture);
}

void ImageCapturerTimerTestV1::captureImage(cv::Mat* frameCopy)
{
	if (!m_capture) LOG_ERROR(m_class_name, "No camera detected");
	//cvNamedWindow( "capture", 1 );

	IplImage* src = cvQueryFrame(m_capture);


	Mat frame, gray/*, smallImage*/;
#if _WIN64
	frame = cvarrToMat(src);
#elif _WIN32
	frame = src;
#endif
	if (frame.empty()) return;

	//small the image size
	CvSize smallSize = Size(src->width / 2, src->height / 2);
	//src = cvQueryFrame(m_capture);//取兩張後，所得到的影像是比較即時的

	//resize(frame, smallImage, smallSize);

	//灰階化圖片
	bool b_needGrey = false;
	if (m_outputChannel == Binary) { //如果需要輸出的是彩色的，則不用經過檢查是否需要轉灰階的程序
		if (uchar chans = 1 + (frame.type() >> CV_CN_SHIFT) == 3){
			b_needGrey = true;
		}
	}
	//end of 灰階化圖片	

	if (src->origin == IPL_ORIGIN_TL){
		if (b_needGrey)
			cv::cvtColor(frame, *frameCopy, CV_BGR2GRAY);
		else
			frame.copyTo(*frameCopy);
	}
	else {
		if (b_needGrey){
			cv::cvtColor(frame, gray, CV_BGR2GRAY);
			flip(gray, *frameCopy, 0);
		}
		else
			flip(frame, *frameCopy, 0);
	}


	//imshow( "capture", frameCopy );//這兩從是顯示影像 不一定要顯示
	//char c = cvWaitKey(10);

	frame.release();
	//smallImage.release();
}

CaptureErrorType ImageCapturerTimerTestV1::openCamera(int cameraNumber)
{
	if (this->isCameraOpend()){
		return Success;
	} else {
		m_capture = cvCaptureFromCAM(cameraNumber); //0=default, -1=any camera, 1..99=your camera
		//cvSetCaptureProperty(m_capture, CV_CAP_PROP_AUTO_EXPOSURE, 0.0);
		//cvSetCaptureProperty(m_capture, CV_CAP_PROP_EXPOSURE, 0.00001);

		if (!m_capture) {
			LOG_ERROR(m_class_name, "No camera detected");
			return CaptureFail;
		} else
			LOG_TRACE(m_class_name, "Camera opened");

		return Success;
	}
}

void ImageCapturerTimerTestV1::closeCamera()
{
	if (this->isCameraOpend()){
		cvReleaseCapture(&m_capture);
		cvDestroyWindow("capture");
		m_capture = NULL;
	}
}

bool ImageCapturerTimerTestV1::isCameraOpend()
{
	if (m_capture)
		return true;
	else
		return false;
}

void ImageCapturerTimerTestV1::setDefaultCamera(int cameraIdx)
{
	m_cameraIdx = cameraIdx;
}

void ImageCapturerTimerTestV1::startNonStopMode(){
	b_nonStopMode = true;
}

void ImageCapturerTimerTestV1::stopNonStopMode(){
	b_nonStopMode = false;
	stopFrameCapture();
}

bool ImageCapturerTimerTestV1::isNeedOutput()
{
	if (m_previewState == preview_start || m_capturerState == capturer_start)
		return true;
	else
		return false;
}

ImageCapturerTimerTestV1::ImageCapturerTimerTestV1()
{
	m_class_name = "ImgCapturerTimerV1";
	LOG_TRACE(m_class_name, "Constructor");
	captureNum = 0;
	m_receiver = NULL;
	m_capture = NULL;
	b_exitThread = false;
	b_saveImageMode = false;
	b_nonStopMode = false;
	m_outputChannel = Binary;
	m_imagePreviewer = new ImagePreviewer();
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

	// Use an event object to track the TimerRoutine execution
	m_timerDoneEvent = CreateEvent(NULL, FALSE, FALSE, NULL);
	if (NULL == m_timerDoneEvent)
	{
		LOG_ERROR(m_class_name, "CreateEvent failed (%d)\n", GetLastError());
		return;
	}	
}

ImageCapturerTimerTestV1::~ImageCapturerTimerTestV1()
{
	b_exitThread = true;
	SetEvent(m_threadWakeEvent);
	//m_queue->releaseAllCV();//放出停掉的flag後,如果有在wait，則讓他啟動，才會跳出迴圈 
	WaitForSingleObject(m_thread, INFINITE);
	CloseHandle(m_thread);
	CloseHandle(m_threadWakeEvent);

	CloseHandle(m_timerDoneEvent);
	
	if (m_capture)
		closeCamera();

	delete m_imagePreviewer;
	LOG_TRACE(m_class_name, "Destroyed");
}
