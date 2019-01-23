#include "KeepAliveSender.h"
#include "log_init.h"
#include "TimeUtils.h"
#include "ZMQCodecUtils.h"


KeepAliveSender::KeepAliveSender() {
	LOG_TRACE(m_class_name, "constructor");
}

KeepAliveSender::~KeepAliveSender() {
	LOG_TRACE(m_class_name, "destroyed");
}

void KeepAliveSender::setCommController(ICommController* controller) {
	commController = controller;
}

void KeepAliveSender::open(int keepAliveTimeOut){
	LOG_TRACE(m_class_name, "[KEEPALIVE_SENDER] start.");
	send_time_out = keepAliveTimeOut;
	bExit = false;
	sendReset();

	DWORD dwThreadID;
	m_cmd_thread = CreateThread(
		NULL,              // default security
		0,                 // default stack size
		(LPTHREAD_START_ROUTINE)this->staticThreadFunc,        // name of the thread function
		(LPVOID)this,      // no thread parameters
		0,                 // default startup flags
		&dwThreadID);
}

void KeepAliveSender::threadFunc(){
	while (!bExit){
		if (TimeUtils::getSystime() - last_send_time > send_time_out){
			//¶Ç°ekeep_alive¸ê®Æ
			commController->outputKeepAlive();
			//ZMQCodecUtils::sendCommandWithOneData(systemSender, "KEEPALIVE", m_send_data);
			sendReset();
		}
		Sleep(100);
	}
}

void KeepAliveSender::close(){
	LOG_TRACE(m_class_name, "[KEEPALIVE_SENDER] exit. enter");
	bExit = true;
	WaitForSingleObject(m_cmd_thread, INFINITE);
	CloseHandle(m_cmd_thread);
	LOG_TRACE(m_class_name, "[KEEPALIVE_SENDER] exit. leave");
}

void KeepAliveSender::onSend(std::string const& cmd) {
	sendReset();
}

void KeepAliveSender::sendReset(){
	last_send_time = TimeUtils::getSystime();
}
