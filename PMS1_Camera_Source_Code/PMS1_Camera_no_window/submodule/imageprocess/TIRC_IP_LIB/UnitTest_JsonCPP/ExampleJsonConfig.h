#ifndef EXAMPLE_JSON_CONFIG_H
#define EXAMPLE_JSON_CONFIG_H

#include "json/json.h"
#include <string>

using namespace std;

class ExampleJsonConfig{
public:
	static ExampleJsonConfig* getInstance();
	void save();
	int getAbc();
	string getMyStr();
	bool reload();
	bool read(string path);
private:
	static ExampleJsonConfig* instance;
	ExampleJsonConfig();
	Json::Value root;
	string filePath = "";
	string fileName = "json_test.json";
	string tag = "ExampleJsonConfig";
};

#endif // EXAMPLE_JSON_CONFIG_H