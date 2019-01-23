#ifndef __ILINE_H_
#define __ILINE_H_

#include "ILineListener.h"

class ILine {
public:
	virtual void doLine(int x0, int y0, int x1, int y1, int stride, int channel) = 0;
	virtual void setListener(ILineListener* listener) = 0;
	virtual ~ILine(){};
};
#endif //__ILINELISTENER_H_