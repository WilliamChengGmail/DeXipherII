/**
* 檔案名稱: BufferedReceiver.h
* 檔案摘要: 可設定延遲幾張輸入後才開始處理影像，若是設定為0張，則代表僅是用另一個thread開啟而已。
* 版本編號: 0.0.1
* 作者:	 Jim
* 完成日期: 2015.9.2
* 修改記錄：
*		版號: 0.0.1 修改日期: 2015.9.2
*			修改內容: 初版建立 修改人: Jim
*		版號: 0.0.2 修改日期: 2016/1/13 修改人: Jim
*			修改內容: 配合增加imgInput metadata，但暫不傳遞。
*/
#ifndef BUFFERED_RECEIVER_H_
#define BUFFERED_RECEIVER_H_
#include "IReceiver.h"
#include "log_init.h"
#include "BlockQueue.h"
#include <opencv/cv.h>
#include <opencv2/core/core.hpp>
#include <opencv2/highgui/highgui.hpp>
#include "ThreadSafeQueue.h"
#include "ImgParcel.h"
#include <memory>

#define QUEUE_DEFAULT_CAPACITY 1000

using namespace std;
using namespace cv;

class BufferedReceiver : public IReceiver {
public:
	/*@param [delayNum] 需要延遲幾張 */
	BufferedReceiver();
	~BufferedReceiver();
	virtual void onStart() override;
	virtual void onStop() override;
	virtual void imgInput(cv::Mat* img, std::string* metadata) override;
	virtual void setDelayConsume(int num) override;
	static void passImg(void* arg);
private:
	HANDLE m_thread;
	BlockQueue<shared_ptr<ImgParcel>>* m_queue;
	//ThreadSafeQueue<string> m_command_queue;
	boolean b_threadExit;
};
#endif // end of MY_ALGORITHM_H_