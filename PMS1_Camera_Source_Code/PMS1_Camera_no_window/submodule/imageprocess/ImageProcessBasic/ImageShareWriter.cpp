#include "ImageShareWriter.h"

#define READ_FINISH -1
#define WRITE_FLAG_IDX 0
#define READ_FLAG_IDX 1
#define IMAGE_INFO_START_IDX 2
#define HEADER_LENGTH 7

ImageShareWriter::ImageShareWriter(){}

ImageShareWriter::~ImageShareWriter(){}

bool ImageShareWriter::init(int width, int height, string share_name)
{
	if (b_init){
		LOG_ERROR(tag, "already init before!");
		return true; // Jim: 2019/8/26 已經打開了，並不代表是一個錯誤
	}
	m_width = width;
	m_height = height;
	m_image_bytes = m_width * m_height;
	int memory_size = m_image_bytes * 2 + HEADER_LENGTH;
	if (!memoryShareCreator.createFileMapping(memory_size, share_name)){
		LOG_ERROR(tag, "createFileMapping failed!");
		return false;
	}
	LOG_INFO(tag, "init share mem size %d\n", memory_size);
	
	memoryShareCreator.writeByte(READ_FINISH, READ_FLAG_IDX);
	char* data = new char[5];
	char bit = 8;
	data[0] = width >> 8;
	data[1] = width;
	data[2] = height >> 8;
	data[3] = height;
	data[4] = bit;
	memoryShareCreator.writeData(IMAGE_INFO_START_IDX, data, 5);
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
		m_downsize_ratio = 0.015625; // Jim: 2019/8/21 以 256 / 16384 的方式來運算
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
	char readFlag;
	memoryShareCreator.readByte(&readFlag, READ_FLAG_IDX);
	while (readFlag != READ_FINISH && next_write_buffer_idx != readFlag){
		Sleep(10);
		memoryShareCreator.readByte(&readFlag, READ_FLAG_IDX);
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
	if (double_buffer_done_idx == 0){
		draw_idx = HEADER_LENGTH + m_image_bytes;
		double_buffer_done_idx = 1;
		next_write_buffer_idx = 0;
	}
	else {
		draw_idx = HEADER_LENGTH;
		double_buffer_done_idx = 0;
		next_write_buffer_idx = 1;
	}
	memoryShareCreator.writeData(draw_idx, (char*)m_origin.data, m_image_bytes);	
	//memoryShareCreator.writeData(0, &double_buffer_done_idx, 1);
	memoryShareCreator.writeByte(double_buffer_done_idx, WRITE_FLAG_IDX);
	LOG_TRACE(tag, "share mem img size %d %d\n", m_image_bytes, double_buffer_done_idx);
	return true;
}

bool ImageShareWriter::deinit()
{
	bool ret = memoryShareCreator.deinit();
	b_init = false;
	return ret;
}
