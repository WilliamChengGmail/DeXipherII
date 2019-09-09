#ifndef PMS1_WELL_CENTER_DET_H_
#define PMS1_WELL_CENTER_DET_H_
#include "IAlgorithm.h"
#include "log_init.h"
#include <opencv/cv.h>
#include <opencv2/core/core.hpp>
#include <opencv2/highgui/highgui.hpp>
#include "ICommController.h"
#include "PMS1_ImageSaveReporter.h"
#include "ImageShareWriter.h"

#define QUEUE_DEFAULT_CAPACITY 1000

using namespace std;
using namespace cv;

class PMS1_WellCenterDet : public IAlgorithm {
public:
	PMS1_WellCenterDet();
	~PMS1_WellCenterDet();
	virtual void onStart() override;
	virtual void onStop() override;
	virtual void imgInput(cv::Mat* img, std::string* metadata) override;
	virtual void showAlgoView(bool b) override;
	int initial(int iImgWidth, int iImgHeight, int iImgBit, int iWellDiameter_Micrometer, float fImage_MicrometerPerPixel, float fMotor_MicrometerPerStep);
	int release();
	int setInitialCenterPos(int iCenterMotorPosX, int iCenterMotorPosY);
	void setMotorPosition(int iSequenceNum, int iCurMotorPosX, int iCurMotorPosY, bool b_need_save);
	int outputWellCenterOffset(float& offsetX, float& offsetY);
	void setCommController(ICommController* commController){ m_commController = commController; }
	void setImageSaver(PMS1_ImageSaveReporter* saver){ m_saver = saver; };
	void setImageShareWriter(ImageShareWriter* imageShareWriter){ m_imageShareWriter = imageShareWriter; }
private:
	Mat m_displayImg;
	//因為有可能會改圖(blur)，所以儲存成另一張圖比較保險。
	Mat m_processImg;
	bool b_show_debug_image = false;
	string m_window_name = "PMS1_WellCenterDet View";
	ICommController* m_commController;
	int iSequenceNum = 0;
	int iCurMotorPosX = 0;
	int iCurMotorPosY = 0;
	bool b_need_save = false;
	PMS1_ImageSaveReporter* m_saver = NULL;
	ImageShareWriter* m_imageShareWriter;
};
#endif // end of PMS1_BETTERID_H_