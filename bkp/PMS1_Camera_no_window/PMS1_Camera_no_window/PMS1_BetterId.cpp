#include "PMS1_BetterId.h"
#include "CommandBuilder.h"
#include "UIManager.h"
#include "BetterId.h"
#include "Picode7.h"

xImgProcessInfo_t v6_info;
xImgProcessInfo_t v7_info;

xImgProcessInfo_t* in_effect_info;

PMS1_BetterId::PMS1_BetterId()
{
	m_class_name = "PMS1_BetterId";
	LOG_TRACE(m_class_name, "Constructor");	
}

PMS1_BetterId::~PMS1_BetterId()
{
	m_whiteImg.release();
	m_fluImg.release();
	LOG_TRACE(m_class_name, "Destroyed");
}

int PMS1_BetterId::initial(int iImgWidth, int iImgHeight){
	//eRetCode_t ret = MicroBarcodeRecog_Initial(1038, 1388);
	eRetCode_t ret = MicroBarcodeRecog_Initial(iImgWidth, iImgHeight);
	LOG_DEBUG(m_class_name, "MicroBarcodeRecog_Initial param: %d, %d ret: %d", iImgWidth, iImgHeight, ret);
	return ret;
}

int PMS1_BetterId::release(){
	eRetCode_t ret = MicroBarcodeRecog_Release();
	LOG_DEBUG(m_class_name, "MicroBarcodeRecog_Release ret: %d", ret);
	return ret;
}

void PMS1_BetterId::onStart()
{
	IReceiver::onStart();
	LOG_TRACE(m_class_name, "OnStart");
	if (m_receiver)
		m_receiver->onStart();
}

void PMS1_BetterId::onStop()
{
	LOG_TRACE(m_class_name, "onStop");
	if (m_receiver)
		m_receiver->onStop();
	IReceiver::onStop();
}

void PMS1_BetterId::setPictureFlag(int flag){
	this->flag = flag;
}

// [parameter]	isCountMode		: [0]-> 檢測模式, [1]-> 計數模式
// [parameter]	isCheckFloArea	: [0]-> 忽略中間螢光區域瑕疵. [1]->檢測中間螢光區域瑕疵
// [parameter]	isFineDet		: [0]-> 不使用二次定位. [1]->使用二次定位
// [parameter]	detRadius		: [BMB1]->27, 可調整此參數因應
// [parameter]	detRadiusRatio	: [BMB1]-> 建議值為 0.9 - 0.95
void PMS1_BetterId::setFastIdParams(unsigned char isCountMode, unsigned char isCheckFloArea, unsigned char isFineDet, int detRadius, float detRadiusRatio){
	this->isCountMode = isCountMode;
	this->isCheckFloArea = isCheckFloArea;
	this->isFineDet = isFineDet;
	this->detRadius = detRadius;
	this->detRadiusRatio = detRadiusRatio;
}

void PMS1_BetterId::setImageBits(int bits){
	this->bits = bits;
	LOG_DEBUG(m_class_name, "setImageBits:%d", bits);
}

//void PMS1_BetterId::eAvgBackgroundValue(xImgProcessInfo_t *xImgInfo, void *pvFluoImg, int imgDepth, float *fAvgFluoBkValue){
	// [parameter]	isCountMode		: [0]-> 檢測模式, [1]-> 計數模式
	// [parameter]	isCheckFloArea	: [0]-> 忽略中間螢光區域瑕疵. [1]->檢測中間螢光區域瑕疵
	// [parameter]	isFineDet		: [0]-> 不使用二次定位. [1]->使用二次定位
	// [parameter]	detRadius		: [BMB1]->27, 可調整此參數因應
	// [parameter]	detRadiusRatio	: [BMB1]-> 建議值為 0.9 - 0.95
	//eRetCode_t DLLDIR eFastId(xImgProcessInfo_t *xImgInfo, unsigned char isCountMode, unsigned char isCheckFloArea, unsigned char isFineDet, int detRadius, float detRadiusRatio);

	////////////////////////////////////////////////////////////////////////////
	//eRetCode_t DLLDIR eFluorescenceValue(xImgProcessInfo_t *xImgInfo, int llIndex);

	////////////////////////////////////////////////////////////////////////////
	//eRetCode_t DLLDIR eAvgBackgroundValue(xImgProcessInfo_t *xImgInfo, void *pvFluoImg, int imgDepth, float *fAvgFluoBkValue);

	////////////////////////////////////////////////////////////////////////////
	//// get 200 fluorescence data
	//eRetCode_t DLLDIR MicroBarcodeRecog_GetFluorescenceAry(xImgProcessInfo_t *xImgInfo, int iBeadNo, int *iFluorescenceValueArray);
//}

void PMS1_BetterId::setMode(int engine){
	this->m_engine = (BetterIdEngine)engine;
	if (m_engine == Both || m_engine == V6)
		in_effect_info = &v6_info;
	else
		in_effect_info = &v7_info;
}

