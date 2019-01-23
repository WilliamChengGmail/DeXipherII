#ifndef FLOW_CONTROLLER_H_
#define FLOW_CONTROLLER_H_
#include <iostream>
#include "log_init.h"
#include "ICapturer.h"
#include "ImageSaver.h"
#include "FileReader.h"
#include "FlowControlConfig.h"
#include "FileReaderController.h"

using namespace std;

class FlowController : public FileReaderController {
public:
	FlowController();
	~FlowController();
	void createSubFolder();
	virtual CaptureErrorType checkPicture(int num) override;
	CaptureErrorType stopFrameCapture();
	virtual void setFileReaderFolder(LPCTSTR folderPath) override;
	virtual void setFileReadersubFolder(LPCTSTR subFolderPath) override;
	virtual void setFileReaderFinishedEvent(HANDLE* workDoneEvent) override;
	virtual void setFileReaderImg(string imgName) override;
	void setCaptureChannel(ImageChannel channel);
protected:
	virtual ICapturer* getCapturer(){ LOG_DEBUG(class_name, "getImageCapturer"); return NULL; };
	virtual void setFileCapturer(ICapturer* iCapturer){};
	virtual void setPipelineHeadReceiver(IReceiver* receiver){};
	virtual IReceiver* getPipelineHeadReceiver() { LOG_DEBUG(class_name, "getReceiver2PipelineHead");  return NULL; };
	virtual IReceiver* getAlgorithmHead(){ LOG_DEBUG(class_name, "getAlgorithm"); return NULL; };
	int init(FlowControlConfig* cp);
	//************************************
	// Method:    setAutoStopCapture
	// FullName:  FlowController::setAutoStopCapture
	// Access:    virtual protected 
	// Returns:   void
	// 註解: 是否在得到辨識結果後自動停止抓圖，通常是設給pipeline的尾端。
	// Parameter: boolean b
	//************************************
	virtual void setAutoStopCapture(boolean b){};
	FlowControlConfig* m_cp;
private:
	void clean();
	string class_name;
	boolean b_init;
	IReceiver* algorithmBuffer = NULL;
	IReceiver* saverBuffer = NULL;	
	ImageSaver* m_imageSaver = NULL;
	IReceiver* m_branchReceiver = NULL;
};
#endif // FLOW_CONTROLLER_H_
