#ifndef __IMG_PROCESS_UTILS_
#define __IMG_PROCESS_UTILS_
#include <opencv/cv.h>
#include <opencv2/core/core.hpp>
#include <opencv2/highgui/highgui.hpp>
#include "RecognitionUtils.h"
#include "TIRC_LOGGER/tirc_logger.h"

using namespace cv;

class ImgProcessUtils {
public:
	ImgProcessUtils();
	~ImgProcessUtils();
	//影像後處理子項目
	void digitImagePrepare(Mat* src, Mat* des);
	void signImagePrepare(Mat* src, Mat* des);
	int checkBorder(int x, int y, int xBorder, int yBorder, int step);
	void checkColor(int idx, int x, int y, uchar* imgPtr, vector<TircPoint>* vec);
	void remove3by3noise(Mat* img);
	void removeRightSideNoise(Mat* img);
	void removeLeftSideNoise(Mat* img);
	void removeTopSideNoise(Mat* img);
	bool preparePureDigitNsignImg(Mat* src, Mat* digit, Mat* sign);
	//影像後處理整合項目
	bool imagePostProcess1(Mat* src, Mat* digit, Mat* sign);
	bool imagePostProcess2(Mat* src, Mat* digit, Mat* sign);
private:
	char CLASS_NAME[2048];
};
#endif //__IMG_PROCESS_UTILS_