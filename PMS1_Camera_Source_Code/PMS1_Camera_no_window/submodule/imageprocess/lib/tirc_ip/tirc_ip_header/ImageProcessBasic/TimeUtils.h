/**
* 檔案名稱: TimeUtils.h
* 檔案摘要: 簡單Time Function。
* 版本編號: 0.0.1
* 作者:	 Jim
*/
#ifndef __TIME_UTILS_H_
#define __TIME_UTILS_H_

#include "log_init.h"
#include <Windows.h>
#include <string>

using namespace std;

class TimeUtils{
public:

	static UINT64 convertSystimeToLong(SYSTEMTIME& sysTime);

	static UINT64 getSystime();

};
#endif // __TIME_UTILS_H_