#include "FrameRateCounter.h"

void FrameRateCounter::count(int frameRate)
{
	if (frameRate < FRAME_RATE_LIMIT)
		counter[frameRate]++;
	else
		counter[FRAME_RATE_LIMIT - 1]++;
}

void FrameRateCounter::printResult()
{
	LOG_DEBUG(class_name, "== Print frame ==");
	for (int i = 0; i < FRAME_RATE_LIMIT; i++){
		if (counter[i] != 0){
			LOG_DEBUG(class_name, "%d : %d", i, counter[i]);
		}
	}
	LOG_DEBUG(class_name, "^^ Print frame ^^");
}

void FrameRateCounter::reset()
{
	memset(counter, 0, sizeof(counter));
}

FrameRateCounter::FrameRateCounter()
{
	class_name = "FrameRateCounter";
	this->reset();
}

FrameRateCounter::~FrameRateCounter()
{

}
