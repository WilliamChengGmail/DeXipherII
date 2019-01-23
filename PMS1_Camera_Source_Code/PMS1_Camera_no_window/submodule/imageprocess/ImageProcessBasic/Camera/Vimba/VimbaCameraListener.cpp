#include "VimbaCameraListener.h"
#include "Common/StreamSystemInfo.h"
#include "Common/ErrorCodeToMessage.h"

namespace AVT {
namespace VmbAPI {
namespace Examples {

VimbaCameraListener::VimbaCameraListener()
	// Get a reference to the Vimba singleton
	: m_system(VimbaSystem::GetInstance()){}

VimbaCameraListener::~VimbaCameraListener(){}

bool VimbaCameraListener::init(){
	LOG_INFO(m_class_name, "VimbaCameraListener init (vimba startup)");
	try {
		VmbErrorType err = m_system.Startup();
		if (VmbErrorSuccess != err){
			std::string strError = AVT::VmbAPI::Examples::ErrorCodeToMessage(err);
			LOG_ERROR(m_class_name, "An error occurred: %s", strError.c_str());
			return false;
		}
		camObserver = new CameraPlugObserver();
		ICameraListObserverPtr pDeviceObs(camObserver);

		m_system.RegisterCameraListObserver(pDeviceObs);
	}
	catch (exception& e){
		LOG_ERROR(m_class_name, "Vimba startup Exception! err:%s", e.what());
		return false;
	}
	catch (...){
		LOG_ERROR(m_class_name, "Vimba startup Exception!");
		return false;
	}
	return true;
}

bool VimbaCameraListener::deinit(){
	try {
		VmbErrorType err = m_system.Shutdown();
		if (VmbErrorSuccess != err){
			std::string strError = AVT::VmbAPI::Examples::ErrorCodeToMessage(err);
			LOG_ERROR(m_class_name, "An error occurred: %s", strError.c_str());
			return false;
		}
		LOG_INFO(m_class_name, "VimbaCameraListener destroy (vimba shutdown)");
	}
	catch (exception& e){
		LOG_ERROR(m_class_name, "Vimba shutdown Exception! err:%s", e.what());
		return false;
	}
	catch (...){
		LOG_ERROR(m_class_name, "Vimba shutdown Exception!");
		return false;
	}
	return true;
}

void VimbaCameraListener::doUnplug(){
	camObserver->doUnplug();
}

}}} // namespace AVT::VmbAPI::Examples