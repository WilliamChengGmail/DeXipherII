#ifndef _GENERAL_CAM_CONTROLLER_H_
#define _GENERAL_CAM_CONTROLLER_H_
#include "FlowController.h"

using namespace std;

class GeneralCamController: public FlowController {
public:
	GeneralCamController();
	~GeneralCamController();

	virtual ICapturer* getCapturer() override;

	void reinitAlgoAndSetReceiver(string algoStr, IReceiver* receiver);
	CaptureErrorType changeAlgoAndReconnect(string algoStr);
	int init(FlowControlConfig* cp);
	CaptureErrorType openCamera();
	CaptureErrorType closeCamera();
	void startPreview(int idxOfCamera);
	void stopPreview();
	void startNonStopCapture();
	void stopNonStopCapture();
	void processFolder(string target);
	void processFolderSingleImg(string target_folder, string target_img);
	void setImageType(string type);
	IReceiver* getAlgorithm(){ return getAlgorithmHead(); }
	void waitForAlgorithm();
protected:
	ICapturer* iCapturer = NULL;
	IReceiver* m_algorithm = NULL;

	int initCamera(FlowControlConfig* cp);
	void clearICapturer(ICapturer*& capt);
	virtual void setPipelineHeadReceiver(IReceiver* receiver) override;
	virtual IReceiver* getPipelineHeadReceiver() override;
	virtual void setFileCapturer(ICapturer* iCapturer) override;
	virtual IReceiver* getAlgorithmHead() override;
	virtual void installCamera() = 0;
	virtual void installAlgorithm() = 0;
	virtual IReceiver* getAlgorithmReceiver() = 0;
private:
	string m_class_name = "GeneralCamController";
};
#endif // _GENERAL_CAM_CONTROLLER_H_