#ifndef __WINDOW_POWER_MONITOR_H_
#define __WINDOW_POWER_MONITOR_H_

#include <Windows.h>
#include <string>
#include <vector>
#include <tchar.h>
#include "log_init.h"
#include "IPowerEventListener.h"

#define WINDOW_NAME "MYWINDOWNAME"

using namespace std;

class WindowPowerMonitor {
public:
	// c++ 11 single instance pattern;
	WindowPowerMonitor(WindowPowerMonitor const&) = delete;
	void operator=(WindowPowerMonitor const&) = delete;
	static WindowPowerMonitor* getInstance()
	{
		if (instance == NULL){
			instance = new WindowPowerMonitor();
		}
		return instance;
	}
	~WindowPowerMonitor();
	// end of c++ 11 single instance pattern;
	
	static LRESULT CALLBACK WindowProc(HWND hWnd, UINT message, WPARAM wParam, LPARAM lParam);
	void onMsg(WPARAM wParam);
	void registerPowerEventListener(IPowerEventListener* listener);
	void unregisterPowerEventListener(IPowerEventListener* listener);
	void onTestSuspend(int wakeup_ms);
private:
	// c++ 11 single instance pattern;
	WindowPowerMonitor();
	static WindowPowerMonitor* instance;
	// end of c++ 11 single instance pattern;
	string class_name = "WindowPowerMonitor";
	HWND m_hWin;
	ATOM m_atom;

	void winMsgFunc();
	static void winMsgThreadFunc(void* arg){
		((WindowPowerMonitor*)arg)->winMsgFunc();
	}
	HANDLE			m_cmd_thread;
	bool			b_stop_thread = false;
	vector<IPowerEventListener*> m_listener_list;

	//memorytest
	HANDLE hTimer;
	HANDLE hTimerQueue = NULL;
	int timerTimes = 0;
	static VOID CALLBACK TimerRoutine(PVOID arg, BOOLEAN TimerOrWaitFired);

	//prevent vector exception
	CRITICAL_SECTION critical_section;
};


#endif //__WINDOW_POWER_MONITOR_H_