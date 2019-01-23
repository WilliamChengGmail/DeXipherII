#ifndef __CAMERA_PREVIEWER_H_
#define __CAMERA_PREVIEWER_H_
#include "UIManager.h"

class CameraPreviewer{
public:
	virtual void closePreviewWindow(){
		if (b_windowOpened){
			UIManager::getInstance()->closeWindow("Preview");
			b_windowOpened = false;
		}
	}
	virtual void openPreviewWindow(){
		if (b_showPreview){
			if (!b_windowOpened){
				b_windowOpened = true;
				UIManager::getInstance()->openWindow("Preview");
			}
		}
	}
	virtual void showPreview(cv::Mat& mat){ 
		if (b_show_calibration_line){
			doShowCalibrationLine(mat);
		}
		if (b_showPreview){
			UIManager::getInstance()->showImg(&mat, "Preview");
		}
	};

	void doShowCalibrationLine(cv::Mat& smallMat){
		line(smallMat, Point(smallMat.cols / 2, 0), Point(smallMat.cols / 2, smallMat.rows), Scalar(255, 255, 255));
		line(smallMat, Point(0, smallMat.rows / 2), Point(smallMat.cols, smallMat.rows / 2), Scalar(255, 255, 255));
	}

	virtual void setShowPreview(bool b){
		b_showPreview = b;
		closePreviewWindow();
	}

	void showCalibrationLine(bool b){ b_show_calibration_line = b; }
protected:
	bool b_show_calibration_line = false;
	bool b_windowOpened = false;
	bool b_showPreview = true;
};
#endif //__CAMERA_PREVIEWER_H_