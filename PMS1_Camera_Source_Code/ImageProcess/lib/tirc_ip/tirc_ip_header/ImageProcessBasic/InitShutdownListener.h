#ifndef __IDESTROY_LISTENER_H_
#define __IDESTROY_LISTENER_H_

#include <string>

class InitShutdownListener{
public:
	virtual void onInit() = 0;
	virtual void onDestroy() = 0;
};
#endif //__IDESTROY_LISTENER_H_