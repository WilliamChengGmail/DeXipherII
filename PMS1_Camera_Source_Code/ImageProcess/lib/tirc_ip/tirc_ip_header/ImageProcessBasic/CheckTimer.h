#ifndef __CHCEK_TIMER_H_
#define __CHCEK_TIMER_H_
#include <string>
#include <thread>
#include "IChecker.h"


using namespace std;
using namespace chrono;

class CheckTimer {
public:
	CheckTimer(int checkTimeout, string user_name);
	~CheckTimer();
	void setChecker(IChecker* checker);
	void setEnable(bool b);
	void setTimeout(int checkTimeout);
	void open();
	void close();
	void checkReset();
	void threadFunc();
	static void staticThreadFunc(void* arg){
		((CheckTimer*)arg)->threadFunc();
	}
	
private:
	string m_class_name = "CheckTimer";
	string m_user_name;
	bool b_exit = false;
	int m_check_time_out;
	steady_clock::time_point m_last_check_time;
	thread m_thread;
	IChecker* m_checker;
	bool b_enable = false;
	
};
#endif // __CHCEK_TIMER_H_