#ifndef MENU_ITEM_H_
#define MENU_ITEM_H_

#include <iostream>
#include <functional>

using namespace std;

class MenuItem {
public:
	typedef function<void()> task;
	MenuItem(string name, string desc, task t) : m_name(name), m_task(t) {
		setDesc(name, desc);
	}

	void setDesc(string name, string desc){
		if (name.length() < 23){
			int addNumber = 23 - name.length();
			m_desc = "[" + name + "]";
			for (int i = 0; i < addNumber; i++){
				m_desc += ".";
			}
			m_desc += ": " + desc;
		}
		else{
			m_desc = "[" + name + "]: " + desc;
		}
	}

	string getDesc(){		
		return m_desc;
	}

	void execution(){
		m_task();
	}
private:
	string m_name;
	string m_desc;
	task m_task;
};

#endif // end of MENU_ITEM_H_