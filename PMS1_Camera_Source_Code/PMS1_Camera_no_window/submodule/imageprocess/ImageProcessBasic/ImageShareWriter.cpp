#include "ImageShareWriter.h"

ImageShareWriter::ImageShareWriter(){}

ImageShareWriter::~ImageShareWriter(){}

bool ImageShareWriter::init(int width, int height, string share_name)
{
	if (b_init){
		LOG_ERROR(tag, "already init before!");
		return false;
	}
	m_width = width;
	m_height = height;
	m_image_bytes = m_width * m_height;
	int memory_size = m_image_bytes * 2 + 6;
	memoryShareCreator.createFileMapping(memory_size, share_name);
	LOG_INFO(tag, "init share mem size %d\n", memory_size);
	
	char* data = new char[5];
	char bit = 8;
	data[0] = width >> 8;
	data[1] = width;
	data[2] = height >> 8;
	data[3] = height;
	data[4] = bit;
	memoryShareCreator.writeData(1, data, 5);
	delete data;
	b_init = true;
	return true;
}

void ImageShareWriter::setImageBitOver8Bit(int bits){
	switch (bits){
	case 16:
		m_downsize_ratio = 0.00390625;
		break;
	case 14:
		m_downsize_ratio = 0.015265;
		break;
	case 12:
		m_downsize_ratio = 0.0625;
		break;
	}
}

bool ImageShareWriter::isInit(){
	return b_init;
}

bool ImageShareWriter::writeImage(cv::Mat& mat)
{
	if (!b_init){
		LOG_ERROR(tag, "not init!");
		return false;
	}
	cv::Mat m_origin;
	if (mat.type() == CV_16UC1)
		mat.convertTo(m_origin, CV_8UC1, m_downsize_ratio);
	else
		m_origin = mat;

	if (mat.cols != m_width || mat.rows != m_height){
		cv::Mat m_smallImg;
		resize(m_origin, m_smallImg, cv::Size(m_width, m_height), 0, 0, cv::INTER_LINEAR);
		m_origin = m_smallImg;
		m_smallImg.release();
	}

	int draw_idx;
	if (double_buffer_done_idx == 0)
		draw_idx = 6 + m_image_bytes;
	else
		draw_idx = 6;
	memoryShareCreator.writeData(draw_idx, (char*)m_origin.data, m_image_bytes);
	if (double_buffer_done_idx == 0)
		double_buffer_done_idx = 1;
	else
		double_buffer_done_idx = 0;
	memoryShareCreator.writeData(0, &double_buffer_done_idx, 1);
	LOG_TRACE(tag, "share mem img size %d %d\n", m_image_bytes, double_buffer_done_idx);
	return true;
}

bool ImageShareWriter::deinit()
{
	bool ret = memoryShareCreator.deinit();
	b_init = false;
	return ret;
}
