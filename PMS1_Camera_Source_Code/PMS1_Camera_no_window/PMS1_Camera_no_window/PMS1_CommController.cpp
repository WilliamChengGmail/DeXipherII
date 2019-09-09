#include "PMS1_CommController.h"
#include "TimeUtils.h"
#include "PMS1_ZMQ_Codec.h"
#include "PMS1_WellCenterDet.h"
#include "PMS1_BetterId.h"
#include "PMS1_CmdExecutor.h"
#include "PMS1_AutoFocus.h"

CommController::CommController()
{
	LOG_INFO(m_class_name, "Constructor");
}

CommController::~CommController()
{
	if (m_codec_utils)
		delete m_codec_utils;
	LOG_INFO(m_class_name, "Destroyed");
}

void CommController::doRegister(CommType registerCommType){
	LOG_INFO(m_class_name, "================ Register Comm Cmd ===================");
	switch (registerCommType){
	case ZMQ:
		m_codec_utils = new PMS1_ZMQ_Codec(); //這個應該分每個專案不同的類別才對
		CmdExecutor::doRegister("CAMERA.init", &CommController::doInit);
		CmdExecutor::doRegister("CAMERA.shutdown", &CommController::doShutDown);
		CmdExecutor::doRegister("CAMERA.enableShareMemory", &CommController::doEnableShareMemory);
		CmdExecutor::doRegister("CAMERA.disableShareMemory", &CommController::doDisableShareMemory);
		CmdExecutor::doRegister("CAMERA.setCameraShootFolder", &CommController::doSetReportFolderPath, &CommController::onlyCheckMyController);
		CmdExecutor::doRegister("CAMERA.captureTest", &CommController::doCaptureTest, &CommController::mainChecker);
		CmdExecutor::doRegister("CAMERA.getEdgeValue", &CommController::doGetEdgeValue, &CommController::mainChecker);
		CmdExecutor::doRegister("CAMERA.setFocusRegion", &CommController::doSetFocusRegion, &CommController::mainChecker);
		CmdExecutor::doRegister("CAMERA.getImgMax", &CommController::doGetImgMax, &CommController::mainChecker);
		CmdExecutor::doRegister("CAMERA.shoot", &CommController::doShoot, &CommController::mainChecker);
		CmdExecutor::doRegister("CAMERA.setAutoFocusMode", &CommController::doSetAutoFocusMode, &CommController::mainChecker);
		CmdExecutor::doRegister("CAMERA.prepareToSetFeatureValue", &CommController::doPrepareToSetFeatureValue, &CommController::mainChecker);
		CmdExecutor::doRegister("CAMERA.afterSetFeatureValueDone", &CommController::doAfterSetFeatureValueDone, &CommController::mainChecker);
		CmdExecutor::doRegister("CAMERA.setFeatureValue", &CommController::doSetFeatureValue, &CommController::mainChecker);
		CmdExecutor::doRegister("CAMERA.singleSetFeatureValue", &CommController::doSingleSetFeatureValue, &CommController::mainChecker);
		CmdExecutor::doRegister("CAMERA.abortShoot", &CommController::doAbortShoot, &CommController::mainChecker);
		CmdExecutor::doRegister("CAMERA.resetCamera", &CommController::doResetCamera, &CommController::mainChecker);
		CmdExecutor::doRegister("CAMERA.startPreview", &CommController::doStartPreview, &CommController::mainChecker);
		CmdExecutor::doRegister("CAMERA.stopPreview", &CommController::doStopPreview, &CommController::mainChecker);

		CmdExecutor::doRegister("CAMERA.changeAlgo", &CommController::doChangeAlgo, &CommController::mainChecker);
		CmdExecutor::doRegister("CAMERA.startNonStop", &CommController::doStartNonStop, &CommController::mainChecker);
		CmdExecutor::doRegister("CAMERA.stopNonStop", &CommController::doStopNonStop, &CommController::mainChecker);
		CmdExecutor::doRegister("CAMERA.closeAlgoView", &CommController::doCloseAlgoView, &CommController::mainChecker);
		CmdExecutor::doRegister("CAMERA.openAlgoView", &CommController::doOpenAlgoView, &CommController::mainChecker);

		//For PMS1
		CmdExecutor::doRegister("CAMERA.initAutoFocus", &CommController::initAutoFocus, &CommController::mainChecker);
		CmdExecutor::doRegister("CAMERA.exitAutoFocus", &CommController::exitAutoFocus, &CommController::mainChecker);
		CmdExecutor::doRegister("CAMERA.getNextMotorZPos", &CommController::getNextMotorZPos, &CommController::mainChecker);
		CmdExecutor::doRegister("CAMERA.doAutoFocus", &CommController::doAutoFocus, &CommController::mainChecker);

		CmdExecutor::doRegister("CAMERA.initBetterId", &CommController::initBetterId);
		CmdExecutor::doRegister("CAMERA.exitBetterId", &CommController::exitBetterId);
		CmdExecutor::doRegister("CAMERA.setBetterIdMode", &CommController::setBetterIdMode);
		CmdExecutor::doRegister("CAMERA.doWhiteRecog", &CommController::doWhiteRecog);
		CmdExecutor::doRegister("CAMERA.doFluRecog", &CommController::doFluRecog);
		CmdExecutor::doRegister("CAMERA.queryBetterIdResult", &CommController::queryBetterIdResult);

		CmdExecutor::doRegister("CAMERA.initWellCenterDet", &CommController::initWellCenterDet, &CommController::mainChecker);
		CmdExecutor::doRegister("CAMERA.exitWellCenterDet", &CommController::exitWellCenterDet, &CommController::mainChecker);
		CmdExecutor::doRegister("CAMERA.setInitialCenterPos", &CommController::setInitialCenterPos, &CommController::mainChecker);
		CmdExecutor::doRegister("CAMERA.setSequenceInput", &CommController::setSequenceInput, &CommController::mainChecker);
		CmdExecutor::doRegister("CAMERA.outputWellCenterOffset", &CommController::outputWellCenterOffset, &CommController::mainChecker);
		break;
	default:
		LOG_INFO(m_class_name, "Not Support CommType %d", registerCommType);
		break;
	}
	LOG_INFO(m_class_name, "======================================================");
}

