#include "SystemBroadcaster.h"
#include "log_init.h"

#define QUEUE_DEFAULT_CAPACITY 1000

SystemBroadcaster* SystemBroadcaster::instance = NULL;

SystemBroadcaster::SystemBroadcaster(){
	LOG_TRACE(m_class_name, "Constructor");
	m_queue = new BlockQueue<shared_ptr<DataParcel>>(QUEUE_DEFAULT_CAPACITY);

	DWORD dwThreadID;
	m_thread = CreateThread(
		NULL,              // default security
		0,                 // default stack size
		(LPTHREAD_START_ROUTINE)passEvent,        // name of the thread function
		(LPVOID)this,              // no thread parameters
		0,                 // default startup flags
		&dwThreadID);

	InitializeCriticalSection(&mapLock);
}

SystemBroadcaster::~SystemBroadcaster(){
	b_threadExit = true;
	m_queue->releaseAllCV();
	WaitForSingleObject(m_thread, INFINITE);
	CloseHandle(m_thread);
	delete m_queue;

	//clear map and vector
	for (m_event_map_iter = m_event_map.begin(); m_event_map_iter != m_event_map.end(); m_event_map_iter++){
		vector<ISystemBroadcasterListener*>* event_vector = m_event_map_iter->second;
		event_vector->clear();
		delete event_vector;
	}

	DeleteCriticalSection(&mapLock);
	LOG_TRACE(m_class_name, "Destroyed");
}

void SystemBroadcaster::registerEvent(string const& eventID, ISystemBroadcasterListener* listener){
	EnterCriticalSection(&mapLock);

	m_event_map_iter = m_event_map.find(eventID);
	vector<ISystemBroadcasterListener*>* vec = NULL;
	if (m_event_map_iter == m_event_map.end()){
		vec = new vector<ISystemBroadcasterListener*>();
		m_event_map.insert(pair<string, vector<ISystemBroadcasterListener*>*>(eventID, vec));
	} else
		vec = m_event_map_iter->second;
	vec->push_back(listener);

	LeaveCriticalSection(&mapLock);
}

void SystemBroadcaster::unregisterEvent(string const& eventID, ISystemBroadcasterListener* listener){
	EnterCriticalSection(&mapLock);

	m_event_map_iter = m_event_map.find(eventID);
	if (m_event_map_iter != m_event_map.end()){
		vector<ISystemBroadcasterListener*>* vec = m_event_map_iter->second;
		vec->erase(std::remove(vec->begin(), vec->end(), listener), vec->end());
	}

	LeaveCriticalSection(&mapLock);
}

void SystemBroadcaster::broadcast(string const& eventID){
	shared_ptr<DataParcel> parcel(new DataParcel(eventID));
	m_queue->push(parcel);
}

void SystemBroadcaster::broadcast(string const& eventID, string const& extra){
	shared_ptr<DataParcel> parcel(new DataParcel(eventID, extra));
	m_queue->push(parcel);
}

void SystemBroadcaster::passEvent(void* arg)
{
	SystemBroadcaster* me = ((SystemBroadcaster*)arg);
	map<string, vector<ISystemBroadcasterListener*>*>::iterator map_iter;

	boolean b_signal_stop = true;

	while (true) {
		shared_ptr<DataParcel> parcel = me->m_queue->pop();
		if (parcel != NULL){
			EnterCriticalSection(&me->mapLock);

			map_iter = me->m_event_map.find(parcel->cmd);
			if (map_iter != me->m_event_map.end()){
				vector<ISystemBroadcasterListener*>* vec = map_iter->second;
				vector<ISystemBroadcasterListener*>::iterator it = vec->begin();
				for (; it != vec->end(); it++){
					(*it)->onEvent(parcel->cmd, parcel->metadata);
				}
			}

			LeaveCriticalSection(&me->mapLock);
		}
		if (me->b_threadExit == TRUE && me->m_queue->size() == 0){
			break;
		}
	}
}