#include "ICapturerFactory.h"

ICapturerFactory::creator_map * ICapturerFactory::m_map; // error LNK2001 //放在cpp檔中，否則會多重定義

ICapturer * ICapturerFactory::createInstance(std::string const& key) {
	creator_map::iterator it = getMap()->find(key);
	if (it == getMap()->end())
		return 0;
	return it->second();
}

ICapturerFactory::creator_map* ICapturerFactory::getMap() {
	// never delete'ed. (exist until program termination)
	// because we can't guarantee correct destruction order 
	if (!m_map) { m_map = new ICapturerFactory::creator_map; }
	return m_map;
}