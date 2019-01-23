#ifndef SYSTEM_SETTINGS_H
#define SYSTEM_SETTINGS_H

#include "json/json.h"
#include <string>

using namespace std;

class SystemSettings{
public:
	static SystemSettings* getInstance();
	void save();
	bool SystemSettings::isEnableMemoryShare();
	bool reload();
	bool read(string path);
private:
	static SystemSettings* instance;
	SystemSettings();
	Json::Value root;
	string filePath = "";
	string fileName = "SystemSettings.json";
	string tag = "SystemSettings";
};

#endif // SYSTEM_SETTINGS_H