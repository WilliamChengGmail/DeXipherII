#ifndef CAMERA_PLUG_OBSERVER_H
#define CAMERA_PLUG_OBSERVER_H

#include <iostream>
#include <thread>
#include <VimbaCPP/Include/VimbaSystem.h>
#include <VimbaCPP/Include/ICameraListObserver.h>
#include "log_init.h"
#include "SystemBroadcaster.h"

class CameraPlugObserver : public AVT::VmbAPI::ICameraListObserver{

public:
	string m_name = "CameraPlugObserver";
	CameraPlugObserver(void) {}
	~CameraPlugObserver(void) { LOG_TRACE(m_name, "Destroyed"); }

	bool drop_unplug_event = false;
	bool b_receive_unplug_event = false;
	string temp_cam_id;

	static void send_broadcast_thread_func(CameraPlugObserver* me){
		std::this_thread::sleep_for(std::chrono::seconds(5));
		if (!me->drop_unplug_event){
			LOG_INFO(me->m_name, "Broadcast unplug event!");
			SystemBroadcaster* broadcaster = SystemBroadcaster::getInstance();
			broadcaster->broadcast("CAMERA_UNPLUG", me->temp_cam_id);
		} else {
			LOG_INFO(me->m_name, "Ignore unplug event!");
		}
		me->b_receive_unplug_event = false;
	}
	
	virtual void CameraListChanged(AVT::VmbAPI::CameraPtr pCam, AVT::VmbAPI::UpdateTriggerType reason) {
		if (reason == AVT::VmbAPI::UpdateTriggerPluggedIn){
			Sleep(100); // prevent sdk deadlock
			std::string strCameraID;
			pCam->GetID(strCameraID);
			drop_unplug_event = true;
			LOG_INFO(m_name, "receive UpdateTriggerPluggedIn! Camera id: %s %d", strCameraID.c_str(), drop_unplug_event);
			if (!b_receive_unplug_event) { //receive unplug event within 5 second
				VmbAccessModeType accessType = VmbAccessModeFull;
				if (VmbErrorSuccess == pCam->GetPermittedAccess(accessType)){
					if (accessType & VmbAccessModeFull){
						LOG_INFO(m_name, "Camera AccessMode: FULL ACCESS");
						SystemBroadcaster* broadcaster = SystemBroadcaster::getInstance();
						broadcaster->broadcast("CAMERA_PLUGIN");
					} else if (accessType & VmbAccessModeRead) {
						LOG_INFO(m_name, "Camera AccessMode: READ ONLY");
					} else if (accessType & VmbAccessModeConfig) {
						LOG_INFO(m_name, "Camera AccessMode: DEVICE CONFIGURATION");
					} else if (accessType & VmbAccessModeLite) {
						LOG_INFO(m_name, "Camera AccessMode: RW WITH NO FEATURE ACCESS");
					} else {
						LOG_INFO(m_name, "Camera AccessMode: NO ACCESS");
					}
				}
			} else {
				SystemBroadcaster* broadcaster = SystemBroadcaster::getInstance();
				broadcaster->broadcast("REOPEN_CAMERA");
			}
		}
		else if (reason == AVT::VmbAPI::UpdateTriggerPluggedOut){
			std::string cmd_id;
			pCam->GetID(cmd_id);
			LOG_INFO(m_name, "receive UpdateTriggerPluggedOut Camera id: %s %p", cmd_id.c_str(), this);
			drop_unplug_event = false;
			b_receive_unplug_event = true;
			temp_cam_id = cmd_id;
			// 千萬注意：如果把system關了，這個類別也會消失，在thread裡面就會參考不到這個類別了。
			std::thread t(CameraPlugObserver::send_broadcast_thread_func, this);
			t.detach();
		}
	}

	void doUnplug(){
		SystemBroadcaster* broadcaster = SystemBroadcaster::getInstance();
		broadcaster->broadcast("CAMERA_UNPLUG");
	}
};

#endif