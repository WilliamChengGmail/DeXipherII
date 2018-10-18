#ifndef PMS1_ZMQ_CODEC_H_
#define PMS1_ZMQ_CODEC_H_
#include "PMS1_Codec.h"
#include "ICommDispatcher.h"
#include <iostream>
#include <sstream>

#define ERRCODE_SUCCESS "0"
#define ERRCODE_INIT_FAIL "10001"
#define ERRCODE_CAPTURE_FAIL "10002"
#define ERRCODE_BAD_PARAMETER "10003"
#define ERRCODE_CLOSE_FAIL "10004"
#define ERRCODE_WRONG_ALGORITHM_TYPE_ERROR "10005"
#define ERRCODE_FATAL_ERROR "10006"
#define ERRCODE_WRONG_CAMERA_TYPE_ERROR "10007"
#define ERRCODE_CREATE_FOLDER_FAIL "10008"
#define ERRCODE_CAMERA_BUSY "10009"
#define ERRCODE_UNKNOWN "77777"

#define ERRCODE_INT_SUCCESS 0
#define ERRCODE_INT_INIT_FAIL 10001
#define ERRCODE_INT_CAPTURE_FAIL 10002
#define ERRCODE_INT_BAD_PARAMETER 10003
#define ERRCODE_INT_CLOSE_FAIL 10004
#define ERRCODE_INT_WRONG_ALGORITHM_TYPE_ERROR 10005
#define ERRCODE_INT_FATAL_ERROR 10006
#define ERRCODE_INT_WRONG_CAMERA_TYPE_ERROR 10007
#define ERRCODE_INT_CREATE_FOLDER_FAIL 10008
#define ERRCODE_INT_CAMERA_BUSY 10009
#define ERRCODE_INT_UNKNOWN 77777

using namespace std;
class PMS1_ZMQ_Codec : public PMS1_Codec {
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
		case CloseFail:
			return ERRCODE_CLOSE_FAIL;
		case WrongAlgorithmTypeError:
			return ERRCODE_WRONG_ALGORITHM_TYPE_ERROR;
		case FatalError:
			return ERRCODE_FATAL_ERROR;
		case WrongCameraTypeError:
			return ERRCODE_WRONG_CAMERA_TYPE_ERROR;
		case CreateFolderFail:
			return ERRCODE_CREATE_FOLDER_FAIL;
		case CameraBusy:
			return ERRCODE_CAMERA_BUSY;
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

	//這一版的命令後面會自帶逗號
	virtual string getCommandID(std::string s) override{
		string commandType;
		stringstream ss(s);
		ss >> commandType;
		ss.clear();
		ss.str("");
		return commandType;
	}

	// Jim: 開始整理 PMS1 2017/8/8
	virtual void decodeCmdIdAndPayload(std::string const& data, string& id, string &payload) override {
		int end_idx = data.find_first_of(",");
		payload = data.substr(end_idx + 1);
		id = data.substr(0, end_idx);
	}

	virtual void sendCmdIDWithDllErrCode(ICommDispatcher* iSender, string const& cmd_id, int retErr) override {
		stringstream ss;
		ss << cmd_id;
		ss << "," << retErr;
		string outputStr = ss.str();
		iSender->send(outputStr);
		ss.clear();
		ss.str("");
	}

	virtual void sendCmdIDWithDllErrCode(ICommDispatcher* iSender, string const& cmd_id, int retErr, string const& data) override {
		stringstream ss;
		ss << cmd_id;
		ss << "," << retErr;
		ss << "," << data;
		string outputStr = ss.str();
		iSender->send(outputStr);
		ss.clear();
		ss.str("");
	}

	virtual void parseAutoFocusInitParams(std::string const& cmd_payload, int& iImgWidth, int& iImgHeight, int& iImgBits, int& iMotorZBasePos, int& iRelativeStartPos, int& iRelativeEndPos, int& iMotorMinMoveStep) override {
		stringstream ss(cmd_payload);
		ss >> iImgWidth;
		ss >> iImgHeight;
		ss >> iImgBits;
		ss >> iMotorZBasePos;
		ss >> iRelativeStartPos;
		ss >> iRelativeEndPos;
		ss >> iMotorMinMoveStep;
		ss.clear();
		ss.str("");
	}

	virtual void parseOneInt(std::string const& cmd_payload, int& data) override {
		stringstream ss(cmd_payload);
		ss >> data;
		ss.clear();
		ss.str("");
	}

