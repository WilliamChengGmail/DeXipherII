#ifndef MEMORY_SHARE_CREATOR_H_
#define MEMORY_SHARE_CREATOR_H_

#include <windows.h>
#include <stdio.h>
#include <conio.h>
#include <tchar.h>
#include <string>
#include "log_init.h"
#pragma comment(lib, "advapi32.lib")

/* 
 * Jim(20180905):沒有Global也可以，如果有的話就要用admin執行才能動
 * SetPrivilege也是要有admin的權限才會執行成功
 * GLOBAL的mapping file名稱 "Global\\MyFileMappingObject"
 */
using namespace std;

class MemoryShareCreator {
public:
	MemoryShareCreator();
	~MemoryShareCreator();
	BOOL SetPrivilege(
		HANDLE hToken,          // access token handle
		LPCTSTR lpszPrivilege,  // name of privilege to enable/disable
		BOOL bEnablePrivilege   // to enable or disable privilege
		);

	BOOL getCreateGlobalPrivilege();
	
	BOOL createFileMapping(int buf_size, string name);

	int writeData(int dest_start, const char* data, int length);

	int readData(char* data, int start, int len);

	int readByte(char* data, int idx);

	int writeByte(char data, int idx);

	BOOL deinit();
private:
	HANDLE hMapFile = NULL;
	LPCTSTR pBuf = NULL;
	string tag = "MemoryShareCreator";
};

#endif // MEMORY_SHARE_CREATOR_H_