void CommController::setController(MyController* myController){
	this->myController = myController;
}

void CommController::setBetterIDController(BetterIDController* betterIDController){
	this->betterIDController = betterIDController;
}

void CommController::setCommDispatcher(ICommDispatcher* sender){
	iSender = sender;
}

ICommDispatcher* CommController::getCommDispatcher(){
	return iSender;
}

void CommController::setInitShutdownListener(InitShutdownListener* listener){
	initShutdownListener = listener;
}

static void destroyThread(void* arg){
	((CommController*)arg)->initShutdownListener->onDestroy();
	exit(0);
}

static void initThread(void* arg){
	((CommController*)arg)->initShutdownListener->onInit();
}

void CommController::onReceive(std::string const& cmd_str){

	std::string cmd_id, cmd_payload;
	m_codec_utils->decodeCmdIdAndPayload(cmd_str, cmd_id, cmd_payload);

	try{
		if (!CmdExecutor::doCheck(cmd_id, cmd_payload, this))
			return;
		b_executing = true;
		CmdExecutor::executeCmd(cmd_id, cmd_payload, this);
		b_executing = false;
	}
	catch (exception& e){
		LOG_ERROR(m_class_name, "execute cmd Exception! err:%s", e.what());
		m_codec_utils->sendCmdIDWithErrorCode(iSender, cmd_id, OpenFail);
	}
	catch (...){
		LOG_ERROR(m_class_name, "execute cmd Exception!");
		m_codec_utils->sendCmdIDWithErrorCode(iSender, cmd_id, OpenFail);
	}
}

bool CommController::mainChecker(std::string const& cmd_id, std::string const& cmd_payload){
	if (myController == NULL){
		LOG_ERROR(m_class_name, "MyController is NULL! Drop message!");
		m_codec_utils->sendCmdIDWithErrorCode(iSender, cmd_id, OpenFail);
		return false;
	} else {
		if (myController->isCameraBusy()){
			LOG_ERROR(m_class_name, "Current camera not open! Return busy signal!");
			m_codec_utils->sendCmdIDWithErrorCode(iSender, cmd_id, CameraBusy);
			return false;
		}
	}

	return true;
}

