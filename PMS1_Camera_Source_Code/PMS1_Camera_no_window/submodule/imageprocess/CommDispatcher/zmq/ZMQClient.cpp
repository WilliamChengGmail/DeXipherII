#include "ZMQClient.h"
#include "IReceiver.h" //為了拿命令參數
#include "WindowPowerMonitor.h"

// c++ 11 single instance pattern;
ZMQClient* ZMQClient::instance = NULL;
// end of c++ 11 single instance pattern;

ZMQClient::ZMQClient()
{
	LOG_TRACE(class_name, "constructor");
	::InitializeCriticalSection(&m_cs);
	::InitializeCriticalSection(&m_streamer_cs);
	//註冊接受power manage機制
	//WindowPowerMonitor* windowPowerMonitor = WindowPowerMonitor::getInstance();
	//windowPowerMonitor->registerPowerEventListener(this);
}

ZMQClient::~ZMQClient()
{
	LOG_TRACE(class_name, "Destroyed enter");
	close();
	::DeleteCriticalSection(&m_cs);
	::DeleteCriticalSection(&m_streamer_cs);

	//WindowPowerMonitor* windowPowerMonitor = WindowPowerMonitor::getInstance();
	//windowPowerMonitor->unregisterPowerEventListener(this);
	LOG_TRACE(class_name, "Destroyed leave");
}

long long ZMQClient::getCurrentTimeInMs()
{
	SYSTEMTIME currentTime;
	GetSystemTime(&currentTime);
	return currentTime.wDay * 86400000 + currentTime.wHour * 3600000 + currentTime.wMinute * 60000 + (currentTime.wSecond * 1000) + currentTime.wMilliseconds;
}

void ZMQClient::close() {
	b_threadExit = true;
	if (m_cmd_thread != NULL){
		WaitForSingleObject(m_cmd_thread, INFINITE);
		CloseHandle(m_cmd_thread);
		m_cmd_thread = NULL;
	}
	if (m_sender){
		m_sender->unbind(m_sendUrl.c_str());
		m_sender->close();
		
		delete m_sender;
		m_sender = NULL;
	}
	if (m_streamer){
		m_streamer->unbind(m_streamUrl.c_str());
		m_streamer->close();
		
		delete m_streamer;
		m_streamer = NULL;
	}
	if (m_pContext){
		m_pContext->close();
		delete m_pContext;
	}
}

void ZMQClient::open(){

	//init zmq
	m_pContext = new zmq::context_t(2);
	m_sender = new zmq::socket_t(*m_pContext, ZMQ_PUB);
	m_sender->bind(m_sendUrl.c_str());
	//讓資料就算傳不出去，也不會關不掉程式
	int linger = 0;
	m_sender->setsockopt(ZMQ_LINGER, &linger, sizeof(linger));

	//Jim: fix enqueue problem 
	//2018/1/5: 解法為pub端要bind
	//解決zmq因queue過多message而造成的異常行為
	/*int immediate = 1;
	m_sender->setsockopt(ZMQ_IMMEDIATE, &immediate, sizeof(immediate));
	int highWaterMark = 1;
	m_sender->setsockopt(ZMQ_SNDHWM, &highWaterMark, sizeof(highWaterMark));*/
	//end of init zmq

	//init streamer
	if (!m_streamUrl.empty()) {
		try {
			m_streamer = new zmq::socket_t(*m_pContext, ZMQ_PUB);
			m_streamer->bind(m_streamUrl.c_str());
			int linger = 0;
			m_streamer->setsockopt(ZMQ_LINGER, &linger, sizeof(linger));
			/*int immediate = 1;
			m_sender->setsockopt(ZMQ_IMMEDIATE, &immediate, sizeof(immediate));
			int highWaterMark = 1;
			m_sender->setsockopt(ZMQ_SNDHWM, &highWaterMark, sizeof(highWaterMark));*/
		} 
		catch (zmq::error_t& e) {
			std::cout << "create streamer socket failed :" << e.what() << std::endl;
			delete m_streamer;
			m_streamer = NULL;
		}
	}
	//end of init zmq

	b_threadExit = false;
	//起始命令接受機制
	DWORD dwThreadID;
	m_cmd_thread = CreateThread(
		NULL,              // default security
		0,                 // default stack size
		(LPTHREAD_START_ROUTINE)this->zmqCmdThreadFunc,        // name of the thread function
		(LPVOID)this,              // no thread parameters
		0,                 // default startup flags
		&dwThreadID);
	//end of 起始命令接受機制
}

void ZMQClient::setCmdReceiver(ICommCmdReceiver* listener){
	this->m_listener = listener;
}

void ZMQClient::send(string const& cmd)
{
	if (m_sender == NULL) return;
	m_keepAliveListener->onSend(cmd);
	//send part	
	if (cmd.find("KEEPALIVE") == std::string::npos || b_show_keep_alive)
		LOG_TRACE(class_name, "send: \"%s\"", cmd.c_str());
	::EnterCriticalSection(&m_cs);
	s_send(*m_sender, cmd);
	::LeaveCriticalSection(&m_cs);	
}

