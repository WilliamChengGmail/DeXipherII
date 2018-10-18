#include "GeneralCamController.h"
#include "ICapturerFactory.h"
#include "AlgorithmFactory.h"
#include "FileReadUtils.h"
#include <chrono>

GeneralCamController::GeneralCamController()
{
	LOG_TRACE(m_class_name, "Constructor");
}

GeneralCamController::~GeneralCamController()
{
	if (m_cp->algo_enable){
		if (m_algorithm){
			delete m_algorithm;
			m_algorithm = NULL;
		}
	}

	//MyController會較FlowController為先解構
	clearICapturer(this->iCapturer);
	LOG_TRACE(m_class_name, "Destroyed");
}

ICapturer* GeneralCamController::getCapturer()
{
	return iCapturer;
}

int GeneralCamController::initCamera(FlowControlConfig* cp){
	this->iCapturer = ICapturerFactory::createInstance(cp->captureCameraType);
	if (this->iCapturer == NULL)
		return OpenFail;
	this->iCapturer->setCameraSettingFolder(cp->camera_setting_folder);
	return this->iCapturer->openCamera(0);
}

void GeneralCamController::clearICapturer(ICapturer*& capt){
	if (capt != NULL){
		capt->closeCamera();
		delete capt;
		capt = NULL;
	}
}

void GeneralCamController::setFileCapturer(ICapturer* capt)
{
	clearICapturer(this->iCapturer);

	this->iCapturer = capt;
}

void GeneralCamController::setPipelineHeadReceiver(IReceiver* receiver)
{
	//如果這邊有另一個session控制元件的話
	//就應該改成 ICapturer -> session controller -> receiver
	this->iCapturer->setReceiver(receiver);
}

IReceiver* GeneralCamController::getPipelineHeadReceiver()
{
	//如果這邊有另一個session控制元件的話
	//就應該改成 ICapturer -> session controller -> receiver
	return iCapturer->getReceiver();
}

void GeneralCamController::reinitAlgoAndSetReceiver(string algoStr, IReceiver* receiver){
	LOG_TRACE(m_class_name, "reinit algo to %s", algoStr.c_str());
	if (m_algorithm){
		delete m_algorithm;
		m_algorithm = NULL;
	}
	m_algorithm = AlgorithmFactory::createInstance(algoStr);
	if (m_algorithm == NULL){
		LOG_TRACE(m_class_name, "Not support algorithm: %s", algoStr.c_str());
		return;
	}

	m_algorithm->setReceiver(receiver);
	LOG_TRACE(m_class_name, "%s -> %s", m_algorithm->getName().c_str(), receiver->getName().c_str());
}

CaptureErrorType GeneralCamController::changeAlgoAndReconnect(string algoStr) {
	LOG_TRACE(m_class_name, "changeAlgo to %s", algoStr.c_str());

	waitForAlgorithm();

	IReceiver* new_algorithm_instance = AlgorithmFactory::createInstance(algoStr);
	if (new_algorithm_instance == NULL){
		LOG_TRACE(m_class_name, "Not support algorithm: %s", algoStr.c_str());
		return BadParameter;
	}

	INode* previousAlgorithm = m_algorithm;
	INode* previous = NULL;
	INode* next = NULL;
	if (previousAlgorithm != NULL){
		previous = previousAlgorithm->getPrevious();
		next = previousAlgorithm->getNext();
	}

	//make sure no one will call this algorithm
	previous->setNext(NULL);

	if (m_algorithm){
		delete m_algorithm;
		m_algorithm = NULL;
	}

	m_algorithm = new_algorithm_instance;

	if (previous != NULL){
		previous->setNextAndRememberAsPrevious(m_algorithm);
		LOG_TRACE(m_class_name, "%s -> %s", previous->getName().c_str(), m_algorithm->getName().c_str());
	}
	if (next != NULL){
		m_algorithm->setNext(next);
		LOG_TRACE(m_class_name, "%s -> %s", m_algorithm->getName().c_str(), next->getName().c_str());
	}
	return Success;
}

void GeneralCamController::waitForAlgorithm(){

	chrono::steady_clock::time_point startTime = chrono::steady_clock::now();
	// wait for onStop
	while (m_algorithm->b_in_use){
		LOG_TRACE(m_class_name, "algorithm in use, wait for stop!");
		Sleep(50);
		UINT64 elapsedTime = chrono::duration_cast<chrono::milliseconds>(chrono::steady_clock::now() - startTime).count();
		if (elapsedTime >= 2000){
			LOG_ERROR(m_class_name, "wait for algorithm timeout!");
			break;
		}
	}
}

IReceiver* GeneralCamController::getAlgorithmHead()
{
	return m_algorithm;
}

int GeneralCamController::init(FlowControlConfig* cp)
{
	m_cp = cp;

	int ret;
	if (cp->algo_enable){
		IReceiver* algorithmReceiver = getAlgorithmReceiver();
		reinitAlgoAndSetReceiver(cp->algorithm_class_name, algorithmReceiver);
	}

	if (Type_ImageCapturer == cp->getCapturerType()) {
		if (this->iCapturer != NULL && this->iCapturer->getName().compare("FileReader") == 0){
			clearICapturer(this->iCapturer);
		}
		if (this->iCapturer == NULL){
			ret = initCamera(cp);
			if (ret){
				LOG_ERROR(m_class_name, "Init camera failed!");
				return ret;
			}
		}
		else{
			LOG_TRACE(m_class_name, "ICapturer is not NULL!");
		}
	}

	LOG_TRACE(m_class_name, "init completed");
	ret = FlowController::init(cp);
	return ret;
}

void GeneralCamController::startPreview(int idxOfCamera)
{
	ICapturer* iCapturer = getCapturer();
	iCapturer->preview(idxOfCamera);
}

void GeneralCamController::stopPreview()
{
	ICapturer* iCapturer = getCapturer();
	iCapturer->stopPreview();
}

CaptureErrorType GeneralCamController::openCamera()
{
	ICapturer* iCapturer = getCapturer();
	return iCapturer->openCamera(0);
}

CaptureErrorType GeneralCamController::closeCamera()
{
	ICapturer* iCapturer = getCapturer();
	return iCapturer->closeCamera();
}

void GeneralCamController::setImageType(string str){
	if (FileReader* fileReader = dynamic_cast<FileReader*>(iCapturer)){
		fileReader->setImageType(str);
		LOG_TRACE(m_class_name, "Set to ImageType %s", str.c_str());
	}
	else {
		LOG_TRACE(m_class_name, "iCapturer is not FileReader! Cannot set image type!");
	}
}

void GeneralCamController::startNonStopCapture(){
	iCapturer->startNonStopMode();
}

void GeneralCamController::stopNonStopCapture(){
	iCapturer->stopNonStopMode();
}


void GeneralCamController::processFolder(string target)
{
	FileReadUtils::readFolderProcess(this, m_cp->folderPath, m_class_name, target);//file mode
}

void GeneralCamController::processFolderSingleImg(string target_folder, string target_img)
{
	FileReadUtils::readFolderSingleImgProcess(this, m_cp->folderPath, m_class_name, target_folder, target_img);//file mode
}