bool CommController::onlyCheckMyController(std::string const& cmd_id, std::string const& cmd_payload){
	if (myController == NULL){
		LOG_ERROR(m_class_name, "MyController is NULL! Drop message!");
		m_codec_utils->sendCmdIDWithErrorCode(iSender, cmd_id, OpenFail);
		return false;
	}
	return true;
}

void CommController::askForShutdownController(){
	while (b_executing){
		LOG_TRACE(m_class_name, "askForShutdownController -> wait for executing work...");
		Sleep(100);
	}
	this->setController(NULL);
}

void CommController::doShoot(std::string const& cmd_id, std::string const& cmd_payload){
	if (Success != myController->doCameraShoot()){
		LOG_ERROR(m_class_name, "shoot fail!");
		m_codec_utils->sendCmdIDWithErrorCode(iSender, cmd_id, CaptureFail);
	}
}

void CommController::doAbortShoot(std::string const& cmd_id, std::string const& cmd_payload){
	bool need_return = m_codec_utils->checkNeedReturn(cmd_payload);
	CaptureErrorType ret = myController->abortShoot();
	if (need_return)
		m_codec_utils->sendCmdIDWithErrorCode(iSender, cmd_id, ret);
}

void CommController::doResetCamera(std::string const& cmd_id, std::string const& cmd_payload){
	bool need_return = m_codec_utils->checkNeedReturn(cmd_payload);
	//CaptureErrorType ret = myController->resetCamera();
	CaptureErrorType ret = myController->resetSystem();
	if (need_return)
		m_codec_utils->sendCmdIDWithErrorCode(iSender, cmd_id, ret);
}

void CommController::doStartPreview(std::string const& cmd_id, std::string const& cmd_payload){
	bool need_return, need_preview, need_stream;
	m_codec_utils->parseThreeIntToBool(cmd_payload, need_return, need_preview, need_stream);
	myController->setupPreview(need_preview, need_stream);
	myController->startPreview(0);
	if (need_return)
		m_codec_utils->sendCmdIDWithErrorCode(iSender, cmd_id, Success);
}

void CommController::doStopPreview(std::string const& cmd_id, std::string const& cmd_payload){
	bool need_return = m_codec_utils->checkNeedReturn(cmd_payload);
	myController->stopPreview();
	if (need_return)
		m_codec_utils->sendCmdIDWithErrorCode(iSender, cmd_id, Success);
}

void CommController::doGetImgMax(std::string const& cmd_id, std::string const& cmd_payload){
	int width, height;
	width = myController->getWidthMax();
	height = myController->getHeightMax();
	m_codec_utils->sendCommandWithTwoData(iSender, "CAMERA.getImgMax", (UINT)width, (UINT)height);
}

void CommController::doSetFocusRegion(std::string const& cmd_id, std::string const& cmd_payload){
	int offset_x, offset_y, width, height;
	bool need_return = false;
	m_codec_utils->getBoolAndSizeAndOffset(cmd_payload, need_return, offset_x, offset_y, width, height);
	CaptureErrorType ret = myController->setImgOffsetAndSize(offset_x, offset_y, width, height);
	if (need_return)
		m_codec_utils->sendCmdIDWithErrorCode(iSender, cmd_id, ret);
}

void CommController::doGetEdgeValue(std::string const& cmd_id, std::string const& cmd_payload){
	if (Success != myController->checkPicture(1))
		m_codec_utils->sendCmdIDWithErrorCode(iSender, cmd_id, CaptureFail);
}

void CommController::doSetReportFolderPath(std::string const& cmd_id, std::string const& cmd_payload){
	bool b_need_return;
	string shoot_folder_path = m_codec_utils->convertToBoolAndString(cmd_payload, b_need_return);
	CaptureErrorType ret = myController->setReportFolderPath(shoot_folder_path.c_str());
	if (b_need_return){
		m_codec_utils->sendCmdIDWithErrorCode(iSender, cmd_id, ret);
	}
	if (PMS1_WellCenterDet* algo = dynamic_cast<PMS1_WellCenterDet*>(myController->getAlgorithm()))
		algo->setImageShareWriter(m_imageShareWriter);
	if (PMS1_AutoFocus* algo = dynamic_cast<PMS1_AutoFocus*>(myController->getAlgorithm()))
		algo->setImageShareWriter(m_imageShareWriter);
}

