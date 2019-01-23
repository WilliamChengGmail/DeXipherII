#include "TriggerController.h"
#include "RecognitionUtils.h"

TriggerController::TriggerController()
{
	sprintf(CLASS_NAME, "%s", "TriggerController: ");
	m_queue = new BlockQueue<Mat>(100);
	b_threadExit = false;
	b_autoTrigger = false;
	DWORD dwThreadID;
	m_thread = CreateThread(
		NULL,              // default security
		0,                 // default stack size
		(LPTHREAD_START_ROUTINE)triggerThreadFunc,        // name of the thread function
		(LPVOID)this,              // no thread parameters
		0,                 // default startup flags
		&dwThreadID);
}

TriggerController::~TriggerController()
{
	b_threadExit = true;
	m_queue->releaseAllCV();
	WaitForSingleObject(m_thread, INFINITE);
	CloseHandle(m_thread);
	TIRC_LOGGER_TRACE("%sDestroyed...", CLASS_NAME);
}

void TriggerController::imgInput(cv::Mat* img, std::string* fileName, std::string* subFolderName)
{
	m_timeQueue.push(*fileName);
	if (subFolderName != NULL)
		m_subFolderQueue.push(*subFolderName);
	m_queue->push(*img);	
}

void TriggerController::setReceiver(IReceiver* receiver)
{
	m_nextReceiver = receiver;
}

void TriggerController::initAutoTrigger(){
	b_capturing = false;
	b_cardThrough = false;
	b_needBackground = true;
}

void TriggerController::checkCapacity(int num)
{
	throw std::exception("The method or operation is not implemented.");
}

void TriggerController::autoTriggerProcess(Mat *img, Mat* background, string* fileName, string* subFolderName){
	if (b_needBackground){
		//前存背景機制
		b_needBackground = false;
		img->copyTo(*background);
		TIRC_LOGGER_DEBUG("%s新的一回，儲存背景", CLASS_NAME);
	}
	else {
		if (!b_capturing){
			double autoTriggerRate = RecognitionUtils::checkRegionDifference(background, img, 290, 100, 10, 30, ROI_THRESHOLD);
			if (autoTriggerRate > 0.8){
				TIRC_LOGGER_DEBUG("%s牌出現，開始傳送", CLASS_NAME);
				m_nextReceiver->onStart();
				b_capturing = true;
			}
		}
		if (b_capturing) {
			m_nextReceiver->imgInput(img, fileName, subFolderName);

			if (!b_cardThrough){
				//檢測看牌是不是正在通過中
				int front = RecognitionUtils::thresCount(img, 0, 20, 160, 160, ROI_BINARY_THRESHOLD);
				if (front > 0){
					TIRC_LOGGER_DEBUG("%s牌經過中，開始後測背景機制。", CLASS_NAME);
					b_cardThrough = true;
				}
			}
			else {
				//通過中，開始檢測後測
				//後測背景機制，檢測若是前面乾淨了，才開始存第一張當背景
				int front = RecognitionUtils::thresCount(img, 0, 20, 160, 160, ROI_BINARY_THRESHOLD);
				if (front == 0){
					TIRC_LOGGER_DEBUG("%s前半區淨空，準備進入下一次手抽。", CLASS_NAME);
					initAutoTrigger();
					m_nextReceiver->onStop();
				}
			}
		}
	}
}

void TriggerController::triggerThreadFunc(void* arg)
{
	TriggerController* me = (TriggerController*)arg;

	static Mat autoTriggerBackground;

	while (!me->b_threadExit){
		///////////////////////////////// pop up //////////////////////////////////////////////////
		if (me->b_autoTrigger) {
			Mat img = me->m_queue->pop();
			String fileName;
			if (me->m_timeQueue.size() > 0){
				fileName = me->m_timeQueue.front();
				me->m_timeQueue.pop();
			}
			String subFolderName;
			if (me->m_subFolderQueue.size() > 0){
				subFolderName = me->m_subFolderQueue.front();
				me->m_subFolderQueue.pop();
			}
			///////////////////////////////////////////////////////////////////////////////////////////
			if (!img.empty()){
				me->autoTriggerProcess(&img, &autoTriggerBackground, &fileName, &subFolderName);
			}
			img.release();
		}		
	}
	autoTriggerBackground.release();
}

void TriggerController::onStart()
{
	b_autoTrigger = true;
	initAutoTrigger();
}

void TriggerController::onStop()
{
	b_autoTrigger = false;
}
