#ifndef __IACQUISITION_START_LISTENER_H_
#define __IACQUISITION_START_LISTENER_H_

class IAcquisitionStartListener{
public:
	virtual void startWaitFirstFrame(){ b_first_frame = false; };
	virtual bool isFirstFrame(){ return b_first_frame; }
	virtual void onFirstFrame(){ if(!b_first_frame) b_first_frame = true; };
protected:
	bool b_first_frame = false;
};
#endif //__IACQUISITION_START_LISTENER_H_