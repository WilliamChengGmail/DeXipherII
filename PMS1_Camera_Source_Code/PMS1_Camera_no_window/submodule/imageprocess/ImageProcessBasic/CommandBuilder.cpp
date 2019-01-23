#include "CommandBuilder.h"
#include <iostream>
#include <iomanip>

void CommandBuilder::build(stringstream* ss, int command, int data)
{
	*ss << command << " " << data << " " << CMD_END_SIGNAL << " ";
}

void CommandBuilder::build(stringstream* ss, int command, int data1, int data2)
{
	*ss << command << " " << data1 << " " << data2 << " " << CMD_END_SIGNAL << " ";
}

void CommandBuilder::build(stringstream* ss, int command, int data1, int data2, int data3, int data4)
{
	*ss << command << " " << data1 << " " << data2 << " " << data3 << " " << data4 << " " << CMD_END_SIGNAL << " ";
}

void CommandBuilder::build(stringstream* ss, int command, UINT data)
{
	*ss << command << " " << data << " " << CMD_END_SIGNAL << " ";
}

void CommandBuilder::build(stringstream* ss, int command, string* data)
{
	*ss << command << " " << *data << " " << CMD_END_SIGNAL << " ";
}

void CommandBuilder::build(stringstream* ss, int command, float f)
{
	*ss << command << " " << f << " " << CMD_END_SIGNAL << " ";
}


void CommandBuilder::build(stringstream* ss, int command, double d)
{
	*ss << command << " " << d << " " << CMD_END_SIGNAL << " ";
}

void CommandBuilder::build(stringstream* ss, int command, float f, string* data){
	*ss << command << " " << f << " " << *data << " " << CMD_END_SIGNAL << " ";
}

void CommandBuilder::build(stringstream* ss, int command)
{
	*ss << command << " " << CMD_END_SIGNAL << " ";
}

string CommandBuilder::buildSingle(int command)
{
	stringstream ss;
	ss << command << " " << CMD_END_SIGNAL << " ";
	string retStr = ss.str();
	ss.clear();
	ss.str("");
	return retStr;
}

bool CommandBuilder::hasCommand(string* cmd, int targetCommand){
	stringstream ss;
	if (cmd != NULL)
		ss << *cmd;
	int command;
	string saveImageName;
	while (ss >> command){ //先讀command
		string content;
		getline(ss, content, CMD_END_SIGNAL); //再讀內容

		if (command == targetCommand)
			return true;
	}
	ss.clear();
	ss.str("");
	return false;
}


int CommandBuilder::getErrorCode(string* cmd){
	stringstream ss;
	if (cmd != NULL)
		ss << *cmd;
	int command;
	string saveImageName;
	while (ss >> command){ //先讀command
		string content;
		getline(ss, content, CMD_END_SIGNAL); //再讀內容

		switch (command) {
		case OutputError:
		{
			stringstream tmp(content);
			int errorCode;
			tmp >> errorCode;
			tmp.clear();
			tmp.str("");
			return errorCode;
		}
		}
	}
	ss.clear();
	ss.str("");
	return 0;
}

int CommandBuilder::getSingleIntData(int code, string* cmd){
	stringstream ss;
	if (cmd != NULL)
		ss << *cmd;
	int command;
	string saveImageName;
	while (ss >> command){ //先讀command
		string content;
		getline(ss, content, CMD_END_SIGNAL); //再讀內容
		if (command == code) {
			stringstream tmp(content);
			int errorCode;
			tmp >> errorCode;
			tmp.clear();
			tmp.str("");
			return errorCode;
		}
	}
	ss.clear();
	ss.str("");
	return -100; //代表沒結果
}

int CommandBuilder::getSingleStringData(int code, string cmdStr, string& retStr){
	stringstream ss;
	ss << cmdStr;

	int command;
	string saveImageName;
	while (ss >> command){ //先讀command
		string content;
		getline(ss, content, CMD_END_SIGNAL); //再讀內容
		if (command == code) {
			stringstream tmp(content);			
			tmp >> retStr;
			tmp.clear();
			tmp.str("");
			return 0;
		}
	}
	ss.clear();
	ss.str("");
	return -100; //代表沒結果
}

UINT CommandBuilder::getUINT( string& content ){
	stringstream tmp(content);
	UINT data;
	tmp >> data;
	tmp.clear();
	tmp.str("");
	return data;
}

double CommandBuilder::getDouble(string& content){
	stringstream tmp(content);
	double data;
	tmp >> data;
	tmp.clear();
	tmp.str("");
	return data;
}

int CommandBuilder::getInt(string& content) {
	stringstream tmp(content);
	int v1;
	tmp >> v1;
	tmp.clear();
	tmp.str("");
	return v1;
}

void CommandBuilder::getInt(string& content, int& v1, int &v2) {
	stringstream tmp(content);
	tmp >> v1;
	tmp >> v2;
	tmp.clear();
	tmp.str("");
}

void CommandBuilder::getInt(string& content, int& v1, int &v2, int& v3, int &v4) {
	stringstream tmp(content);
	tmp >> v1;
	tmp >> v2;
	tmp >> v3;
	tmp >> v4;
	tmp.clear();
	tmp.str("");
}

string CommandBuilder::getStrAndClear(stringstream& ss){
	string cmd = ss.str();
	ss.clear();
	ss.str("");
	return cmd;
}

void CommandBuilder::getCurrentTimeString(string* str, SYSTEMTIME* sys){
	stringstream ss;
	ss << sys->wYear;
	ss << std::setfill('0') << std::setw(2) << sys->wMonth;
	ss << std::setfill('0') << std::setw(2) << sys->wDay;
	ss << std::setfill('0') << std::setw(2) << sys->wHour;
	ss << std::setfill('0') << std::setw(2) << sys->wMinute;
	ss << std::setfill('0') << std::setw(2) << sys->wSecond;
	ss << std::setfill('0') << std::setw(3) << sys->wMilliseconds;
	*str = ss.str();
	ss.clear();
	ss.str("");
}

void CommandBuilder::buildOutputCommand(string& command, string& imgSubFolder, int& save_image_num) {
	//記錄時間
	SYSTEMTIME sys;
	GetLocalTime(&sys);
	string numString;
	getCurrentTimeString(&numString, &sys);

	//傳送檔案位置命令
	stringstream outputCommand;
	if (imgSubFolder.length() != 0)
		CommandBuilder::build(&outputCommand, SaveImageFolder, &(imgSubFolder));
	CommandBuilder::build(&outputCommand, SaveImageName, &numString);
	if (save_image_num > 0){
		CommandBuilder::build(&outputCommand, CameraShoot);
		save_image_num--;
	}
	command = outputCommand.str();
	outputCommand.clear();
	outputCommand.str("");
}