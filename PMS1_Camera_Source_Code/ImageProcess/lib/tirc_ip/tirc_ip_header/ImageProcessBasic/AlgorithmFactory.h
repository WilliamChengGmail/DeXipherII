#ifndef __ALGORITHM_FACTORY_H_
#define __ALGORITHM_FACTORY_H_

#include "IReceiver.h"

// ======================
// = reflection pattern =
// ======================
template<typename T> IReceiver * createAlgorithm() { return new T; }

struct AlgorithmFactory {
	typedef std::map<std::string, IReceiver*(*)()> creator_map;

	static IReceiver * createInstance(std::string const& key);

	static creator_map* getMap();
private:
	static creator_map * AlgorithmFactory::m_map;
};

template<typename T>
struct AlgorithmRegister : AlgorithmFactory {
	static void doRegister(std::string const& key){
		LOG_TRACE("AlgorithmRegister", "add Algorithm: %s", key.c_str());
		getMap()->insert(std::make_pair(key, &createAlgorithm<T>));
	}
};
#endif //__ALGORITHM_FACTORY_H_