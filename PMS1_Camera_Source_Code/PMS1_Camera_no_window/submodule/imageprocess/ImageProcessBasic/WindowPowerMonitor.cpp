#include "WindowPowerMonitor.h"
#include "ICommDispatcher.h"

// c++ 11 single instance pattern;
WindowPowerMonitor* WindowPowerMonitor::instance = NULL;
// end of c++ 11 single instance pattern;

WindowPowerMonitor::WindowPowerMonitor()
{
	//起始命令接受機制
	DWORD dwThreadID;
	m_cmd_thread = CreateThread(
		NULL,              // default security
		0,                 // default stack size
		(LPTHREAD_START_ROUTINE)this->winMsgThreadFunc,        // name of the thread function
		(LPVOID)this,              // no thread parameters
		0,                 // default startup flags
		&dwThreadID);
	//end of 起始命令接受機制

	InitializeCriticalSection(&critical_section);

	LOG_TRACE(class_name, "Constructor");
}

void WindowPowerMonitor::winMsgFunc(){
	
	WNDCLASS wc;
	HMODULE hInstance = GetModuleHandle(NULL);
	if (GetClassInfo(hInstance, WINDOW_NAME, &wc) == 0){
		// Set up and register window class
		wc.lpfnWndProc = WindowProc;
		wc.lpszClassName = WINDOW_NAME;
		m_atom = RegisterClass(&wc);
		LOG_TRACE(class_name, "Register complete!");
		if (m_atom != NULL)
		{
			m_hWin = CreateWindow(WINDOW_NAME, _T(""), 0, 0, 0, 0, 0, NULL, NULL, NULL, 0);
			LOG_TRACE(class_name, "Create window complete!");
		}
	}
	
	while (!b_stop_thread)
	{
		// Reduces high cpu load
		Sleep(1);
		// get all messages
		MSG msg;
		BOOL bRet;
		bRet = PeekMessage(&msg, NULL , 0, 0, PM_REMOVE);
		if (bRet == -1)
		{
			// handle the error and possibly exit
		}
		else
		{
			DispatchMessage(&msg);
		}
	}
	LOG_TRACE(class_name, "Exit cmd thread");
}

WindowPowerMonitor::~WindowPowerMonitor(){

	if (m_atom != NULL){
		HMODULE hInstance = GetModuleHandle(NULL);

		SendMessage(m_hWin, WM_CLOSE, 0, 0);
		SendMessage(m_hWin, WM_DESTROY, 0, 0);

		UnregisterClass(WINDOW_NAME, hInstance);

		m_atom = NULL;
		m_hWin = NULL;
	}
	b_stop_thread = true;
	WaitForSingleObject(m_cmd_thread, INFINITE);
	CloseHandle(m_cmd_thread);
	m_listener_list.clear();

	DeleteCriticalSection(&critical_section);

	LOG_TRACE(class_name, "Destroyed");
}

LRESULT CALLBACK WindowPowerMonitor::WindowProc(HWND hWnd, UINT message, WPARAM wParam, LPARAM lParam)
{
	if (message == WM_POWERBROADCAST){

		WindowPowerMonitor::getInstance()->onMsg(wParam);
		return TRUE;
	}
	else
		return DefWindowProc(hWnd, message, wParam, lParam);
}

void WindowPowerMonitor::onMsg(WPARAM wParam)
{
	switch (wParam){
	case PBT_APMSUSPEND:
	{
		EnterCriticalSection(&critical_section);
		for (std::vector<IPowerEventListener*>::iterator it = m_listener_list.begin(); it != m_listener_list.end(); ++it){
			(*it)->onSuspend();
		}
		LeaveCriticalSection(&critical_section);
		break;
	}
	case PBT_APMRESUMEAUTOMATIC:
	{
		EnterCriticalSection(&critical_section);
		for (std::vector<IPowerEventListener*>::iterator it = m_listener_list.begin(); it != m_listener_list.end(); ++it){
			(*it)->onResume();
		}
		LeaveCriticalSection(&critical_section);
		break;
	}
	}
}

void WindowPowerMonitor::registerPowerEventListener(IPowerEventListener* listener){
	EnterCriticalSection(&critical_section);
	m_listener_list.push_back(listener);
	LeaveCriticalSection(&critical_section);
	LOG_DEBUG(class_name, "register one listener, the size of listener list is %d", m_listener_list.size());
}

void WindowPowerMonitor::unregisterPowerEventListener(IPowerEventListener* listener){
	EnterCriticalSection(&critical_section);
	for (std::vector<IPowerEventListener*>::iterator it = m_listener_list.begin(); it != m_listener_list.end(); ++it){
		if (*it == listener){
			m_listener_list.erase(it);
			LOG_DEBUG(class_name, "unregister one listener, the size of listener list is %d", m_listener_list.size());
			break;
		}
	}
	LeaveCriticalSection(&critical_section);
}

//測試用
void WindowPowerMonitor::onTestSuspend(int wakeup_ms){
	for (std::vector<IPowerEventListener*>::iterator it = m_listener_list.begin(); it != m_listener_list.end(); ++it){
		if (ICommDispatcher* sender = dynamic_cast<ICommDispatcher*>(*it)){
			//不能睡zmq
		}
		else{
			(*it)->onSuspend();
		}
	}

	//起始自動起床的timerqueue
	hTimerQueue = CreateTimerQueue();
	if (NULL == hTimerQueue){
		LOG_ERROR(class_name, "CreateTimerQueue failed (%d)\n", GetLastError());
		return;
	}

	if (!CreateTimerQueueTimer(&hTimer, hTimerQueue, (WAITORTIMERCALLBACK)TimerRoutine, this, 0, wakeup_ms, WT_EXECUTEDEFAULT))	{
		LOG_ERROR(class_name, "CreateTimerQueueTimer failed (%d)\n", GetLastError());
		return;
	}
}

VOID CALLBACK WindowPowerMonitor::TimerRoutine(PVOID arg, BOOLEAN TimerOrWaitFired){
	WindowPowerMonitor* me = (WindowPowerMonitor*)arg;
	if (me->timerTimes == 0){
		for (std::vector<IPowerEventListener*>::iterator it = me->m_listener_list.begin(); it != me->m_listener_list.end(); ++it){
			if (ICommDispatcher* sender = dynamic_cast<ICommDispatcher*>(*it)){
				//只睡zmq
				LOG_DEBUG(me->class_name, "sleep isender");
				(*it)->onSuspend();
				break;
			}
		}
		me->timerTimes++;
	}
	else if (me->timerTimes == 1){
		for (std::vector<IPowerEventListener*>::iterator it = me->m_listener_list.begin(); it != me->m_listener_list.end(); ++it){
			(*it)->onResume();
		}
		if (me->hTimerQueue != NULL){
			// Delete all timers in the timer queue.
			if (!DeleteTimerQueueEx(me->hTimerQueue, NULL)){
				DWORD lastError = GetLastError();
				if (lastError != ERROR_IO_PENDING){
					LOG_ERROR(me->class_name, "DeleteTimerQueue failed (%d)\n", lastError);
				}
				else {
					LOG_ERROR(me->class_name, "ERROR_IO_PENDING (%d), it is not necessary to call this function again\n", lastError);
				}
			}
		}
		me->timerTimes = 0;
	}
}