void CommController::doChangeAlgo(std::string const& cmd_id, std::string const& cmd_payload){
	string newAlgo = m_codec_utils->convertToString(cmd_payload);
	CaptureErrorType ret = myController->changeAlgoAndReconnect(newAlgo);
	m_codec_utils->sendCmdIDWithErrorCode(iSender, cmd_id, ret);
}

void CommController::doStartNonStop(std::string const& cmd_id, std::string const& cmd_payload){
	myController->startNonStopCapture();
	m_codec_utils->sendCmdIDWithErrorCode(iSender, cmd_id, Success);
}

void CommController::doStopNonStop(std::string const& cmd_id, std::string const& cmd_payload){
	myController->stopNonStopCapture();
	m_codec_utils->sendCmdIDWithErrorCode(iSender, cmd_id, Success);
}

void CommController::doOpenAlgoView(std::string const& cmd_id, std::string const& cmd_payload){
	myController->setAlgoShow(true);
	m_codec_utils->sendCmdIDWithErrorCode(iSender, cmd_id, Success);
}

void CommController::doCloseAlgoView(std::string const& cmd_id, std::string const& cmd_payload){
	myController->setAlgoShow(false);
	m_codec_utils->sendCmdIDWithErrorCode(iSender, cmd_id, Success);
}

//PMS1
void CommController::initAutoFocus(std::string const& cmd_id, std::string const& cmd_payload){
	CaptureErrorType ret = myController->changeAlgoAndReconnect(AlgoPMS1_AutoFocus);
	if (ret != Success){
		m_codec_utils->sendCmdIDWithErrorCode(iSender, cmd_id, ret);
		LOG_ERROR(m_class_name, "initAutoFocus fail! ret:%d cmd_payload:%s", ret, cmd_payload.c_str());
	}
	if (PMS1_AutoFocus* algo = dynamic_cast<PMS1_AutoFocus*>(myController->getAlgorithm())){
		algo->setCommController(this);
		algo->setImageShareWriter(m_imageShareWriter);
		int iImgWidth, iImgHeight, iImgBits, iMotorZBasePos, iRelativeStartPos, iRelativeEndPos, iMotorMinMoveStep;
		m_codec_utils->parseAutoFocusInitParams(cmd_payload, iImgWidth, iImgHeight, iImgBits, iMotorZBasePos, iRelativeStartPos, iRelativeEndPos, iMotorMinMoveStep);
		//LOG_TRACE(m_class_name, "initAutoFocus %d, %d, %d, %d, %d, %d, %d", iImgWidth, iImgHeight, iImgBits, iMotorZBasePos, iRelativeStartPos, iRelativeEndPos, iMotorMinMoveStep);
		int dllRet = algo->initial(iImgWidth, iImgHeight, iImgBits, iMotorZBasePos, iRelativeStartPos, iRelativeEndPos, iMotorMinMoveStep);
		m_codec_utils->sendCmdIDWithDllErrCode(iSender, cmd_id, dllRet);
	} else
		m_codec_utils->sendCmdIDWithErrorCode(iSender, cmd_id, OpenFail);
}

void CommController::exitAutoFocus(std::string const& cmd_id, std::string const& cmd_payload){
	if (PMS1_AutoFocus* algo = dynamic_cast<PMS1_AutoFocus*>(myController->getAlgorithm())){
		algo->setCommController(NULL);
		int dllRet = algo->release();
		m_codec_utils->sendCmdIDWithDllErrCode(iSender, cmd_id, dllRet);
	} else
		m_codec_utils->sendCmdIDWithErrorCode(iSender, cmd_id, OpenFail);
}

void CommController::getNextMotorZPos(std::string const& cmd_id, std::string const& cmd_payload){
	if(PMS1_AutoFocus* algo = dynamic_cast<PMS1_AutoFocus*>(myController->getAlgorithm())){
		int nextZPos;
		int dllRet = algo->getNextMotorZPos(nextZPos);
		if (dllRet != Success)
			m_codec_utils->sendCmdIDWithDllErrCode(iSender, cmd_id, dllRet);
		else
			m_codec_utils->sendCommandWithOneData(iSender, cmd_id, nextZPos);
	} else
	 m_codec_utils->sendCmdIDWithErrorCode(iSender, cmd_id, OpenFail);
}

