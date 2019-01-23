#ifndef __ICAPTURER_FACTORY_H_
#define __ICAPTURER_FACTORY_H_

#include "ICapturer.h"

// ======================
// = reflection pattern =
// ======================
template<typename T> ICapturer * createICapture() { return new T; }

struct ICapturerFactory {
	typedef std::map<std::string, ICapturer*(*)()> creator_map;

	static ICapturer * createInstance(std::string const& key);

	static creator_map* getMap();
private:
	static creator_map * ICapturerFactory::m_map;
};

template<typename T>
struct ICapturerRegister : ICapturerFactory {
	static void doRegister(std::string const& key){
		LOG_TRACE("ICapturerRegister", "add ICapturer: %s", key.c_str());
		getMap()->insert(std::make_pair(key, &createICapture<T>));
	}
};
#endif //__ICAPTURER_FACTORY_H_