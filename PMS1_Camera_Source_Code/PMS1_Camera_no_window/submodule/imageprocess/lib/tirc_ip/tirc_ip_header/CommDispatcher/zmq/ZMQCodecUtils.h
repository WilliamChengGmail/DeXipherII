#ifndef ZMQ_CODEC_UTILS_H_
#define ZMQ_CODEC_UTILS_H_
#include "ICodecUtils.h"
#include "ICommDispatcher.h"
#include <iostream>
#include <sstream>

#define ERRCODE_SUCCESS "0"
#define ERRCODE_INIT_FAIL "10001"
#define ERRCODE_CAPTURE_FAIL "10002"
#define ERRCODE_BAD_PARAMETER "10003"
#define ERRCODE_UNKNOWN "10004"

using namespace std;
class ZMQCodecUtils : public ICodecUtils {
public:
	virtual string convertToBoolAndString(std::string const& cmd_payload, bool& need_return) override {
		string value;
		int i_need_return;
		stringstream ss(cmd_payload);
		ss >> i_need_return;
		ss >> value;
		ss.clear();
		ss.str("");
		if (i_need_return == 1)
			need_return = true;
		else
			need_return = false;
		return value;
	}

	virtual std::string convertToString(std::string const& cmd_payload) override {
		string value;
		stringstream ss(cmd_payload);
		ss >> value;
		ss.clear();
		ss.str("");
		return value;
	}

	virtual void convertToBoolAndTwoString(std::string const& cmd_payload, bool& need_return, std::string& s1, std::string& s2) override{
		int i_need_return;
		stringstream ss(cmd_payload);
		ss >> i_need_return;
		ss >> s1;
		ss >> s2;
		ss.clear();
		ss.str("");
		if (i_need_return == 1)
			need_return = true;
		else
			need_return = false;
	}

	virtual int convertToInt(std::string const& cmd_payload) override{
		int value;
		stringstream ss(cmd_payload);
		ss >> value;
		ss.clear();
		ss.str("");
		return value;
	}

	virtual void getBoolAndSizeAndOffset(std::string const& cmd_payload, bool& need_return, int& offset_x, int& offset_y, int& width, int& height) override{
		int i_need_return;
		stringstream ss(cmd_payload);
		ss >> i_need_return;
		ss >> offset_x;
		ss >> offset_y;
		ss >> width;
		ss >> height;
		ss.clear();
		ss.str("");
		if (i_need_return == 1)
			need_return = true;
		else
			need_return = false;
	}

	virtual std::string errorCodeToProtocol(CaptureErrorType type) override{
		switch (type){
		case Success:
			return ERRCODE_SUCCESS;
		case OpenFail:
			return ERRCODE_INIT_FAIL;
		case CaptureFail:
			return ERRCODE_CAPTURE_FAIL;
		case BadParameter:
			return ERRCODE_BAD_PARAMETER;
		}
		return ERRCODE_UNKNOWN;
	}

	virtual void sendCmdIDWithErrorCode(ICommDispatcher* iSender, string const& cmd_id, CaptureErrorType retErr) override{
		string retStr = cmd_id;
		retStr += ",";
		retStr += errorCodeToProtocol(retErr);
		iSender->send(retStr);
	}

	virtual bool checkNeedReturn(std::string const& cmd_payload) override{
		int i_need_return;
		stringstream ss(cmd_payload);
		ss >> i_need_return;
		ss.clear();
		ss.str("");
		if (i_need_return == 1)
			return true;
		else
			return false;
	}
	//from MyReporter
	void buildMethodWithErrorCode(stringstream& ss, string const& cmd_id, CaptureErrorType retErr){
		ss << cmd_id;
		ss << "," << errorCodeToProtocol(retErr) << ","; //error code
	}

	void sendCommandAndReleaseSS(ICommDispatcher* sender, stringstream& ss){
		string outputStr = ss.str();
		sender->send(outputStr);
		ss.clear();
		ss.str("");
	}

	virtual void sendCommandWithOneData(ICommDispatcher* sender, string const& cmd_id, double const& data) override{
		if (sender){
			stringstream ss;
			buildMethodWithErrorCode(ss, cmd_id, Success);
			ss << data;
			sendCommandAndReleaseSS(sender, ss);
		}
	}

