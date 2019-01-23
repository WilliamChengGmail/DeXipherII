#ifndef __RECOGNITION_UTILS_
#define __RECOGNITION_UTILS_
#include <opencv/cv.h>
#include <opencv2/core/core.hpp>
#include <opencv2/highgui/highgui.hpp>
#include <string>
#include "svm.h"

using namespace std;
using namespace cv;

class TircPoint{
public:
	int x, y;
	TircPoint() :x(0), y(0){}
	TircPoint(const TircPoint& other){
		x = other.x;
		y = other.y;
	}
};

class RecognitionUtils {
public:
	static void imgToSVMNode(Mat* img, struct svm_node* predictX){
		int idx = 0;

		uchar* imgPtr = (uchar*)img->data;
		int imgStep = img->step - img->cols;
		for (int i = 0; i < img->rows; i++) {
			for (int j = 0; j < img->cols; j++) {
				predictX[idx].index = idx + 1;
				predictX[idx].value = imgPtr[0] / 255.0;
				imgPtr++;
				idx++;
			}
			imgPtr += imgStep;
		}
		predictX[idx].index = -1;
	}

	static void halfBinary(Mat* sign, int threshold, int asignValue){
		uchar* binaryImgPtr = (uchar*)sign->data;
		int imageStep = sign->step - sign->cols;
		for (int y = 0; y < sign->rows; y++){
			for (int x = 0; x < sign->cols; x++){
				if (binaryImgPtr[0] > threshold){
					binaryImgPtr[0] = asignValue;
				}
				binaryImgPtr++;
			}
			binaryImgPtr += imageStep;
		}
	}

	static double checkRegionDifference(Mat* bg, Mat* fg, int x, int y, int w, int h, int thres){

		int rightJump = fg->step - w - x;
		int total = w*h;
		
		uchar* backgroundPtr = (uchar*)bg->data;
		uchar* foregroundPtr = (uchar*)fg->data;

		int thresCounter = 0;
		
		backgroundPtr += y*bg->step;
		foregroundPtr += y*fg->step;

		for (int y = 0; y < h; y++)
		{
			backgroundPtr += x;
			foregroundPtr += x;

			for (int x = 0; x < w; x++)
			{
				if (abs(backgroundPtr[0] - foregroundPtr[0]) >= thres) {
					thresCounter++;
				}
				backgroundPtr++;
				foregroundPtr++;
			}

			backgroundPtr += rightJump;
			foregroundPtr += rightJump;
		}
		return (double)thresCounter / total;
	}

	static int thresCount( Mat* fg, int x, int y, int w, int h, int thres){
		int rightJump = fg->step - w - x;

		uchar* foregroundPtr = (uchar*)fg->data;

		int thresCounter = 0;

		foregroundPtr += y*fg->step;

		for (int y = 0; y < h; y++)
		{
			foregroundPtr += x;

			for (int x = 0; x < w; x++)
			{
				if ( foregroundPtr[0] >= thres) {
					thresCounter++;
				}
				foregroundPtr++;
			}

			foregroundPtr += rightJump;
		}
		return thresCounter;
	}

	static bool stringOperate(string left, string right) { return left < right; }

	/////////////////////// not in use /////////////////////////////////
	//opencv 看圖片類型使用
	static string type2str(int type) {
		string r;

		uchar depth = type & CV_MAT_DEPTH_MASK;
		uchar chans = 1 + (type >> CV_CN_SHIFT);

		switch (depth) {
		case CV_8U:  r = "8U"; break;
		case CV_8S:  r = "8S"; break;
		case CV_16U: r = "16U"; break;
		case CV_16S: r = "16S"; break;
		case CV_32S: r = "32S"; break;
		case CV_32F: r = "32F"; break;
		case CV_64F: r = "64F"; break;
		default:     r = "User"; break;
		}

		r += "C";
		r += (chans + '0');

		return r;
	}	
};

#endif // end of __RECOGNITION_UTILS_