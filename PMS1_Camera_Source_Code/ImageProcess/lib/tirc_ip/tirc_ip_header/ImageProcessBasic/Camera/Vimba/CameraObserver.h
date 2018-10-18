
#ifndef CAMERAOBSERVER_H
#define CAMERAOBSERVER_H

#include <iostream>
#include <VimbaCPP/Include/VimbaSystem.h>
#include <VimbaCPP/Include/ICameraListObserver.h>
#include "log_init.h"
#include "SystemBroadcaster.h"


class CameraObserver : public AVT::VmbAPI::ICameraListObserver
{

public:
	CameraObserver(void) {}
	~CameraObserver(void) { LOG_TRACE("CameraObserver", "Destroyed"); }
	virtual void CameraListChanged(AVT::VmbAPI::CameraPtr pCam, AVT::VmbAPI::UpdateTriggerType reason) {
		if (reason == AVT::VmbAPI::UpdateTriggerPluggedOut){
			std::string strCameraID;
			pCam->GetID(strCameraID);
			if (strCameraID.compare(m_current_open_camera_id) == 0){
				LOG_TRACE("CameraObserver", "UpdateTriggerPluggedOut : %s", strCameraID.c_str());
				m_current_open_camera_id = "";
				SystemBroadcaster* broadcaster = SystemBroadcaster::getInstance();
				broadcaster->broadcast("CAMERA_UNPLUG");
			}
		}
	}

	void doUnplug(){
		m_current_open_camera_id = "";
		SystemBroadcaster* broadcaster = SystemBroadcaster::getInstance();
		broadcaster->broadcast("CAMERA_UNPLUG");
	}

	void setID(std::string current_open_camera_id){
		m_current_open_camera_id = current_open_camera_id;
	}
protected:
private:
	std::string m_current_open_camera_id;
};

#endif