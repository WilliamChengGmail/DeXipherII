/**
* 檔案名稱: BresenhamLine.h
* 檔案摘要: 線演算法
* 版本編號: 0.0.1
* 作者:	 Jim
* 完成日期: 2016.4.6
* 修改記錄：
*			版號: 0.0.1 修改日期: 2016.4.6
*			修改內容: 初版建立 修改人: Jim
*/
#ifndef __BRESENHAMLINE_H_
#define __BRESENHAMLINE_H_

#include <string>
#include "ILine.h"

using namespace std;

class BresenhamLine : public ILine{
public:
	BresenhamLine();
	~BresenhamLine();
	void doLine(int x0, int y0, int x1, int y1, int stride, int channel);
	void setListener(ILineListener* listener);
private:
	ILineListener* listener = NULL;
	string class_name = "BresenhamLine";
};
#endif // end of __BRESENHAMLINE_H_