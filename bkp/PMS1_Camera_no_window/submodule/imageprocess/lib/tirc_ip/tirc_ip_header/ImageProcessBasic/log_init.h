/**
* 檔案名稱: log_init.h
* 檔案摘要: 標頭檔在影像處理函式庫內，實作檔在函式庫外，若是需要修改成另外的函式庫，修改實作檔即可。
* 設定開關: 在log_config.h 中設定*          
* 版本編號: 0.0.1
* 作者:	 Jim
* 完成日期: 2015.9.1
* 修改記錄：
*			版號: 0.0.1 修改日期: 2015.9.1
*			修改內容: 初版建立 修改人: Jim
*/
#ifndef IMAGE_PROCESS_LOG_INIT_H
#define IMAGE_PROCESS_LOG_INIT_H

//舊版要使用<log_config.h>的保留
/**
* 檔案名稱: log_config.h
* 檔案摘要: 系統記錄檔功能開關。(log_init.h那邊是用 <log_config.h> 來include的，因此，原專案必需要將自己的source file資料夾設為include資料夾)
* 版本編號: 0.0.1
* 作者:	 Jim
* 完成日期: 2015.9.1
* 修改記錄：
*			版號: 0.0.1 修改日期: 2015.9.1
*			修改內容: 初版建立 修改人: Jim
*/

//#ifndef IMAGE_PROCESS_LOG_CONFIG_H
//#define IMAGE_PROCESS_LOG_CONFIG_H

// CONFIG_IP_LOG_DEBUG->是否開啟記錄
//#define CONFIG_LOG_DEBUG

// CONFIG_IP_LOG_FILENAME_LINENUMBER -> 是否開啟檔案名稱與行號列印，預設關閉
//#define CONFIG_LOG_FILENAME_LINENUMBER

//#endif // end of IMAGE_PROCESS_LOG_CONFIG_H

//#include <log_config.h>

// 改為在build的時候加入 /D CONFIG_LOG_DEBUG or /D CONFIG_LOG_FILENAME_LINENUMBER 來開關

#include <iostream>
#include <string>

#define	LOG_LEVEL_ALL 0
#define	LOG_LEVEL_TRACE 1
#define	LOG_LEVEL_DEBUG 2
#define	LOG_LEVEL_INFO 3
#define	LOG_LEVEL_WARN 4
#define	LOG_LEVEL_ERROR 5
#define	LOG_LEVEL_FATAL 6
#define	LOG_LEVEL_NONE 7

#ifdef CONFIG_LOG_DEBUG

#ifdef CONFIG_LOG_FILENAME_LINENUMBER
#define __FILENAME__ (strrchr(__FILE__, '\\') ? strrchr(__FILE__, '\\') + 1 : __FILE__)
#define FILE_NAME_LINEN_NUMBER std::cout << __FILENAME__ << "(" << __LINE__ << ") " ;
#else
#define FILE_NAME_LINEN_NUMBER
#endif

void log_init();
void log_set_name(std::string name);
void log_fatal(std::string name, const char *psFmt, ...);
void log_error(std::string name, const char *psFmt, ...);
void log_warn(std::string name, const char *psFmt, ...);
void log_info(std::string name, const char *psFmt, ...);
void log_debug(std::string name, const char *psFmt, ...);
void log_trace(std::string name, const char *psFmt, ...);

#define LOG_INIT log_init
#define LOG_SET_NAME log_set_name
#define LOG_FATAL FILE_NAME_LINEN_NUMBER log_fatal
#define LOG_ERROR FILE_NAME_LINEN_NUMBER log_error
#define LOG_WARN FILE_NAME_LINEN_NUMBER log_warn
#define LOG_INFO FILE_NAME_LINEN_NUMBER log_info
#define LOG_DEBUG FILE_NAME_LINEN_NUMBER log_debug
#define LOG_TRACE FILE_NAME_LINEN_NUMBER log_trace

#else

#define LOG_INIT()
#define LOG_SET_NAME
#define LOG_FATAL
#define LOG_ERROR
#define LOG_WARN
#define LOG_INFO
#define LOG_DEBUG
#define LOG_TRACE
#endif

class LogConfig {
public:
	static int logLevel;
	static void setLogLevel(std::string logLevelStr){
		if (logLevelStr.compare("all") == 0)
			LogConfig::logLevel = LOG_LEVEL_ALL;
		else if (logLevelStr.compare("fatal") == 0)
			LogConfig::logLevel = LOG_LEVEL_FATAL;
		else if (logLevelStr.compare("error") == 0)
			LogConfig::logLevel = LOG_LEVEL_ERROR;
		else if (logLevelStr.compare("warn") == 0)
			LogConfig::logLevel = LOG_LEVEL_WARN;
		else if (logLevelStr.compare("info") == 0)
			LogConfig::logLevel = LOG_LEVEL_INFO;
		else if (logLevelStr.compare("debug") == 0)
			LogConfig::logLevel = LOG_LEVEL_DEBUG;
		else if (logLevelStr.compare("trace") == 0)
			LogConfig::logLevel = LOG_LEVEL_TRACE;
		else if (logLevelStr.compare("none") == 0)
			LogConfig::logLevel = LOG_LEVEL_NONE;
		std::cout << "Set log level to " << LogConfig::logLevel << std::endl;
	}
};

#endif // end of IMAGE_PROCESS_LOG_INIT_H