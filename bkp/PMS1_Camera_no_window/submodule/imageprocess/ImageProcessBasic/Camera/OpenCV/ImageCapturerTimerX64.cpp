#if _WIN64
#include "ImageCapturerTimerX64.h"

using namespace std;

VOID CALLBACK ImageCapturerTimerX64::TimerRoutine(PVOID arg, BOOLEAN TimerOrWaitFired) {
	ImageCapturerTimerX64* me = (ImageCapturerTimerX64*)arg;
	me->doCapture();
}

void ImageCapturerTimerX64::doCapture() {
	ImageCapturerX64::doCapture();
}

void ImageCapturerTimerX64::stopDoCapture() {
	if (!b_exitDoCaptureProcedure){
		b_exitDoCaptureProcedure = true;
		LOG_TRACE(m_class_name, "stopDoCapture SetEvent");
		SetEvent(m_timerDoneEvent);
		m_capturerState = capturer_stopped;
	}
}

void ImageCapturerTimerX64::doCaptureProcedure() {
	LOG_TRACE(m_class_name, "doCaptureProcedure %d", b_exitThread);
	//©I¥sTimer°_©l
	static bool b_triggerLock = false;
	//if (me->captureNum != 0)
	if (!b_triggerLock && isNeedOutput()){
		b_triggerLock = true;

		//pop one image to prevent from buffer cache
		skipOneImage();
		b_exitDoCaptureProcedure = false;
		b_timerKillDone = false;

		// Create the timer queue.
		LOG_TRACE(m_class_name, "CreateTimerQueue");
		hTimerQueue = CreateTimerQueue();
		if (NULL == hTimerQueue){
			LOG_ERROR(m_class_name, "CreateTimerQueue failed (%d)", GetLastError());
			return;
		}

		// Set a timer to call the timer routine in 10 seconds.
		if (!CreateTimerQueueTimer(&hTimer, hTimerQueue, (WAITORTIMERCALLBACK)TimerRoutine, this, 0, TIMER_PERIOD, WT_EXECUTEDEFAULT))	{
			LOG_ERROR(m_class_name, "CreateTimerQueueTimer failed (%d)", GetLastError());
			return;
		}

		// Wait for the timer-queue thread to complete using an event 
		// object. The thread will signal the event at that time.
		if (WaitForSingleObject(m_timerDoneEvent, INFINITE) != WAIT_OBJECT_0){
			DWORD lastError = GetLastError();
			LOG_ERROR(m_class_name, "WaitForSingleObject failed (%d)", lastError);
		}

		Sleep(50);
		// Delete all timers in the timer queue.
		if (!DeleteTimerQueueEx(hTimerQueue, NULL)){
			DWORD lastError = GetLastError();
			if (lastError != ERROR_IO_PENDING){
				LOG_ERROR(m_class_name, "DeleteTimerQueue failed (%d)", lastError);
			}
			else {
				LOG_ERROR(m_class_name, "ERROR_IO_PENDING (%d), it is not necessary to call this function again", lastError);
			}
		}
		b_timerKillDone = true;
		b_triggerLock = false;
	}
	//©I¥sTimerµ²§ô
}

ImageCapturerTimerX64::ImageCapturerTimerX64() : ImageCapturerX64() {
	m_class_name = "ImageCapturerTimerX64";
	LOG_TRACE(m_class_name, "Constructor");
	// Use an event object to track the TimerRoutine execution
	m_timerDoneEvent = CreateEvent(NULL, FALSE, FALSE, NULL);
	if (NULL == m_timerDoneEvent)
	{
		LOG_ERROR(m_class_name, "CreateEvent failed (%d)\n", GetLastError());
		return;
	}
}

ImageCapturerTimerX64::~ImageCapturerTimerX64() {
	closeCamera();

	//wait until timer is killed
	while (!b_timerKillDone){
		Sleep(200);
		LOG_TRACE(m_class_name, "wait until timer is killed...");
	}
	CloseHandle(m_timerDoneEvent);
	LOG_TRACE(m_class_name, "Destroyed");
}
#endif