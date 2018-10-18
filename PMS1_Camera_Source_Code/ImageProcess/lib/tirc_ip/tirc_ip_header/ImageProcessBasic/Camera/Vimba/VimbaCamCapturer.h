#ifndef __VIMBA_CAM_CAPTURER_H_
#define __VIMBA_CAM_CAPTURER_H_

#if _WIN64
#include <opencv2/opencv.hpp>
#include <opencv2/highgui.hpp>      //for imshow
#elif _WIN32
#include <opencv/cv.h>
#include <opencv2/core/core.hpp>
#include <opencv2/highgui/highgui.hpp>
#endif

#include <queue>
#include <mutex>
#include "BlockQueue.h"
#include "ICapturer.h"
#include "log_init.h"
#include "IReceiver.h"
#include "ImagePreviewer.h"

#include "VimbaCPP/Include/VimbaCPP.h"
#include "ApiController.h"
#include "IStopListener.h"
#include "IPowerEventListener.h"
#include "CameraPreviewer.h"

using namespace cv;
using namespace std;

class VimbaCamCapturer : public ICapturer, public IStopListener, public IPowerEventListener {
public:
	CaptureErrorType startFrameCapture(int num);
	void stopFrameCapture();
	void stopFrameCaptureWithoutOnStop();
	CaptureErrorType openCamera(int cameraNumber);
	CaptureErrorType closeCamera();
	void preview(int cameraIdx);
	void stopPreview();
	void setImageSubFolder(string folderPath);
	bool isCameraOpend();
	void startNonStopMode();
	void stopNonStopMode();
	VimbaCamCapturer();
	~VimbaCamCapturer();
	virtual void setImageSize(int w, int h) override;
	void setOffset(int x, int y);
	CaptureErrorType setImgOffsetSize(int x, int y, int w, int h);
	virtual int getWidthMax() override;
	virtual int getHeightMax() override;
	CaptureErrorType setPixelFormat(string name);
	virtual void doStop() override;
	virtual void doCount() override { if (!b_nonStopMode) m_numOfCapture--;	}
	virtual bool isNeedImg() override { return m_numOfCapture > 0; }
	virtual void onFrame(cv::Mat& mat) override;
	void VimbaCamCapturer::doPassImg(cv::Mat& mat);
	void VimbaCamCapturer::showPreview(cv::Mat& mat);
	bool VimbaCamCapturer::detect_black_frame(cv::Mat& frame);
	virtual string getMetaData() override;
	CaptureErrorType VimbaCamCapturer::setCameraBestResolution();
	double VimbaCamCapturer::getDeviceTemperature();
	CaptureErrorType VimbaCamCapturer::prepareToSetFeatureValue();
	CaptureErrorType VimbaCamCapturer::afterSetFeatureValueDone();
	CaptureErrorType VimbaCamCapturer::setFeatureValue(string name, string value);
	void VimbaCamCapturer::printPixelFormat();
	CaptureErrorType VimbaCamCapturer::reloadCameraSetting();
	CaptureErrorType VimbaCamCapturer::resetBuffer();
	CaptureErrorType VimbaCamCapturer::getPixelFormat(int& pixelFormat);
	virtual void VimbaCamCapturer::setCameraSettingFolder(string setting_folder) override;
	virtual void setFlip(boolean vertical_flip, boolean horizontal_flip) override {
		b_vertical_flip = vertical_flip;
		b_horizontal_flip = horizontal_flip;
	}
	void VimbaCamCapturer::flipImage(cv::Mat& mat);
	void VimbaCamCapturer::setEnablePreventCameraBug(bool b);
	//void showCalibrationLine(bool b){ b_show_calibration_line = b; }
	void setCameraPreviewer(CameraPreviewer* new_previewer);
	CameraPreviewer* getCameraPreviewer(){ return m_camera_previewer; }
	//IPowerEventListener
	virtual void onSuspend() override;
	virtual void onResume() override;

	void VimbaCamCapturer::resetRememberFirstFrameTime();
	void VimbaCamCapturer::preventImgLeak(cv::Mat& mat);
	void VimbaCamCapturer::ignoreSomeCloseProcedure(){
		apiController.ignoreSomeCloseProcedure();
	}
	void setVimbaCameraListener(AVT::VmbAPI::Examples::VimbaCameraListener* listener){
		apiController.setVimbaCameraListener(listener);
	}
	string getCameraId(){
		return apiController.getCameraId();
	}
	static void VimbaCamCapturer::enableGevSCPSPacketSize(bool b, string value);
protected:

private:
	bool bExit = false;
	HANDLE m_cmd_thread;
	static void camControlThreadFunc(void* arg){
		((VimbaCamCapturer*)arg)->camControlFunc();
	}
	void camControlFunc();


	CaptureErrorType VimbaCamCapturer::toggleCapture(boolean isOpen);
	void VimbaCamCapturer::stopAll();
	void VimbaCamCapturer::closePreviewWindow();

	AVT::VmbAPI::Examples::ApiController apiController;
	AVT::VmbAPI::Examples::ProgramConfig Config;

	CRITICAL_SECTION   toggleLock;

	bool m_isPreview = false;
	bool m_isLive = false;
	int m_numOfCapture = 0;
	bool m_bNeedStop = false;
	bool b_nonStopMode = false;
	std::string m_imgSubFolder;
	bool b_doStop = false;
	bool b_do_onStop = false;
	CONDITION_VARIABLE cv;
	CRITICAL_SECTION   csLock;

	//bool b_windowOpened = false;

	VmbInt64_t m_width_max = 0;
	VmbInt64_t m_height_max = 0;

	bool b_show_fps = true;
	//bool b_show_calibration_line = false;
	bool b_adjust_preview_brightness = true;

	int m_cameraNumber;
	int m_wait_for_suspend = 0;
	
	CameraPreviewer* m_camera_previewer;

	bool b_vertical_flip = false;
	bool b_horizontal_flip = false;

	bool b_prevent_preview_leak_flag = true;

	bool b_destroying = false;
	bool b_suspending = false;
	bool b_closing = false;
	
	bool b_detecting_black_frame = false;
	int debub_black_frame_count = 0;

	int m_remember_first_frame_time;
	chrono::steady_clock::time_point m_capture_startTime;
	bool b_skip_remember_first_frame = true;
	bool b_enable_prevent_img_leak = true;
};
#endif //__VIMBA_CAM_CAPTURER_H_