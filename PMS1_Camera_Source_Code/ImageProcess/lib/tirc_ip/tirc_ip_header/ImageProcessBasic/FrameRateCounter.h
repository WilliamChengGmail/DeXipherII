/**
* 檔案名稱: FrameRateCounter.h
* 檔案摘要: 使用 count 記錄每個 frame 之間的時間，並記錄發生幾次，用 printResult() 印出。
* 版本編號: 0.0.1
* 作者:	 Jim
*/
#ifndef __FrameRateCounter_H_
#define __FrameRateCounter_H
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <iostream>
#include "log_init.h"

#define FRAME_RATE_LIMIT 500

using namespace std;

class FrameRateCounter{
public:
	void count(int frameRate);
	void printResult();
	void reset();
	FrameRateCounter();
	~FrameRateCounter();
private:
	int counter[FRAME_RATE_LIMIT];
	string class_name;
};
#endif //__FrameRateCounter_H_