#ifndef MY_CONTROLLER_H_
#define MY_CONTROLLER_H_
#include "GeneralCamController.h"
#include "MyAlgorithm.h"
#include "PMS1_Reporter.h"
#include "AlgorithmNameDefine.h"
#include "VimbaCamCapturer.h"
#include "PMS1_ImageSaveReporter.h"
#include "PMS1_CameraPreviewer.h"
#include "BufferedReceiver.h"
#include "IVimbaCameraListenerHolder.h"

class MyController : public GeneralCamController{
public:
	MyController();
	~MyController();
	
	int init(FlowControlConfig* cp);
	//若有儲存某些關鍵影格的需求，可設定這個
	CaptureErrorType setReportFolderPath(LPCTSTR folderPath);
	//設定演算法延遲張數，預設為0
	//void preInit_setAlgoDelayNum(int num);
	void setAlgoShow(bool b);
	CaptureErrorType MyController::doCameraShoot();
	CaptureErrorType MyController::doColorCameraShoot();
	CaptureErrorType MyController::initToAutoFocusMode();
	MyReporter* getReporter(){ return m_reporter; };
	// Vimba Camera 特有功能
	CaptureErrorType MyController::prepareToSetFeatureValue();
	CaptureErrorType MyController::afterSetFeatureValueDone();
	CaptureErrorType MyController::setFeatureValue(string name, string value);
	void MyController::printPixelFormat();
	int MyController::getWidthMax();
	int MyController::getHeightMax();
	CaptureErrorType MyController::setImgOffsetAndSize(int x, int y, int width, int height);
	void MyController::setPixelFormat(string name);
	void MyController::showDeviceTemperature();
	CaptureErrorType MyController::abortShoot();
	CaptureErrorType MyController::reloadCameraSetting();
	CaptureErrorType MyController::reopenCamera();
	CaptureErrorType MyController::resetSystem();
	void MyController::setVimbaCameraListener(AVT::VmbAPI::Examples::VimbaCameraListener* vimbaCameraListener);
	void MyController::setVimbaCameraListenerHolder(IVimbaCameraListenerHolder* holder);
	//// DIS Camera 特有功能
	//void MyController::setAutoFocus(boolean isAuto);
	//void MyController::focusOnce();
	//int MyController::getFocus();
	//void MyController::setFocus(UINT distance);
	void MyController::setImageSize(int width, int height);
	//void MyController::setAutoSensorGainShutter(boolean isAuto);
	//void MyController::exposureCap();
	//void MyController::setExposure(double exposure_time_ms);
	//void MyController::showImageSizeList();
	//void MyController::getGain();
	//void MyController::inquireGain(int type, int value);
	//void MyController::setGainFactor(int type, int value);
	//void MyController::setAutoFocusArea(int x, int y, int w, int h);
	void MyController::setROI(int x, int y, int width, int height);
	//CaptureErrorType MyController::readFocusSpec(UINT& minFocus, UINT& maxFocus);
	//bool MyController::isSetFocusDone();
	void MyController::setFlip(bool vertical_flip, bool horizontal_flip);
	bool MyController::captureCanChangeFocus();
	VimbaCamCapturer* MyController::checkIsVimbaCamera();
	void MyController::setReportDataExt(string type);
	PMS1_ImageSaveReporter* MyController::getImageSaver(){ return m_saver; };
	// commController
	void MyController::setCommController(ICommController* sender);
	//數據分析
	void MyController::initAnalysis();
	void MyController::writeOutAnalysis();
	//設定顯示preview
	void MyController::setupPreview(bool b_show_preview, bool b_send_preview);
	void MyController::ignoreSomeCloseProcedure();

	CaptureErrorType ensureResetVimba();

	bool isCameraBusy();
	void setCameraBusy(bool b);

	void onSuspend();
	void onResume();

	string getCameraId();
protected:
	virtual void setAutoStopCapture(boolean b) override;
	virtual void installCamera() override;
	virtual void installAlgorithm() override;
	virtual IReceiver* getAlgorithmReceiver() override;
private:
	string class_name;
	bool b_camera_busy = false;
	MyReporter* m_reporter = NULL;
	BufferedReceiver* m_bufferedReceiver = NULL;

	PMS1_ImageSaveReporter* m_saver;

	PMS1_CameraPreviewer* previewer = NULL;

	VimbaCamCapturer* vimbaCapture = NULL;
	
	IVimbaCameraListenerHolder* m_holder = NULL;
};
#endif // end of MY_CONTROLLER_H_
