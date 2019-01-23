#ifndef __IALGORITHM_H_
#define __IALGORITHM_H_

#include "IReceiver.h"

class IAlgorithm : public IReceiver{
public:
	virtual void showAlgoView(bool b) {};
};
#endif //__IALGORITHM_H_