#ifndef ZMQ_CONTROLLER_H_
#define ZMQ_CONTROLLER_H_
#include "PMS1_Controller.h"
#include "ICommCmdReceiver.h"
#include "InitShutdownListener.h"
#include "CmdCodec.h"
#include "ICommController.h"
#include "PMS1_Codec.h"
#include "BetterIDController.h"
#include "ImageShareWriter.h"


class CommController : public ICommCmdReceiver, public IReceiver, public ICommController {
public:
	CommController();
	~CommController();
	
	void doRegister(CommType registerCommType);
	// zmq
	void setController(MyController* myController);
	void setBetterIDController(BetterIDController* betterIDController);
	void setCommDispatcher(ICommDispatcher* sender);
	void askForShutdownController();
	ICommDispatcher* getCommDispatcher();
	void setInitShutdownListener(InitShutdownListener* initShutdownListener);
	virtual void onReceive(std::string const& cmd) override;
	virtual void onReceive(Command* cmd) override ;
	void waitForInit();
	InitShutdownListener* initShutdownListener = NULL;

	bool mainChecker(std::string const& cmd_id, std::string const& cmd_payload);
	bool onlyCheckMyController(std::string const& cmd_id, std::string const& cmd_payload);
	//ZMQ Command
	void doInit(std::string const& cmd_id, std::string const& cmd_payload);
	void doShoot(std::string const& cmd_id, std::string const& cmd_payload);
	void doGetImgMax(std::string const& cmd_id, std::string const& cmd_payload);
	void doGetEdgeValue(std::string const& cmd_id, std::string const& cmd_payload);
	void doSetReportFolderPath(std::string const& cmd_id, std::string const& cmd);
	void doSetFocusRegion(std::string const& cmd_id, std::string const& cmd_payload);
	void doShutDown(std::string const& cmd_id, std::string const& cmd);
	void doCaptureTest(std::string const& cmd_id, std::string const& cmd_payload);
	void doSetAutoFocusMode(std::string const& cmd_id, std::string const& cmd_payload);
	void doPrepareToSetFeatureValue(std::string const& cmd_id, std::string const& cmd_payload);
	void doAfterSetFeatureValueDone(std::string const& cmd_id, std::string const& cmd_payload);
	void doSetFeatureValue(std::string const& cmd_id, std::string const& cmd_payload);
	void doAbortShoot(std::string const& cmd_id, std::string const& cmd_payload);
	void doResetCamera(std::string const& cmd_id, std::string const& cmd_payload);
	void doStartPreview(std::string const& cmd_id, std::string const& cmd_payload);
	void doStopPreview(std::string const& cmd_id, std::string const& cmd_payload);

	void doSingleSetFeatureValue(std::string const& cmd_id, std::string const& cmd_payload);

	void doChangeAlgo(std::string const& cmd_id, std::string const& cmd_payload);
	void doStartNonStop(std::string const& cmd_id, std::string const& cmd_payload);
	void doStopNonStop(std::string const& cmd_id, std::string const& cmd_payload);
	void doOpenAlgoView(std::string const& cmd_id, std::string const& cmd_payload);
	void doCloseAlgoView(std::string const& cmd_id, std::string const& cmd_payload);

	//For PMS1
	void initAutoFocus(std::string const& cmd_id, std::string const& cmd_payload);
	void exitAutoFocus(std::string const& cmd_id, std::string const& cmd_payload);
	void getNextMotorZPos(std::string const& cmd_id, std::string const& cmd_payload);
	void doAutoFocus(std::string const& cmd_id, std::string const& cmd_payload);
	void initBetterId(std::string const& cmd_id, std::string const& cmd_payload);
	void exitBetterId(std::string const& cmd_id, std::string const& cmd_payload);
	void setBetterIdMode(std::string const& cmd_id, std::string const& cmd_payload);
	void doWhiteRecog(std::string const& cmd_id, std::string const& cmd_payload);
	void doFluRecog(std::string const& cmd_id, std::string const& cmd_payload);
	void queryBetterIdResult(std::string const& cmd_id, std::string const& cmd_payload);
	void initWellCenterDet(std::string const& cmd_id, std::string const& cmd_payload);
	void exitWellCenterDet(std::string const& cmd_id, std::string const& cmd_payload);
	void setInitialCenterPos(std::string const& cmd_id, std::string const& cmd_payload);
	void setSequenceInput(std::string const& cmd_id, std::string const& cmd_payload);
	void outputWellCenterOffset(std::string const& cmd_id, std::string const& cmd_payload);	

	void doEnableShareMemory(std::string const& cmd_id, std::string const& cmd_payload);
	void doDisableShareMemory(std::string const& cmd_id, std::string const& cmd_payload);

	virtual void onStart() override {};
	virtual void onStop() override { b_got_img = true; };
	virtual void imgInput(cv::Mat* img, std::string* metadata) override {};

	void setCmdCodec(CmdCodec* codec){ m_cmd_codec = codec; }
	void setImageShareWriter(ImageShareWriter* imageShareWriter){ m_imageShareWriter = imageShareWriter; }

	//for my reporter to output the result
	virtual void output(const std::string cmd_id, const int& errcode, const char *format, ...) override;
	virtual void outputResult(const std::string &cmd_id, const double &value) override;
	virtual void outputResult(const std::string &cmd_id, const long &value) override;
	virtual void outputResult(const std::string &cmd_id, const long &value, const long &value2) override;
	virtual void outputResult(const std::string &cmd_id, const long &value, const std::string& valueStr) override;
	virtual void outputResult(const std::string &cmd_id, const long &value, const long &value2, const std::string& valueStr) override;
	virtual void outputResult(const std::string &cmd_id, const std::string &value) override;
	virtual void outputResultWithDLLErrorCode(const std::string &cmd_id, const int &errcode, const std::string& valueStr) override;
	virtual void sendImgWithStreamer(uchar* data, int data_length) override;

	virtual void responseWithErrCode(const std::string &cmd_id, const int &errcode) override;
	virtual void outputKeepAlive() override;
	
	ICodecUtils* getCodecUtils(){ return m_codec_utils;	};
private:
	
	string m_class_name = "CommController";
	MyController* myController = NULL;
	BetterIDController* betterIDController = NULL;
	//zmq
	ICommDispatcher* iSender;

	bool b_got_img = false;
	CmdCodec* m_cmd_codec;
	PMS1_Codec* m_codec_utils = NULL;

	int keep_alive_sn = 0;

	bool b_executing = false;

	ImageShareWriter* m_imageShareWriter = NULL;
};
#endif // end of ZMQ_CONTROLLER_H_