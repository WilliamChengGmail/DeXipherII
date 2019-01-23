#ifndef _TIRC_LOGGER_H_
#define _TIRC_LOGGER_H_
#include "stdarg.h"
#define LOG_MSG_MAX_LEN 512//len of each log command

/* choose the logger solution by user
*/
//#define BOOST_LOGGER 
#define LOG4CXX_LOGGER
//#define USER_LOGGER

#if defined(LOG4CXX_LOGGER)

#include <string>
#include <iostream>
#include "log4cxx/logger.h"
#include "log4cxx/basicconfigurator.h"
#include "log4cxx/helpers/exception.h"
#include "log4cxx/PropertyConfigurator.h"
using namespace std;
using namespace log4cxx;
using namespace log4cxx::helpers;
#define PROJECT_NAME "DRS"

#elif defined(BOOST_LOGGER)
// STL Header
#include <fstream>

// Boost Log Header
#include <boost/log/trivial.hpp>
#include <boost/log/expressions.hpp>
#include <boost/log/sinks/sync_frontend.hpp>
#include <boost/log/sinks/text_ostream_backend.hpp>
#include <boost/log/support/date_time.hpp>
#include <boost/log/utility/empty_deleter.hpp>
#include <boost/log/utility/setup/common_attributes.hpp>

using namespace std;
namespace logging = boost::log;
namespace src = boost::log::sources;
namespace sinks = boost::log::sinks;
namespace keywords = boost::log::keywords;

#else //user define LOGGER

#endif

int tirc_logger_init();
int tirc_logger_trace(const char *psFmt, ...);
int tirc_logger_debug(const char *psFmt, ...);
int tirc_logger_warn(const char *psFmt, ...);
int tirc_logger_info(const char *psFmt, ...);
int tirc_logger_error(const char *psFmt, ...);
int tirc_logger_fatal(const char *psFmt, ...);

#define TIRC_LOGGER_INIT tirc_logger_init

#define TIRC_LOGGER_TRACE tirc_logger_trace
#define TIRC_LOGGER_DEBUG tirc_logger_debug
#define TIRC_LOGGER_WARN tirc_logger_warn
#define TIRC_LOGGER_INFO tirc_logger_info
#define TIRC_LOGGER_ERROR tirc_logger_error
#define TIRC_LOGGER_FATAL tirc_logger_fatal

#endif //end _TIRC_LOGGER_H_