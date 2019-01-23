#include "AlgorithmFactory.h"

AlgorithmFactory::creator_map * AlgorithmFactory::m_map; // error LNK2001 //放在cpp檔中，否則會多重定義

IReceiver * AlgorithmFactory::createInstance(std::string const& key) {
	creator_map::iterator it = getMap()->find(key);
	if (it == getMap()->end())
		return 0;
	return it->second();
}

AlgorithmFactory::creator_map* AlgorithmFactory::getMap() {
	// never delete'ed. (exist until program termination)
	// because we can't guarantee correct destruction order 
	if (!m_map) { m_map = new AlgorithmFactory::creator_map; }
	return m_map;
}