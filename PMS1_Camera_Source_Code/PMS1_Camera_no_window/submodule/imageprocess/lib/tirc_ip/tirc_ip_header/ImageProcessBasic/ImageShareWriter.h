#ifndef __IMAGE_SHARE_WRITER_H_
#define __IMAGE_SHARE_WRITER_H_

#include "MemoryShareCreator.h"
#if _WIN64
#include <opencv2/opencv.hpp>
#include <opencv2/highgui.hpp>      //for imshow
#elif _WIN32
#include <opencv/cv.h>
#include <opencv2/core/core.hpp>
#include <opencv2/highgui/highgui.hpp>
#endif

class ImageShareWriter{
public:
	ImageShareWriter();
	~ImageShareWriter();
	bool init(int width, int height, string share_name);
	void setImageBitOver8Bit(int bits);
	bool isInit();
	bool writeImage(cv::Mat& mat);
	bool deinit();
private:
	int m_width = 0;
	int m_height = 0;
	char double_buffer_done_idx = 0;
	char next_write_buffer_idx = 1;
	int m_image_bytes = 0;
	double m_downsize_ratio = 0;
	int b_init = false;
	string tag = "ImageShareWriter";
	MemoryShareCreator memoryShareCreator;
};

#endif // __IMAGE_SHARE_WRITER_H_