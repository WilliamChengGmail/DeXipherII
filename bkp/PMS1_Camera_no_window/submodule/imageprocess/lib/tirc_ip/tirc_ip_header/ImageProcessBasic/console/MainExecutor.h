#ifndef MAIN_EXECUTOR_H_
#define MAIN_EXECUTOR_H_

#include "log_init.h"
#include "MenuManager.h"

class MainExecutor {
public:
	MainExecutor(){
		installSystemFunction();
		
	}
	~MainExecutor(){
		releaseResources();
	}

	void installSystemFunction(){
		add("System", "help", "Print-out the user manual.",
			[&]()-> void { menuManager.printAll();	});
		add("System", "q", "Exit program.",
			[&]()-> void { LOG_TRACE(tag, "Exit");  });
		add("System", "exit", "Exit program.",
			[&]()-> void { LOG_TRACE(tag, "Exit");  });
	}
	
	void add(string category, string name, string desc, MenuItem::task exe){
		menuManager.add(category, name, desc, exe);
	}

	void executeTask(string keyword){
		map<string, MenuItem*>::iterator iter;
		if (menuManager.findItems(keyword, iter) == MENU_MANGER_SUCCESS)
			iter->second->execution();
		else
			cout << " Not support command: " << keyword << endl;
	}
	
	void doMainThread(){
		executeTask("help");
		string command;
		while (cin >> command) {
			if (b_ignore_cmd){
				LOG_INFO(tag, "System busy! Ignore command!");
				continue;
			}
			executeTask(command);
			if (command == "q" || command.compare("exit") == 0){
				break;
			}
		}
	}
	void clearMenu(){
		menuManager.clear();
	}

	MenuManager* getMenuManager(){
		return &menuManager;
	}

	void setIgnoreCmd(bool b){
		b_ignore_cmd = b;
	}
private:
	MenuManager menuManager;
	string tag = "MainExecutor";
	bool b_ignore_cmd = false;

	void releaseResources(){
		LOG_TRACE(tag, "Release all resources start");
		clearMenu();
		LOG_TRACE(tag, "Release all resources done!");
	}
};

#endif // MAIN_EXECUTOR_H_