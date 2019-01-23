#include "ImageCapturerTimer.h"
#include "RecognitionUtils.h"
#include <Windows.h>
#include "CommandBuilder.h"

using namespace std;

double pcFreq = 0.0;
__int64 counterStart = 0;

void startCounter()
{
	LARGE_INTEGER li;
	if (!QueryPerformanceFrequency(&li))
		cout << "QueryPerformanceFrequency failed!\n";

	pcFreq = double(li.QuadPart) / 1000.0;

	QueryPerformanceCounter(&li);
	counterStart = li.QuadPart;
}

double getCounter()
{
	LARGE_INTEGER li;
	QueryPerformanceCounter(&li);
	return double(li.QuadPart - counterStart) / pcFreq;
}

void ImageCapturerTimer::preview(int cameraIdx){
	DWORD dwThreadID;
	this->setDefaultCamera(cameraIdx);
	HANDLE m_thread = CreateThread(
		NULL,              // default security
		0,                 // default stack size
		(LPTHREAD_START_ROUTINE)this->previewThreadFunc,        // name of the thread function
		(LPVOID)this,              // no thread parameters
		0,                 // default startup flags
		&dwThreadID);
}

void ImageCapturerTimer::stopPreview(){

}

void ImageCapturerTimer::previewFunc()
{
	m_capture = cvCaptureFromCAM(m_cameraIdx); //0=default, -1=any camera, 1..99=your camera CV_CAP_DSHOW
	if (!m_capture) cout << typeid(*this).name() << ": No camera detected" << endl;
	cvSetCaptureProperty(m_capture, CV_CAP_PROP_AUTO_EXPOSURE, 0.0);
	cvSetCaptureProperty(m_capture, CV_CAP_PROP_EXPOSURE, 0.00001);

	bool always = true;
	Mat frame, frameCopy;

	cvNamedWindow("preview", 1);

	if (m_capture)
	{
		cout << typeid(*this).name() << ": In capture ..." << endl;
		while (always)
		{
			char c = cvWaitKey(20);
			//if( c == 'r' ) record = true;
			if (c == 'q') always = false;

			IplImage* src = cvQueryFrame(m_capture);
#if _WIN64
			frame = cvarrToMat(src);
#elif _WIN32
			frame = src;
#endif
			if (frame.empty()){
				//cout<< "empty wait..." <<endl;
				continue;
			}
			if (src->origin == IPL_ORIGIN_TL)
				frame.copyTo(frameCopy);
			else
				flip(frame, frameCopy, 0);

			imshow("preview", frameCopy);//用來存的圖片			
		}

		cvReleaseCapture(&m_capture);
		cvDestroyWindow("preview");
		frameCopy.release();
		frame.release();
		cout << typeid(*this).name() << ": Capture done" << endl;
	}
}

VOID CALLBACK ImageCapturerTimer::TimerRoutine(PVOID arg, BOOLEAN TimerOrWaitFired)
{
	
	ImageCapturerTimer* me = (ImageCapturerTimer*)arg;
	static bool b_inProcess = false;
	if ( b_inProcess ) return;
	//cout << "outside " << ((ImageCapturerTimer*)arg)->counter << " " << *((ImageCapturerTimer*)arg)->captureNum << endl;
	if (((ImageCapturerTimer*)arg)->counter < ((ImageCapturerTimer*)arg)->captureNum){
		b_inProcess = true;
		if (!((ImageCapturerTimer*)arg)->b_nonStopMode)
			((ImageCapturerTimer*)arg)->counter++;		

		//startCounter();
#ifdef DEBUG_TIME_SPEND
		//for time test
		((ImageCapturerTimer*)arg)->timeCounter.add();
		//end for time test
#endif
		// get the image	
		Mat frameCopy;
		((ImageCapturerTimer*)arg)->captureImage(&frameCopy);
#ifdef DEBUG_TIME_SPEND
		//for time test
		((ImageCapturerTimer*)arg)->timeCounter.add();
		static long long frameCount = 0;
		frameCount++;
		if (((ImageCapturerTimer*)arg)->timeCounter.report()){
			LOG_DEBUG(me->class_name, "count: %d", frameCount);
		}
		//end for time test
#endif		
		//記錄時間
		SYSTEMTIME sys;
		GetLocalTime(&sys);
		string numString;
		RecognitionUtils::getCurrentTimeString(&numString, &sys);

#ifdef REPORT_FRAME_RATE				
		DWORD afterMillis = sys.wDay * 86400000 + sys.wHour * 3600000 + sys.wMinute * 60000 + sys.wSecond * 1000 + sys.wMilliseconds;
		DWORD millis = afterMillis - ((ImageCapturerTimer*)arg)->beforeMillis;
		//cout << typeid(ImageCapturerTimer).name() << ": time between frame: " << millis << "(" << afterMillis << "-" << ((ImageCapturerTimer*)arg)->beforeMillis << ")" << endl;
		((ImageCapturerTimer*)arg)->beforeMillis = afterMillis;
		if (((ImageCapturerTimer*)arg)->counter > 1)
			((ImageCapturerTimer*)arg)->frameRateCounter->count(millis);
#endif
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

		frameCopy.release();
		// end of get image
		//cout << "fps(between f): " << millis << " after c:" << getCounter() << " times:" << ((ImageCapturerTimer*)arg)->counter << endl;
		if (((ImageCapturerTimer*)arg)->counter == ((ImageCapturerTimer*)arg)->captureNum){
			((ImageCapturerTimer*)arg)->stopTimer();
		}
		b_inProcess = false;
	} else {
		((ImageCapturerTimer*)arg)->stopTimer();
	}
}

