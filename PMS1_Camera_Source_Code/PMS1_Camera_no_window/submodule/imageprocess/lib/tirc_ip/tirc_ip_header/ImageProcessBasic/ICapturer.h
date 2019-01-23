#ifndef __ICAPTURE_H_
#define __ICAPTURE_H_

#include <Windows.h>
#include "IReceiver.h"
#include "INode.h"

enum ImageChannel{
	Binary = 0,
	Color
};

typedef enum _CaptureErrorType
{
	Success = 0,
	OpenFail = 1,
	CaptureFail = 2,
	BadParameter = 3,
	CloseFail = 4,
	WrongAlgorithmTypeError = 5,
	FatalError = 6,
	WrongCameraTypeError = 7,
	CreateFolderFail = 8,
	CameraBusy = 9

} CaptureErrorType;

class ICapturer: public INode {
protected:
	int camera_shoot_num = 0;
	ImageChannel m_output_channel = Binary;
	std::string m_setting_folder;
	int m_width_max = 0;
	int m_height_max = 0;
	IReceiver* m_receiver = NULL;
public:
	virtual CaptureErrorType openCamera(int cameraNumber){ return Success; };
	virtual CaptureErrorType closeCamera(){ return Success; };
	virtual void preview(int cameraIdx){};
	virtual void stopPreview(){};
	virtual void startNonStopMode(){};
	virtual void stopNonStopMode(){};
	virtual CaptureErrorType startFrameCapture(int num) = 0;
	virtual void stopFrameCapture() = 0;
	virtual bool isCameraOpend() = 0;
	virtual void setImageSubFolder(std::string folderPath) = 0;
	
	virtual void setReceiver(INode* receiver) {
		this->setNextAndRememberAsPrevious(receiver);
	};

	virtual IReceiver* getReceiver(){ return m_receiver; }
	virtual void onSetNext(INode* next){
		if (next != NULL)
			m_receiver = dynamic_cast<IReceiver*>(next);
		else
			m_receiver = NULL;
	}

	virtual ~ICapturer(){};
	virtual void setImageChannel(ImageChannel channel){ m_output_channel = channel; }; //影像擷取後，往下傳的格式
	virtual ImageChannel getImageChannel(){ return m_output_channel; };
	virtual void setROI(int x, int y, int width, int height){}; // optional method
	virtual bool canChangeFocus(){ return false; }; // optional method
	virtual void cameraShootCmd(int num){ camera_shoot_num = num; };
	virtual int getCameraShootNum(){ return camera_shoot_num; };
	virtual void setCameraSettingFolder(std::string setting_folder){ m_setting_folder = setting_folder; };
	virtual int getWidthMax(){ return m_width_max; };
	virtual int getHeightMax(){ return m_height_max; };
	virtual void setImageSize(int w, int h){}
	virtual void setFlip(boolean vertical_flip, boolean horizontal_flip){}

	static std::string errorCodeToString(CaptureErrorType type){
		switch (type){
		case Success:
			return "Success";
		case OpenFail:
			return "OpenFail";
		case CaptureFail:
			return "CaptureFail";
		case BadParameter:
			return "BadParameter";
		case CloseFail:
			return "CloseFail";
		case WrongAlgorithmTypeError:
			return "WrongAlgorithmTypeError";
		case FatalError:
			return "FatalError";
		case WrongCameraTypeError:
			return "WrongCameraTypeError";
		case CreateFolderFail:
			return "CreateFolderFail";
		case CameraBusy:
			return "CameraBusy";
		}
		return "Unknown";
	}

	//virtual void onSuspend(){};
	//virtual void onResume(){};
};
#endif //__ICAPTURE_H_