void CommController::doAutoFocus(std::string const& cmd_id, std::string const& cmd_payload){
	if (PMS1_AutoFocus* algo = dynamic_cast<PMS1_AutoFocus*>(myController->getAlgorithm())){
		int currMotorZPos;
		m_codec_utils->parseOneInt(cmd_payload, currMotorZPos);
		algo->setCurrMotorZPos(currMotorZPos);
		if (Success != myController->checkPicture(1))
			m_codec_utils->sendCmdIDWithErrorCode(iSender, cmd_id, CaptureFail);
	} else
		m_codec_utils->sendCmdIDWithErrorCode(iSender, cmd_id, OpenFail);
}

void CommController::initBetterId(std::string const& cmd_id, std::string const& cmd_payload){
	//CaptureErrorType ret = myController->changeAlgoAndReconnect(AlgoPMS1_BetterId);
	//if (ret != Success)
	//	m_codec_utils->sendCmdIDWithErrorCode(iSender, cmd_id, ret);
	if (PMS1_BetterId* algo = dynamic_cast<PMS1_BetterId*>(betterIDController->getAlgorithm())){
		//algo->setImageSaver(myController->getImageSaver());
		algo->setCommController(this);
		int iImgWidth, iImgHeight;
		m_codec_utils->parseTwoInt(cmd_payload, iImgWidth, iImgHeight);
		//LOG_TRACE(m_class_name, "initBetterId %d, %d", iImgWidth, iImgHeight);
		int dllRet = algo->initial(iImgWidth, iImgHeight);
		m_codec_utils->sendCmdIDWithDllErrCode(iSender, cmd_id, dllRet);
	} else
		m_codec_utils->sendCmdIDWithErrorCode(iSender, cmd_id, OpenFail);
}

void CommController::exitBetterId(std::string const& cmd_id, std::string const& cmd_payload){
	if (PMS1_BetterId* algo = dynamic_cast<PMS1_BetterId*>(betterIDController->getAlgorithm())){
		algo->setCommController(NULL);
		int dllRet = algo->release();
		m_codec_utils->sendCmdIDWithDllErrCode(iSender, cmd_id, dllRet);
	} else
		m_codec_utils->sendCmdIDWithErrorCode(iSender, cmd_id, OpenFail);
}

void CommController::setBetterIdMode(std::string const& cmd_id, std::string const& cmd_payload){
	if (PMS1_BetterId* algo = dynamic_cast<PMS1_BetterId*>(betterIDController->getAlgorithm())){
		int engineType;
		m_codec_utils->parseOneInt(cmd_payload, engineType);
		algo->setMode(engineType);
		m_codec_utils->sendCmdIDWithDllErrCode(iSender, cmd_id, 0);
	}
	else
		m_codec_utils->sendCmdIDWithErrorCode(iSender, cmd_id, OpenFail);
}

void CommController::doWhiteRecog(std::string const& cmd_id, std::string const& cmd_payload){
	if (PMS1_BetterId* algo = dynamic_cast<PMS1_BetterId*>(betterIDController->getAlgorithm())){
		algo->setPictureFlag(0);
		int isCountMode;
		int isCheckFloArea;
		int isFineDet;
		int detRadius;
		float detRadiusRatio;
		int bits;
		string image_path;
		m_codec_utils->parseBetterIdDoWhiteRecogParams(cmd_payload, isCountMode, isCheckFloArea, isFineDet, detRadius, detRadiusRatio, bits, image_path);
		algo->setNeedSaveImage(false);
		algo->setFastIdParams(isCountMode, isCheckFloArea, isFineDet, detRadius, detRadiusRatio);
		algo->setImageBits(bits);
		//if (Success != myController->checkPicture(1))
		//	m_codec_utils->sendCmdIDWithErrorCode(iSender, cmd_id, CaptureFail);
		betterIDController->doRecog(image_path);
	} else
		m_codec_utils->sendCmdIDWithErrorCode(iSender, cmd_id, OpenFail);
}

