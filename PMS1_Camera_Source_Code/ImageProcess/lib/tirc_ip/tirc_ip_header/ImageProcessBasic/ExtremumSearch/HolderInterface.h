#ifndef _HOLDER_INTERFACE_H_
#define _HOLDER_INTERFACE_H_

class FunctionHolder{
public:
	virtual double func(double) = 0;
};

class IFunctionHolder{
public:
	virtual double func(int) = 0;
};

enum Target{
	FindMin,
	FindMax
};

#endif // _HOLDER_INTERFACE_H_