void ZMQClient::sendImgWithStreamer(uchar* data, int data_length){
	if (m_streamer == NULL) return;
	::EnterCriticalSection(&m_streamer_cs);
	zmq::message_t message(data_length);
	void* msgData = message.data();
	memcpy(message.data(), data, data_length);
	bool rc = m_streamer->send(message);
	//LOG_TRACE(class_name, "sendImgWithStreamer: %d", rc);
	::LeaveCriticalSection(&m_streamer_cs);
}

void ZMQClient::setErrorCode(CaptureErrorType errType)
{
	std::string errorCode = m_codec_utils->errorCodeToProtocol(errType);
	LOG_TRACE(class_name, "setErrorCode:%s", errorCode);
	this->m_errorCode = errorCode;
}

void ZMQClient::setReceiveUrl(string url){
	this->m_receiveUrl = url;
}

void ZMQClient::setSendUrl(string url){

	this->m_sendUrl = url;
}

void ZMQClient::setStreamUrl(string url){
	this->m_streamUrl = url;
}

void ZMQClient::setReceiveCmdPrefix(string prefix)
{
	this->m_CMD_PREFIX = prefix;
}

void ZMQClient::zmqCmdFunc()
{
	//清理 reset thread (如果存在的話)
	if (m_reset_thread != NULL){
		WaitForSingleObject(m_reset_thread, INFINITE);
		CloseHandle(m_reset_thread);
		m_reset_thread = NULL;
		LOG_TRACE(class_name, "Destroy reset thread...");
		//傳送重啟完畢訊息
		send(m_CMD_PREFIX + ",RESET_DONE");
	}
	
	//get start time
	long long startTime = getCurrentTimeInMs();
	
	zmq::socket_t subscriber(*m_pContext, ZMQ_SUB);
	subscriber.setsockopt(ZMQ_SUBSCRIBE, m_CMD_PREFIX.c_str(), m_CMD_PREFIX.length());//20180222 debug mode 一定要用.c_str()才收到的訊息
	subscriber.connect(m_receiveUrl.c_str());
	int linger = 0;
	subscriber.setsockopt(ZMQ_LINGER, &linger, sizeof(linger));

	zmq::pollitem_t items[] = {
		{subscriber, 0 , ZMQ_POLLIN, 0}
	};

	while (!b_threadExit){

		try {

			//receiver part
			int rc = zmq::poll(&items[0], 1, 2500);
			if (rc == -1)
				break;

			if (items[0].revents & ZMQ_POLLIN){
				std::string s = s_recv(subscriber);
				LOG_TRACE(class_name, "(%d) Recieved: %s", rc, s.c_str());
				if (m_errorCode.length() > 0){
					sendGlobalError(s);
				} else {
					if (this->m_listener)
						this->m_listener->onReceive(s);
					//for test
					if (m_cmd_codec)
						m_cmd_codec->read(s);
				}
			}			
			//LOG_DEBUG(class_name, "loop... %d", items[0].revents);

			//get start time
			if (b_enable_reset){
				long long nowTime = getCurrentTimeInMs();
				if ((nowTime - startTime) > REQ_RESET_TIME && m_reset_thread == NULL) {
					startTime = nowTime;
					string sendStr = m_CMD_PREFIX + ",DURING_RESET";
					send(sendStr);

					//直接去睡
					DWORD dwThreadID;
					m_reset_thread = CreateThread(
						NULL,              // default security
						0,                 // default stack size
						(LPTHREAD_START_ROUTINE)this->zmqResetThreafFunc,        // name of the thread function
						(LPVOID)this,              // no thread parameters
						0,                 // default startup flags
						&dwThreadID);
				}
			}
		}
		catch (zmq::error_t& err){
			std::cerr << "zmq::error:" << err.what() << endl;
		}
		catch (const std::exception &e){
			std::cerr << "exception:" << e.what() << endl;
		}
	}
	LOG_TRACE(class_name, "start exiting cmd thread...");
	b_threadExit = true;
	subscriber.disconnect(m_receiveUrl.c_str());
	subscriber.close();	
	LOG_TRACE(class_name, "Exited cmd thread");
}

void ZMQClient::sendGlobalError(std::string s){
	string sendStr = m_codec_utils->getCommandID(s) + m_errorCode; //回報全局錯誤
	send(sendStr);

	//關機命令還是傳送給zmqController
	if (s.find("shutdown") != std::string::npos && this->m_listener)
		this->m_listener->onReceive(s);
}

void ZMQClient::zmqResetThreafFunc(void* arg)
{
	ZMQClient* me = ((ZMQClient*)arg);
	LOG_TRACE(me->class_name, "Go to sleep...");
	me->close();
	Sleep(1000);
	LOG_TRACE(me->class_name, "Wake up...");
	me->open();
	LOG_TRACE(me->class_name, "Reset complete...");
}

void ZMQClient::onSuspend()
{
	LOG_DEBUG(class_name, "onSuspend");
	close();
}

void ZMQClient::onResume()
{
	LOG_DEBUG(class_name, "onResume");
	open();
}

void ZMQClient::setEnableAutoReset(boolean b)
{
	b_enable_reset = b;
}

void ZMQClient::setKeepAliveListener(ISenderListener* listener){
	m_keepAliveListener = listener;
}
