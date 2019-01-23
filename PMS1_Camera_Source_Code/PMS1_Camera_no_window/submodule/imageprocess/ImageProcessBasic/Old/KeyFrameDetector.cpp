#include "KeyFrameDetector.h"
#include "RecognitionUtils.h"

KeyFrameDetector::KeyFrameDetector()
{
	sprintf(CLASS_NAME, "%s", "ImgProcess : ");
}

KeyFrameDetector::~KeyFrameDetector()
{
	background.release();
	backupImg.release();
	saveImage.release();
}

void KeyFrameDetector::reset()
{
	b_resetBackground = true;
	b_backupImageAvail = false;
}

bool KeyFrameDetector::checkKeyFrame(Mat* img, string* fileName)
{
	int findEdge = checkImage(img);
#ifndef MODE_DEMO
	TIRC_LOGGER_TRACE("%s檢測圖片 邊界在:%d fileName:%s", CLASS_NAME, findEdge, (*fileName).c_str());
#endif
	if (findEdge < IMAGE_CAPTURE_THRESHOLD){
		if (findEdge <= 15 && b_backupImageAvail){
			TIRC_LOGGER_TRACE("%s太靠近邊邊，使用備用圖片", CLASS_NAME);
			backupImg.copyTo(saveImage);
			return true;
		} else{
			saveImage.release();
			saveImage = (*img)(cv::Rect(findEdge + 3, ROI_Y, ROI_WIDTH, ROI_HEIGHT));
			return true;
		}
	} else
		return false;
}

float KeyFrameDetector::checkImage(Mat* img)
{
	if (b_resetBackground) {
		//TIRC_LOGGER_TRACE("%s 重置背景", CLASS_NAME);
		background.release();
		img->copyTo(background);
		b_resetBackground = false;
		return 50000;
	}
	else {
		//cv::Mat foreground;
		//img->copyTo(foreground);
		/*
		int diffCount = 0;
		uchar* backgroundPtr = (uchar*)background.data;
		uchar* foregroundPtr = (uchar*)foreground.data;
		//新的大小，應以校正為基礎
		int newWidth = ROI_WIDTH;
		int newHeight = ROI_HEIGHT;
		int yMargin = ROI_Y;
		int leftJump = ROI_X;
		int rightJump = foreground.cols - newWidth - leftJump;

		int total = newHeight*newWidth;

		//跳過前面的高度
		backgroundPtr += yMargin*background.step;
		foregroundPtr += yMargin*foreground.step;

		for (int y = 0; y < newHeight; y++) {

		backgroundPtr += leftJump;
		foregroundPtr += leftJump;
		for (int x = 0; x < newWidth; x++) {

		//使用標準介面版 (average 67-70ms)
		//unsigned char foregroundPixel = foreground.at<unsigned char>(y, x);
		//unsigned char backgroundPixel = background.at<unsigned char>(y, x);
		//if (abs(foregroundPixel - backgroundPixel) >= 10){
		//	diffCount++;
		//}
		//加速版 (average 50ms)
		if (abs(backgroundPtr[0] - foregroundPtr[0]) >= ROI_THRESHOLD){
		diffCount++;
		}
		backgroundPtr++;
		foregroundPtr++;
		}
		backgroundPtr += rightJump;
		foregroundPtr += rightJump;
		}
		foreground.release();
		return (float)diffCount / total;
		*/
		/////////////////////////////////////////////////////////////////////////////////////////
		/////////////////// 牌靴內 1 版 //////////////////////////////////////////////////////////
		/////////////////////////////////////////////////////////////////////////////////////////
		//uchar* backgroundPtr = (uchar*)background.data;
		//uchar* foregroundPtr = (uchar*)img->data;

		//int startPoint = ROI_HEIGHT*background.cols - ROI_WIDTH * 0.5;
		//int findEdge = ROI_HEIGHT; //目標為底部的y
		//int limit = ROI_HEIGHT / 2;

		//backgroundPtr += startPoint;
		//foregroundPtr += startPoint;
		//while (findEdge > limit){
		//	if (abs(backgroundPtr[0] - foregroundPtr[0]) > (ROI_THRESHOLD)){
		//		break;
		//	}
		//	findEdge--;
		//	backgroundPtr -= background.cols;
		//	foregroundPtr -= background.cols;
		//}
		/////////////////////////////////////////////////////////////////////////////////////////
		/////////////////// 牌靴內 2 版 //////////////////////////////////////////////////////////
		/////////////////////////////////////////////////////////////////////////////////////////
		uchar* backgroundPtr = (uchar*)background.data;
		uchar* foregroundPtr = (uchar*)img->data;
		int startPoint = background.rows * 0.5 * background.step;
		int findEdge = 0; //目標為底部的y
		int limit = IMAGE_CAPTURE_BACKUP_THRESHOLD;

		int whiteCounter = 0;

		backgroundPtr += startPoint;
		foregroundPtr += startPoint;
		while (findEdge < limit){
			if (foregroundPtr[0] > ROI_BINARY_THRESHOLD) { //抗雜訊 累計一路經過的白點
				whiteCounter++;
			}

			if (abs(backgroundPtr[0] - foregroundPtr[0]) > (ROI_THRESHOLD)){
				if (whiteCounter > 3)
					return (IMAGE_CAPTURE_THRESHOLD + 1);//假設是錯的
				else{
					//確定是牌的檢查
					//TIRC_LOGGER_DEBUG("%d", foregroundPtr[0]);
					if (foregroundPtr[0] > ROI_BINARY_THRESHOLD &&
						foregroundPtr[1] > ROI_BINARY_THRESHOLD &&
						foregroundPtr[2] > ROI_BINARY_THRESHOLD){
						break;
					}
					else {
						findEdge++;
						backgroundPtr++;
						foregroundPtr++;
						continue;
					}
				}
			}
			findEdge++;
			backgroundPtr++;
			foregroundPtr++;
		}

		if (findEdge < IMAGE_CAPTURE_BACKUP_THRESHOLD && findEdge >= IMAGE_CAPTURE_THRESHOLD){
			b_backupImageAvail = true;
			backupImg.release();
			backupImg = (*img)(cv::Rect(findEdge + 3, ROI_Y, ROI_WIDTH, ROI_HEIGHT));
		}
		//foreground.release();		
		return findEdge;
	}
}

void KeyFrameDetector::copyBackupImg(Mat* img)
{
	backupImg.copyTo(*img);
}

Mat* KeyFrameDetector::getSaveImg()
{
	return &saveImage;
}