void PMS1_BetterId::imgInput(cv::Mat* img, std::string* metadata)
{
	if (!CommandBuilder::hasCommand(metadata, CameraShoot)) {
		LOG_DEBUG(m_class_name, "imgInput wh %d, %d (channel:%d) type:%d", img->cols, img->rows, img->channels(), img->type());
		m_displayImg.release();

		if (flag == 0)
			doWhiteRecog(img, metadata);
		else
			doFluRecog(img, metadata);
		
		showDebugImg(img);
	}
	if (m_receiver)
		m_receiver->imgInput(img, metadata);
}

void PMS1_BetterId::sendResult(){
	// upload result to java
	stringstream ss;
	for (int i = 0; i < in_effect_info->lNumOfBeads; i++){
		ss << in_effect_info->pxBeadAry[i].lId << ",";
		ss << in_effect_info->pxBeadAry[i].lCx << ",";
		ss << in_effect_info->pxBeadAry[i].lCy << ",";
		ss << in_effect_info->pxBeadAry[i].lAng << ",";
		ss << in_effect_info->pxBeadAry[i].lSumFluorescence[0] << ",";
		ss << in_effect_info->pxBeadAry[i].lSumFluorescence[1] << ",";
		ss << in_effect_info->pxBeadAry[i].lSumFluorescence[2] << ",";
		ss << in_effect_info->pxBeadAry[i].lSumFluorescence[3] << ",";
	}
	string retStr = ss.str();
	ss.clear();
	ss.str("");
	//LOG_TRACE(m_class_name, "%s", retStr.c_str());
	m_commController->outputResult("CAMERA.queryBetterIdResult", retStr); //因為LOG系統設計最長只有512所以不會完全顯示出來
}

void PMS1_BetterId::showAlgoView(bool b)
{
	b_show_debug_image = b;
	if (!b_show_debug_image){
		UIManager::getInstance()->closeWindow(m_window_name);
		UIManager::getInstance()->closeWindow(m_window_name_white);
		UIManager::getInstance()->closeWindow(m_window_name_flu);
	}
}

//private method
void PMS1_BetterId::doWhiteRecog(cv::Mat* img, std::string* metadata){
	img->copyTo(m_whiteImg);

	bool b_do_v6 = false;
	bool b_do_v7 = false;
	v6_info.lNumOfBeads = 0;
	v7_info.lNumOfBeads = 0;
	chooseV6V7(b_do_v6, b_do_v7);

	if (b_do_v6)
		doV6WhiteRecog();

	if (b_do_v7)
		doV7WhiteRecog();

	if (b_do_v6){
		in_effect_info = &v6_info;
	} else {
		in_effect_info = &v7_info;
	}

	if (b_need_save_image){
		string fileFullPath;
		string saveImageName;
		CommandBuilder::getSingleStringData(SaveImageName, *metadata, saveImageName);
		if (m_saver->isCaptureFolderSet()){
			fileFullPath = m_saver->saveImage(&saveImageName, &m_whiteImg);
		}
		m_commController->outputResult("CAMERA.doWhiteRecog", v6_info.lNumOfBeads, v7_info.lNumOfBeads, fileFullPath);
	} else {
		//回傳lNumofBeads
		m_commController->outputResult("CAMERA.doWhiteRecog", v6_info.lNumOfBeads, v7_info.lNumOfBeads);
	}

	showWhiteImg();

	m_whiteImg.release();
}

void PMS1_BetterId::doFluRecog(cv::Mat* img, std::string* metadata){
	img->copyTo(m_fluImg);
	//m_fluImg.convertTo(m_fluImg, CV_8UC1, 20);

	LOG_DEBUG(m_class_name, "doFluRecog %d, bits:%d, %d", (flag - 1), this->bits, b_need_save_image);

	in_effect_info->lImgSzDepth = this->bits;
	in_effect_info->pvImg = m_fluImg.data;
	int ret = eFluorescenceValue(in_effect_info, flag - 1);
	for (int i = 0; i < in_effect_info->lNumOfBeads; i++){
		LOG_DEBUG(m_class_name, "%d, %d, %d, %d, %d, %d", in_effect_info->pxBeadAry[i].lCx, in_effect_info->pxBeadAry[i].lCy,
			in_effect_info->pxBeadAry[i].lSumFluorescence[0], in_effect_info->pxBeadAry[i].lSumFluorescence[1], in_effect_info->pxBeadAry[i].lSumFluorescence[2], in_effect_info->pxBeadAry[i].lSumFluorescence[3]);
	}

	//float outputFAvgBackgroundValue;
	//ret = eAvgBackgroundValue(&imgInfo, m_fluImg.data, 8, &outputFAvgBackgroundValue);
	//LOG_TRACE(m_class_name, "outputFAvgBackgroundValue %f lNumOfBeads %d", outputFAvgBackgroundValue, imgInfo.lNumOfBeads);

	if (b_need_save_image){
		string fileFullPath;
		string saveImageName;
		CommandBuilder::getSingleStringData(SaveImageName, *metadata, saveImageName);
		if (m_saver && m_saver->isCaptureFolderSet()){
			fileFullPath = m_saver->saveImage(&saveImageName, &m_fluImg);
		}
		m_commController->outputResult("CAMERA.doFluRecog", fileFullPath);
	} else {
		m_commController->responseWithErrCode("CAMERA.doFluRecog", ret);
	}

	showFluImg();

	m_fluImg.release();
}

