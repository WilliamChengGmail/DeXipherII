#ifndef __ZMQ_CODEC_H_
#define __ZMQ_CODEC_H_
#include "CmdCodec.h"
#include "log_init.h"

class ZMQCodec:public CmdCodec {
public:
	virtual std::string encode(Command* cmd) override {
		std::string sendCmd = cmd->getCmdId();
		sendCmd += ",";
		sendCmd += cmd->encode();
		return sendCmd;
	}

	virtual void decode(std::string const& cmd_str) override {
		int end_idx = cmd_str.find_first_of(",");
		std::string cmd_payload = cmd_str.substr(end_idx + 1);
		std::string cmd_id = cmd_str.substr(0, end_idx);
		Command* cmd = CommandFactory::createInstance(cmd_id);
		if (cmd){
			cmd->decode(cmd_payload);
			cmd->setCodecUtils(m_codec_utils);
			getCommCmdReceiver()->onReceive(cmd);
		} else { 
			LOG_TRACE("ZMQCodec", "decode fail! CmdID: %s", cmd_id.c_str());
		}
	}
};
#endif // __ZMQ_CODEC_H_