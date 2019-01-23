#include "VHLine.h"



VHLine::VHLine()
{

}

VHLine::~VHLine()
{

}

void VHLine::doLine(int x0, int y0, int x1, int y1, int stride, int channel)
{
	if (listener == NULL){
		printf("listener is null\n");
		return;
	}

	if (x0 != x1 && y0 != y1){
		printf("Not a vertical or horizontal line!\n");
	}
	else if (x0 == x1){ //ª½½u
		int yStep = 1;
		int idx = y0 * stride + x0 * channel;

		if (y0 > y1){
			yStep = -1;
			stride = -stride;
		}

		for (int y = y0; y != y1; y += yStep){
			int ret = listener->lineReport(x0, y, channel, idx);
			if (ret){
				printf("Error occurred!");
				break;
			}
			idx += stride;
		}
	}
	else if (y0 == y1){ //¾î½u
		int xStep = 1;
		int idx = y0 * stride + x0 * channel;

		if (x0 > x1){
			xStep = -1;
			channel = -channel;
		}
		int absChannel = abs(channel);
		for (int x = x0; x != x1; x += xStep){
			int ret = listener->lineReport(x, y0, absChannel, idx);
			if (ret){
				printf("Error occurred!");
				break;
			}
			idx += channel;
		}
	}
}

void VHLine::setListener(ILineListener* listener)
{
	this->listener = listener;
}
