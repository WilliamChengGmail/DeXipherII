#ifndef PMS1_AUTOFOCUS_H_
#define PMS1_AUTOFOCUS_H_
#include "IAlgorithm.h"
#include "log_init.h"
#include <opencv/cv.h>
#include <opencv2/core/core.hpp>
#include <opencv2/highgui/highgui.hpp>
#include "ICommController.h"
#include "ImageShareWriter.h"

#define QUEUE_DEFAULT_CAPACITY 1000

using namespace std;
using namespace cv;

class PMS1_AutoFocus : public IAlgorithm {
public:
	PMS1_AutoFocus();
	~PMS1_AutoFocus();
	virtual void onStart() override;
	virtual void onStop() override;
	virtual void imgInput(cv::Mat* img, std::string* metadata) override;
	virtual void showAlgoView(bool b) override;
	int initial(int iImgWidth, int iImgHeight, int iImgBits, int iMotorZBasePos, int iRelativeStartPos, int iRelativeEndPos, int iMotorMinMoveStep);
	int release();
	int getNextMotorZPos(int& iNextMotorPos);
	void setCurrMotorZPos(int  pos);
	void setCommController(ICommController* commController){ m_commController = commController; }
	void setImageShareWriter(ImageShareWriter* imageShareWriter){ m_imageShareWriter = imageShareWriter; }

private:
	Mat m_displayImg;
	//因為有可能會改圖(blur)，所以儲存成另一張圖比較保險。
	Mat m_processImg;
	bool b_show_debug_image = false;
	string m_window_name = "PMS1_AutoFocus View";
	ICommController* m_commController;
	int currMotorZPos;
	ImageShareWriter* m_imageShareWriter;
};
#endif // end of PMS1_AUTOFOCUS_H_