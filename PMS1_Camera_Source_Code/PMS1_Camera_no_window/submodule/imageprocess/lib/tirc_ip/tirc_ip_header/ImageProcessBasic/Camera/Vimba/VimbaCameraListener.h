#ifndef VIMBA_CAMERA_LISTENER_H_
#define VIMBA_CAMERA_LISTENER_H_

#include "VimbaCPP/Include/VimbaCPP.h"
#include "log_init.h"
#include <string>
#include "CameraPlugObserver.h"

namespace AVT {
namespace VmbAPI {
namespace Examples {

class VimbaCameraListener {
public:
	VimbaCameraListener();
	~VimbaCameraListener();
	bool init();
	bool deinit();
	void doUnplug();
private:
	VimbaSystem &       m_system; // A reference to our Vimba singleton
	std::string m_class_name = "VimbaCameraListener";
	CameraPlugObserver* camObserver;
};


}}} // namespace AVT::VmbAPI::Examples

#endif //VIMBA_CAMERA_LISTENER_H_