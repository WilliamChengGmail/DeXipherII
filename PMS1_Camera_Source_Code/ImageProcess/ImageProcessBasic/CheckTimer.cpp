#include "CheckTimer.h"
#include "log_init.h"


CheckTimer::CheckTimer(int checkTimeout, string user_name) {
	LOG_TRACE(m_class_name, "constructor");
	m_user_name = user_name;
	setTimeout(checkTimeout);
	open();
}

CheckTimer::~CheckTimer() {
	close();
	LOG_TRACE(m_class_name, "destroyed");
}

void CheckTimer::setChecker(IChecker* checker) {
	m_checker = checker;
}

void CheckTimer::setEnable(bool b){
	if (b)
		LOG_INFO(m_class_name, "[%s TIMER_CHECKER] enable.", m_user_name.c_str());
	else
		LOG_INFO(m_class_name, "[%s TIMER_CHECKER] disable.", m_user_name.c_str());
	if (b_enable == false && b)
		checkReset();
	b_enable = b;
}

void CheckTimer::setTimeout(int checkTimeout){
	m_check_time_out = checkTimeout;
}

void CheckTimer::open(){
	LOG_INFO(m_class_name, "[%s TIMER_CHECKER] start.", m_user_name.c_str());
	b_exit = false;
	checkReset();

	m_thread = thread(this->staticThreadFunc, this);
}

void CheckTimer::threadFunc(){
	while (!b_exit){
		long long pass_time = duration_cast<milliseconds>(steady_clock::now() - m_last_check_time).count();
		if (pass_time > m_check_time_out){
			
			if (b_enable){
				m_checker->doCheck();
			}

			checkReset();
		}

		this_thread::sleep_for(milliseconds(100));
	}
	LOG_TRACE(m_class_name, "thread leave");
}

void CheckTimer::close(){
	LOG_INFO(m_class_name, "[%s TIMER_CHECKER] exit. enter", m_user_name.c_str());
	b_exit = true;
	m_thread.join();
	LOG_INFO(m_class_name, "[%s TIMER_CHECKER] exit. leave", m_user_name.c_str());
}

void CheckTimer::checkReset(){
	m_last_check_time = steady_clock::now();
}
