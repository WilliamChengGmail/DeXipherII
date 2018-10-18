
#ifndef IMG_PARCEL_H_
#define IMG_PARCEL_H_
#include <opencv/cv.h>
#include <opencv2/core/core.hpp>
#include <opencv2/highgui/highgui.hpp>
#include "log_init.h"

using namespace std;
using namespace cv;

class ImgParcel {
public:
	ImgParcel(){
	}

	ImgParcel(Mat* img, string* metadata){
		this->metadata = *metadata;
		if (img != NULL)
			this->img = *img;
	}

	~ImgParcel(){
		this->img.release();
		//LOG_TRACE("ImgParcel", "**************destroyed %s", this->metadata.c_str());
	}

	string metadata;
	Mat img;
};

#endif // end of IMG_PARCEL_H_