#ifndef __ISTOP_LISTENER_H_
#define __ISTOP_LISTENER_H_

#include <string>

#if _WIN64
#include <opencv2/opencv.hpp>
#include <opencv2/highgui.hpp>      //for imshow
#elif _WIN32
#include <opencv/cv.h>
#include <opencv2/core/core.hpp>
#include <opencv2/highgui/highgui.hpp>
#endif

class IStopListener{
public:
	virtual std::string getMetaData() = 0;
	virtual bool isNeedImg() = 0;
	virtual void doCount() = 0;
	virtual void doStop() = 0;
	virtual void onFrame(cv::Mat& mat) = 0;
};
#endif //__ISTOP_LISTENER_H_