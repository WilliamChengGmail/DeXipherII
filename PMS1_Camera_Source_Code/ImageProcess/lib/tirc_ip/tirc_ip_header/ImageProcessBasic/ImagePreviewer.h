/**
* 檔案名稱: ImagePreviewer.h
* 檔案摘要: 設計為某些取圖片程式並非單一thread輸出，在輸出同時顯示preview會有一些問題，就以此程式為顯示介面
* 版本編號: 0.0.1
* 作者:	 Jim
* 完成日期: 2016.6.2
* 修改記錄：
*		版號: 0.0.1 修改日期: 2016.6.2
*			修改內容: 初版建立 修改人: Jim
*/
#ifndef IMAGE_PREVIEWER_H_
#define IMAGE_PREVIEWER_H_
#include "IReceiver.h"
#include "log_init.h"
#include "BlockQueue.h"
#include <opencv/cv.h>
#include <opencv2/core/core.hpp>
#include <opencv2/highgui/highgui.hpp>

using namespace std;
using namespace cv;

class ImagePreviewer : public IReceiver {
public:
	ImagePreviewer();
	~ImagePreviewer();
	virtual void onStart() override;
	virtual void onStop() override;
	virtual void imgInput(cv::Mat* img, std::string* metadata) override;
	static void previewImg(void* arg);
private:
	HANDLE m_thread;
	BlockQueue<Mat>* m_queue;
	boolean b_threadExit;
};
#endif // end of IMAGE_PREVIEWER_H_