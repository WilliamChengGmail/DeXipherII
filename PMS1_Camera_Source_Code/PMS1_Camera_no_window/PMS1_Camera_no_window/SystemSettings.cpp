#include "SystemSettings.h"
#include <fstream>
#include "log_init.h"

SystemSettings* SystemSettings::instance = 0;

SystemSettings* SystemSettings::getInstance(){
	if (instance == 0){
		instance = new SystemSettings();
	}
	return instance;
}

SystemSettings::SystemSettings(){
	if (!read(filePath + fileName)){
		LOG_INFO(tag, "Create default file!");
		root["enable_memory_share"] = false;
		save();
	}
	cout << "========== Dump config ===========" << endl;
	cout << root << endl;
	cout << "==================================" << endl;
}

bool SystemSettings::read(string path){
	std::ifstream file(path);
	bool ret = false;
	if (!file.fail()){
		file >> root;
		ret = true;
	}
	else {
		LOG_ERROR(tag, "File does not exists!");
		ret = false;
	}
	file.close();
	return ret;
}

bool SystemSettings::reload(){
	return read(filePath + fileName);
}

void SystemSettings::save(){
	ofstream ofile(filePath + fileName);
	ofile << root;
	ofile.close();
}

bool SystemSettings::isEnableMemoryShare(){
	return root.get("enable_memory_share", false).asBool();
}