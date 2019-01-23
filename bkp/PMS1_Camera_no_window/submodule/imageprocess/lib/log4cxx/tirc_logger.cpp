#include "tirc_logger.h"
/* define the required namespace definition
*/

#if defined(LOG4CXX_LOGGER)
using namespace std;
using namespace log4cxx;
using namespace log4cxx::helpers;
static LoggerPtr logger_log4cxx;
// compile with: /DX /Za /W1
#elif defined(BOOST_LOGGER)

using namespace std;
namespace logging = boost::log;
namespace src = boost::log::sources;
namespace sinks = boost::log::sinks;
namespace keywords = boost::log::keywords;
#else

#endif

int tirc_logger_init(){

	
#if defined(LOG4CXX_LOGGER)
	printf("log4cxx logger\n");
	string Property = "./log4cxx.properties";
	log4cxx::PropertyConfigurator::configure(Property);
	logger_log4cxx = Logger::getLogger(PROJECT_NAME);
#elif defined(BOOST_LOGGER)
	printf("boost logger\n");
	// create sink backend
	boost::shared_ptr< boost::log::sinks::text_ostream_backend > backend(
		new boost::log::sinks::text_ostream_backend() );

	// add stream
	backend->add_stream( boost::shared_ptr< std::ostream >(
		&std::clog, boost::empty_deleter()));
	backend->add_stream( boost::shared_ptr< std::ostream >(
		new std::ofstream("sample.log",std::ofstream::app)));

	// other setting
	backend->auto_flush(true);

	// create sink frontend
	typedef boost::log::sinks::synchronous_sink< boost::log::sinks::text_ostream_backend > sink_t;
	boost::shared_ptr< sink_t > sink(new sink_t(backend));

	// sink format
	sink->set_formatter(
		boost::log::expressions::stream 
		<< boost::log::expressions::format_date_time< boost::posix_time::ptime >("TimeStamp", "%Y-%m-%d %T")
		<< "[" << boost::log::trivial::severity  << "]\t"
		<< boost::log::expressions::smessage
		);

	// sink filter
	sink->set_filter(
		boost::log::trivial::severity > boost::log::trivial::trace
		);

	// add sink
	boost::shared_ptr< boost::log::core > core = boost::log::core::get();
	core->add_sink(sink);

	// setup common attributes
	boost::log::add_common_attributes();
#else

#endif
	return 0;
}//tirc_logger_init

int tirc_logger_trace(const char *psFmt, ...){
	char strlog[LOG_MSG_MAX_LEN]={0};
	va_list argp;
	va_start(argp, psFmt);

	int ret = vsnprintf_s(strlog, LOG_MSG_MAX_LEN, _TRUNCATE, psFmt, argp);
	if( ret == -1 || ret == LOG_MSG_MAX_LEN)
		strlog[LOG_MSG_MAX_LEN-1] = 0;

	va_end(argp);

	string msg;
#if defined(LOG4CXX_LOGGER)
	LOG4CXX_TRACE(logger_log4cxx, msg.assign(strlog));
#elif defined(BOOST_LOGGER)
	BOOST_LOG_TRIVIAL(trace) << msg.assign(strlog);
#else

#endif
	return 0;
}//tirc_logger_trace

int tirc_logger_debug(const char *psFmt, ...){
	char strlog[LOG_MSG_MAX_LEN]={0};
	va_list argp;
	va_start(argp, psFmt);

	int ret = vsnprintf_s(strlog, LOG_MSG_MAX_LEN, _TRUNCATE, psFmt, argp);
	if( ret == -1 || ret == LOG_MSG_MAX_LEN)
		strlog[LOG_MSG_MAX_LEN-1] = 0;

	va_end(argp);

	string msg;
#if defined(LOG4CXX_LOGGER)
	LOG4CXX_DEBUG(logger_log4cxx, msg.assign(strlog));
#elif defined(BOOST_LOGGER)
	BOOST_LOG_TRIVIAL(debug) << msg.assign(strlog);
#else

#endif
	return 0;
}//tirc_logger_debug

int tirc_logger_warn(const char *psFmt, ...){
	char strlog[LOG_MSG_MAX_LEN]={0};
	va_list argp;
	va_start(argp, psFmt);

	int ret = vsnprintf_s(strlog, LOG_MSG_MAX_LEN, _TRUNCATE, psFmt, argp);
	if( ret == -1 || ret == LOG_MSG_MAX_LEN)
		strlog[LOG_MSG_MAX_LEN-1] = 0;

	va_end(argp);

	string msg;

#if defined(LOG4CXX_LOGGER)
	LOG4CXX_WARN(logger_log4cxx, msg.assign(strlog));
#elif defined(BOOST_LOGGER)
	BOOST_LOG_TRIVIAL(warning) << msg.assign(strlog);
#else

#endif
	return 0;
}//tirc_logger_warn

int tirc_logger_info(const char *psFmt, ...){

	char strlog[LOG_MSG_MAX_LEN]={0};
	va_list argp;
	va_start(argp, psFmt);
	
	int ret = vsnprintf_s(strlog, LOG_MSG_MAX_LEN, _TRUNCATE, psFmt, argp);
	if( ret == -1 || ret == LOG_MSG_MAX_LEN)
		strlog[LOG_MSG_MAX_LEN-1] = 0;

	va_end(argp);

	string msg;

#if defined(LOG4CXX_LOGGER)
	LOG4CXX_INFO(logger_log4cxx, msg.assign(strlog));
#elif defined(BOOST_LOGGER)
	BOOST_LOG_TRIVIAL(info) << msg.assign(strlog);
#else

#endif
	return 0;
}//tirc_logger_info

int tirc_logger_error(const char *psFmt, ...){
	char strlog[LOG_MSG_MAX_LEN]={0};
	va_list argp;
	va_start(argp, psFmt);

	int ret = vsnprintf_s(strlog, LOG_MSG_MAX_LEN, _TRUNCATE, psFmt, argp);
	if( ret == -1 || ret == LOG_MSG_MAX_LEN)
		strlog[LOG_MSG_MAX_LEN-1] = 0;

	va_end(argp);

	string msg;
#if defined(LOG4CXX_LOGGER)
	LOG4CXX_ERROR(logger_log4cxx, msg.assign(strlog));
#elif defined(BOOST_LOGGER)
	BOOST_LOG_TRIVIAL(error) << msg.assign(strlog);
#else

#endif
	return 0;
}//tirc_logger_error

int tirc_logger_fatal(const char *psFmt, ...){
	char strlog[LOG_MSG_MAX_LEN]={0};
	va_list argp;
	va_start(argp, psFmt);

	int ret = vsnprintf_s(strlog, LOG_MSG_MAX_LEN, _TRUNCATE, psFmt, argp);
	if( ret == -1 || ret == LOG_MSG_MAX_LEN)
		strlog[LOG_MSG_MAX_LEN-1] = 0;

	va_end(argp);

	string msg;

#if defined(LOG4CXX_LOGGER)
	LOG4CXX_FATAL(logger_log4cxx, msg.assign(strlog));
#elif defined(BOOST_LOGGER)
	BOOST_LOG_TRIVIAL(fatal) << msg.assign(strlog);
#else

#endif
	return 0;
}//tirc_logger_fatal