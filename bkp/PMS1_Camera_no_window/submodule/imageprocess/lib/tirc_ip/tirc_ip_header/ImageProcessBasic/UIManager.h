/**
* 檔案名稱: UIManager.h
* 檔案摘要: 專門用來顯示UI使用，獨有的UI Thread
* 版本編號: 0.0.1
* 作者:	 Jim
* 完成日期: 2016.6.13
* 修改記錄：
*			版號: 0.0.1 修改日期: 2016.6.13
*			修改內容: 初版建立 修改人: Jim
*/
#ifndef UI_MANAGER_H_
#define UI_MANAGER_H_
#include <memory>
#include "log_init.h"
#include "BlockQueue.h"
#if _WIN64
#include <opencv2/opencv.hpp>
#include <opencv2/highgui.hpp>      //for imshow
#elif _WIN32
#include <opencv/cv.h>
#include <opencv2/core/core.hpp>
#include <opencv2/highgui/highgui.hpp>
#endif
#include "UIMsg.h"

using namespace std;
using namespace cv;
using namespace tirc;

class UIManager {
public:
	// c++ 11 single instance pattern;
	UIManager(UIManager const&) = delete;
	void operator=(UIManager const&) = delete;
	static UIManager* getInstance()
	{
		if (instance == NULL){
			instance = new UIManager();
		}
		return instance;
	}
	~UIManager();
	// end of c++ 11 single instance pattern;

	int openWindow(const string& window_name);
	int closeWindow(const string& window_name);
	int moveWindow(const string& window_name, int x, int y);
	int showImg(cv::Mat* img, const string& window_name);
private:
	// c++ 11 single instance pattern;
	UIManager();
	static UIManager* instance;
	// end of c++ 11 single instance pattern;

	void uiFunc();
	static void uiThread(void* arg){
		((UIManager*)arg)->uiFunc();
	}

	HANDLE m_thread;
	BlockQueue<shared_ptr<UIMsg>>* m_queue;
	boolean b_threadExit = false;

	string class_name = "UIManager";
};
#endif // end of UI_MANAGER_H_