void ImageCapturerTimer::setImageChannel(ImageChannel channel)
{
	m_outputChannel = channel;
}

void ImageCapturerTimer::stopTimer()
{
	if (!b_timeQueueStoping){
		b_timeQueueStoping = true;
		//cout << "set end event 2" << endl;
		SetEvent(m_timerDoneEvent);
		if (m_receiver)
			m_receiver->onStop();
	}
}

void ImageCapturerTimer::setImageSubFolder(string folderPath)
{
	m_imageSubFolder = folderPath;
}

CaptureErrorType ImageCapturerTimer::startFrameCapture(int num)
{
	if (!this->isCameraOpend()) LOG_ERROR(class_name, "No camera detected");
	captureNum = num;
	counter = 0;
	if (m_receiver)
		m_receiver->onStart();
	SetEvent(m_threadWakeEvent);
	return Success;
}

void ImageCapturerTimer::stopFrameCapture()
{
	captureNum = 0;
}

void ImageCapturerTimer::captureImageThreadFunc(void *arg) {
	// lpParam not used in this example.	

	ImageCapturerTimer* me = (ImageCapturerTimer*)arg;
	DWORD dwWaitResult;

	while (!((ImageCapturerTimer*)arg)->b_exitThread){

		//printf("Thread %d waiting for event...\n", GetCurrentThreadId());

		dwWaitResult = WaitForSingleObject(
			((ImageCapturerTimer*)arg)->m_threadWakeEvent, // event handle
			INFINITE);
		// indefinite wait
#ifdef DEBUG_TIME_SPEND
		LOG_TRACE(me->class_name, "switch to img capture thread");
#endif

		if (((ImageCapturerTimer*)arg)->b_exitThread)
			break;	


		switch (dwWaitResult){
			// Event object was signaled
		case WAIT_OBJECT_0:
		{
			//呼叫Timer起始
			static bool b_triggerLock = false;
			if (b_triggerLock)break;
			if (((ImageCapturerTimer*)arg)->captureNum != 0){
				b_triggerLock = true;

				//pop one image to prevent from buffer cache
#ifdef DEBUG_TIME_SPEND
				TimeCounter smallTimeCounter;
				smallTimeCounter.addLimit(0, 1, 17);
				//for time test
				smallTimeCounter.add();
				//end for time test
#endif
				((ImageCapturerTimer*)arg)->skipOneImage();
#ifdef DEBUG_TIME_SPEND
				//for time test
				smallTimeCounter.add();
				if (smallTimeCounter.report()){
					LOG_DEBUG(me->class_name, "==^^==skipOne");
				}
				//end for time test
#endif
				((ImageCapturerTimer*)arg)->b_timeQueueStoping = false;

				// Create the timer queue.
				LOG_TRACE(me->class_name, "CreateTimerQueue");
				((ImageCapturerTimer*)arg)->hTimerQueue = CreateTimerQueue();
				if (NULL == ((ImageCapturerTimer*)arg)->hTimerQueue){
					LOG_ERROR(me->class_name, "CreateTimerQueue failed (%d)\n", GetLastError());
					return;
				}

				// Set a timer to call the timer routine in 10 seconds.
				if (!CreateTimerQueueTimer(&((ImageCapturerTimer*)arg)->hTimer, ((ImageCapturerTimer*)arg)->hTimerQueue, (WAITORTIMERCALLBACK)TimerRoutine, arg, 0, TIMER_PERIOD, WT_EXECUTEDEFAULT))	{
					LOG_ERROR(me->class_name, "CreateTimerQueueTimer failed (%d)\n", GetLastError());
					return;
				}

				// Wait for the timer-queue thread to complete using an event 
				// object. The thread will signal the event at that time.
				if (WaitForSingleObject(((ImageCapturerTimer*)arg)->m_timerDoneEvent, INFINITE) != WAIT_OBJECT_0)
					LOG_ERROR(me->class_name, "WaitForSingleObject failed (%d)\n", GetLastError());
				
				Sleep(50);
				// Delete all timers in the timer queue.
				if (!DeleteTimerQueueEx(((ImageCapturerTimer*)arg)->hTimerQueue, NULL)){
					DWORD lastError = GetLastError();
					if (lastError != ERROR_IO_PENDING){
						LOG_ERROR(me->class_name, "DeleteTimerQueue failed (%d)\n", lastError);
					} else {
						LOG_ERROR(me->class_name, "ERROR_IO_PENDING (%d), it is not necessary to call this function again\n", lastError);
					}
				}

#ifdef REPORT_FRAME_RATE	
				((ImageCapturerTimer*)arg)->frameRateCounter->printResult();
#endif
				b_triggerLock = false;
			}
			//呼叫Timer結束	
			break;
		}
			// An error occurred
		default:
			LOG_ERROR(me->class_name, "Wait error %d", GetLastError());
			return;
		}
	}
	LOG_TRACE(me->class_name, "Thread %d exiting",GetCurrentThreadId());
	return;
}

