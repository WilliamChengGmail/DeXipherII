
#ifndef _SYSTEM_BROADCASTER_LISTENER_H_
#define _SYSTEM_BROADCASTER_LISTENER_H_

#include <string>

class ISystemBroadcasterListener {
public:
	virtual void onEvent(std::string const& eventID, std::string const& extra) = 0; // Don't do busy work in function.
};

#endif //_SYSTEM_BROADCASTER_LISTENER_H_