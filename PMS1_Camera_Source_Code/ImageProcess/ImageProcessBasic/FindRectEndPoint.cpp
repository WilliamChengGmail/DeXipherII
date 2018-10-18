#include "FindRectEndPoint.h"

FindRectEndPoint::FindRectEndPoint()
{
	
}

FindRectEndPoint::~FindRectEndPoint()
{

}

void FindRectEndPoint::addPoint(Point* p)
{
	rectPointList.push_back(*p);
}

void FindRectEndPoint::clear()
{
	rectPointList.clear();
}

void FindRectEndPoint::getLeftDown(Point* target)
{
	getLeftDown(&rectPointList, target);
}

void FindRectEndPoint::getLeftDown(vector<Point>* rectPointList, Point* target)
{
	int value = INT_MAX;
	for (Point p : *rectPointList){
		int lineValue = p.x - p.y;
		if (lineValue < value){
			value = lineValue;
			target->x = p.x;
			target->y = p.y;
		}
		else if (lineValue == value){
			//使用第二種方法
			if (p.x < target->x){
				target->x = p.x;
				target->y = p.y;
			}
		}
	}
}

void FindRectEndPoint::getRightTop(Point* target)
{
	getRightTop(&rectPointList, target);
}

void FindRectEndPoint::getRightTop(vector<Point>* rectPointList, Point* target)
{
	int value = INT_MIN;
	for (Point p : *rectPointList){
		int lineValue = p.x - p.y;
		if (lineValue > value){
			value = lineValue;
			target->x = p.x;
			target->y = p.y;
		}
		else if (lineValue == value){
			//使用第二種方法
			if (p.x > target->x){
				target->x = p.x;
				target->y = p.y;
			}
		}
	}
}

void FindRectEndPoint::getRightDown(Point* target)
{
	getRightDown(&rectPointList, target);
}

void FindRectEndPoint::getRightDown(vector<Point>* rectPointList, Point* target)
{
	int value = INT_MIN;
	for (Point p : *rectPointList){
		int lineValue = p.x + p.y;
		if (lineValue > value){
			value = lineValue;
			target->x = p.x;
			target->y = p.y;
		}
		else if (lineValue == value){
			//使用第二種方法
			if (p.y > target->y){
				target->x = p.x;
				target->y = p.y;
			}
		}
	}
}

void FindRectEndPoint::getLeftTop(Point* target)
{
	getLeftTop(&rectPointList, target);
}

void FindRectEndPoint::getLeftTop(vector<Point>* rectPointList, Point* target)
{
	int value = INT_MAX;
	for (Point p : *rectPointList){
		int lineValue = p.x + p.y;
		if (lineValue < value){
			value = lineValue;
			target->x = p.x;
			target->y = p.y;
		}
		else if (lineValue == value){
			//使用第二種方法
			if (p.y < target->y){
				target->x = p.x;
				target->y = p.y;
			}
		}
	}
}

void FindRectEndPoint::mathSelfTest()
{
	FindRectEndPoint* frep = new FindRectEndPoint();
	frep->addPoint(new Point(-3, 3));
	frep->addPoint(new Point(-3, 2));
	frep->addPoint(new Point(-3, 1));
	frep->addPoint(new Point(-3, 0));
	frep->addPoint(new Point(-3, -1));
	frep->addPoint(new Point(-3, -2));
	frep->addPoint(new Point(-3, -3));

	frep->addPoint(new Point(3, 3));
	frep->addPoint(new Point(3, 2));
	frep->addPoint(new Point(3, 1));
	frep->addPoint(new Point(3, 0));
	frep->addPoint(new Point(3, -1));
	frep->addPoint(new Point(3, -2));
	frep->addPoint(new Point(3, -3));

	frep->addPoint(new Point(2, 3));
	frep->addPoint(new Point(1, 3));
	frep->addPoint(new Point(0, 3));
	frep->addPoint(new Point(-1, 3));
	frep->addPoint(new Point(-2, 3));

	frep->addPoint(new Point(2, -3));
	frep->addPoint(new Point(1, -3));
	frep->addPoint(new Point(0, -3));
	frep->addPoint(new Point(-1, -3));
	frep->addPoint(new Point(-2, -3));

	Point leftTop, rightTop, rightDown, leftDown;
	(frep->getLeftTop)(&leftTop);
	(frep->getRightTop)(&rightTop);
	(frep->getRightDown)(&rightDown);
	(frep->getLeftDown)(&leftDown);
	printf("===============================================\n");
	printf("LeftTop: %d, %d\n", leftTop.x, leftTop.y);
	printf("RightTop: %d, %d\n", rightTop.x, rightTop.y);
	printf("RightDown: %d, %d\n", rightDown.x, rightDown.y);
	printf("LeftDown: %d, %d\n", leftDown.x, leftDown.y);
	delete frep;
}

