#include "BetterIDController.h"

BetterIDController::BetterIDController(){
	m_class_name = "BetterIDController";
	LOG_TRACE(m_class_name, "Constructor");
	fileReader = new SingleFileReader();
	betterId = new PMS1_BetterId();
	fileReader->setReceiver(betterId);
	//fileReader->setImageChannel(Binary);
}

BetterIDController::~BetterIDController(){
	LOG_TRACE(m_class_name, "Destroyed");
	if (fileReader)
		delete fileReader;
	if (betterId)
		delete betterId;
}

void BetterIDController::doRecog(string img_path){
	fileReader->setImagePath(img_path);
	fileReader->startFrameCapture(1);
}