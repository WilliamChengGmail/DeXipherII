#ifndef __PMS1_IMAGE_SAVE_REPORTER_H_
#define __PMS1_IMAGE_SAVE_REPORTER_H_
#if _WIN64
#include <opencv2/opencv.hpp>
#include <opencv2/highgui.hpp>      //for imshow
#elif _WIN32
#include <opencv/cv.h>
#include <opencv2/core/core.hpp>
#include <opencv2/highgui/highgui.hpp>
#endif
#include <iostream>
#include <Windows.h>
#include <tchar.h>
#include "log_init.h"
#include "BlockQueue.h"
#include "IReceiver.h"

using namespace cv;
using namespace std;

#define QUEUE_DEFAULT_CAPACITY 1000
#define QUEUE_DEFAULT_DELAY 500

class PMS1_ImageSaveReporter : public IReceiver{
public:
	PMS1_ImageSaveReporter();
	~PMS1_ImageSaveReporter();
	bool isCaptureFolderSet();
	bool setCaptureFolder(LPCTSTR folderPath);
	void createSubFolder(string folderPath);
	string saveImage(string* fileName, Mat* img);
	string getSaveImagePath(string* fileName);
	void setImageType(string type){ m_img_ext = type; };

	virtual void onStart() override;
	virtual void onStop() override;
	virtual void imgInput(cv::Mat* img, std::string* metadata) override;
private:
	string m_folderPathString;
	bool b_captureFolderSet;
	string m_img_ext = ".tiff";
};
#endif //__PMS1_IMAGE_SAVE_REPORTER_H_