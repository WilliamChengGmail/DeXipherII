/**
* 檔案名稱: MyAlgorithm.h
* 檔案摘要: 放演算法的地方
* 版本編號: 0.0.1
* 作者:	 Jim
* 完成日期: 2015.9.2
* 修改記錄：
*			版號: 0.0.1 修改日期: 2015.9.2
*			修改內容: 初版建立 修改人: Jim
*/
#ifndef MY_ALGORITHM_H_
#define MY_ALGORITHM_H_
#include "IAlgorithm.h"
#include "log_init.h"
#include <opencv/cv.h>
#include <opencv2/core/core.hpp>
#include <opencv2/highgui/highgui.hpp>

#define QUEUE_DEFAULT_CAPACITY 1000

using namespace std;
using namespace cv;


enum MoveDirection{
	Left,
	Right,
	Top,
	Down
};

class MyAlgorithm : public IAlgorithm {
public:
	MyAlgorithm();
	~MyAlgorithm();
	virtual void onStart() override;
	virtual void onStop() override;
	virtual void imgInput(cv::Mat* img, std::string* metadata) override;
	virtual void showAlgoView(bool b) override;
private:
	Mat m_displayImg;
	//因為有可能會改圖(blur)，所以儲存成另一張圖比較保險。
	Mat m_processImg;
	bool b_show_debug_image = true;
	bool b_windowOpened = false;
};
#endif // end of MY_ALGORITHM_H_