#ifndef _BETTERID_CONTROLLER_H_
#define _BETTERID_CONTROLLER_H_
#include "SingleFileReader.h"
#include "PMS1_Betterid.h"

using namespace std;

class BetterIDController {
public:
	BetterIDController();
	~BetterIDController();
	void doRecog(string img_path);
	IReceiver* getAlgorithm(){ return betterId; }
	
private:
	string m_class_name;
	SingleFileReader* fileReader;
	PMS1_BetterId* betterId;

};
#endif // end of _BETTERID_CONTROLLER_H_
