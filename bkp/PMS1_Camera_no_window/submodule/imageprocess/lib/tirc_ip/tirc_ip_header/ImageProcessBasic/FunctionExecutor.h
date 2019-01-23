#ifndef _FUNCTION_EXECUTOR_H_
#define _FUNCTION_EXECUTOR_H_
#include <map>
#include "log_init.h"

template < typename T >
struct FunctionExecutor {

	typedef void(T::*task)(std::string const& cmd_id, std::string const& cmd_payload);

	typedef std::map<std::string, task> command_map;

	FunctionExecutor(){};

	void executeCmd(std::string const& cmd_id, std::string const& cmd_payload, T* controller) {
		command_map::iterator it = getMap()->find(cmd_id);
		if (it == getMap()->end()){
			LOG_TRACE("FunctionExecutor", "Not suppert command: %s", cmd_id.c_str());
			return;
		}
		return (controller->*(it->second))(cmd_id, cmd_payload);
	}

	command_map* getMap(){
		// never delete'ed. (exist until program termination)
		// because we can't guarantee correct destruction order 
		if (!m_map) { m_map = new command_map; }
		return m_map;
	}

	void doRegister(std::string const& s, task t){
		LOG_TRACE("FunctionExecutor", "add command: %s", s.c_str());
		getMap()->insert(std::make_pair(s, t));
	}
private:
	command_map * m_map;
};

#endif // _FUNCTION_EXECUTOR_H_
