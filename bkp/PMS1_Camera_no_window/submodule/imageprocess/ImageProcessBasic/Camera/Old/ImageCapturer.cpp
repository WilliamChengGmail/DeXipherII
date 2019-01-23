#include "ImageCapturer.h"
#include <Windows.h>

using namespace std;

void ImageCapturer::setQueue(BlockQueue<Mat>* queue)
{
	m_queue = queue;
}

void ImageCapturer::setBackupQueue(BlockQueue<Mat>* queue)
{
	m_backup_queue = queue;
}

void ImageCapturer::preview(int cameraIdx){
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

void ImageCapturer::stopPreview(){

}

void ImageCapturer::previewFunc()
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
			frame = src;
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

void ImageCapturer::startFrameCapture(int num)
{
	if (!this->isCameraOpend()) cout << "No camera detected" << endl;
	//_tcscpy(m_folderPath, folderPath);
	SetEvent(m_threadWakeEvent);
}

void ImageCapturer::captureImageThreadFunc(void *arg) {
	// lpParam not used in this example.	

	DWORD dwWaitResult;

	while (!((ImageCapturer*)arg)->b_exitThread){

		//printf("Thread %d waiting for event...\n", GetCurrentThreadId());

		dwWaitResult = WaitForSingleObject(
			((ImageCapturer*)arg)->m_threadWakeEvent, // event handle
			INFINITE);
		// indefinite wait
		
		if (((ImageCapturer*)arg)->b_exitThread)
			break;
		
		switch (dwWaitResult){
			// Event object was signaled
		case WAIT_OBJECT_0:
		{
			//printf("Thread %d capture image\n", GetCurrentThreadId());
			//
			// capture image
			//
			((ImageCapturer*)arg)->skipOneImage();
			//Mat background;
			int i = 0;
			while (i < *((ImageCapturer*)arg)->captureNum && !((ImageCapturer*)arg)->b_exitThread){
				Mat frameCopy;
				// get the image				
				((ImageCapturer*)arg)->captureImage(&frameCopy);

				//記錄時間
				SYSTEMTIME sys;
				GetLocalTime(&sys);				
				stringstream ss;
				ss << sys.wYear;
				ss << std::setfill('0') << std::setw(2) << sys.wMonth;
				ss << std::setfill('0') << std::setw(2) << sys.wDay;
				ss << std::setfill('0') << std::setw(2) << sys.wHour;
				ss << std::setfill('0') << std::setw(2) << sys.wMinute;
				ss << std::setfill('0') << std::setw(2) << sys.wSecond;
				ss << std::setfill('0') << std::setw(3) << sys.wMilliseconds;
				string numString = ss.str();
				ss.clear();

				((ImageCapturer*)arg)->m_timeQueue->push(numString);

#ifdef SHOW_DEBUG_IMAGE
				if (((PokerCardRecognition*)arg)->b_resetBackground){
					cv::imshow("Display window", frameCopy);
				}
#endif
#ifdef REPORT_FRAME_RATE				
				DWORD afterMillis = sys.wDay * 86400000 + sys.wHour * 3600000 + sys.wMinute * 60000 + sys.wSecond * 1000 + sys.wMilliseconds;
				//DWORD afterMillis = GetTickCount(); //記得要用大寫的
				DWORD millis = afterMillis - ((ImageCapturer*)arg)->beforeMillis;
				cout << typeid(ImageCapturer).name() << ": time between frame: " << millis << "(" << afterMillis << "-" << ((ImageCapturer*)arg)->beforeMillis << ")" << endl;
				((ImageCapturer*)arg)->beforeMillis = afterMillis;
				if (i > 0)
					((ImageCapturer*)arg)->frameRateCounter->count(millis);
#endif
				((ImageCapturer*)arg)->m_queue->push(frameCopy); //假設 mat對mat是copy一份
				//for backup
				if (((ImageCapturer*)arg)->m_backup_queue != NULL){
					//Mat backupCopy;
					//frameCopy.copyTo(backupCopy);
					((ImageCapturer*)arg)->m_backup_queue->push(frameCopy);
					//backupCopy.release();
				}
				cout << typeid(ImageCapturer).name() << ": 加入待處理圖片 BlockQueue.size()=" << ((ImageCapturer*)arg)->m_queue->size() << endl;

				frameCopy.release();
				char c = cvWaitKey(1);
				i++;
			}

#ifdef REPORT_FRAME_RATE	
			((ImageCapturer*)arg)->frameRateCounter->printResult();
#endif
			//
			// end capture image
			//
			break;
		}
			// An error occurred
		default:
			cout << "Wait error " << GetLastError() << std::endl;
			return;
		}
	}
	cout << "Thread " << GetCurrentThreadId() << " exiting" << std::endl;
	return;
}

void ImageCapturer::skipOneImage(){
	cvQueryFrame(m_capture);
}

void ImageCapturer::captureImage(cv::Mat* frameCopy)
{
#ifndef CAPTURE_FROM_FILE
	if (!m_capture) cout << typeid(*this).name() << ":No camera detected" << endl;
	//cvNamedWindow( "capture", 1 );

	IplImage* src = cvQueryFrame(m_capture);

	Mat frame, gray/*, smallImage*/;
	frame = src;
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
			wstring wstr( fd.cFileName );
			string str(wstr.begin(), wstr.end());
			cout << strRoot + str << endl;
			frame = imread(strRoot+str, IMREAD_GRAYSCALE);
		}
	}
	IplImage *src = &IplImage(frame);
	
