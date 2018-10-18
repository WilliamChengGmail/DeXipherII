/**
* 檔案名稱: StringLine.h
* 檔案摘要: 垂直或橫線的類別，為了使其與斜線可相容
* 版本編號: 0.0.1
* 作者:	 Jim
* 完成日期: 2016.5.20
* 修改記錄：
*			版號: 0.0.1 修改日期: 2016.5.20
*			修改內容: 初版建立 修改人: Jim
*/
#ifndef __VHLINE_H_
#define __VHLINE_H_

#include <string>
#include "ILine.h"

using namespace std;

class VHLine : public ILine{
public:
	VHLine();
	~VHLine();
	void doLine(int x0, int y0, int x1, int y1, int stride, int channel);
	void setListener(ILineListener* listener);
private:
	ILineListener* listener = NULL;
	string class_name = "VHLine";
};
#endif // end of __VHLINE_H_