void FindRectEndPoint::mathSelfTest2()
{
	FindRectEndPoint* frep2 = new FindRectEndPoint();
	frep2->addPoint(new Point(0, 1));
	frep2->addPoint(new Point(-1, 0));
	frep2->addPoint(new Point(1, 0));
	frep2->addPoint(new Point(0, -1));

	Point leftTop, rightTop, rightDown, leftDown;
	(frep2->getLeftTop)(&leftTop);
	(frep2->getRightTop)(&rightTop);
	(frep2->getRightDown)(&rightDown);
	(frep2->getLeftDown)(&leftDown);
	printf("===============================================\n");
	printf("LeftTop: %d, %d\n", leftTop.x, leftTop.y);
	printf("RightTop: %d, %d\n", rightTop.x, rightTop.y);
	printf("RightDown: %d, %d\n", rightDown.x, rightDown.y);
	printf("LeftDown: %d, %d\n", leftDown.x, leftDown.y);
	delete frep2;
}

void FindRectEndPoint::imageSelfTest()
{
	FindRectEndPoint* frep = new FindRectEndPoint();
	frep->addPoint(new Point(5, 5));
	frep->addPoint(new Point(5, 6));
	frep->addPoint(new Point(5, 7));
	frep->addPoint(new Point(5, 8));

	frep->addPoint(new Point(6, 5));
	frep->addPoint(new Point(7, 5));
	frep->addPoint(new Point(8, 5));

	frep->addPoint(new Point(8, 6));
	frep->addPoint(new Point(8, 7));
	frep->addPoint(new Point(8, 8));

	frep->addPoint(new Point(6, 8));
	frep->addPoint(new Point(7, 8));

	Point leftTop, rightTop, rightDown, leftDown;
	(frep->getLeftTop)(&leftTop);
	(frep->getRightTop)(&rightTop);
	(frep->getRightDown)(&rightDown);
	(frep->getLeftDown)(&leftDown);
	printf("===============================================\n");
	printf("LeftTop: %d, %d\n", leftTop.x, leftTop.y);
	printf("RightTop: %d, %d\n", rightTop.x, rightTop.y);
	printf("RightDown: %d, %d\n", rightDown.x, rightDown.y);
	printf("LeftDown: %d, %d\n", leftDown.x, leftDown.y);
	delete frep;
}

void FindRectEndPoint::imageSelfTest2()
{
	FindRectEndPoint* frep = new FindRectEndPoint();
	frep->addPoint(new Point(3, 3));
	frep->addPoint(new Point(4, 4));
	frep->addPoint(new Point(2, 4));
	frep->addPoint(new Point(3, 5));

	Point leftTop, rightTop, rightDown, leftDown;
	(frep->getLeftTop)(&leftTop);
	(frep->getRightTop)(&rightTop);
	(frep->getRightDown)(&rightDown);
	(frep->getLeftDown)(&leftDown);
	printf("===============================================\n");
	printf("LeftTop: %d, %d\n", leftTop.x, leftTop.y);
	printf("RightTop: %d, %d\n", rightTop.x, rightTop.y);
	printf("RightDown: %d, %d\n", rightDown.x, rightDown.y);
	printf("LeftDown: %d, %d\n", leftDown.x, leftDown.y);
	delete frep;
}
