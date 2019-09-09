#include "PMS1_WellCenterDet.h"
#include "CommandBuilder.h"
#include "UIManager.h"
#include "WellCenterDet.h"

PMS1_WellCenterDet::PMS1_WellCenterDet()
{
	m_class_name = "PMS1_WellCenterDet";
	LOG_TRACE(m_class_name, "Constructor");
}

PMS1_WellCenterDet::~PMS1_WellCenterDet()
{
	m_processImg.release();
	LOG_TRACE(m_class_name, "Destroyed");
}

int PMS1_WellCenterDet::initial(int iImgWidth, int iImgHeight, int iImgBit, int iWellDiameter_Micrometer, float fImage_MicrometerPerPixel, float fMotor_MicrometerPerStep){
	//eRetCode_t ret = WellCenterDet_Initial(1038, 1388, 8, 6000, 1.058820f, 0.312500f);
	eRetCode_t ret = WellCenterDet_Initial(iImgWidth, iImgHeight, iImgBit, iWellDiameter_Micrometer, fImage_MicrometerPerPixel, fMotor_MicrometerPerStep);
	LOG_TRACE(m_class_name, "WellCenterDet_Initial param: %d, %d, %d, %d, %f, %f ret:%d", iImgWidth, iImgHeight, iImgBit, iWellDiameter_Micrometer, fImage_MicrometerPerPixel, fMotor_MicrometerPerStep, ret);
	return ret;
}

int PMS1_WellCenterDet::release(){
	eRetCode_t  ret = WellCenterDet_Release();
	LOG_TRACE(m_class_name, "WellCenterDet_Release %d", ret);
	return ret;
}

int PMS1_WellCenterDet::setInitialCenterPos(int iCenterMotorPosX, int iCenterMotorPosY){
	//WellCenterDet_SetInitialCenterPos(0, 0);
	eRetCode_t ret = WellCenterDet_SetInitialCenterPos(iCenterMotorPosX, iCenterMotorPosY);
	LOG_TRACE(m_class_name, "WellCenterDet_SetInitialCenterPos param: %d, %d ret:%d", iCenterMotorPosX, iCenterMotorPosY, ret);
	return ret;
}

void PMS1_WellCenterDet::onStart()
{
	IReceiver::onStart();
	LOG_TRACE(m_class_name, "OnStart");
	m_receiver->onStart();
}

void PMS1_WellCenterDet::setMotorPosition(int iSequenceNum, int iCurMotorPosX, int iCurMotorPosY, bool b_need_save){
	LOG_TRACE(m_class_name, "WellCenterDet_SetSequenceInput param: %d, %d %d %d", iSequenceNum, iCurMotorPosX, iCurMotorPosY, b_need_save);
	this->iSequenceNum = iSequenceNum;
	this->iCurMotorPosX = iCurMotorPosX;
	this->iCurMotorPosY = iCurMotorPosY;
	this->b_need_save = b_need_save;
}

int PMS1_WellCenterDet::outputWellCenterOffset(float& offsetX, float& offsetY){
	return WellCenterDet_OutputWellCenterOffset(&offsetX, &offsetY);
}

void PMS1_WellCenterDet::onStop()
{
	LOG_TRACE(m_class_name, "onStop");
	m_receiver->onStop();
	IReceiver::onStop();
}

void PMS1_WellCenterDet::imgInput(cv::Mat* img, std::string* metadata)
{
	if (m_imageShareWriter != NULL && m_imageShareWriter->isInit())
		m_imageShareWriter->writeImage(*img);
	LOG_TRACE(m_class_name, "imgInput (channel:%d) type:%d", img->channels(), img->type());
	if (!CommandBuilder::hasCommand(metadata, CameraShoot)) {
		m_processImg.release();
		m_displayImg.release();

		img->copyTo(m_processImg);

		int ret = WellCenterDet_SetSequenceInput(m_processImg.data, this->iSequenceNum, this->iCurMotorPosX, this->iCurMotorPosY);
		if (b_need_save){
			string fileFullPath;
			string saveImageName;
			CommandBuilder::getSingleStringData(SaveImageName, *metadata, saveImageName);
			if (m_saver && m_saver->isCaptureFolderSet()){
				fileFullPath = m_saver->saveImage(&saveImageName, &m_processImg);
			}
			m_commController->outputResultWithDLLErrorCode("CAMERA.setSequenceInput", ret, fileFullPath);
		}
		else {
			m_commController->responseWithErrCode("CAMERA.setSequenceInput", ret);
		}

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

void PMS1_WellCenterDet::showAlgoView(bool b)
{
	b_show_debug_image = b;
	if (!b_show_debug_image){
		UIManager::getInstance()->closeWindow(m_window_name);
	}
}
