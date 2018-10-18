#include "ExampleJsonConfig.h"
#include <fstream>
#include "log_init.h"

ExampleJsonConfig* ExampleJsonConfig::instance = 0;

ExampleJsonConfig* ExampleJsonConfig::getInstance(){
	if (instance == 0){
		instance = new ExampleJsonConfig();
	}
	return instance;
}

ExampleJsonConfig::ExampleJsonConfig(){
	if (!read(filePath+fileName)){
		LOG_INFO(tag, "Create default file!");
		root["abc"] = 8;
		root["myStr"] = "YA!";
		save();
	}
	cout << "========== Dump config ===========" << endl;
	cout << root << endl;
	cout << "==================================" << endl;
}

bool ExampleJsonConfig::read(string path){
	std::ifstream file(path);
	bool ret = false;
	if (!file.fail()){
		file >> root;
		ret = true;
	} else {
		LOG_ERROR(tag, "File does not exists!");
		ret = false;
	}
	file.close();
	return ret;
}

bool ExampleJsonConfig::reload(){
	return read(filePath + fileName);
}

void ExampleJsonConfig::save(){
	ofstream ofile(filePath + fileName);
	ofile << root;
	ofile.close();
}

int ExampleJsonConfig::getAbc(){
	return root.get("abc", 12).asInt(); // default value 12
}

string ExampleJsonConfig::getMyStr(){
	return root.get("myStr", "DefaultValue").asString();
}