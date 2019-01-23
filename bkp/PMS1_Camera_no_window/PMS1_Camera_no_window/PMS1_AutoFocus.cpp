#include "PMS1_AutoFocus.h"
#include "CommandBuilder.h"
#include "UIManager.h"
#include "AutoFocusProc.h"

PMS1_AutoFocus::PMS1_AutoFocus()
{
	m_class_name = "PMS1_AutoFocus";
	LOG_TRACE(m_class_name, "Constructor");
}

PMS1_AutoFocus::~PMS1_AutoFocus()
{
	m_processImg.release();
	LOG_TRACE(m_class_name, "Destroyed");
}

int PMS1_AutoFocus::initial(int iImgWidth, int iImgHeight, int iImgBits, int iMotorZBasePos, int iRelativeStartPos, int iRelativeEndPos, int iMotorMinMoveStep){
	//int ret = AutoFocusProc_Initial(1038, 1388, 8, 37809, -1200, 1200, 1);
	int ret = AutoFocusProc_Initial(iImgWidth, iImgHeight, iImgBits, iMotorZBasePos, iRelativeStartPos, iRelativeEndPos, iMotorMinMoveStep);
	LOG_DEBUG(m_class_name, "AutoFocusProc_Initial param: %d, %d, %d, %d, %d, %d, %d ret: %d", iImgWidth, iImgHeight, iImgBits, iMotorZBasePos, iRelativeStartPos, iRelativeEndPos, iMotorMinMoveStep, ret);
	return ret;
}

int PMS1_AutoFocus::release(){
	int ret = AutoFocusProc_Release();
	LOG_DEBUG(m_class_name, "AutoFocusProc_Release %d", ret);
	return ret;
}

void PMS1_AutoFocus::onStart()
{
	IReceiver::onStart();
	LOG_TRACE(m_class_name, "OnStart");
	m_receiver->onStart();
}

void PMS1_AutoFocus::onStop()
{
	LOG_TRACE(m_class_name, "onStop");
	m_receiver->onStop();
	IReceiver::onStop();
}

int PMS1_AutoFocus::getNextMotorZPos(int& iNextMotorPos){
	int iErrorCode = AutoFocusProc_GetNextMotorZPos(&iNextMotorPos);
	LOG_TRACE(m_class_name, "iNextMotorPos %d", iNextMotorPos);
	return iErrorCode;
}

void PMS1_AutoFocus::setCurrMotorZPos(int  pos){
	currMotorZPos = pos;
}

void PMS1_AutoFocus::imgInput(cv::Mat* img, std::string* metadata)
{
	if (m_imageShareWriter != NULL && m_imageShareWriter->isInit())
		m_imageShareWriter->writeImage(*img);
	//LOG_TRACE(m_class_name, "imgInput (channel:%d) type:%d", img->channels(), img->type());
	if (!CommandBuilder::hasCommand(metadata, CameraShoot)) {
		m_processImg.release();
		m_displayImg.release();

		img->copyTo(m_processImg);

		stringstream ss;

		int iErrorCode;
		int iAFProcStatus = 0;
		iErrorCode = AutoFocusProc_SetInputImage(m_processImg.data, currMotorZPos, &iAFProcStatus);
		LOG_TRACE(m_class_name,  "iAFProcStatus %d", iAFProcStatus);
		ss << iAFProcStatus;

		if (iAFProcStatus == 1){
			int iFocusStatus, iFocusMotorZPos;
			iErrorCode = AutoFocusProc_GetFocusStatus(&iFocusStatus, &iFocusMotorZPos);
			LOG_INFO(m_class_name, "iFocusStatus %d, iFocusMotorZPos %d", iFocusStatus, iFocusMotorZPos);
			ss << "," << iFocusStatus << "," << iFocusMotorZPos;
		}
	
		string outputStr = ss.str(); 
		if (m_commController)
			m_commController->outputResult("CAMERA.doAutoFocus", outputStr);
		ss.clear();
		ss.str("");
	

		if (b_show_debug_image){
			cvtColor(*img, m_displayImg, COLOR_GRAY2RGB);
			int display_width = img->cols / 4;
			int display_height = img->rows / 4;
			resize(m_displayImg, m_displayImg, Size(display_width, display_height), 0, 0, INTER_LINEAR);
			line(m_displayImg, Point(display_width / 2, 0), Point(display_width / 2, display_height), Scalar(0, 255, 0));
			line(m_displayImg, Point(0, display_height / 2), Point(display_width, display_height / 2), Scalar(0, 255, 0));
			UIManager::getInstance()->showImg(&m_displayImg, m_window_name);
		}
		m_receiver->imgInput(img, metadata);
	} else {
		m_receiver->imgInput(img, metadata);
	}
}

void PMS1_AutoFocus::showAlgoView(bool b)
{
	b_show_debug_image = b;
	if (!b_show_debug_image){
		UIManager::getInstance()->closeWindow(m_window_name);
	}
}
