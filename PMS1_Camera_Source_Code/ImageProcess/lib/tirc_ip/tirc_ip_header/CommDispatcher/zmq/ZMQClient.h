#ifndef __ZMQ_CLIENT_H_
#define __ZMQ_CLIENT_H_

#include "zhelpers.hpp"
#include <WinSock2.h>
#include <string.h>
#include "log_init.h"
#include "ThreadSafeQueue.h"
#include "ICommDispatcher.h"
#include "IPowerEventListener.h"
#include "ISenderListener.h"
#include "ICodecUtils.h"

#include "CmdCodec.h"

//60*60*1000 一小時 3600000
#define REQ_RESET_TIME (3600000) 

using namespace std;

class ZMQClient : public ICommDispatcher, public IPowerEventListener{
public:
	// c++ 11 single instance pattern;
	ZMQClient(ZMQClient const&) = delete;
	void operator=(ZMQClient const&) = delete;
	static ZMQClient* getInstance()
	{
		if (instance == NULL){
			instance = new ZMQClient();
		}
		return instance;
	}
	~ZMQClient();
	// end of c++ 11 single instance pattern;
	long long getCurrentTimeInMs();

	void open();
	void close();
	void setCmdReceiver(ICommCmdReceiver* controller);
	virtual void send(std::string const& cmd) override;
	virtual void setErrorCode(CaptureErrorType errType) override;
	virtual void resetErrorCode() override { m_errorCode = ""; };
	void setReceiveUrl(string url);
	void setSendUrl(string url);
	void setStreamUrl(string url);
	void setReceiveCmdPrefix(string prefix);
	virtual void sendImgWithStreamer(uchar* data, int data_length) override;
	virtual void onSuspend() override;
	virtual void onResume() override;
	void setEnableAutoReset(boolean b);
	virtual void setKeepAliveListener(ISenderListener* listener) override ;
	void showKeepAliveLog(boolean b){ this->b_show_keep_alive = b; }

	void sendGlobalError(std::string s);

	void setCodecUtils(ICodecUtils* codecUtils) { m_codec_utils = codecUtils; }
	void setCmdCodec(CmdCodec* cmd_codec){ m_cmd_codec = cmd_codec; }
private:
	// c++ 11 single instance pattern;
	ZMQClient();
	static ZMQClient* instance;
	// end of c++ 11 single instance pattern;

	void zmqCmdFunc() ;
	static void zmqCmdThreadFunc(void* arg){
		((ZMQClient*)arg)->zmqCmdFunc();
	}

	//for reset connection state(解兩小時當掉問題)
	static void zmqResetThreafFunc(void* arg);
	HANDLE			m_reset_thread = NULL;
	boolean b_enable_reset = false;

	string class_name = "ZMQClient";
	HANDLE			m_cmd_thread;
	boolean b_threadExit = false;
	std::string m_receiveUrl;
	std::string m_sendUrl;
	std::string m_streamUrl;
	ICommCmdReceiver* m_listener = NULL;
	string m_CMD_PREFIX = "";
	std::string m_errorCode = "";

	ISenderListener* m_keepAliveListener = NULL;

	zmq::context_t *m_pContext;
	zmq::socket_t  *m_sender;
	zmq::socket_t *m_streamer = NULL;
	CRITICAL_SECTION m_cs;
	CRITICAL_SECTION m_streamer_cs;

	bool b_show_keep_alive = false;

	CmdCodec* m_cmd_codec = NULL;

	ICodecUtils* m_codec_utils = NULL;
};
#endif // __ZMQ_CLIENT_H_