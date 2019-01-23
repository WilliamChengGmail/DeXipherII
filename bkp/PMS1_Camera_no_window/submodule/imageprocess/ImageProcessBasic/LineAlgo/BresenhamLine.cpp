#include "BresenhamLine.h"



BresenhamLine::BresenhamLine()
{

}

BresenhamLine::~BresenhamLine()
{

}

void BresenhamLine::doLine(int x0, int y0, int x1, int y1, int stride, int channel)
{
	if (this->listener == NULL){
		printf("listener is null");
		return;
	}

	//畫圖指標
	int index;
	//先算出差，後面便可以重覆使用
	int deltax = x1 - x0;
	int deltay = y1 - y0;
	bool steep = abs(deltay) > abs(deltax);
	//若是斜率大於1，則將其做y=x的鏡射，則斜率大於1的直線變會便成斜率小於1的直線
	if (steep){
		swap(x0, y0);
		swap(x1, y1);
		// recompute Dx, Dy after swap
		deltax = x1 - x0;
		deltay = y1 - y0;
	}

	//若是線由右到左，則將其交換，使的此方法能夠畫反方向的線
	if (steep){
		int xstep = 1;
		if (deltax < 0){
			xstep = -1;
			deltax = -deltax;
			stride = -stride;
		}
		int ystep = 1;
		if (deltay < 0){
			ystep = -1;
			deltay = -deltay;
			channel = -channel;
		}
		int TwoDy = 2 * deltay;
		int TwoDx = 2 * deltax;
		int error = deltax;
		int y = y0;
		//這個if裡面看到的y其實是x 看到的x其實是y;
		index = y * abs(channel) + x0 * abs(stride);
		int absChannel = abs(channel);
		for (int x = x0; x != x1; x += xstep){
			//處理像素
			int ret = this->listener->lineReport(y, x, absChannel, index);
			if (ret){
				printf("Error occurred!");
				break;
			}
			//處理像素結束
			index += stride;
			error = error - TwoDy;
			if (error < 0){
				error += TwoDx;
				y = y + ystep;
				index += channel;
			}
		}
	}
	else{
		int xstep = 1;
		if (deltax < 0){
			xstep = -1;
			deltax = -deltax;
			channel = -channel;
		}
		int ystep = 1;
		if (deltay < 0){
			ystep = -1;
			deltay = -deltay;
			stride = -stride;
		}
		int TwoDy = 2 * deltay;
		int TwoDx = 2 * deltax;
		int error = deltax;
		int y = y0;
		//前面提到，斜率大於1的話則把線做y=x的鏡射
		index = x0 * abs(channel) + y * abs(stride);
		int absChannel = abs(channel);
		for (int x = x0; x != x1; x += xstep){
			//處理像素
			int ret = this->listener->lineReport(x, y, absChannel, index);
			if (ret){
				printf("Error occurred!");
				break;
			}
			//處理像素結束
			index += channel;
			error = error - TwoDy;
			if (error < 0){
				error += TwoDx;
				y = y + ystep;
				index += stride;
			}
		}
	}
}

void BresenhamLine::setListener(ILineListener* listener)
{
	this->listener = listener;
}