void CommController::doFluRecog(std::string const& cmd_id, std::string const& cmd_payload){
	if (PMS1_BetterId* algo = dynamic_cast<PMS1_BetterId*>(betterIDController->getAlgorithm())){
		int fluIdx;
		string image_path;
		int bits;
		m_codec_utils->parseFluRecog(cmd_payload, fluIdx, bits, image_path);
		if (fluIdx < 0) fluIdx = 0;
		if (fluIdx > 4) fluIdx = 4;
		LOG_TRACE(m_class_name, "fluIdx %d", fluIdx);
		algo->setNeedSaveImage(false);
		algo->setPictureFlag(fluIdx + 1);
		algo->setImageBits(bits);
		//if (Success != myController->checkPicture(1))
		//	m_codec_utils->sendCmdIDWithErrorCode(iSender, cmd_id, CaptureFail);
		betterIDController->doRecog(image_path);
	} else
		m_codec_utils->sendCmdIDWithErrorCode(iSender, cmd_id, OpenFail);
}

void CommController::queryBetterIdResult(std::string const& cmd_id, std::string const& cmd_payload){
	if (PMS1_BetterId* algo = dynamic_cast<PMS1_BetterId*>(betterIDController->getAlgorithm())){
		algo->sendResult();
	} else
		m_codec_utils->sendCmdIDWithErrorCode(iSender, cmd_id, OpenFail);
}

void CommController::initWellCenterDet(std::string const& cmd_id, std::string const& cmd_payload){
	CaptureErrorType ret = myController->changeAlgoAndReconnect(AlgoPMS1_WellCenterDet);
	if (ret != Success)
		m_codec_utils->sendCmdIDWithErrorCode(iSender, cmd_id, ret);
	if (PMS1_WellCenterDet* algo = dynamic_cast<PMS1_WellCenterDet*>(myController->getAlgorithm())){
		algo->setCommController(this);
		algo->setImageSaver(myController->getImageSaver());
		algo->setImageShareWriter(m_imageShareWriter);
		int iImgWidth, iImgHeight, iImgBit, iWellDiameter_Micrometer;
		float fImage_MicrometerPerPixel, fMotor_MicrometerPerStep;
		m_codec_utils->parseWellCenterDetInitParams(cmd_payload, iImgWidth, iImgHeight, iImgBit, iWellDiameter_Micrometer, fImage_MicrometerPerPixel, fMotor_MicrometerPerStep);
		int dllRet = algo->initial(iImgWidth, iImgHeight, iImgBit, iWellDiameter_Micrometer, fImage_MicrometerPerPixel, fMotor_MicrometerPerStep);
		m_codec_utils->sendCmdIDWithDllErrCode(iSender, cmd_id, dllRet);
	} else
		m_codec_utils->sendCmdIDWithErrorCode(iSender, cmd_id, OpenFail);
}

void CommController::exitWellCenterDet(std::string const& cmd_id, std::string const& cmd_payload){
	if (PMS1_WellCenterDet* algo = dynamic_cast<PMS1_WellCenterDet*>(myController->getAlgorithm())){
		algo->setCommController(NULL);
		int dllRet = algo->release();
		m_codec_utils->sendCmdIDWithDllErrCode(iSender, cmd_id, dllRet);
	} else
		m_codec_utils->sendCmdIDWithErrorCode(iSender, cmd_id, OpenFail);
}

void CommController::setInitialCenterPos(std::string const& cmd_id, std::string const& cmd_payload){
	if (PMS1_WellCenterDet* algo = dynamic_cast<PMS1_WellCenterDet*>(myController->getAlgorithm())){
		int iCenterMotorPosX, iCenterMotorPosY;
		m_codec_utils->parseTwoInt(cmd_payload, iCenterMotorPosX, iCenterMotorPosY);
		int dllRet = algo->setInitialCenterPos(iCenterMotorPosX, iCenterMotorPosY);
		m_codec_utils->sendCmdIDWithDllErrCode(iSender, cmd_id, dllRet);
	} else
		m_codec_utils->sendCmdIDWithErrorCode(iSender, cmd_id, OpenFail);
}

void CommController::setSequenceInput(std::string const& cmd_id, std::string const& cmd_payload){
	if (PMS1_WellCenterDet* algo = dynamic_cast<PMS1_WellCenterDet*>(myController->getAlgorithm())){
		int iSequenceNum, iCurMotorPosX, iCurMotorPosY;
		bool b_need_save;
		m_codec_utils->parseSequenceInput(cmd_payload, iSequenceNum, iCurMotorPosX, iCurMotorPosY, b_need_save);
		algo->setMotorPosition(iSequenceNum, iCurMotorPosX, iCurMotorPosY, b_need_save);
		if (Success != myController->checkPicture(1))
			m_codec_utils->sendCmdIDWithErrorCode(iSender, cmd_id, CaptureFail);
	} else
		m_codec_utils->sendCmdIDWithErrorCode(iSender, cmd_id, OpenFail);
}

