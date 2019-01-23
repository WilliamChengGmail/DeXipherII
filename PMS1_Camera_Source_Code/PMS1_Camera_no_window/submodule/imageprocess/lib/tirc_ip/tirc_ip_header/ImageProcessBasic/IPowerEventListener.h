#ifndef __I_POWER_EVENT_LISTENER_H
#define __I_POWER_EVENT_LISTENER_H

class IPowerEventListener{
public:
	virtual void onSuspend() = 0;
	virtual void onResume() = 0;
};
#endif //__I_POWER_EVENT_LISTENER_H