	virtual void parseFluRecog(std::string const& cmd_payload, int& data, int& bits, string& image_path) override {
		stringstream ss(cmd_payload);
		ss >> data;
		ss >> bits;
		//int i_need_save;
		//ss >> i_need_save;
		//if (i_need_save == 1)
		//	b_data = true;
		//else
		//	b_data = false;
		ss >> image_path;
		ss.clear();
		ss.str("");
	}

	virtual void parseTwoInt(std::string const& cmd_payload, int& iImgWidth, int& iImgHeight) override {
		stringstream ss(cmd_payload);
		ss >> iImgWidth;
		ss >> iImgHeight;
		ss.clear();
		ss.str("");
	}

	virtual void parseTwoIntToBool(std::string const& cmd_payload, bool& bool1, bool& bool2) override {
		stringstream ss(cmd_payload);
		int data1, data2;
		ss >> data1;
		ss >> data2;
		if (data1 == 1)
			bool1 = true;
		else
			bool1 = false;
		if (data2 == 1)
			bool2 = true;
		else
			bool2 = false;
		ss.clear();
		ss.str("");
	}

	virtual void parseThreeIntToBool(std::string const& cmd_payload, bool& bool1, bool& bool2, bool& bool3) override {
		stringstream ss(cmd_payload);
		int data1, data2, data3;
		ss >> data1;
		ss >> data2;
		ss >> data3;
		if (data1 == 1)
			bool1 = true;
		else
			bool1 = false;
		if (data2 == 1)
			bool2 = true;
		else
			bool2 = false;
		if (data3 == 1)
			bool3 = true;
		else
			bool3 = false;
		ss.clear();
		ss.str("");
	}

	virtual void parseThreeInt(std::string const& cmd_payload, int& value1, int& value2, int& value3) override {
		stringstream ss(cmd_payload);
		ss >> value1;
		ss >> value2;
		ss >> value3;
		ss.clear();
		ss.str("");
	}

	virtual void parseSequenceInput(std::string const& cmd_payload, int& value1, int& value2, int& value3, bool& b_data) override{
		stringstream ss(cmd_payload);
		ss >> value1;
		ss >> value2;
		ss >> value3;
		int i_need_save;
		ss >> i_need_save;
		if (i_need_save == 1)
			b_data = true;
		else
			b_data = false;
		ss.clear();
		ss.str("");
	}

	virtual void parseBetterIdDoWhiteRecogParams(std::string const& cmd_payload, int& isCountMode, int& isCheckFloArea, int& isFineDet, int& detRadius, float& detRadiusRatio, int& bits, string& image_path) override {
		stringstream ss(cmd_payload);
		ss >> isCountMode;
		ss >> isCheckFloArea;
		ss >> isFineDet;
		ss >> detRadius;
		ss >> detRadiusRatio;
		ss >> bits;
		/*int i_need_save;
		ss >> i_need_save;
		if (i_need_save == 1)
			b_data = true;
		else
			b_data = false;*/
		ss >> image_path;
		ss.clear();
		ss.str("");
	}

	virtual void parseWellCenterDetInitParams(std::string const& cmd_payload, int& iImgWidth, int& iImgHeight, int& iImgBit, int& iWellDiameter_Micrometer, float& fImage_MicrometerPerPixel, float& fMotor_MicrometerPerStep) override {
		stringstream ss(cmd_payload);
		ss >> iImgWidth;
		ss >> iImgHeight;
		ss >> iImgBit;
		ss >> iWellDiameter_Micrometer;
		ss >> fImage_MicrometerPerPixel;
		ss >> fMotor_MicrometerPerStep;
		ss.clear();
		ss.str("");
	}

	virtual void sendCommandWithTwoDataAndPureErr(ICommDispatcher* iSender, string const& cmd_id, int const& errcode, float const& value1, float const& value2) override {
		stringstream ss;
		buildCmdIDAndPureErr(ss, cmd_id, errcode);
		ss << value1 << "," << value2;
		sendCommandAndReleaseSS(iSender, ss);
	}

	virtual void buildCmdIDAndPureErr(stringstream& ss, string const& cmd_id, int const& errcode) override {
		ss << cmd_id;
		ss << "," << errcode << ","; //error code
	}

	virtual void outputKeepAliveWithOneData(ICommDispatcher* sender, std::string const& data){
		sendCommandWithOneData(sender, "CAMERA.KEEPALIVE", data);
	}

	virtual void outputKeepAlive(ICommDispatcher* sender, std::string const& isOnline, int const& sn){
		sendCommandWithTwoData(sender, "CAMERA.KEEPALIVE", isOnline, sn);
	}

