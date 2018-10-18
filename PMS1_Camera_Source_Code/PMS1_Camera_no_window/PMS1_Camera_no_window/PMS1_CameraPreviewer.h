#ifndef __PMA1_CAMERA_PREVIEWER_H_
#define __PMA1_CAMERA_PREVIEWER_H_
#include "CameraPreviewer.h"
#include "ICommController.h"

class PMS1_CameraPreviewer : public CameraPreviewer{
public:
	virtual void showPreview(cv::Mat& mat) override {
		
		if (b_stream){
			Mat m_origin;
			if (mat.type() == CV_16UC1)
				mat.convertTo(m_origin, CV_8UC1, 0.00390625);
			else
				m_origin = mat; 

			Mat m_smallImg;
			resize(m_origin, m_smallImg, Size(mat.cols / 4, mat.rows / 4), 0, 0, INTER_LINEAR);
			
			int imgBytes = m_smallImg.cols*m_smallImg.rows;
			uchar* data = new uchar[imgBytes + 5];
			//printf("stream img size %d, %d %d\n", m_smallImg.cols, m_smallImg.rows, imgBytes);
			short w = m_smallImg.cols;
			short h = m_smallImg.rows;
			char bit = 8;
			data[0] = w >> 8;
			data[1] = w;
			data[2] = h >> 8;
			data[3] = h;
			data[4] = bit;
			memcpy(data + 5, m_smallImg.data, imgBytes);
			commController->sendImgWithStreamer(data, imgBytes + 5);
			delete [] data;
			m_smallImg.release();
		}

		if (b_showPreview)
			UIManager::getInstance()->showImg(&mat, "Preview");
	}

	void setCommDispatcher(ICommController* commController){
		this->commController = commController;
	}

	void setEnableStream(bool b){
		b_stream = b;
	}
private:
	bool b_stream = false;
	ICommController* commController = NULL;
};
#endif //__CMA1_CAMERA_PREVIEWER_H_