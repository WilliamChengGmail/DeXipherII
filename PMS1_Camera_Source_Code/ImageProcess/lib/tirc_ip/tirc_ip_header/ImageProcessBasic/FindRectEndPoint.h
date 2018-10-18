/**
* 檔案名稱: FindRectEndPoint.h
* 檔案摘要: 找出矩型的端點，以45度線找出四個端點，偵測出矩型為45度時，換公式為使用軸線找四點。(影像模式 x向右方，y向下方)
* 版本編號: 0.0.1
* 作者:	 Jim
* 完成日期: 2016.4.19
* 修改記錄：
*			版號: 0.0.1 修改日期: 2016.4.19
*			修改內容: 初版建立 修改人: Jim
*/
#ifndef FIND_RECT_END_POINT_H_
#define FIND_RECT_END_POINT_H_
#if _WIN64
#include <opencv2/opencv.hpp>
#include <opencv2/highgui.hpp>      //for imshow
#elif _WIN32
#include <opencv/cv.h>
#include <opencv2/core/core.hpp>
#include <opencv2/highgui/highgui.hpp>
#include <limits.h>
#endif

using namespace std;
using namespace cv;

class FindRectEndPoint {
public:
	FindRectEndPoint();
	~FindRectEndPoint();
	void addPoint(Point* p);
	void clear();
	void getLeftTop(Point* target);
	void getRightDown(Point* target);
	void getRightTop(Point* target);
	void getLeftDown(Point* target);

	void getLeftTop(vector<Point>* rectPointList, Point* target);
	void getRightDown(vector<Point>* rectPointList, Point* target);
	void getRightTop(vector<Point>* rectPointList, Point* target);
	void getLeftDown(vector<Point>* rectPointList, Point* target);

	void mathSelfTest();
	void mathSelfTest2();
	void imageSelfTest();
	void imageSelfTest2();
private:
	string class_name = "FindRectEndPoint";
	vector<Point> rectPointList;
};
#endif // end of FIND_RECT_END_POINT_H_