	virtual void sendCommandWithTwoData(ICommDispatcher* sender, std::string const& cmd_id, std::string const& data, int const& data2) override{
		if (sender){
			stringstream ss;
			buildMethodWithErrorCode(ss, cmd_id, Success);
			ss << data << "," << data2;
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

	virtual void sendCommandWithTwoData(ICommDispatcher* sender, string const& cmd_id, long const& value1, long const& value2) override{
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

	virtual void sendCommandWithThreeData(ICommDispatcher* sender, std::string const& cmd_id, long const& data, long const& data2, std::string const& data3) override {
		if (sender){
			stringstream ss;
			buildMethodWithErrorCode(ss, cmd_id, Success);
			ss << data << "," << data2 << "," << data3;
			sendCommandAndReleaseSS(sender, ss);
		}
	}

	int convertErrcode(int errcode){
		switch (errcode){
		case Success:
			return ERRCODE_INT_SUCCESS;
		case OpenFail:
			return ERRCODE_INT_INIT_FAIL;
		case CaptureFail:
			return ERRCODE_INT_CAPTURE_FAIL;
		case BadParameter:
			return ERRCODE_INT_BAD_PARAMETER;
		case CloseFail:
			return ERRCODE_INT_CLOSE_FAIL;
		case WrongAlgorithmTypeError:
			return ERRCODE_INT_WRONG_ALGORITHM_TYPE_ERROR;
		case FatalError:
			return ERRCODE_INT_FATAL_ERROR;
		case WrongCameraTypeError:
			return ERRCODE_INT_WRONG_CAMERA_TYPE_ERROR;
		case CreateFolderFail:
			return ERRCODE_INT_CREATE_FOLDER_FAIL;
		case CameraBusy:
			return ERRCODE_INT_CAMERA_BUSY;
		}
		return errcode;
	}

	void insert_cmd_and_error(stringstream& ss, string const& cmd_id, const int& errcode){
		ss << cmd_id << ",";
		ss << convertErrcode(errcode) << ","; //error code
	}

	// example: m_codec_utils->sendCommand(iSender, "MYCOMMAND", Success, "isffl", 1, "str", 0.2f, 0.8, 688);
	// example: m_codec_utils->sendCommand(iSender, "MYCOMMAND", Success, "is", 1, "ya");
	// example: m_codec_utils->sendCommand(iSender, "MYCOMMAND", -2867, "is", 2, "notya");
	virtual void sendCommand(ICommDispatcher* sender, const std::string cmd_id, const int& errcode, const char *format, ...) override{
		if (sender){

			stringstream ss;
			insert_cmd_and_error(ss, cmd_id, errcode);

			va_list args;
			int count;

			va_start(args, format);

			count = 0;
			while (*format != '\0') {
				switch (*format++) {
				case 's':
					ss << va_arg(args, const char *);
					break;
				case 'i':
					ss << va_arg(args, int);
					break;
				case 'l':
					ss << va_arg(args, long);
					break;
				case 'f':
					ss << va_arg(args, double);
					break;
				}
				count += 1;
				if (*format != '\0')
					ss << ',';
			}
			va_end(args);

			sendCommandAndReleaseSS(sender, ss);
		}
	}

	/* example: 
	 * void** arr = m_codec_utils->decode("sif", "abc 2 3.5");
	 * printf("decode %s, %d, %f\n",
	 * 		m_codec_utils->getString(arr, 0).c_str(),
	 *		m_codec_utils->getInt(arr, 1),
	 *		m_codec_utils->getFloat(arr, 2));
	 * m_codec_utils->releaseDecodeData("sif", arr);
	 */
	virtual void** decode(const char *format, std::string const& cmd_payload) override {
		int num = strlen(format);
		stringstream ss(cmd_payload);
		void **arr = (void **)malloc(num * sizeof(void *));
		int idx = 0;
		while (*format != '\0') {
			switch (*format++) {
			case 's':
			{
				string* str = new string();
				ss >> *str;
				arr[idx] = str;
				break;
			}
			case 'i':
			{
				arr[idx] = malloc(sizeof(int));
				ss >> *((int *)(arr[idx]));
				break;
			}
			case 'f':
			{
				arr[idx] = malloc(sizeof(float));
				ss >> *((float *)(arr[idx]));
				break;
			}
			}
			idx++;
		}

		ss.clear();
		ss.str("");
		return arr;
	}
};
#endif // PMS1_ZMQ_CODEC_H_