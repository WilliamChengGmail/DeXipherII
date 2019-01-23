#ifndef __IMAGE_CAPTURER_TIMER_H_
#define __IMAGE_CAPTURER_TIMER_H_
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

//#define CAPTURE_FROM_FILE //¼ÒÀÀ±qÀÉ®×Åª¨ú

#define TIMER_PERIOD 17

//#define DEBUG_TIME_SPEND
#ifdef DEBUG_TIME_SPEND
#include "TimeCounter.h"
#endif

//#define REPORT_FRAME_RATE
#ifdef REPORT_FRAME_RATE
#include "FrameRateCounter.h"
#endif

using namespace cv;
using namespace std;

class ImageCapturerTimer : public ICapturer{
public:
	//backup mode
	//void saveBackUpImageMode(bool isSaveBackUpMode);
	//void setBackupQueue(BlockQueue<Mat>* queue);
	//void setBackupTimeQueue(queue<string>* queue);
	//end of backup mode
	void stopTimer();
	//void saveAllImageMode(bool isSaveImageMode);
	CaptureErrorType startFrameCapture(int num);
	void stopFrameCapture();
	CaptureErrorType openCamera(int cameraNumber);
	void closeCamera();
	void preview(int cameraIdx);
	void stopPreview();
	//void setQueue(BlockQueue<Mat>* queue);
	void previewFunc();
	void skipOneImage();
	void captureImage(cv::Mat* frameCopy);
	void setImageSubFolder(string folderPath);
	bool isCameraOpend();
	void setDefaultCamera(int cameraIdx);
	void startNonStopMode();
	void stopNonStopMode();
	void setReceiver(IReceiver* receiver);
	ImageCapturerTimer();
	~ImageCapturerTimer();
	static void captureImageThreadFunc(void *arg);
	static VOID CALLBACK TimerRoutine(PVOID lpParam, BOOLEAN TimerOrWaitFired);
	static void previewThreadFunc(void* arg){
		((ImageCapturerTimer*)arg)->previewFunc();
	}

	virtual void setImageChannel(ImageChannel channel) override;

private:
	CvCapture* m_capture;
	int m_cameraIdx;

	//thread
	IReceiver* m_receiver;
	//BlockQueue<Mat>* m_queue;
	bool b_exitThread;
	bool b_nonStopMode;
	int captureNum;
	int counter;
	HANDLE m_threadWakeEvent;
	HANDLE m_thread;

	HANDLE hTimer;
	HANDLE hTimerQueue;
	HANDLE m_timerDoneEvent;
	//CRITICAL_SECTION   bufferLock;

	//queue<string>* m_timeQueue;

	string class_name; 

	string m_imageSubFolder;

	bool b_saveImageMode;
	bool b_timeQueueStoping;

	ImageChannel m_outputChannel;

	//backup
	//BlockQueue<Mat>* m_backup_queue;
	//queue<string>* m_backupTimeQueue;
	//bool b_saveBackUpImageMode;	
#ifdef DEBUG_TIME_SPEND
	TimeCounter timeCounter;
#endif
#ifdef REPORT_FRAME_RATE
	FrameRateCounter* frameRateCounter;
	DWORD beforeMillis;	
#endif
};
#endif //__IMAGE_CAPTURER_TIMER_H_