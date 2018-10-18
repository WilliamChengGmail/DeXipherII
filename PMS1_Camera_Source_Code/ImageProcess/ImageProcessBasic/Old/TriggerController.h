#ifndef __TRIGGER_CONTROLLER_H_
#define __TRIGGER_CONTROLLER_H_

#include "TIRC_LOGGER/tirc_logger.h"
#include "IReceiver.h"
#include "BlockQueue.h"

using namespace cv;

class TriggerController : public IReceiver {
public:
	TriggerController();
	~TriggerController();
	void imgInput(cv::Mat* img, std::string* fileName, std::string* subForlderName);
	void setReceiver(IReceiver* receiver);	
	void onStart();
	void onStop();
	virtual void checkCapacity(int num) override;
private:
	void autoTriggerProcess(Mat *img, Mat* background, string* fileName, string* subFolderName);
	static void triggerThreadFunc(void* arg);
	void initAutoTrigger();

	char CLASS_NAME[2048];
	std::queue<string> m_timeQueue;
	std::queue<string> m_subFolderQueue;
	BlockQueue<Mat>* m_queue;
	bool b_threadExit;
	bool b_autoTrigger;
	HANDLE m_thread;
	IReceiver* m_nextReceiver;
	bool b_needBackground;
	bool b_capturing;
	bool b_cardThrough;
};
#endif //__TRIGGER_CONTROLLER_H_