#include "log_init.h"
#include <stdio.h>
#include <stdarg.h>
#include <iostream>
#include <string>


//決定使用哪一種log系統
//#if _WIN64
//#define CONFIG_MODULE_PLOG //缺點 不能記錄是誰發的log
#define CONFIG_MODULE_LOG4CPLUS
//#elif _WIN32
///* 只支援x86模式，x64時關掉 */
//#define CONFIG_MODULE_LOG4CXX
//#endif

using namespace std;

int LogConfig::logLevel = LOG_LEVEL_ALL;

/*內部使用*/
#define LOG_MSG_MAX_LEN 512

#define LOG_PREPARE_DATA string msg; \
va_list args; \
va_start(args, psFmt); \
ip_prepare_msg(&msg, psFmt, args); \
va_end(args);

void ip_prepare_msg(std::string* msg, const char *psFmt, va_list args){
	char strlog[LOG_MSG_MAX_LEN] = { 0 };

	int ret = vsnprintf_s(strlog, LOG_MSG_MAX_LEN, _TRUNCATE, psFmt, args);
	if (ret == -1 || ret == LOG_MSG_MAX_LEN)
		strlog[LOG_MSG_MAX_LEN - 1] = 0;

	msg->assign(strlog);
}

#ifdef CONFIG_MODULE_LOG4CXX
/*LOG4CXX 記錄系統*/
#include "log4cxx/logger.h"
#include "log4cxx/basicconfigurator.h"
#include "log4cxx/helpers/exception.h"
#include "log4cxx/PropertyConfigurator.h"
using namespace log4cxx;
using namespace log4cxx::helpers;

static std::map<string, LoggerPtr> loggerMap;

#define LOG_CHECK_LOGGER ip_check_logger(name); \
map<string, LoggerPtr>::iterator it = loggerMap.find(name);

void log_init(){
	cout << " == log4cxx init == " << endl;
	string Property = "./log4cxx.properties";
	log4cxx::PropertyConfigurator::configure(Property);
}

void log_set_name(std::string name){
	loggerMap[name] = Logger::getLogger(name);	
}

void ip_check_logger(std::string name){
	if (loggerMap.find(name) == loggerMap.end()){
		//cout << " == create a new key : " << name << " == " << endl;
		log_set_name(name);
	}
}

void log_trace(std::string name, const char *psFmt, ...){
	if (LogConfig::logLevel > LOG_LEVEL_TRACE) return;
	LOG_PREPARE_DATA;
	LOG_CHECK_LOGGER;
	LOG4CXX_TRACE(it->second, msg);
}

void log_debug(std::string name, const char *psFmt, ...){
	if (LogConfig::logLevel > LOG_LEVEL_DEBUG) return;
	LOG_PREPARE_DATA;
	LOG_CHECK_LOGGER;
	LOG4CXX_DEBUG(it->second, msg);
}

void log_warn(std::string name, const char *psFmt, ...){
	if (LogConfig::logLevel > LOG_LEVEL_WARN) return;
	LOG_PREPARE_DATA;
	LOG_CHECK_LOGGER;
	LOG4CXX_WARN(it->second, msg);
}

void log_info(std::string name, const char *psFmt, ...){
	if (LogConfig::logLevel > LOG_LEVEL_INFO) return;
	LOG_PREPARE_DATA;
	LOG_CHECK_LOGGER;
	LOG4CXX_INFO(it->second, msg);
}

void log_error(std::string name, const char *psFmt, ...){
	if (LogConfig::logLevel > LOG_LEVEL_ERROR) return;
	LOG_PREPARE_DATA;
	LOG_CHECK_LOGGER;
	LOG4CXX_ERROR(it->second, msg);
}

void log_fatal(std::string name, const char *psFmt, ...){
	if (LogConfig::logLevel > LOG_LEVEL_FATAL) return;
	LOG_PREPARE_DATA;
	LOG_CHECK_LOGGER;
	LOG4CXX_FATAL(it->second, msg);
}

#elif defined CONFIG_MODULE_PLOG
#include <plog/Log.h>
#include <plog/Appenders/ConsoleAppender.h>

void log_init(){
	static plog::RollingFileAppender<plog::TxtFormatter> fileAppender("plog.txt", 1000000, 3); // Create the 1st appender.
	static plog::ConsoleAppender<plog::TxtFormatter> consoleAppender; // Create the 2nd appender.
	plog::init(plog::verbose, &fileAppender).addAppender(&consoleAppender); // Initialize the logger with the both appenders.
	//plog::init(plog::verbose, "Hello.txt", 1000000, 5); // Step2: initialize the logger.
}

void log_trace(std::string name, const char *psFmt, ...){
	if (LogConfig::logLevel > LOG_LEVEL_TRACE) return;
	LOG_PREPARE_DATA;
	LOGV << msg; 
}

void log_debug(std::string name, const char *psFmt, ...){
	if (LogConfig::logLevel > LOG_LEVEL_DEBUG) return;
	LOG_PREPARE_DATA;
	LOGD << msg;
}

