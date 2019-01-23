#ifndef __FILE_READER_H_
#define __FILE_READER_H_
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

class FileReader : public ICapturer{
public:
	void setImageSubFolder(string folderPath);
	CaptureErrorType startFrameCapture(int num);
	void stopFrameCapture(){};
	bool isCameraOpend();
	FileReader();
	~FileReader();
	static void captureImageThreadFunc(void *arg);

	void setFileReaderFinishEvent(HANDLE* workDoneEvent);
	void setReadFolder(LPCTSTR folderPath);
	void setReadSubFolder(LPCTSTR folderPath);
	virtual void setImageChannel(ImageChannel channel) override;
	void setImageType(string type);
	void setReadImage(string img);
	void enableAnalysisMode(bool b){ b_enable_analysis_mode = b; };
private:
	bool b_exitThread;
	HANDLE m_threadWakeEvent;
	HANDLE m_thread;
	TCHAR m_folderPath[2048];
	TCHAR m_subfolderPath[2048];
	string m_saveImgSubFolder;
	HANDLE* m_workDownEvent;// for fileReader mode
	int m_outputChannel;
	string m_img_search_type = "*.jpg";
	string m_img_name;
	bool b_enable_analysis_mode = false;
};
#endif //__FILE_READER_H_