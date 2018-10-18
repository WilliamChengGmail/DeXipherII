#include "TimeUtils.h"

UINT64 TimeUtils::convertSystimeToLong(SYSTEMTIME& sysTime){
	return sysTime.wDay * 86400000 + sysTime.wHour * 3600000 + sysTime.wMinute * 60000 + (sysTime.wSecond * 1000) + sysTime.wMilliseconds;
}

UINT64 TimeUtils::getSystime(){
	SYSTEMTIME sysTime;
	GetSystemTime(&sysTime);
	return convertSystimeToLong(sysTime);
}