	virtual void sendCommandWithOneData(ICommDispatcher* sender, string const& cmd_id, long const& data) override{
		if (sender){
			stringstream ss;
			buildMethodWithErrorCode(ss, cmd_id, Success);
			ss << data;
			sendCommandAndReleaseSS(sender, ss);
		}
	}

	virtual void sendCommandWithOneData(ICommDispatcher* sender, string const& cmd_id, int const& data) override{
		if (sender){
			stringstream ss;
			buildMethodWithErrorCode(ss, cmd_id, Success);
			ss << data;
			sendCommandAndReleaseSS(sender, ss);
		}
	}

	virtual void sendCommandWithOneData(ICommDispatcher* sender, string const& cmd_id, string const& data) override{
		if (sender){
			stringstream ss;
			buildMethodWithErrorCode(ss, cmd_id, Success);
			ss << data;
			sendCommandAndReleaseSS(sender, ss);
		}
	}

	virtual void sendCommandWithTwoData(ICommDispatcher* sender, string const& cmd_id, UINT const& value1, UINT const& value2) override{
		if (sender){
			stringstream ss;
			buildMethodWithErrorCode(ss, cmd_id, Success);
			ss << value1 << "," << value2;
			sendCommandAndReleaseSS(sender, ss);
		}
	}

	virtual void sendCommandWithTwoData(ICommDispatcher* sender, string const& cmd_id, long const& data, string const& data2) override{
		if (sender){
			stringstream ss;
			buildMethodWithErrorCode(ss, cmd_id, Success);
			ss << data << "," << data2;
			sendCommandAndReleaseSS(sender, ss);
		}
	}

	virtual void outputKeepAliveWithOneData(ICommDispatcher* sender, std::string const& data){
		sendCommandWithOneData(sender, "CAMERA.KEEPALIVE", data);
	}

	//// old version
	//static void returnCmdWithErrorCode(ICommDispatcher* iSender, string inputCmd, CaptureErrorType retErr){
	//	iSender->send(getCommandType(inputCmd) + errorCodeToProtocol(retErr));
	//}

	//這一版的命令後面會自帶逗號
	virtual string getCommandID(std::string s) override{
		string commandType;
		stringstream ss(s);
		ss >> commandType;
		ss.clear();
		ss.str("");
		return commandType;
	}

	//static int convertSecondParameterToInt(std::string s){
	//	string dummy;
	//	int value;
	//	stringstream ss(s);
	//	ss >> dummy;
	//	ss >> value;
	//	ss.clear();
	//	ss.str("");
	//	return value;
	//}

	//static string convertSecondParameterToString(std::string s, bool& need_return){
	//	string dummy;
	//	string value;
	//	int i_need_return;
	//	stringstream ss(s);
	//	ss >> dummy;
	//	ss >> i_need_return;
	//	ss >> value;
	//	ss.clear();
	//	ss.str("");
	//	if (i_need_return == 1)
	//		need_return = true;
	//	else
	//		need_return = false;
	//	return value;
	//}

	//static bool checkNeedReturn(std::string s){
	//	string dummy;
	//	int i_need_return;
	//	stringstream ss(s);
	//	ss >> dummy;
	//	ss >> i_need_return;
	//	ss.clear();
	//	ss.str("");
	//	if (i_need_return == 1)
	//		return true;
	//	else
	//		return false;
	//}

	//static void convertParametersToTwoString(std::string input, bool& need_return, std::string& s1, std::string& s2){
	//	string dummy;
	//	int i_need_return;
	//	stringstream ss(input);
	//	ss >> dummy;
	//	ss >> i_need_return;
	//	ss >> s1;
	//	ss >> s2;
	//	ss.clear();
	//	ss.str("");
	//	if (i_need_return == 1)
	//		need_return = true;
	//	else
	//		need_return = false;
	//}

	//static void getSizeAndOffset(std::string s, bool& need_return, int& offset_x, int& offset_y, int& width, int& height){
	//	string dummy;
	//	int i_need_return;
	//	stringstream ss(s);
	//	ss >> dummy;
	//	ss >> i_need_return;
	//	ss >> offset_x;
	//	ss >> offset_y;
	//	ss >> width;
	//	ss >> height;
	//	ss.clear();
	//	ss.str("");
	//	if (i_need_return == 1)
	//		need_return = true;
	//	else
	//		need_return = false;
	//}
};
#endif // ZMQ_CODEC_UTILS_H_