void CommController::outputWellCenterOffset(std::string const& cmd_id, std::string const& cmd_payload){
	if (PMS1_WellCenterDet* algo = dynamic_cast<PMS1_WellCenterDet*>(myController->getAlgorithm())){
		float iCenterMotorOffsetX, iCenterMotorOffsetY;
		int dllRet = algo->outputWellCenterOffset(iCenterMotorOffsetX, iCenterMotorOffsetY);
		m_codec_utils->sendCommandWithTwoDataAndPureErr(iSender, cmd_id, dllRet, iCenterMotorOffsetX, iCenterMotorOffsetY);
	} else
		m_codec_utils->sendCmdIDWithErrorCode(iSender, cmd_id, OpenFail);
}

void CommController::doEnableShareMemory(std::string const& cmd_id, std::string const& cmd_payload) {
	void** arr = m_codec_utils->decode("iis", cmd_payload);
	int width = m_codec_utils->getInt(arr, 0);
	int height = m_codec_utils->getInt(arr, 1);
	string name = m_codec_utils->getString(arr, 2);
	LOG_INFO(m_class_name, "doEnableShareMemory width: %d, height: %d, name: %s", width, height, name.c_str());
	m_codec_utils->releaseDecodeData("iis", arr);

	bool ret = false;
	if (m_imageShareWriter != NULL){
		ret = m_imageShareWriter->init(width, height, name);
		m_imageShareWriter->setImageBitOver8Bit(12);
	}

	if (ret)
		m_codec_utils->sendCmdIDWithErrorCode(iSender, cmd_id, Success);
	else
		m_codec_utils->sendCmdIDWithErrorCode(iSender, cmd_id, OpenFail);
}

void CommController::doDisableShareMemory(std::string const& cmd_id, std::string const& cmd_payload){
	LOG_INFO(m_class_name, "doDisableShareMemory");
	if (m_imageShareWriter != NULL)
		m_imageShareWriter->deinit();
	m_codec_utils->sendCmdIDWithErrorCode(iSender, cmd_id, Success);
}

//End of PMS1

void CommController::doShutDown(std::string const& cmd_id, std::string const& cmd_payload){
	LOG_TRACE(m_class_name, "Do shutdown!");
	DWORD dwThreadID;
	CreateThread(
		NULL,              // default security
		0,                 // default stack size
		(LPTHREAD_START_ROUTINE)destroyThread,        // name of the thread function
		(LPVOID)this,              // no thread parameters
		0,                 // default startup flags
		&dwThreadID);
}

void CommController::doInit(std::string const& cmd_id, std::string const& cmd_payload){
	LOG_TRACE(m_class_name, "Do init!");
	DWORD dwThreadID;
	CreateThread(
		NULL,              // default security
		0,                 // default stack size
		(LPTHREAD_START_ROUTINE)initThread,        // name of the thread function
		(LPVOID)this,              // no thread parameters
		0,                 // default startup flags
		&dwThreadID);
}

void CommController::doCaptureTest(std::string const& cmd_id, std::string const& cmd_payload){
	MyReporter* reporter = myController->getReporter();
	reporter->setReceiver(this);

	b_got_img = false;
	UINT64 startTime = TimeUtils::getSystime();
	myController->checkPicture(1);
	while (!b_got_img){
		Sleep(10);
	}
	m_codec_utils->sendCmdIDWithErrorCode(iSender, cmd_id, Success);
	reporter->setReceiver(NULL);
}

void CommController::doSetAutoFocusMode(std::string const& cmd_id, std::string const& cmd_payload){
	bool need_return = m_codec_utils->checkNeedReturn(cmd_payload);
	CaptureErrorType ret = myController->initToAutoFocusMode();
	if (need_return)
		m_codec_utils->sendCmdIDWithErrorCode(iSender, cmd_id, ret);
}

void CommController::doPrepareToSetFeatureValue(std::string const& cmd_id, std::string const& cmd_payload){
	bool need_return = m_codec_utils->checkNeedReturn(cmd_payload);
	CaptureErrorType ret = myController->prepareToSetFeatureValue();
	if (need_return)
		m_codec_utils->sendCmdIDWithErrorCode(iSender, cmd_id, ret);
}

