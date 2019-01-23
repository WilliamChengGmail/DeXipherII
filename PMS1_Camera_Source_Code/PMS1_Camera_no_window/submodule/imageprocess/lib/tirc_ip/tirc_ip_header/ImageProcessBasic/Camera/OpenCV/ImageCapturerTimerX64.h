/**
* 檔案名稱: ImageCapturerTimerX64.h
* 檔案摘要: 繼承ImageCapturerX64，本類別專注處理定時擷取圖片的部份(Timer)
* 版本編號: 0.0.1
* 作者:	 Jim
* 完成日期: 2017/3/9
* 修改記錄：
*			版號: 0.0.1 修改日期: 2017/3/9
*			修改內容: 初版建立 修改人: Jim
*/

#ifndef __IMAGE_CAPTURER_TIMER_X64_H_
#define __IMAGE_CAPTURER_TIMER_X64_H_

#include "ImageCapturerX64.h"

#define TIMER_PERIOD 17

using namespace cv;
using namespace std;

class ImageCapturerTimerX64 : public ImageCapturerX64{
public:
	ImageCapturerTimerX64();
	~ImageCapturerTimerX64();
protected:
	HANDLE hTimer;
	HANDLE hTimerQueue;
	HANDLE m_timerDoneEvent;
	void doCapture();
	void doCaptureProcedure();
	void stopDoCapture();
	static VOID CALLBACK TimerRoutine(PVOID lpParam, BOOLEAN TimerOrWaitFired);
private:
	bool b_timerKillDone = true;
};
#endif //__IMAGE_CAPTURER_TIMER_X64_H_