#ifndef _PMS1_CMD_EXECUTOR_H_
#define _PMS1_CMD_EXECUTOR_H_
#include <map>
#include "log_init.h"

//Jim(20180814)：增加確定cmd是否可以使用功能

class CommController;
typedef void(CommController::*task)(std::string const& cmd_id, std::string const& cmd_payload);
typedef bool(CommController::*checker)(std::string const& cmd_id, std::string const& cmd_payload);

struct CmdExecutor {
	typedef std::map<std::string, task> command_map;
	typedef std::map<std::string, checker> checker_map;

	static void executeCmd(std::string const& cmd_id, std::string const& cmd_payload, CommController* controller) {
		command_map::iterator it = getMap()->find(cmd_id);
		if (it == getMap()->end()){
			LOG_TRACE("CmdExecutor", "Not suppert command: %s", cmd_id.c_str());
			return;
		}
		return (controller->*(it->second))(cmd_id, cmd_payload);
	}

	static bool doCheck(std::string const& cmd_id, std::string const& cmd_payload, CommController* controller){
		checker_map::iterator checker_it = getChecker()->find(cmd_id);
		if (checker_it != getChecker()->end()){
			bool ret = (controller->*(checker_it->second))(cmd_id, cmd_payload);
			if (ret == false){
				LOG_TRACE("CmdExecutor", "Cannot pass checker: %s", cmd_id.c_str());
				return false;
			}
		}
		return true;
	}

	static command_map* getMap(){
		// never delete'ed. (exist until program termination)
		// because we can't guarantee correct destruction order 
		if (!m_map) { m_map = new command_map; }
		return m_map;
	}

	static void doRegister(std::string const& s, task t){
		LOG_INFO("CmdExecutor", "add command: %s", s.c_str());
		getMap()->insert(std::make_pair(s, t));
	}

	static void doRegister(std::string const& s, task t, checker c){
		LOG_INFO("CmdExecutor", "add command: %s", s.c_str());
		getMap()->insert(std::make_pair(s, t));
		getChecker()->insert(std::make_pair(s, c));
	}

	static checker_map* getChecker(){
		// never delete'ed. (exist until program termination)
		// because we can't guarantee correct destruction order 
		if (!m_checker) { m_checker = new checker_map; }
		return m_checker;
	}
private:
	static command_map * CmdExecutor::m_map;
	static checker_map * CmdExecutor::m_checker;
};

#endif //_PMS1_CMD_EXECUTOR_H_