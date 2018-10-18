#ifndef __CMD_CODEC_H_
#define __CMD_CODEC_H_
#include "ICommDispatcher.h"
#include "Command.h"

class CmdCodec {
protected:
	ICommDispatcher* m_sender;
	ICommCmdReceiver* m_receiver;
	ICodecUtils* m_codec_utils;
public:
	virtual int send(Command* cmd){
		m_sender->send(encode(cmd));
		delete cmd;
		return 0;
	}
	virtual int read(std::string cmd_str){
		decode(cmd_str);
		return 0;
	}
	virtual std::string encode(Command* cmd) = 0;
	virtual void decode(std::string const& cmd_str) = 0;
	void setCommDispatcher(ICommDispatcher* sender){ m_sender = sender; };
	ICommDispatcher* getCommDispatcher(){ return m_sender; }
	void setCommCmdReceiver(ICommCmdReceiver* receiver){ m_receiver = receiver; };
	ICommCmdReceiver* getCommCmdReceiver(){ return m_receiver; }
	virtual void setCodecUtils(ICodecUtils* codecUtils){ m_codec_utils = codecUtils; }
};
#endif // __CMD_CODEC_H_