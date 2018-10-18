#ifndef SPRING_PROPERTY_READER_H_
#define SPRING_PROPERTY_READER_H_

#include <iostream>
#include <fstream>
#include <map>
#include <string>
#include <sstream>   
#include "log_init.h"

#define PUB_PROPERTY_NAME "pms1_config.camera_pub_port"
#define PULL_PROPERTY_NAME "pms1_config.camera_pull_port"
#define STREAM_PROPERTY_NAME "pms1_config.camera_stream_port"
#define CAMERA_SETTING_FOLDER "pms1_config.camera_setting_folder"
#define VERTICAL_FLIP "pms1_config.camera_vertical_flip"
#define HORIZONTAL_FLIP "pms1_config.camera_horizontal_flip"
#define DEFAULT_PUB_PORT "5555"
#define DEFAULT_PULL_PORT "5554"
#define DEFAULT_STREAM_PORT "5565"
#define DEFAULT_CAMERA_SETTING_FOLDER "./camera_setting/"

#define SHOW_CONSOLE "pms1_config.camera_show_console"

using namespace std;

static string class_name = "SpringPropertyReader";

class PMS1_PropertyReader {
public:
	static inline string trim(std::string str) {
		size_t first = str.find_first_not_of(' ');
		size_t last = str.find_last_not_of(' ');
		return str.substr(first, (last - first + 1));
	}

	static void read_camera_port(string path, string& java_pub_port, string& java_pul_port, string& java_stream_port, string& camera_setting_folder, bool& vertical_flip, bool& horizontal_flip){
		LOG_TRACE(class_name, "[Load property] start.");
		ifstream read(path);
		if (read){
			string line;
			while (std::getline(read, line)){
				if (line.find(PUB_PROPERTY_NAME) != std::string::npos){
					java_pub_port = trim(line.substr(sizeof(PUB_PROPERTY_NAME)));
					LOG_TRACE(class_name, "java pub port: %s", java_pub_port.c_str());
				}
				else if (line.find(PULL_PROPERTY_NAME) != std::string::npos){
					java_pul_port = trim(line.substr(sizeof(PULL_PROPERTY_NAME)));
					LOG_TRACE(class_name, "java pull port: %s", java_pul_port.c_str());
				}
				else if (line.find(STREAM_PROPERTY_NAME) != std::string::npos){
					java_stream_port = trim(line.substr(sizeof(STREAM_PROPERTY_NAME)));
					LOG_TRACE(class_name, "java stream port: %s", java_stream_port.c_str());
				}
				else if (line.find(CAMERA_SETTING_FOLDER) != std::string::npos){
					camera_setting_folder = trim(line.substr(sizeof(CAMERA_SETTING_FOLDER)));
					LOG_TRACE(class_name, "camera setting folder: %s", camera_setting_folder.c_str());
				}
				else if (line.find(VERTICAL_FLIP) != std::string::npos){
					string vertical_flip_str = trim(line.substr(sizeof(VERTICAL_FLIP)));
					if (vertical_flip_str.compare("true") == 0)
						vertical_flip = true;
					else
						vertical_flip = false;
					LOG_TRACE(class_name, "vertical_flip: %d", vertical_flip);
				}
				else if (line.find(HORIZONTAL_FLIP) != std::string::npos){
					string horizontal_flip_str = trim(line.substr(sizeof(HORIZONTAL_FLIP)));
					if (horizontal_flip_str.compare("true") == 0)
						horizontal_flip = true;
					else
						horizontal_flip = false;
					LOG_TRACE(class_name, "horizontal_flip: %d", horizontal_flip);
				}
				/*else if (line.find(SHOW_CONSOLE) != std::string::npos){
					string show_console_str = trim(line.substr(sizeof(SHOW_CONSOLE)));
					if (show_console_str.compare("true") == 0)
						show_console = true;
					else
						show_console = false;
					LOG_TRACE(class_name, "show_console: %d", show_console);
				}*/
			}
		}
		else{
			LOG_TRACE(class_name, "File not exists! use default setting!");
		}
		if (java_pub_port.empty())
			java_pub_port = DEFAULT_PUB_PORT;
		if (java_pul_port.empty())
			java_pul_port = DEFAULT_PULL_PORT;
		if (java_stream_port.empty())
			java_stream_port = DEFAULT_STREAM_PORT;
		if (camera_setting_folder.empty())
			camera_setting_folder = DEFAULT_CAMERA_SETTING_FOLDER;
		LOG_TRACE(class_name, "[Load property] end.");
	}
};

#endif // end of SPRING_PROPERTY_READER_H_