void ImageCapturerTimer::skipOneImage(){
	cvQueryFrame(m_capture);
}

void ImageCapturerTimer::captureImage(cv::Mat* frameCopy)
{
#ifndef CAPTURE_FROM_FILE
	if (!m_capture) LOG_ERROR(class_name, "No camera detected");
	//cvNamedWindow( "capture", 1 );

	IplImage* src = cvQueryFrame(m_capture);
#ifdef DEBUG_TIME_SPEND
	//for time test
	timeCounter.add();
	//end for time test
#endif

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

#endif
#ifdef CAPTURE_FROM_FILE
	Mat frame, gray;
	if (FindNextFile(hFind, &fd)){
		if (!(fd.dwFileAttributes & FILE_ATTRIBUTE_DIRECTORY)) {
			string strRoot("..\\TestImage\\simulate\\");
			wstring wstr(fd.cFileName);
			string str(wstr.begin(), wstr.end());
			cout << strRoot + str << endl;
			frame = imread(strRoot + str, IMREAD_GRAYSCALE);
		}
	}
	IplImage *src = &IplImage(frame);

#endif		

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
#ifdef DEBUG_TIME_SPEND
	//for time test
	timeCounter.add();
	//end for time test
#endif
}

CaptureErrorType ImageCapturerTimer::openCamera(int cameraNumber)
{
#ifdef CAPTURE_FROM_FILE
	hFind = ::FindFirstFile(L"..\\TestImage\\simulate\\*", &fd);
#else
	if (this->isCameraOpend()){
		return Success;
	} else {
		m_capture = cvCaptureFromCAM(cameraNumber); //0=default, -1=any camera, 1..99=your camera
		//cvSetCaptureProperty(m_capture, CV_CAP_PROP_AUTO_EXPOSURE, 0.0);
		//cvSetCaptureProperty(m_capture, CV_CAP_PROP_EXPOSURE, 0.00001);

		if (!m_capture) {
			LOG_ERROR(class_name, "No camera detected");
			return CaptureFail;
		} else
			LOG_TRACE(class_name, "Camera opened");

		return Success;
	}
#endif
}

void ImageCapturerTimer::closeCamera()
{
#ifdef CAPTURE_FROM_FILE
	FindClose(hFind);
#else
	if (this->isCameraOpend()){
		cvReleaseCapture(&m_capture);
		cvDestroyWindow("capture");
		m_capture = NULL;
	}
#endif
}

bool ImageCapturerTimer::isCameraOpend()
{
	if (m_capture)
		return true;
	else
		return false;
}

void ImageCapturerTimer::setDefaultCamera(int cameraIdx)
{
	m_cameraIdx = cameraIdx;
}

void ImageCapturerTimer::startNonStopMode(){
	b_nonStopMode = true;
}

void ImageCapturerTimer::stopNonStopMode(){
	b_nonStopMode = false;
	stopFrameCapture();
}

void ImageCapturerTimer::setReceiver(IReceiver* receiver){
	m_receiver = receiver;
}

ImageCapturerTimer::ImageCapturerTimer()
{
	class_name = "ImgCapturerTimer";

#ifdef REPORT_FRAME_RATE
	frameRateCounter = new FrameRateCounter();
#endif
	captureNum = 0;
	m_receiver = NULL;
	m_capture = NULL;
	b_exitThread = false;
	b_saveImageMode = false;
	b_nonStopMode = false;
	m_outputChannel = Binary;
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
		LOG_ERROR(class_name, "CreateEvent failed (%d)\n", GetLastError());
		return;
	}	
#ifdef DEBUG_TIME_SPEND
	timeCounter.addLimit(0, 1, 0);
	timeCounter.addLimit(1, 2, 0);
	timeCounter.addLimit(0, 3, 0);
#endif
}

ImageCapturerTimer::~ImageCapturerTimer()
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
	LOG_TRACE(class_name, "Destroyed");
#ifdef REPORT_FRAME_RATE
	delete frameRateCounter;
#endif
}
