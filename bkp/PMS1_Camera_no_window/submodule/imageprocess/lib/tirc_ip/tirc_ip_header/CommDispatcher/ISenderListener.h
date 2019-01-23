#ifndef __ISENDERLISTENER_H_
#define __ISENDERLISTENER_H_

#include <string>

class ISenderListener{
public:
	virtual void onSend(std::string const& cmd) = 0;
};
#endif //__ISENDERLISTENER_H_