void log_warn(std::string name, const char *psFmt, ...){
	if (LogConfig::logLevel > LOG_LEVEL_WARN) return;
	LOG_PREPARE_DATA;
	LOGW << msg;
}

void log_info(std::string name, const char *psFmt, ...){
	if (LogConfig::logLevel > LOG_LEVEL_INFO) return;
	LOG_PREPARE_DATA;
	LOGI << msg;
}

void log_error(std::string name, const char *psFmt, ...){
	if (LogConfig::logLevel > LOG_LEVEL_ERROR) return;
	LOG_PREPARE_DATA;
	LOGE << msg;
}

void log_fatal(std::string name, const char *psFmt, ...){
	if (LogConfig::logLevel > LOG_LEVEL_FATAL) return;
	LOG_PREPARE_DATA;
	LOGF << msg;
}

#elif defined CONFIG_MODULE_LOG4CPLUS
#include <log4cplus/logger.h>
#include <log4cplus/configurator.h>
#include <log4cplus/loggingmacros.h>

static std::map<string, log4cplus::Logger> loggerMap;

#define LOG_CHECK_LOGGER ip_check_logger(name); \
map<string, log4cplus::Logger>::iterator it = loggerMap.find(name);

void log_init(){
	cout << " == log4plus init == " << endl;
	log4cplus::initialize();
	log4cplus::PropertyConfigurator::doConfigure("log4cplus_configure.ini");
}

void log_set_name(std::string name){
	loggerMap[name] = log4cplus::Logger::getInstance(LOG4CPLUS_TEXT(name));
}

void ip_check_logger(std::string name){
	if (loggerMap.find(name) == loggerMap.end()){
		//cout << " == create a new key : " << name << " == " << endl;
		log_set_name(name);
	}
}

void log_trace(std::string name, const char *psFmt, ...){
	if (LogConfig::logLevel > LOG_LEVEL_TRACE) return;
	LOG_PREPARE_DATA;
	LOG_CHECK_LOGGER;
	LOG4CPLUS_TRACE(it->second, msg);
}

void log_debug(std::string name, const char *psFmt, ...){
	if (LogConfig::logLevel > LOG_LEVEL_DEBUG) return;
	LOG_PREPARE_DATA;
	LOG_CHECK_LOGGER;
	LOG4CPLUS_DEBUG(it->second, msg);
}

void log_warn(std::string name, const char *psFmt, ...){
	if (LogConfig::logLevel > LOG_LEVEL_WARN) return;
	LOG_PREPARE_DATA;
	LOG_CHECK_LOGGER;
	LOG4CPLUS_WARN(it->second, msg);
}

void log_info(std::string name, const char *psFmt, ...){
	if (LogConfig::logLevel > LOG_LEVEL_INFO) return;
	LOG_PREPARE_DATA;
	LOG_CHECK_LOGGER;
	LOG4CPLUS_INFO(it->second, msg);
}

void log_error(std::string name, const char *psFmt, ...){
	if (LogConfig::logLevel > LOG_LEVEL_ERROR) return;
	LOG_PREPARE_DATA;
	LOG_CHECK_LOGGER;
	LOG4CPLUS_ERROR(it->second, msg);
}

void log_fatal(std::string name, const char *psFmt, ...){
	if (LogConfig::logLevel > LOG_LEVEL_FATAL) return;
	LOG_PREPARE_DATA;
	LOG_CHECK_LOGGER;
	LOG4CPLUS_FATAL(it->second, msg);
}
#else 
/*簡單記錄系統*/
void log_init(){}

void log_set_name(std::string name){}

void log_trace(std::string name, const char *psFmt, ...){
	if (LogConfig::logLevel > LOG_LEVEL_TRACE) return;
	LOG_PREPARE_DATA;
	std::cout << msg << std::endl;
}

void log_debug(std::string name, const char *psFmt, ...){
	if (LogConfig::logLevel > LOG_LEVEL_DEBUG) return;
	LOG_PREPARE_DATA;
	std::cout << msg << std::endl;
}

void log_warn(std::string name, const char *psFmt, ...){
	if (LogConfig::logLevel > LOG_LEVEL_WARN) return;
	LOG_PREPARE_DATA;
	std::cout << msg << std::endl;
}

void log_info(std::string name, const char *psFmt, ...){
	if (LogConfig::logLevel > LOG_LEVEL_INFO) return;
	LOG_PREPARE_DATA;
	std::cout << msg << std::endl;
}

void log_error(std::string name, const char *psFmt, ...){
	if (LogConfig::logLevel > LOG_LEVEL_ERROR) return;
	LOG_PREPARE_DATA;
	std::cout << msg << std::endl;
}

void log_fatal(std::string name, const char *psFmt, ...){
	if (LogConfig::logLevel > LOG_LEVEL_FATAL) return;
	LOG_PREPARE_DATA;
	std::cout << msg << std::endl;
}
#endif