void CommController::doAfterSetFeatureValueDone(std::string const& cmd_id, std::string const& cmd_payload){
	bool need_return = m_codec_utils->checkNeedReturn(cmd_payload);
	CaptureErrorType ret = myController->afterSetFeatureValueDone();
	if (need_return)
		m_codec_utils->sendCmdIDWithErrorCode(iSender, cmd_id, ret);
}

void CommController::doSetFeatureValue(std::string const& cmd_id, std::string const& cmd_payload){
	string feature, value;
	bool need_return = true;
	m_codec_utils->convertToBoolAndTwoString(cmd_payload, need_return, feature, value);
	CaptureErrorType ret = myController->setFeatureValue(feature, value);
	if (need_return)
		m_codec_utils->sendCmdIDWithErrorCode(iSender, cmd_id, ret);
}

void CommController::doSingleSetFeatureValue(std::string const& cmd_id, std::string const& cmd_payload){
	CaptureErrorType ret = myController->prepareToSetFeatureValue();
	if (ret != Success){
		m_codec_utils->sendCmdIDWithErrorCode(iSender, cmd_id, ret);
		myController->afterSetFeatureValueDone();
		return;
	}
	string feature, value;
	bool need_return = true;
	m_codec_utils->convertToBoolAndTwoString(cmd_payload, need_return, feature, value);
	CaptureErrorType outputRet = myController->setFeatureValue(feature, value);
	ret = myController->afterSetFeatureValueDone();
	if (ret != Success){
		m_codec_utils->sendCmdIDWithErrorCode(iSender, cmd_id, ret);
		return;
	}

	if (need_return)
		m_codec_utils->sendCmdIDWithErrorCode(iSender, cmd_id, outputRet);
}

// for myreporter to output the result
void CommController::output(const std::string cmd_id, const int& errcode, const char *format, ...){
	va_list args;
	va_start(args, format);
	m_codec_utils->sendCommand(iSender, cmd_id, errcode, format, args);
	va_end(args);
}

void CommController::outputResult(const std::string &cmd_id, const double &value){
	m_codec_utils->sendCommandWithOneData(iSender, cmd_id, value);
}

void CommController::outputResult(const std::string &cmd_id, const long &value){
	m_codec_utils->sendCommandWithOneData(iSender, cmd_id, value);
}

void CommController::outputResult(const std::string &cmd_id, const long &value, const long &value2){
	m_codec_utils->sendCommandWithTwoData(iSender, cmd_id, value, value2);
}

void CommController::outputResult(const std::string &cmd_id, const long &value, const std::string& valueStr){
	m_codec_utils->sendCommandWithTwoData(iSender, cmd_id, value, valueStr);
}

void CommController::outputResult(const std::string &cmd_id, const long &value, const long &value2, const std::string& valueStr){
	m_codec_utils->sendCommandWithThreeData(iSender, cmd_id, value, value2, valueStr);
}

void CommController::outputResult(const std::string &cmd_id, const std::string &value){
	m_codec_utils->sendCommandWithOneData(iSender, cmd_id, value);
}

void CommController::outputResultWithDLLErrorCode(const std::string &cmd_id, const int &errcode, const std::string& valueStr){
	m_codec_utils->sendCmdIDWithDllErrCode(iSender, cmd_id, errcode, valueStr);
}

void CommController::sendImgWithStreamer(uchar* data, int data_length){
	iSender->sendImgWithStreamer(data, data_length);
}

void CommController::responseWithErrCode(const std::string &cmd_id, const int &errcode){
	m_codec_utils->sendCmdIDWithDllErrCode(iSender, cmd_id, errcode);
}

void CommController::outputKeepAlive(){
	LOG_TRACE(m_class_name, "output keep alive %d", keep_alive_sn);
	if (myController == NULL)
		m_codec_utils->outputKeepAlive(iSender, "0", keep_alive_sn);
	else
		m_codec_utils->outputKeepAlive(iSender, "1", keep_alive_sn);
	keep_alive_sn++;
	if (keep_alive_sn > 999999)
		keep_alive_sn = 0;
}

//物件化版本，目前未採用
void CommController::onReceive(Command* cmd) {
	
};