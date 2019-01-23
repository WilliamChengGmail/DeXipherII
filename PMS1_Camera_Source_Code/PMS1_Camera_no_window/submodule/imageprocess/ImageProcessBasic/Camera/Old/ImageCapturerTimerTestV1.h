/**
* 檔案名稱: ImageCapturerTimerV1.h
* 檔案摘要: 可以preview同時擷取輸出圖片的版本，還需大量測試確認正確性。
* 版本編號: 0.0.1
* 作者:	 Jim
* 完成日期: 2016.6.2
* 修改記錄：
*			版號: 0.0.1 修改日期: 2016.6.2
*			修改內容: 初版建立 修改人: Jim
*/

#ifndef __IMAGE_CAPTURER_TIMER_TEST_V1_H_
#define __IMAGE_CAPTURER_TIMER_TEST_V1_H_
#if _WIN64
#include <opencv2/opencv.hpp>
#include <opencv2/highgui.hpp>      //for imshow
#elif _WIN32
#include <opencv/cv.h>
#include <opencv2/core/core.hpp>
#include <opencv2/highgui/highgui.hpp>
#endif
#include <Windows.h>
#include <queue>
#include "BlockQueue.h"
#include "ICapturer.h"
#include "log_init.h"
#include "IReceiver.h"
#include "ImagePreviewer.h"

#define TIMER_PERIOD 17

using namespace cv;
using namespace std;

enum CapturerState {
	capturer_start, 
	capturer_stopping,
	capturer_stopped
};

enum PreviewState {
	preview_start,
	preview_stopping,
	preview_stopped
};

class ImageCapturerTimerTestV1 : public ICapturer{
public:
	void stopTimer();
	CaptureErrorType startFrameCapture(int num);
	void stopFrameCapture();
	CaptureErrorType openCamera(int cameraNumber);
	void closeCamera();
	void preview(int cameraIdx);
	void stopPreview();
	void skipOneImage();
	void captureImage(cv::Mat* frameCopy);
	void setImageSubFolder(string folderPath);
	bool isCameraOpend();
	void setDefaultCamera(int cameraIdx);
	void startNonStopMode();
	void stopNonStopMode();
	bool isNeedOutput();
	ImageCapturerTimerTestV1();
	~ImageCapturerTimerTestV1();
	static void captureImageThreadFunc(void *arg);
	static VOID CALLBACK TimerRoutine(PVOID lpParam, BOOLEAN TimerOrWaitFired);
	virtual void setImageChannel(ImageChannel channel) override;
private:
	CvCapture* m_capture;
	int m_cameraIdx;

	//thread
	bool b_exitThread;
	bool b_nonStopMode;
	int captureNum;
	int counter;
	HANDLE m_threadWakeEvent;
	HANDLE m_thread;

	HANDLE hTimer;
	HANDLE hTimerQueue;
	HANDLE m_timerDoneEvent;

	string m_imageSubFolder;

	bool b_saveImageMode;
	bool b_timeQueueStoping;

	ImageChannel m_outputChannel;

	ImagePreviewer* m_imagePreviewer;
	PreviewState m_previewState = preview_stopped;
	CapturerState m_capturerState = capturer_start;
};
#endif //__IMAGE_CAPTURER_TIMER_TEST_V1_H_