#ifndef __I_COMM_DISPATCHER_H_
#define __I_COMM_DISPATCHER_H_
#include "ICommCmdReceiver.h"
#include "ICapturer.h";
#include "ISenderListener.h"

class ICommDispatcher {
protected:
	ICommCmdReceiver* m_listener = NULL;
public:
	virtual void open() = 0;
	virtual void close() = 0;
	virtual void send(std::string const& cmd) = 0;	
	virtual void setCmdReceiver(ICommCmdReceiver* listener){ m_listener = listener; };
	virtual ICommCmdReceiver* getCmdReceiver() { return m_listener; }
	virtual ~ICommDispatcher(){}; // when you want to delete an instance of a derived class through a pointer to base class.

	virtual void setKeepAliveListener(ISenderListener* listener){};
	virtual void setErrorCode(CaptureErrorType errType){};
	virtual void resetErrorCode(){};

	virtual void sendImgWithStreamer(uchar* data, int data_length){};
};
#endif // __I_COMM_DISPATCHER_H_