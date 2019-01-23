#include "LineDataCollector.h"



int LineDataCollector::lineReport(int x, int y, int channel, int index)
{
	if (m_Img == NULL){
		printf("No img!\n"); 
		return LINE_NO_IMG;
	}

	if (x < 0 || x >= m_Img->cols || y < 0 || y >= m_Img->rows){
		printf("Out of img bound!\n"); 
		return LINE_OUT_OF_BOUND;
	}

	if ( (m_dataArrayIdx + (channel-1)) >= m_dataArrayLen){
		printf("Out of data array bound!");
		return LINE_OUT_OF_ARR_BOUND;
	}

	uchar* imgData = (uchar*)m_Img->data;
	if (channel == 1){
		m_dataArray[m_dataArrayIdx].x = x;
		m_dataArray[m_dataArrayIdx].y = y;
		m_dataArray[m_dataArrayIdx++].intensity = imgData[index];
	}else{
		for (int i = 0; i < channel; i++){
			m_dataArray[m_dataArrayIdx].x = x;
			m_dataArray[m_dataArrayIdx].y = y;
			m_dataArray[m_dataArrayIdx++].intensity = imgData[index + i];
		}
	}

	return 0;
}

void LineDataCollector::setImg(Mat* img)
{
	m_Img = img;
}

LineDataCollector::LineDataCollector()
{
	
}

LineDataCollector::~LineDataCollector()
{

}

int LineDataCollector::doCollect(int x0, int y0, int x1, int y1, int stride, int channel, ImgData* data, int dataArrLen)
{
	m_dataArray = data;
	m_dataArrayIdx = 0;
	m_dataArrayLen = dataArrLen;
	m_lineAlgo->doLine(x0, y0, x1, y1, stride, channel);
	return m_dataArrayIdx;
}

void LineDataCollector::setLineAlgotirhm(ILine* lineAlgo)
{
	m_lineAlgo = lineAlgo;
	m_lineAlgo->setListener( this );
}
