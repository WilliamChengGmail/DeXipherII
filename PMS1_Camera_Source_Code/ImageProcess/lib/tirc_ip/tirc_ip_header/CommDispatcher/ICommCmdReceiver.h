#ifndef __IZMQ_CLIENT_LISTENER_H_
#define __IZMQ_CLIENT_LISTENER_H_

#include "Command.h"
#include <string>

class ICommCmdReceiver{
public:
	virtual void onReceive(std::string const& cmd) = 0;
	virtual void onReceive(Command* cmd) = 0; // must release pointer
};
#endif //__IZMQ_CLIENT_LISTENER_H_