#ifndef _I_COMM_CONTROLLER_H_
#define _I_COMM_CONTROLLER_H_

#include <string>

class ICommController {
public:
	virtual void output(const std::string cmd_id, const int& errcode, const char *format, ...){};
	virtual void outputResult(const std::string &cmd_id, const double &value){};
	virtual void outputResult(const std::string &cmd_id, const long &value){};
	virtual void outputResult(const std::string &cmd_id, const long &value, const long &value2){};
	virtual void outputResult(const std::string &cmd_id, const long &value, const std::string& valueStr){};
	virtual void outputResult(const std::string &cmd_id, const long &value, const long &value2, const std::string& valueStr){};
	virtual void outputResult(const std::string &cmd_id, const std::string &value){};
	virtual void outputResultWithDLLErrorCode(const std::string &cmd_id, const int &errcode, const std::string& valueStr){};
	virtual void responseWithErrCode(const std::string &cmd_id, const int &errcode){};
	virtual void outputKeepAlive(){};

	virtual void sendImgWithStreamer(uchar* data, int data_length){};
};

#endif // _I_COMM_CONTROLLER_H_
