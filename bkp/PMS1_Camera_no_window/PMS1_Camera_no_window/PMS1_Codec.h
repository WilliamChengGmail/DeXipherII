#ifndef PMS1_CODEC_H_
#define PMS1_CODEC_H_
#include "ICodecUtils.h"

using namespace std;

class ICommDispatcher;
class PMS1_Codec : public ICodecUtils {
public:
	virtual void decodeCmdIdAndPayload(std::string const& data, string& id, string &payload) = 0 ;
	virtual void sendCmdIDWithDllErrCode(ICommDispatcher* iSender, string const& cmd_id, int retErr) = 0;
	virtual void sendCmdIDWithDllErrCode(ICommDispatcher* iSender, string const& cmd_id, int retErr, string const& data) = 0;
	virtual void parseAutoFocusInitParams(std::string const& cmd_payload, int& iImgWidth, int& iImgHeight, int& iImgBits, int& iMotorZBasePos, int& iRelativeStartPos, int& iRelativeEndPos, int& iMotorMinMoveStep) = 0;
	virtual void parseOneInt(std::string const& cmd_payload, int& data) = 0;
	virtual void parseFluRecog(std::string const& cmd_payload, int& data, int& bits, string& image_path) = 0;
	virtual void parseTwoInt(std::string const& cmd_payload, int& iImgWidth, int& iImgHeight) = 0;
	virtual void parseTwoIntToBool(std::string const& cmd_payload, bool& bool1, bool& bool2) = 0;
	virtual void parseThreeIntToBool(std::string const& cmd_payload, bool& bool1, bool& bool2, bool& bool3) = 0;
	virtual void parseThreeInt(std::string const& cmd_payload, int& value1, int& value2, int& value3) = 0;
	virtual void parseSequenceInput(std::string const& cmd_payload, int& value1, int& value2, int& value3, bool& b_data) = 0;
	virtual void parseBetterIdDoWhiteRecogParams(std::string const& cmd_payload, int& isCountMode, int& isCheckFloArea, int& isFineDet, int& detRadius, float& detRadiusRatio, int& bits, string& image_path) = 0;
	virtual void parseWellCenterDetInitParams(std::string const& cmd_payload, int& iImgWidth, int& iImgHeight, int& iImgBit, int& iWellDiameter_Micrometer, float& fImage_MicrometerPerPixel, float& fMotor_MicrometerPerStep) = 0;
	virtual void sendCommandWithTwoDataAndPureErr(ICommDispatcher* iSender, string const& cmd_id, int const& errcode, float const& value1, float const& value2) = 0;
	virtual void buildCmdIDAndPureErr(stringstream& ss, string const& cmd_id, int const& errcode) = 0;
	virtual void outputKeepAlive(ICommDispatcher* sender, std::string const& isOnline, int const& sn) = 0;
	virtual void sendCommandWithTwoData(ICommDispatcher* sender, std::string const& cmd_id, std::string const& data, int const& data2) = 0;
	virtual void sendCommandWithTwoData(ICommDispatcher* sender, std::string const& cmd_id, UINT const& value1, UINT const& value2) = 0;
	virtual void sendCommandWithTwoData(ICommDispatcher* sender, std::string const& cmd_id, long const& value1, long const& value2) = 0;
	virtual void sendCommandWithTwoData(ICommDispatcher* sender, std::string const& cmd_id, long const& data, std::string const& data2) = 0;
	virtual void sendCommandWithThreeData(ICommDispatcher* sender, std::string const& cmd_id, long const& data, long const& data2, std::string const& data3) = 0;

#if 0
	template <typename T>
	string buildMulti(stringstream& ss, T t)
	{
		ss << t;
		string cmd = ss.str();
		ss.clear();
		ss.str("");
		return cmd;
	}

	template<typename T, typename... Args>
	string buildMulti(stringstream& ss, T t, Args... args) // recursive variadic function
	{
		ss << t << ",";
		return buildMulti(ss, args...);
	}

	template<typename T, typename... Args>
	void sendCommand(ICommDispatcher* sender, T t, Args... args) {
		stringstream outputCommand;
		string command = buildMulti(outputCommand, t, args...);
		sender->send(command);
	}
#endif
	/* send command ultimate version
	 * format information:
	 * i = int
	 * f = float
	 * s = char * (c_str)
	 * l = long
	 */
	virtual void sendCommand(ICommDispatcher* sender, const std::string cmd_id, const int& errcode, const char *format, ...) = 0;
	/* get command ulimate version
	 * format information:
	 * i = int
	 * f = float
	 * s = string
	 */
	virtual void** decode(const char *format, std::string const& cmd_payload) = 0;

	void releaseDecodeData(const char *format, void** arr) {
		/* ALL values were dynamically allocated, so we free every one */
		int idx = 0;
		while (*format != '\0') {
			switch (*format++) {
			case 's':
				delete (string *)arr[idx];
				break;
			case 'i':
			case 'f':
				free(arr[idx]);
				break;
			}
			idx++;
		}
		/* free the malloc'ed array */
		free(arr);
	}

	int getInt(void** arr, int idx){
		return *((int *)(arr[idx]));
	}

	float getFloat(void** arr, int idx){
		return *((float *)(arr[idx]));
	}

	string getString(void** arr, int idx){
		return *((string *)(arr[idx]));
	}
};
#endif // PMS1_CODEC_H_