#ifndef __IMAGE_CAPTURER_H_
#define __IMAGE_CAPTURER_H_
#include <opencv/cv.h>
#include <opencv2/core/core.hpp>
#include <opencv2/highgui/highgui.hpp>
#include <Windows.h>
#include <queue>
#include "BlockQueue.h"
#include "ICapturer.h"

//#define CAPTURE_FROM_FILE //模擬從檔案讀取
//#define DEBUG_PRINT_TIME //顯示跑的時間

//#define REPORT_FRAME_RATE
#ifdef REPORT_FRAME_RATE
#include "FrameRateCounter.h"
#endif

using namespace cv;
using namespace std;

class ImageCapturer : public ICapturer{
public:	
	void setImageSubFolder(string folderPath){};
	void startFrameCapture(int num);
	void stopFrameCapture() {};
	bool openCamera(int cameraNumber);
	void closeCamera();
	void preview(int cameraIdx);
	void stopPreview();
	void setQueue(BlockQueue<Mat>* queue);
	void setBackupQueue(BlockQueue<Mat>* queue);
	void previewFunc();
	void skipOneImage();
	void captureImage(cv::Mat* frameCopy);	
	bool isCameraOpend();
	void setDefaultCamera(int cameraIdx);
	ImageCapturer(int* counterPoint, BlockQueue<Mat>* bqueue, queue<string>* timeQueue);
	~ImageCapturer();
	static void captureImageThreadFunc(void *arg);
	static void previewThreadFunc(void* arg){
		((ImageCapturer*)arg)->previewFunc();
	}
private:
	CvCapture* m_capture;
	int m_cameraIdx;

	//thread
	BlockQueue<Mat>* m_queue;
	bool b_exitThread;
	int* captureNum;
	HANDLE m_threadWakeEvent;
	HANDLE m_thread;

	queue<String>* m_timeQueue;

	String CLASS_NAME;

	//for backup
	BlockQueue<Mat>* m_backup_queue;
#ifdef REPORT_FRAME_RATE
	FrameRateCounter* frameRateCounter;
#endif
#ifdef CAPTURE_FROM_FILE
	WIN32_FIND_DATA fd; 
	HANDLE hFind;
#endif
#ifdef REPORT_FRAME_RATE
	DWORD beforeMillis;
#endif
};
#endif //__IMAGE_CAPTURER_H_