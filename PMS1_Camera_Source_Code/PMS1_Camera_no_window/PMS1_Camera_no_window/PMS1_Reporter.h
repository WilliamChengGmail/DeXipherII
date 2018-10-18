/**
* 檔案名稱: PMS1_REPORTER_H_.h
* 檔案摘要: 回報資料給其他程式，以及本身其他部份需要知道程式辨識完成的元件
* 版本編號: 0.0.1
* 作者:	 Jim
* 完成日期: 2015.9.2
* 修改記錄：
*			版號: 0.0.1 修改日期: 2015.9.2
*			修改內容: 初版建立 修改人: Jim
*/
#ifndef PMS1_REPORTER_H_
#define PMS1_REPORTER_H_
#include "IReceiver.h"
#include "ICapturer.h"
#include "ICommDispatcher.h"
#include "log_init.h"
#include <opencv/cv.h>
#include <opencv2/core/core.hpp>
#include <opencv2/highgui/highgui.hpp>
#include "PMS1_ImageSaveReporter.h"
#include "ICommController.h"

#define QUEUE_DEFAULT_CAPACITY 1000

using namespace std;
using namespace cv;

class MyReporter : public IReceiver {
public:
	MyReporter();
	~MyReporter();
	virtual void onStart() override;
	virtual void onStop() override;
	virtual void imgInput(cv::Mat* img, std::string* metadata) override;
	void sendResult();
	void cleanResult();
	//virtual void dataInput(ReceiverData* data) override;
	static void processImg(void* arg);
	void setICapturer(ICapturer* capturer);
	CaptureErrorType setReportDataPath(LPCTSTR folderPath);
	void MyReporter::setReportDataExt(string type);
	void setOriginChannel(ImageChannel origin_channel){ this->m_origin_channel = origin_channel; };
	//ICommController
	void setCommController(ICommController* commController){ m_commController = commController; }
	

	void enableOneTimeDebug(){ b_one_time_debug = true; };
private:
	ICapturer* m_capturer;
	PMS1_ImageSaveReporter* m_saver;

	ImageChannel m_origin_channel;

	bool b_one_time_debug = false;

	ICommController* m_commController;

};
#endif // end of PMS1_REPORTER_H_