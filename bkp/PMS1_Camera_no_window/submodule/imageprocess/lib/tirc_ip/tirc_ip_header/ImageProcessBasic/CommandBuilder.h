#/**
* 檔案名稱: CommandBuilder.h
* 檔案摘要: 包裝String command以空格分隔
* 版本編號: 0.0.1
* 作者:	 Jim
* 完成日期: 2015.9.2
* 修改記錄：
*			版號: 0.0.1 修改日期: 2015.9.2
*			修改內容: 初版建立 修改人: Jim
*/
#ifndef COMMAND_BUILDER_H_
#define COMMAND_BUILDER_H_
#include "log_init.h"
#include "IReceiver.h"
#include <sstream>

using namespace std;

class CommandBuilder {
public:
	static void build(stringstream* ss, int command, int data);
	static void build(stringstream* ss, int command, int data1, int data2);
	static void build(stringstream* ss, int command, int data1, int data2, int data3, int data4);
	static void CommandBuilder::build(stringstream* ss, int command, UINT data);
	static void build(stringstream* ss, int command, string* data);
	static void build(stringstream* ss, int command);
	static void build(stringstream* ss, int command, float f, string* data);
	static void build(stringstream* ss, int command, float f);
	static void build(stringstream* ss, int command, double d);
	static string buildSingle(int command);
	static bool hasCommand(string* cmd, int targetCommand);
	static int getErrorCode(string* cmd);
	static int getSingleIntData(int code, string* cmd);
	static int getSingleStringData(int code, string cmdStr, string& retStr);

	static UINT getUINT(string& content);
	static double getDouble(string& content);
	static int getInt(string& content);
	static void getInt(string& content, int& v1, int &v2);
	static void getInt(string& content, int& v1, int &v2, int& v3, int &v4);
	static string getStrAndClear(stringstream& ss);

	template <typename T>
	static string buildMulti(stringstream& ss, T t)
	{
		ss << t << " " << CMD_END_SIGNAL << " ";
		return getStrAndClear(ss);
	}

	template<typename T, typename... Args>
	static string buildMulti(stringstream& ss, T t, Args... args) // recursive variadic function
	{
		ss << t << " ";
		return buildMulti(ss, args...);
	}

	static void getCurrentTimeString(string* str, SYSTEMTIME* sys);

	static void buildOutputCommand(string& command, string& imgSubFolder, int& save_image_num);
};
#endif // end of COMMAND_BUILDER_H_