void PMS1_BetterId::chooseV6V7(bool& b_do_v6, bool& b_do_v7){
	switch (m_engine){
	case Both:
		b_do_v6 = true;
		b_do_v7 = true;
		break;
	case V6:
		b_do_v6 = true;
		break;
	case V7:
		b_do_v7 = true;
		break;
	}
}

void PMS1_BetterId::doV6WhiteRecog(){
	v6_info = {};
	v6_info.lImgSzX = m_whiteImg.cols;
	v6_info.lImgSzY = m_whiteImg.rows;
	v6_info.lImgSzDepth = this->bits;
	v6_info.pvImg = m_whiteImg.data;
	v6_info.lEnhance = 0;
	v6_info.lNumOfBeads = 0;
	v6_info.lSize = sizeof(v6_info);
	LOG_DEBUG(m_class_name, "imgInfo.lSize %d", v6_info.lSize);

	LOG_DEBUG(m_class_name, "doWhiteRecog %d, %d, %d, %d, %f, bits:%d, %d", isCountMode, isCheckFloArea, isFineDet, detRadius, detRadiusRatio, bits, b_need_save_image);
	eRetCode_t ret = eFastId(&v6_info, isCountMode, isCheckFloArea, isFineDet, detRadius, detRadiusRatio);
	LOG_DEBUG(m_class_name, "v6 ret:%d lNumOfBeads %d", ret, v6_info.lNumOfBeads);
	for (int i = 0; i < v6_info.lNumOfBeads; i++){
		LOG_DEBUG(m_class_name, "%d, %d, %d, %d, %d, %d", v6_info.pxBeadAry[i].lCx, v6_info.pxBeadAry[i].lCy,
			v6_info.pxBeadAry[i].lSumFluorescence[0], v6_info.pxBeadAry[i].lSumFluorescence[1], v6_info.pxBeadAry[i].lSumFluorescence[2], v6_info.pxBeadAry[i].lSumFluorescence[3]);
	}
}

void PMS1_BetterId::doV7WhiteRecog(){
	if (m_whiteImg.type() != 0){
		// v7
		v7_info = {}; // 此種reset方式不會更改記憶體位址
		v7_info.lImgSzX = m_whiteImg.cols;
		v7_info.lImgSzY = m_whiteImg.rows;
		v7_info.lImgSzDepth = this->bits;
		v7_info.pvImg = m_whiteImg.data;
		v7_info.lEnhance = 0;
		v7_info.lNumOfBeads = 0;
		v7_info.lSize = sizeof(v7_info);
		LOG_DEBUG(m_class_name, "start to do v7");
		eRetCode_t ret2 = Picode7::eFastId_V7(&v7_info);
		LOG_DEBUG(m_class_name, "v7 ret:%d lNumOfBeads %d", ret2, v7_info.lNumOfBeads);
		// end of v7
	} else {
		LOG_ERROR(m_class_name, "v7 does not support this type of image! cv_type:%d", m_whiteImg.type());
	}
}

void PMS1_BetterId::showWhiteImg(){
	if (b_show_debug_image){
		int display_width = m_whiteImg.cols / 2;
		int display_height = m_whiteImg.rows / 2;
		resize(m_whiteImg, m_whiteImg, Size(display_width, display_height), 0, 0, INTER_LINEAR);
		UIManager::getInstance()->showImg(&m_whiteImg, m_window_name_white);
	}
}

void PMS1_BetterId::showFluImg(){
	if (b_show_debug_image){
		int display_width = m_fluImg.cols / 2;
		int display_height = m_fluImg.rows / 2;
		resize(m_fluImg, m_fluImg, Size(display_width, display_height), 0, 0, INTER_LINEAR);
		UIManager::getInstance()->showImg(&m_fluImg, m_window_name_flu);
	}
}

void PMS1_BetterId::showDebugImg(Mat* img){
	if (b_show_debug_image){
		cvtColor(*img, m_displayImg, COLOR_GRAY2RGB);
		int display_width = img->cols / 4;
		int display_height = img->rows / 4;
		resize(m_displayImg, m_displayImg, Size(display_width, display_height), 0, 0, INTER_LINEAR);
		line(m_displayImg, Point(display_width / 2, 0), Point(display_width / 2, display_height), Scalar(0, 255, 0));
		line(m_displayImg, Point(0, display_height / 2), Point(display_width, display_height / 2), Scalar(0, 255, 0));
		UIManager::getInstance()->showImg(&m_displayImg, m_window_name);
	}
}
