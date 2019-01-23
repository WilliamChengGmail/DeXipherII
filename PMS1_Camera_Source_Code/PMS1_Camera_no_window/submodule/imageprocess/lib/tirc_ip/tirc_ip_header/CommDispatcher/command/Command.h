#ifndef _COMMAND_H_
#define _COMMAND_H_
#include "SupportCommType.h"
#include "ICapturer.h"
#include <map>
#include "log_init.h"
#include "ICodecUtils.h"

class Command{
public:
	virtual std::string getCmdId() = 0;
	virtual void setCmdId(std::string cmdId) = 0;
	virtual std::string encode() = 0;
	virtual void decode(std::string const& cmd) = 0;
	virtual void setErrorCode(CaptureErrorType type){ errorCode = type;	}
	virtual CaptureErrorType getErrorCode(){ return errorCode; }
	virtual void setCodecUtils(ICodecUtils* codecUtils){ m_codec_utils = codecUtils; }
protected:
	CaptureErrorType errorCode = Success;
	ICodecUtils* m_codec_utils;
};

// ======================
// = reflection pattern =
// ======================
template<typename T> Command * createCommand() { return new T; }

struct CommandFactory {
	typedef std::map<std::string, Command*(*)()> command_map;

	static Command * createInstance(std::string const& s) {
		command_map::iterator it = getMap()->find(s);
		if (it == getMap()->end())
			return 0;
		return it->second();
	}

	static command_map* getMap() {
		// never delete'ed. (exist until program termination)
		// because we can't guarantee correct destruction order 
		if (!m_map) { m_map = new command_map; }
		return m_map;
	}
private:
	static command_map * CommandFactory::m_map;
};



template<typename T>
struct CommandRegister : CommandFactory {
	static void doRegister(std::string const& s){
		LOG_TRACE("CommandRegister", "add command: %s", s.c_str());
		getMap()->insert(std::make_pair(s, &createCommand<T>));
	}
};

#endif //_COMMAND_H_