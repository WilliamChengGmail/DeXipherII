/**
* 檔案名稱: ImageCapturerX64.h
* 檔案摘要: 可以preview同時擷取輸出圖片的版本，還需大量測試確認正確性。 X86 X64皆用此類別讀取普通Camera
* 版本編號: 0.0.2
* 作者:	 Jim
* 完成日期: 2017/3/20
* 修改記錄：
*			版號: 0.0.2 修改日期: 2017/3/20
*			修改內容: 修改為X86, x64皆共用此類別。
*			修改人: Jim
*
*			版號: 0.0.1 修改日期: 2017/3/9
*			修改內容: 把擷取的部份分出來，讓ImageCapturerTimerX64繼承，將Timer的部份獨立出來。
*			修改人: Jim
*/

#ifndef __IMAGE_CAPTURER_X64_H_
#define __IMAGE_CAPTURER_X64_H_

#if _WIN64
#include <opencv2/opencv.hpp>
#include <opencv2/highgui.hpp>      //for imshow
#elif _WIN32
#include <opencv/cv.h>
#include <opencv2/core/core.hpp>
#include <opencv2/highgui/highgui.hpp>
#endif

#include <Windows.h>
#include <queue>
#include <mutex>
#include "BlockQueue.h"
#include "ICapturer.h"
#include "log_init.h"
#include "IReceiver.h"
#include "ImagePreviewer.h"

using namespace cv;
using namespace std;

enum CapturerState {
	capturer_start,
	capturer_stopping,
	capturer_stopped
};

enum PreviewState {
	preview_start,
	preview_stopping,
	preview_stopped
};

#define DEFAULT_IMAGE_WIDTH 640
#define DEFAULT_IMAGE_HEIGHT 480

class ImageCapturerX64 : public ICapturer{
public:
	CaptureErrorType startFrameCapture(int num);
	void stopFrameCapture();
	CaptureErrorType openCamera(int cameraNumber);
	CaptureErrorType closeCamera();
	void preview(int cameraIdx);
	void stopPreview();
	void captureImage(cv::Mat* frameCopy);
	void setImageSubFolder(string folderPath);
	bool isCameraOpend();
	void readMaxResolution();
	void setDefaultCamera(int cameraIdx);
	void startNonStopMode();
	void stopNonStopMode();
	virtual void setImageSize(int w, int h) override;
	ImageCapturerX64();
	~ImageCapturerX64();
protected:
#if _WIN64
	VideoCapture m_capture;
#elif _WIN32
	CvCapture* m_capture;
#endif
	int m_cameraIdx;

	//thread
	bool b_exitThread = false;
	bool b_nonStopMode = false;
	bool b_capturing = false;
	int captureNum = 0;
	int counter;
	HANDLE m_threadWakeEvent;
	HANDLE m_thread;

	int m_curr_img_width = DEFAULT_IMAGE_WIDTH;
	int m_curr_img_height = DEFAULT_IMAGE_HEIGHT;

	string m_imageSubFolder;

	bool b_exitDoCaptureProcedure = true;

	mutex m_camera_mtx;

	ImagePreviewer* m_imagePreviewer = new ImagePreviewer();
	PreviewState m_previewState = preview_stopped;
	CapturerState m_capturerState = capturer_stopped;

	virtual void doCapture();
	virtual void stopDoCapture();
	virtual void doCaptureProcedure();	
	bool isNeedOutput();
	void skipOneImage();
private:
	static void captureImageThreadFunc(void *arg);
	void doPreview(Mat* frame);
	void buildOutputCommand(string* command);
	bool isStopSignalTriggered();
	void sendOneImageToReceiver(Mat* frame);
	bool checkCameraOpenAndOutputError();
	bool isPreviewAndCaptureStopped();
	void waitNextTrigger(DWORD* dwWaitResult);
};
#endif //__IMAGE_CAPTURER_X64_H_