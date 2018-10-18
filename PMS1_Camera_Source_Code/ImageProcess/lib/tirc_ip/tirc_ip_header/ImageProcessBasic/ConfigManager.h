/**
* 檔案名稱: ConfigManager.h
* 檔案摘要: 儲存和讀取參數檔
* 版本編號: 0.0.1
* 作者:	 Jim
* 完成日期: 2016.5.10
* 修改記錄：
*			版號: 0.0.1 修改日期: 2016.5.10
*			修改內容: 初版建立 修改人: Jim
*/
#ifndef CONFIG_MANAGER_H_
#define CONFIG_MANAGER_H_

//記錄檔案
#include <iostream>
#include <fstream>
#include <map>
#include <string>
#include <sstream>   
#include "log_init.h"

#define CONFIG_FILE_NAME "config.cfg"
#define CONFIG_MANAGER_NO_RESULT (-1)

using namespace std;

class ConfigManager {
public:
	static void config_write(string key, int value);
	static int config_get_map_str_int(string key, map<string, int> *retMap);
	static void config_set(string key, int value);
	static void config_write(string key, map<string, int> *data);
	static int config_get_int(string key);
	static void config_write(string key, float value);
	static float config_get_float(string key);
	static void config_dump();
	static void config_read_all();
private:
	static void config_save_all();
};
#endif // end of CONFIG_MANAGER_H_