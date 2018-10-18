#include "VimbaCameraListener.h"
#include "Common/StreamSystemInfo.h"
#include "Common/ErrorCodeToMessage.h"

namespace AVT {
namespace VmbAPI {
namespace Examples {

VimbaCameraListener::VimbaCameraListener()
	// Get a reference to the Vimba singleton
	: m_system(VimbaSystem::GetInstance()){
	LOG_INFO(m_class_name, "VimbaCameraListener init (vimba startup)");
	VmbErrorType err = m_system.Startup();
	if (VmbErrorSuccess != err){
		std::string strError = AVT::VmbAPI::Examples::ErrorCodeToMessage(err);
		LOG_ERROR(m_class_name, "An error occurred: %s", strError);
	}
	camObserver = new CameraPlugObserver();
	ICameraListObserverPtr pDeviceObs(camObserver);

	m_system.RegisterCameraListObserver(pDeviceObs);
}

VimbaCameraListener::~VimbaCameraListener(){
	Sleep(100);
	
	VmbErrorType err = m_system.Shutdown();
	if (VmbErrorSuccess != err){
		std::string strError = AVT::VmbAPI::Examples::ErrorCodeToMessage(err);
		LOG_ERROR(m_class_name, "An error occurred: %s", strError);
	}
	LOG_INFO(m_class_name, "VimbaCameraListener destroy (vimba shutdown)");
}

void VimbaCameraListener::doUnplug(){
	camObserver->doUnplug();
}

}}} // namespace AVT::VmbAPI::Examples