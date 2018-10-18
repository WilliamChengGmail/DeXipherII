#ifndef __SINGLE_FILE_READER_H_
#define __SINGLE_FILE_READER_H_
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
#include <tchar.h>
#include "BlockQueue.h"
#include "ICapturer.h"
#include "IReceiver.h"

using namespace cv;
using namespace std;

class SingleFileReader: public ICapturer{
public:
	void setImageSubFolder(string folderPath){};
	CaptureErrorType startFrameCapture(int num);
	void stopFrameCapture(){};
	bool isCameraOpend();
	SingleFileReader();
	~SingleFileReader();
	static void captureImageThreadFunc(void *arg);

	void setFileReaderFinishEvent(HANDLE* workDoneEvent);
	//virtual void setImageChannel(ImageChannel channel) override;
	void setImagePath(string img);
private:
	bool b_exitThread;
	HANDLE m_threadWakeEvent;
	HANDLE m_thread;
	HANDLE* m_workDownEvent;// for fileReader mode
	int m_outputChannel;
	string m_img_path;
};
#endif //__SINGLE_FILE_READER_H_