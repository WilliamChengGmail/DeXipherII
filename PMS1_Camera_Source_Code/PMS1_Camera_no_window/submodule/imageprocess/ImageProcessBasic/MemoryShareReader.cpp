#include "MemoryShareReader.h"

MemoryShareReader::MemoryShareReader(){}

MemoryShareReader::~MemoryShareReader(){
	deinit();
}

int MemoryShareReader::SetPrivilege(HANDLE hToken, /* access token handle */ LPCTSTR lpszPrivilege, /* name of privilege to enable/disable */ BOOL bEnablePrivilege /* to enable or disable privilege */)
{
	TOKEN_PRIVILEGES tp;
	LUID luid;

	if (!LookupPrivilegeValue(
		NULL,            // lookup privilege on local system
		lpszPrivilege,   // privilege to lookup 
		&luid)){         // receives LUID of privilege
		cout << "LookupPrivilegeValue error : " << GetLastError() << endl;
		return 20002;
	}

	tp.PrivilegeCount = 1;
	tp.Privileges[0].Luid = luid;
	if (bEnablePrivilege)
		tp.Privileges[0].Attributes = SE_PRIVILEGE_ENABLED;
	else
		tp.Privileges[0].Attributes = 0;

	// Enable the privilege or disable all privileges.

	if (!AdjustTokenPrivileges(
		hToken,
		FALSE,
		&tp,
		sizeof(TOKEN_PRIVILEGES),
		(PTOKEN_PRIVILEGES)NULL,
		(PDWORD)NULL)){
		cout << "AdjustTokenPrivileges error: " << GetLastError() << endl;
		return 20003;
	}

	DWORD lastError = GetLastError();
	if (lastError == ERROR_NOT_ALL_ASSIGNED) {
		cout << "The token does not have the specified privilege. error: " << lastError << endl;
		return 20004;
	}

	return TRUE;
}

int MemoryShareReader::getCreateGlobalPrivilege()
{
	HANDLE hToken;
	if (!OpenProcessToken(GetCurrentProcess(),
		TOKEN_ADJUST_PRIVILEGES | TOKEN_QUERY, &hToken)){
		cout << "OpenProcessToken error: " << GetLastError() << endl;
		return 20001;
	}

	return SetPrivilege(hToken, SE_CREATE_GLOBAL_NAME, true);
}

int MemoryShareReader::createFileMapping(int buf_size, string name)
{

	m_buf_size = buf_size;

	hMapFile = OpenFileMapping(
		FILE_MAP_ALL_ACCESS,   // read/write access
		FALSE,                 // do not inherit the name
		name.c_str());         // name of mapping object
	cout << hMapFile << ", " << FILE_MAP_ALL_ACCESS << endl;
	if (hMapFile == NULL){
		cout << "Could not open file mapping object (" << GetLastError() << ")." << endl;
		return 10001;
	}

	pBuf = (LPTSTR)MapViewOfFile(hMapFile, // handle to map object
		FILE_MAP_ALL_ACCESS,  // read/write permission
		0,
		0,
		buf_size);

	if (pBuf == NULL){
		cout << "Could not map view of file (" << GetLastError() << ")." << endl;
		CloseHandle(hMapFile);
		return 10002;
	}

	cout << "open mapping file done!" << endl;
	return 0;
}

int MemoryShareReader::readData(char* data, int start, int len)
{
	if (pBuf != NULL)
		CopyMemory(data, pBuf + start, len);
	else {
		cout << "pBuf is NULL!" << endl;
		return 10003;
	}
	return 0;
}


int MemoryShareReader::writeData(int dest_start, const char* data, int length)
{
	if (pBuf != NULL)
		CopyMemory((PVOID)(pBuf + dest_start), data, length);
	else {
		cout << "pBuf is NULL!" << endl;
		return 10004;
	}
	return 0;
}

int MemoryShareReader::readByte(char* data, int idx){
	if (pBuf != NULL)
		*data = *(pBuf + idx);
	else {
		cout << "pBuf is NULL!" << endl;
		return 10005;
	}
	return 0;
}

int MemoryShareReader::writeByte(char data, int idx){
	if (pBuf != NULL)
		*(char*)(pBuf + idx) = data; // 如果是使用unicode的話，要轉成w_char*
	else {
		cout << "pBuf is NULL!" << endl;
		return 10006;
	}
	return 0;
}

int MemoryShareReader::deinit()
{
	if (pBuf != NULL){
		UnmapViewOfFile(pBuf);
		CloseHandle(hMapFile);
		pBuf = NULL;
		hMapFile = NULL;
		cout << "MemoryShareReader deinit" << endl;
	} else
		cout << "MemoryShareReader no need deinit" << endl;
	return 0;
}
