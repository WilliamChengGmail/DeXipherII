/**
* 檔案名稱: IReceiver.h
* 檔案摘要: 圖片接收者程式
* 版本編號: 0.0.2
* 作者:	 Jim
* 修改記錄：
*		版號: 0.0.1 修改日期: 2015/11/1 修改人: Jim
*			修改內容: 初版建立 
*           
*       版號: 0.0.2 修改日期: 2016/1/13 修改人: Jim
*			修改內容: 將DataInput與ImageInput合併，減少呼叫時機問題。 
*/
#ifndef __IRECEIVER_H_
#define __IRECEIVER_H_

#if _WIN64
#include <opencv2/opencv.hpp>
#include <opencv2/highgui.hpp>      //for imshow
#elif _WIN32
#include <opencv/cv.h>
#include <opencv2/core/core.hpp>
#include <opencv2/highgui/highgui.hpp>
#endif
#include <iostream>
#include <Windows.h>
#include <vector>

#include "INode.h"

#define CMD_END_SIGNAL '#'

//儲存通用的
enum CommandCode{
	OutputInt = 0,
	OutputDouble,
	OutputString,
	SaveImageData,
	StopCapturer,
	StopNonStopCapture,
	RestartCapturer,
	SaveImageFolder,
	SaveImageName,
	output_result,
	output_no_result,
	OutputError,
	OutputDoubleDebug,
	CameraShoot,
	AnalysisExtraData
};

class IReceiver: public INode{
protected:
	IReceiver* m_receiver = NULL;
public:
	bool b_in_use = false;
	virtual void onStart(){ b_in_use = true; };
	virtual void onStop(){ b_in_use = false; };
	virtual void imgInput(cv::Mat* img, std::string* metadata) = 0;

	virtual void setReceiver(INode* receiver) {
		this->setNextAndRememberAsPrevious(receiver);
	};

	virtual IReceiver* getReceiver() { return m_receiver; }
	virtual void onSetNext(INode* next){
		if (next != NULL)
			m_receiver = dynamic_cast<IReceiver*>(next);
		else
			m_receiver = NULL;
	}
	/* 主要目的：資料分支，
	* 問：為何不設在Receiver就好
	* 答：這樣才不用每一個Receiver都要跑for迴圈
	*/
	virtual void addBranch(IReceiver* branch){};
	virtual std::vector<IReceiver*>* getBranches(){ return NULL; };
	virtual void setDelayConsume(int num){}; //{}<= optional
	//virtual void dataInput(ReceiverData* data){}; //{}<= optional
	virtual ~IReceiver(){};
};
#endif //__IRECEIVER_H_