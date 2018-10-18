#ifndef __KEEPALIVE_SENDER_H_
#define __KEEPALIVE_SENDER_H_
#include "ICommDispatcher.h"
#include "ISenderListener.h"
#include "ICommController.h"

using namespace std;

class KeepAliveSender : public ISenderListener {
public:
	KeepAliveSender();
	~KeepAliveSender();
	void setCommController(ICommController* controller);
	virtual void onSend(std::string const& cmd) override;
	void open(int keepAliveTimeOut);
	void close();
	void sendReset();
	void threadFunc();
	static void staticThreadFunc(void* arg){
		((KeepAliveSender*)arg)->threadFunc();
	}
	
private:
	ICommDispatcher* systemSender;
	string m_class_name = "KeepAliveSender";
	bool bExit = false;
	int send_time_out;
	long long last_send_time = 0;
	HANDLE m_cmd_thread;
	ICommController* commController;
	
};
#endif // __KEEPALIVE_SENDER_H_