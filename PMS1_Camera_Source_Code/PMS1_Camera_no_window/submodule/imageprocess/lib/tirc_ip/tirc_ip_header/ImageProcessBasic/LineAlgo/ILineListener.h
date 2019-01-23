#ifndef __ILINELISTENER_H_
#define __ILINELISTENER_H_

#define LINE_OUT_OF_ARR_BOUND (-3)
#define LINE_OUT_OF_BOUND (-2)
#define LINE_NO_IMG (-1)

class ILineListener{
public:
	//************************************
	// Method:    lineReport
	// FullName:  ILineListener::lineReport
	// Access:    virtual public 
	// Returns:   int 若是超出限界則非0
	// Qualifier:
	// Parameter: int index 輸出圖片的index
	//************************************
	virtual int lineReport(int x, int y, int channel, int index) = 0;
};
#endif //__ILINELISTENER_H_