#endif		

	//resize(frame, smallImage, smallSize);

	//灰階化圖片
	bool b_needGray = false;
	if (uchar chans = 1 + (frame.type() >> CV_CN_SHIFT) == 3){
		b_needGray = true;
	}
	//end of 灰階化圖片

	if (src->origin == IPL_ORIGIN_TL){
		if (b_needGray)
			cv::cvtColor(frame, *frameCopy, CV_BGR2GRAY);
		else
			frame.copyTo(*frameCopy);
	} else {
		if (b_needGray){
			cv::cvtColor(frame, gray, CV_BGR2GRAY);
			flip(gray, *frameCopy, 0);
		}else
			flip(frame, *frameCopy, 0);
	}


	//imshow( "capture", frameCopy );//這兩從是顯示影像 不一定要顯示
	//char c = cvWaitKey(10);

	frame.release();
	//smallImage.release();
}

bool ImageCapturer::openCamera(int cameraNumber)
{
#ifdef CAPTURE_FROM_FILE
	hFind = ::FindFirstFile(L"..\\TestImage\\simulate\\*", &fd);
#else
	m_capture = cvCaptureFromCAM(cameraNumber); //0=default, -1=any camera, 1..99=your camera
	cvSetCaptureProperty(m_capture, CV_CAP_PROP_AUTO_EXPOSURE, 0.0);
	cvSetCaptureProperty(m_capture, CV_CAP_PROP_EXPOSURE, 0.00001);

	if (!m_capture) {
		cout << CLASS_NAME << "No camera detected" << endl;
		return false;
	} else
		cout << CLASS_NAME << "Camera opened" << endl;

	return true;
#endif
}

void ImageCapturer::closeCamera()
{
#ifdef CAPTURE_FROM_FILE
	FindClose(hFind);
#else
	cvReleaseCapture(&m_capture);
	cvDestroyWindow("capture");
#endif
}

bool ImageCapturer::isCameraOpend()
{
	if (m_capture)
		return true;
	else
		return false;
}

void ImageCapturer::setDefaultCamera(int cameraIdx)
{
	m_cameraIdx = cameraIdx;
}

ImageCapturer::ImageCapturer(int* counterPoint, BlockQueue<Mat>* bqueue, queue<string>* timeQueue)
{
	CLASS_NAME = "class ImageCapturer : ";
#ifdef REPORT_FRAME_RATE
	frameRateCounter = new FrameRateCounter();
#endif
	m_capture = NULL;
	captureNum = counterPoint;
	m_queue = bqueue;
	m_timeQueue = timeQueue;
	m_backup_queue = NULL;
	b_exitThread = false;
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

ImageCapturer::~ImageCapturer()
{
	b_exitThread = true;
	SetEvent(m_threadWakeEvent);
	m_queue->releaseAllCV();//放出停掉的flag後,如果有在wait，則讓他啟動，才會跳出迴圈 
	WaitForSingleObject(m_thread, INFINITE);
	CloseHandle(m_thread);
	CloseHandle(m_threadWakeEvent);
	if (m_capture)
		closeCamera();
	cout << CLASS_NAME << "Destroyed" << endl;
#ifdef REPORT_FRAME_RATE
	delete frameRateCounter;
#endif
}
