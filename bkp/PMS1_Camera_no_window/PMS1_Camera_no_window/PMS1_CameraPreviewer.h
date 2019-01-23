#ifndef __PMA1_CAMERA_PREVIEWER_H_
#define __PMA1_CAMERA_PREVIEWER_H_
#include "CameraPreviewer.h"
#include "ICommController.h"
#include "ImageShareWriter.h"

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

		//if (b_share_mem)
		//	shareMemory(mat);

		if (b_showPreview)
			UIManager::getInstance()->showImg(&mat, "Preview");
	}

	void setCommDispatcher(ICommController* commController){
		this->commController = commController;
	}

	void setEnableStream(bool b){
		b_stream = b;
	}

	//void shareMemory(cv::Mat& mat){
	//	ImageShareWriter::writeImage(mat);
		/*Mat m_origin;
		if (mat.type() == CV_16UC1)
		mat.convertTo(m_origin, CV_8UC1, 0.00390625);
		else
		m_origin = mat;

		Mat m_smallImg;
		resize(m_origin, m_smallImg, Size(mat.cols, mat.rows), 0, 0, INTER_LINEAR);

		int imgBytes = m_smallImg.cols*m_smallImg.rows;
		char* data = new char[5];
		printf("share mem img size %d, %d %d %d\n", m_smallImg.cols, m_smallImg.rows, imgBytes + 5, double_buffer_done_idx[0]);
		short w = m_smallImg.cols;
		short h = m_smallImg.rows;
		char bit = 8;
		data[0] = w >> 8;
		data[1] = w;
		data[2] = h >> 8;
		data[3] = h;
		data[4] = bit;
		MemoryShareCreator::writeData( 1, data, 5);
		int draw_idx;
		if (double_buffer_done_idx[0] == 0)
		draw_idx = 6 + w*h;
		else
		draw_idx = 6;
		MemoryShareCreator::writeData( draw_idx, (char*)m_smallImg.data, imgBytes);
		if (double_buffer_done_idx[0] == 0)
		double_buffer_done_idx[0] = 1;
		else
		double_buffer_done_idx[0] = 0;
		MemoryShareCreator::writeData( 0, double_buffer_done_idx, 1);
		delete[] data;
		m_smallImg.release();*/
	//}
private:
	bool b_stream = false;
	ICommController* commController = NULL;
};
#endif //__CMA1_CAMERA_PREVIEWER_H_