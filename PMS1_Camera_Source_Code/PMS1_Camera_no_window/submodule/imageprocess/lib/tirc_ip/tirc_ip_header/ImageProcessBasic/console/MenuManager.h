#ifndef MENU_MANAGER_H_
#define MENU_MANAGER_H_

#include <map>
#include <string>
#include "MenuItem.h"

using namespace std;

#define MENU_MANGER_SUCCESS 0
#define MENU_MANAGER_NOT_FOUND -1

class MenuManager {
public:

	void add(string category, string name, string desc, MenuItem::task exe){

		MenuItem* item = new MenuItem(name, desc, exe);

		bool b_add = false;
		for (categoryIter = categoryMap.begin(); categoryIter != categoryMap.end(); categoryIter++){
			if (categoryIter->first.compare(category) == 0){
				map<string, MenuItem*>* menuItems = categoryIter->second;
				menuItems->insert(pair<string, MenuItem*>(name, item));
				b_add = true;
			}
		}

		if (b_add == false){
			map<string, MenuItem*>* menuItems = new map<string, MenuItem*>;
			menuItems->insert(pair<string, MenuItem*>(name, item));
			categoryMap.insert(pair<string, map<string, MenuItem*>*>(category, menuItems));
		}

		//MenuItem* item = new MenuItem(name, desc, exe);
		//同步加到另一個位置，執行的時候比較快
		m_menuItems.insert(pair<string, MenuItem*>(name, item));

	}

	void clear(){
		for (categoryIter = categoryMap.begin(); categoryIter != categoryMap.end(); categoryIter++){
			map<string, MenuItem*>* menuItems = categoryIter->second;
			for (iter = menuItems->begin(); iter != menuItems->end(); iter++)
				delete iter->second;
			menuItems->clear();
			delete categoryIter->second;
		}
		categoryMap.clear();
		m_menuItems.clear();
	}

	void printAll(){
		printf(" ---------------------------------------------------------------\n" \
			" The following commands can be executed:\n\n");
		/*for (iter = menuItems.begin(); iter != menuItems.end(); iter++){
		MenuItem* item = iter->second;
		cout << " " << item->getDesc() << endl;
		}*/
		for (categoryIter = categoryMap.begin(); categoryIter != categoryMap.end(); categoryIter++){
			cout << "== " << categoryIter->first << " =============================================== " << endl;
			map<string, MenuItem*>* menuItems = categoryIter->second;
			for (iter = menuItems->begin(); iter != menuItems->end(); iter++){
				MenuItem* item = iter->second;
				cout << " " << item->getDesc() << endl;
			}
			cout << " " << endl;
		}
		printf(" ---------------------------------------------------------------\n");
	}

	int findItems(string keyworld, map<string, MenuItem*>::iterator& iter){
		iter = m_menuItems.find(keyworld);
		if (iter != m_menuItems.end())
			return MENU_MANGER_SUCCESS;
		else
			return MENU_MANAGER_NOT_FOUND;
	}
	
private:
	map<string, map<string, MenuItem*>*> categoryMap;
	map<string, map<string, MenuItem*>*>::iterator categoryIter;
	map<string, MenuItem*> m_menuItems; // for speed up execution
	map<string, MenuItem*>::iterator iter;
};

#endif // end of MENU_MANAGER_H_
