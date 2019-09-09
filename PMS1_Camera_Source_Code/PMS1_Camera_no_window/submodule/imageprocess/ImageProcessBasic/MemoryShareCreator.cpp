#include "MemoryShareCreator.h"

MemoryShareCreator::MemoryShareCreator()
{

}

MemoryShareCreator::~MemoryShareCreator()
{
	deinit();
}

BOOL MemoryShareCreator::SetPrivilege(HANDLE hToken, /* access token handle */ LPCTSTR lpszPrivilege, /* name of privilege to enable/disable */ BOOL bEnablePrivilege /* to enable or disable privilege */)
{
	TOKEN_PRIVILEGES tp;
	LUID luid;

	if (!LookupPrivilegeValue(
		NULL,            // lookup privilege on local system
		lpszPrivilege,   // privilege to lookup 
		&luid)) {        // receives LUID of privilege
		LOG_ERROR(tag, "LookupPrivilegeValue error: %u\n", GetLastError());
		return FALSE;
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
		(PDWORD)NULL)) {
		LOG_ERROR(tag, "AdjustTokenPrivileges error: %u\n", GetLastError());
		return FALSE;
	}

	DWORD lastError = GetLastError();
	if (lastError == ERROR_NOT_ALL_ASSIGNED) {
		LOG_ERROR(tag, "The token does not have the specified privilege. error: %u \n", lastError);
		return FALSE;
	}

	return TRUE;
}

BOOL MemoryShareCreator::getCreateGlobalPrivilege()
{
	HANDLE hToken;
	if (!OpenProcessToken(GetCurrentProcess(),
		TOKEN_ADJUST_PRIVILEGES | TOKEN_QUERY, &hToken)) {
		LOG_ERROR(tag, "OpenProcessToken error: %u\n", GetLastError());
		return FALSE;
	}

	SetPrivilege(hToken, SE_CREATE_GLOBAL_NAME, true);
}

BOOL MemoryShareCreator::createFileMapping(int buf_size, string name)
{
	hMapFile = CreateFileMapping(
		INVALID_HANDLE_VALUE,    // use paging file
		NULL,                    // default security
		PAGE_READWRITE,          // read/write access
		0,                       // maximum object size (high-order DWORD)
		buf_size,                // maximum object size (low-order DWORD)
		name.c_str());           // name of mapping object

	if (hMapFile == NULL) {
		LOG_ERROR(tag, "Could not create file mapping object (%d).\n", GetLastError());
		return FALSE;
	}

	pBuf = (LPTSTR)MapViewOfFile(hMapFile,   // handle to map object
		FILE_MAP_ALL_ACCESS, // read/write permission
		0,
		0,
		buf_size);

	if (pBuf == NULL) {
		LOG_ERROR(tag, "Could not map view of file (%d).\n", GetLastError());
		CloseHandle(hMapFile);
		return FALSE;
	}

	LOG_INFO(tag, "create mapping file done! buf_size: %d", buf_size );
	return TRUE;
}

int MemoryShareCreator::writeData(int dest_start, const char* data, int length)
{
	if (pBuf != NULL)
		CopyMemory((PVOID)(pBuf + dest_start), data, length);
	else {
		LOG_ERROR(tag, "pBuf is NULL!");
		return 10004;
	}
	return 0;
}

int MemoryShareCreator::readData(char* data, int start, int len)
{
	if (pBuf != NULL)
		CopyMemory(data, pBuf + start, len);
	else {
		LOG_ERROR(tag, "pBuf is NULL!");
		return 10003;
	}
	return 0;
}

int MemoryShareCreator::readByte(char* data, int idx){
	if (pBuf != NULL)
		*data = *(pBuf + idx);
	else {
		LOG_ERROR(tag, "pBuf is NULL!");
		return 10005;
	}
	return 0;
}

int MemoryShareCreator::writeByte(char data, int idx){
	if (pBuf != NULL)
		*(char*)(pBuf + idx)= data; // 如果是使用unicode的話，要轉成w_char*
	else {
		LOG_ERROR(tag, "pBuf is NULL!");
		return 10006;
	}
	return 0;
}


BOOL MemoryShareCreator::deinit()
{
	if (pBuf != NULL){
		UnmapViewOfFile(pBuf);
		CloseHandle(hMapFile);
		pBuf = NULL;
		hMapFile = NULL;
		LOG_INFO(tag, "deinit");
	} else
		LOG_INFO(tag, "no need deinit");
	return TRUE;
}