#include "ConfigManager.h"

static map<string, string> configData;
static bool b_init = false;
static std::string class_name = "ConfigManager";

void ConfigManager::config_write(string key, int value)
{
	configData[key] = to_string(value);
	ConfigManager::config_save_all();
}

void ConfigManager::config_write(string key, map<string, int> *data)
{
	stringstream ss;
	map<string, int>::iterator iter;
	for (iter = data->begin(); iter != data->end(); iter++)
	{
		ss << iter->first << " " << iter->second << " ";
	}

	string retStr = ss.str();
	ss.clear();
	ss.str("");
	LOG_TRACE(class_name, "write map str %s", retStr.c_str());
	configData[key] = retStr;
	ConfigManager::config_save_all();
}

int ConfigManager::config_get_map_str_int(string key, map<string, int> *retMap){
	if (!b_init){
		config_read_all();
		b_init = true;
	}
	map<string, string>::iterator iter;
	iter = configData.find(key);

	if (iter != configData.end()){
		stringstream ss;
		ss << iter->second ;
		LOG_TRACE(class_name, "prepare to read %s ", iter->second.c_str());
		string mapKey;
		while (ss >> mapKey){
			int content;
			ss >> content;
			(*retMap)[mapKey] = content;
			LOG_TRACE(class_name, "%s %d", mapKey.c_str(), content);
		}
		ss.clear();
		ss.str("");
		
		return 0;
	}
	else{
		LOG_TRACE(class_name, "Do not Find %s!", key);
		return CONFIG_MANAGER_NO_RESULT;
	}
}

void ConfigManager::config_set(string key, int value)
{
	configData[key] = to_string(value);
}

int ConfigManager::config_get_int(string key)
{
	if (!b_init){
		config_read_all();
		b_init = true;
	}

	map<string, string>::iterator iter;
	iter = configData.find(key);

	if (iter != configData.end()){
		std::string::size_type sz;   // alias of size_t
		int i_dec = std::stoi(iter->second, &sz);
		return i_dec;
	}
	else{
		LOG_TRACE(class_name, "Do not Find %s!", key);
		return CONFIG_MANAGER_NO_RESULT;
	}
}

void ConfigManager::config_write(string key, float value)
{
	configData[key] = to_string(value);
	ConfigManager::config_save_all();
}

float ConfigManager::config_get_float(string key)
{
	if (!b_init){
		config_read_all();
		b_init = true;
	}

	map<string, string>::iterator iter;
	iter = configData.find(key);

	if (iter != configData.end()){
		std::string::size_type sz;   // alias of size_t
		float f_dec = std::stof(iter->second, &sz);
		return f_dec;
	}
	else{
		LOG_TRACE(class_name, "Do not Find %s!", key);
		return CONFIG_MANAGER_NO_RESULT;
	}
}

void ConfigManager::config_dump()
{
	if (!b_init){
		config_read_all();
		b_init = true;
	}
	LOG_TRACE(class_name, " == config_dump == ");
	map<string, string>::iterator iter;
	for (iter = configData.begin(); iter != configData.end(); iter++)
		LOG_TRACE(class_name, "key=%s -> value=%s", iter->first.c_str(), iter->second.c_str());
	LOG_TRACE(class_name, " ================= ");
}

static inline string trim(std::string str) {
	size_t first = str.find_first_not_of(' ');
	size_t last = str.find_last_not_of(' ');
	return str.substr(first, (last - first + 1));
}

void ConfigManager::config_read_all()
{
	LOG_TRACE(class_name, " == config_read_all == ");
	ifstream read(CONFIG_FILE_NAME);
	string line;
	while (std::getline(read, line)){
		
		stringstream ss;
		ss << line;
		string key,value;
		ss >> key;

		getline(ss, value);
		//ss >> value;
		configData[key] = trim(value);
		ss.clear();
		ss.str("");
	}
}

void ConfigManager::config_save_all()
{
	if (!b_init){ //避免在沒有讀取的情況下儲存，把原本的值都洗掉了
		config_read_all();
		b_init = true;
	}

	LOG_TRACE(class_name, " == config_save_all == ");

	ofstream logFile;
	logFile.open(CONFIG_FILE_NAME);

	map<string, string>::iterator iter;
	for (iter = configData.begin(); iter != configData.end(); iter++)
		logFile << iter->first << " " << iter->second << endl;

	logFile.close();
}
