#include "TimeCounter.h"



TimeCounter::TimeCounter()
{
	count = 0;
	limitsCount = 0;
	class_name = "TimeCounter";
}

void TimeCounter::add()
{
	if (count > TIME_COUNTER_SIZE) return;
	SYSTEMTIME currentTime;
	GetSystemTime(&currentTime);
	millis[count] = currentTime.wDay * 86400000 + currentTime.wHour * 3600000 + currentTime.wMinute * 60000 + (currentTime.wSecond * 1000) + currentTime.wMilliseconds;
	count++;
}

//************************************
// Method:    report
// FullName:  TimeCounter::report
// Access:    public 
// Returns:   bool
// 註解: 印出目前記錄的所有時間，並歸零
// Parameter: const char * psFmt 加印一些資訊在時間之前
//************************************
bool TimeCounter::report(const char *psFmt)
{
	bool needReport = false;
	for (int i = 0; i < limitsCount; i++){
		if (millis[tos[i]] - millis[froms[i]] > limits[i]){
			needReport = true;
			break;
		}
	}
	if (needReport){
		if (psFmt != NULL)
			LOG_DEBUG(class_name, psFmt);
		for (int i = 0; i < limitsCount; i++){
			//TIRC_LOGGER_DEBUG("ms:%d", millis[froms[i]]);
			//TIRC_LOGGER_DEBUG("ms:%d", millis[tos[i]]);
			LOG_DEBUG(class_name, "from:%d to:%d ms:%d", froms[i], tos[i], millis[tos[i]] - millis[froms[i]]);
		}
	}

	for (int i = 0; i < count; i++){
		millis[i] = 0;
	}
	count = 0;
	if (needReport)
		return true;
	else
		return false;
}

//************************************
// Method:    printFPS
// FullName:  TimeCounter::printFPS
// Access:    public 
// Returns:   void
// 註解: 印出fps
// Parameter: int from	要計算fps的起始點
// Parameter: int to	要計算fps的終點
//************************************
void TimeCounter::printFPS(int from, int to)
{
	int ms = millis[1] - millis[0];
	LOG_TRACE(class_name, "fps:%f", 1000.0 / ms);
}

void TimeCounter::addLimit(int from, int to, WORD limit)
{
	if (limitsCount > TIME_COUNTER_SIZE) return;
	froms[limitsCount] = from;
	tos[limitsCount] = to;
	limits[limitsCount] = limit;
	limitsCount++;
}
