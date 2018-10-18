#ifndef _CMD_EXECUTOR_H_
#define _CMD_EXECUTOR_H_
#include <map>
#include "log_init.h"

class CommController;
typedef void(CommController::*task)(std::string const& cmd_id, std::string const& cmd_payload);

struct CmdExecutor {
	typedef std::map<std::string, task> command_map;

	static void executeCmd(std::string const& cmd_id, std::string const& cmd_payload, CommController* controller) {
		command_map::iterator it = getMap()->find(cmd_id);
		if (it == getMap()->end()){
			LOG_TRACE("CmdExecutor", "Not suppert command: %s", cmd_id.c_str());
			return;
		}
		return (controller->*(it->second))(cmd_id, cmd_payload);
	}

	static command_map* getMap(){
		// never delete'ed. (exist until program termination)
		// because we can't guarantee correct destruction order 
		if (!m_map) { m_map = new command_map; }
		return m_map;
	}

	static void doRegister(std::string const& s, task t){
		LOG_TRACE("CmdExecutor", "add command: %s", s.c_str());
		getMap()->insert(std::make_pair(s, t));
	}
private:
	static command_map * CmdExecutor::m_map;
};

#endif //_CMD_EXECUTOR_H_