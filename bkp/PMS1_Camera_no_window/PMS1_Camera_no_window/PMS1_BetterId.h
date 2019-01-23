#ifndef PMS1_BETTERID_H_
#define PMS1_BETTERID_H_
#include "IAlgorithm.h"
#include "log_init.h"
#include <opencv/cv.h>
#include <opencv2/core/core.hpp>
#include <opencv2/highgui/highgui.hpp>
#include "ICommController.h"
#include "PMS1_ImageSaveReporter.h"

#define QUEUE_DEFAULT_CAPACITY 1000

using namespace std;
using namespace cv;

typedef enum {
	V6 = 6,
	V7 = 7,
	Both = 0
} BetterIdEngine;

class PMS1_BetterId : public IAlgorithm {
public:
	PMS1_BetterId();
	~PMS1_BetterId();
	virtual void onStart() override;
	virtual void onStop() override;
	virtual void imgInput(cv::Mat* img, std::string* metadata) override;
	virtual void showAlgoView(bool b) override;
	
	int initial(int iImgWidth, int iImgHeight);
	int release();
	void setPictureFlag(int flag);
	void setFastIdParams(unsigned char isCountMode, unsigned char isCheckFloArea, unsigned char isFineDet, int detRadius, float detRadiusRatio);
	void setCommController(ICommController* commController){ m_commController = commController; }
	void sendResult();
	void setNeedSaveImage(bool b){ b_need_save_image = b; };
	void setImageSaver(PMS1_ImageSaveReporter* saver){ m_saver = saver; };
	void setImageBits(int bits);
	void setMode(int engine);
private:
	void doWhiteRecog(cv::Mat* img, std::string* metadata);
	void doFluRecog(cv::Mat* img, std::string* metadata);
	void doV6WhiteRecog();
	void doV7WhiteRecog();
	void chooseV6V7(bool& b_do_v6, bool& b_do_v7);
	void showWhiteImg();
	void showFluImg();
	void showDebugImg(Mat* img);

	Mat m_displayImg;
	//因為有可能會改圖(blur)，所以儲存成另一張圖比較保險。
	Mat m_fluImg;
	bool b_show_debug_image = false;
	string m_window_name = "PMS1_BetterId View";
	string m_window_name_white = "PMS1_BetterId_white";
	string m_window_name_flu = "PMS1_BetterId_flue";
	Mat m_whiteImg;

	int flag;
	ICommController* m_commController;

	unsigned char isCountMode;
	unsigned char isCheckFloArea;
	unsigned char isFineDet;
	int detRadius;
	float detRadiusRatio;
	bool b_need_save_image = false;
	PMS1_ImageSaveReporter* m_saver = NULL;
	int bits;

	BetterIdEngine m_engine = Both;
};
#endif // end of PMS1_BETTERID_H_