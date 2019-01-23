/**
* 檔案名稱: TimeCounter.h
* 檔案摘要: 藉由 addLimit() 設定時間長度限制後，使用 add() 來設定計時位置，最後再用 report() 來印出。
* 版本編號: 0.0.1
* 作者:	 Jim
*/
#ifndef __TIME_COUNTER_H_
#define __TIME_COUNTER_H_

#include "log_init.h"
#include <Windows.h>
#include <string>

#define TIME_COUNTER_SIZE 20

using namespace std;

class TimeCounter{
public:
	TimeCounter();
	void add();
	bool report(const char *psFmt = NULL);
	void printFPS(int from, int to);
	void addLimit(int from, int to, WORD limit);
private:
	int count;
	int limitsCount;
	long long millis[TIME_COUNTER_SIZE];
	long long limits[TIME_COUNTER_SIZE];
	WORD froms[TIME_COUNTER_SIZE];
	WORD tos[TIME_COUNTER_SIZE];
	string class_name;

};
#endif // __TIME_COUNTER_H_