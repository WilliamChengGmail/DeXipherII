
#ifndef _I_VIMBA_CAMERA_LISTENER_HOLDER_H_
#define _I_VIMBA_CAMERA_LISTENER_HOLDER_H_

#include "VimbaCameraListener.h"

class IVimbaCameraListenerHolder {
public:
	virtual AVT::VmbAPI::Examples::VimbaCameraListener* resetVimbaCameraLitener() = 0;
};

#endif //_I_VIMBA_CAMERA_LISTENER_HOLDER_H_