#include "SingleFileReader.h"
#include "FileReadUtils.h"
#include "log_init.h"
#include "CommandBuilder.h"

CaptureErrorType SingleFileReader::startFrameCapture(int num)
{
	SetEvent(m_threadWakeEvent);
	return Success;
}

bool SingleFileReader::isCameraOpend(){
	return true;
}

void SingleFileReader::setImagePath(string img){
	m_img_path = img;
}

void SingleFileReader::captureImageThreadFunc(void *arg) {
	// lpParam not used in this example.	
	SingleFileReader* me = ((SingleFileReader*)arg);
	DWORD dwWaitResult;

	while (!me->b_exitThread){

		dwWaitResult = WaitForSingleObject(
			me->m_threadWakeEvent, // event handle
			INFINITE);
		// indefinite wait

		if (me->b_exitThread)
			break;

		switch (dwWaitResult){
		// Event object was signaled
		case WAIT_OBJECT_0:
		{
			// capture image
			//	
			if (me->m_receiver)
				me->m_receiver->onStart();

			LOG_TRACE(me->m_class_name, me->m_img_path.c_str());
			Mat frameCopy = imread(me->m_img_path, IMREAD_UNCHANGED);
			while (frameCopy.empty()){
				Sleep(50);
				frameCopy = imread(me->m_img_path, IMREAD_UNCHANGED);
			}
			LOG_TRACE(me->m_class_name, "depth:%d", frameCopy.depth());
			
			//去掉後面的點
			if (me->m_receiver){
				string command = "";
				me->m_receiver->imgInput(&frameCopy, &command);
			}

			frameCopy.release();
			char c = cvWaitKey(1);

			//這邊才是真正的做完了
			//回報以進行下一個處理
			if (me->m_receiver)
				me->m_receiver->onStop();

			if (me->m_workDownEvent){
				SetEvent(*me->m_workDownEvent);
			}
			//
			// end capture image
			//
			break;
		}
		// An error occurred
		default:
			LOG_ERROR(me->m_class_name, "Wait error %d", GetLastError());
			return;
		}
	}

	LOG_TRACE(me->m_class_name, "Thread %d exiting", GetCurrentThreadId());
	return;
}

void SingleFileReader::setFileReaderFinishEvent(HANDLE* workDoneEvent)
{
	m_workDownEvent = workDoneEvent;
}

//void SingleFileReader::setImageChannel(ImageChannel channel)
//{
//	m_output_channel = channel;
//	if (channel == Binary)
//		m_outputChannel = IMREAD_GRAYSCALE;
//	else if (channel == Color)
//		m_outputChannel = IMREAD_COLOR;
//}

SingleFileReader::SingleFileReader()
{
	m_class_name = "SingleFileReader";
	LOG_TRACE(m_class_name, "Constructor");
	m_outputChannel = IMREAD_GRAYSCALE;
	b_exitThread = false;
	m_receiver = NULL;
	m_thread = NULL;
	m_workDownEvent = NULL;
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

SingleFileReader::~SingleFileReader()
{
	b_exitThread = true;
	SetEvent(m_threadWakeEvent);
	if (m_thread){
		WaitForSingleObject(m_thread, INFINITE);
		CloseHandle(m_thread);
		CloseHandle(m_threadWakeEvent);
	}
	LOG_TRACE(m_class_name, "Destroyed");
}
