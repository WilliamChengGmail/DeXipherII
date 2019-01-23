#ifndef I_CODEC_UTILS_H_
#define I_CODEC_UTILS_H_
#include <string>
#include "ICapturer.h"

class ICommDispatcher;
class ICodecUtils {
public:
	virtual std::string convertToBoolAndString(std::string const& cmd_payload, bool& need_return) = 0;

	virtual std::string convertToString(std::string const& cmd_payload) = 0;

	virtual void convertToBoolAndTwoString(std::string const& cmd_payload, bool& need_return, std::string& s1, std::string& s2) = 0;

	virtual int convertToInt(std::string const& cmd_payload) = 0;

	virtual void getBoolAndSizeAndOffset(std::string const& cmd_payload, bool& need_return, int& offset_x, int& offset_y, int& width, int& height) = 0;

	virtual std::string errorCodeToProtocol(CaptureErrorType type) = 0;

	virtual void sendCmdIDWithErrorCode(ICommDispatcher* iSender, std::string const& cmd_id, CaptureErrorType retErr) = 0;

	virtual bool checkNeedReturn(std::string const& cmd_payload) = 0;

	//from MyReporter	
	virtual void sendCommandWithOneData(ICommDispatcher* sender, std::string const& cmd_id, double const& data) = 0;

	virtual void sendCommandWithOneData(ICommDispatcher* sender, std::string const& cmd_id, long const& data) = 0;

	virtual void sendCommandWithOneData(ICommDispatcher* sender, std::string const& cmd_id, int const& data) = 0;

	virtual void sendCommandWithOneData(ICommDispatcher* sender, std::string const& cmd_id, std::string const& data) = 0;

	virtual void sendCommandWithTwoData(ICommDispatcher* sender, std::string const& cmd_id, UINT const& value1, UINT const& value2) = 0;

	virtual void sendCommandWithTwoData(ICommDispatcher* sender, std::string const& cmd_id, long const& data, std::string const& data2) = 0;

	virtual std::string getCommandID(std::string s) = 0;

	virtual void outputKeepAliveWithOneData(ICommDispatcher* sender, std::string const& data) = 0;
};
#endif // I_CODEC_UTILS_H_