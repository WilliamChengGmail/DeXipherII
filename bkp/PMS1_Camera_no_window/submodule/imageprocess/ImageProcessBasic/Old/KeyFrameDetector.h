#ifndef __IMAGE_PROCESS_UTILS_H_
#define __IMAGE_PROCESS_UTILS_H_

#include <opencv/cv.h>
#include <opencv2/core/core.hpp>
#include <opencv2/highgui/highgui.hpp>
#include "TIRC_LOGGER/tirc_logger.h"

using namespace cv;

typedef enum E_KEY_FRAME_RESULT{
	CAN_USE = 0,
	CANT_USE,
	USE_BACKUP_IMG
}KEY_FRAME_RESULT;

class KeyFrameDetector {
public:
	KeyFrameDetector();
	~KeyFrameDetector();
	void reset();		
	bool checkKeyFrame(Mat* img, string* fileName);
	float checkImage(Mat* img);
	void copyBackupImg(Mat* img);
	Mat* getSaveImg();
private:
	char CLASS_NAME[2048];
	Mat background;
	Mat backupImg;
	Mat saveImage;
	bool b_backupImageAvail;
	bool b_resetBackground;
};
#endif //__IMAGE_PROCESS_UTILS_H_