#ifndef __BASE_H_
#define __BASE_H_
#include <map>

class Base{
public:
	string b = "Base";
};

template<typename T> Base * createBase() { return new T; }

struct BaseFactory {
	typedef std::map<std::string, Base*(*)()> map_type;

	static Base * createInstance(std::string const& s) {
		map_type::iterator it = getMap()->find(s);
		if (it == getMap()->end())
			return 0;
		return it->second();
	}

	static map_type* getMap() {
		// never delete'ed. (exist until program termination)
		// because we can't guarantee correct destruction order 
		if (!m_map) { m_map = new map_type; }
		return m_map;
	}
private:
	static map_type * BaseFactory::m_map;
};

BaseFactory::map_type * BaseFactory::m_map; // error LNK2001 //放在cpp檔中，否則會多重定義

template<typename T>
struct DerivedRegister : BaseFactory {
	DerivedRegister(std::string const& s) {
		getMap()->insert(std::make_pair(s, &createBase<T>));
	}
};

#endif //__BASE_H_