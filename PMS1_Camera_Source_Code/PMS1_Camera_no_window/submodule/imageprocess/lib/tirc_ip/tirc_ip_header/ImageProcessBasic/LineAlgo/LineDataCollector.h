/**
* 檔案名稱: LineDataCollector.h
* 檔案摘要: 收集線的資料以便於後續檢測
* 版本編號: 0.0.1
* 作者:	 Jim
* 完成日期: 2016.5.20
* 修改記錄：
*			版號: 0.0.1 修改日期: 2016.5.20
*			修改內容: 初版建立 修改人: Jim
*/
#ifndef __LINE_DATA_COLLECTOR_H_
#define __LINE_DATA_COLLECTOR_H_

#include <string>
#include "ILine.h"
#include <opencv/cv.h>
#include <opencv2/core/core.hpp>
#include <opencv2/highgui/highgui.hpp>

using namespace cv;
using namespace std;

class ImgData{
public:
	int x;
	int y;
	uchar intensity;
};

class LineDataCollector : public ILineListener {
public:
	LineDataCollector();
	~LineDataCollector();
	//************************************
	// Method:    doCollect
	// FullName:  LineDataCollector::doCollect
	// Access:    public 
	// Returns:   int 輸出共收集到多少值
	// Qualifier:
	// Parameter: int x0 起始點
	// Parameter: int y0
	// Parameter: int x1 結束點
	// Parameter: int y1
	// Parameter: int stride 圖片寬
	// Parameter: int channel 圖片高
	// Parameter: uchar * data 收集資料陣列
	// Parameter: int dataArrLen 收集資料陣列長度
	//************************************
	int doCollect(int x0, int y0, int x1, int y1, int stride, int channel, ImgData* data, int dataArrLen);
	void setLineAlgotirhm( ILine* lineAlgo );
	virtual int lineReport(int x, int y, int channel, int index) override;
	void setImg(Mat* img);

private:
	string class_name = "LineDataCollector";
	ILine* m_lineAlgo;
	Mat* m_Img = NULL;
	ImgData* m_dataArray;
	int m_dataArrayIdx = 0;
	int m_dataArrayLen = 0;
};

#endif // end of __LINE_DATA_COLLECTOR_H_