
#ifndef _SYSTEM_BROADCASTER_H_
#define _SYSTEM_BROADCASTER_H_
#include "ISystemBroadcasterListener.h"
#include "BlockQueue.h"
#include "DataParcel.h"
#include <map>
#include <vector>
#include <memory>

using namespace std;

class SystemBroadcaster {
public:
	// c++ 11 single instance pattern;
	SystemBroadcaster(SystemBroadcaster const&) = delete;
	void operator=(SystemBroadcaster const&) = delete;
	static SystemBroadcaster* getInstance()
	{
		if (instance == NULL){
			instance = new SystemBroadcaster();
		}
		return instance;
	}
	~SystemBroadcaster();
	// end of c++ 11 single instance pattern;

	void registerEvent(string const& eventID, ISystemBroadcasterListener* listener);
	void unregisterEvent(string const& eventID, ISystemBroadcasterListener* listener);
	void broadcast(string const& eventID);
	void broadcast(string const& eventID, string const& extra);
	static void passEvent(void* arg);
private:
	// c++ 11 single instance pattern;
	SystemBroadcaster();
	static SystemBroadcaster* instance;
	// end of c++ 11 single instance pattern;

	HANDLE m_thread;
	boolean b_threadExit;
	BlockQueue<shared_ptr<DataParcel>>* m_queue;
	map<string, vector<ISystemBroadcasterListener*>*> m_event_map;
	map<string, vector<ISystemBroadcasterListener*>*>::iterator m_event_map_iter;
	CRITICAL_SECTION   mapLock;
	string m_class_name = "SystemBroadcaster";
};

#endif //_SYSTEM_BROADCASTER_H_