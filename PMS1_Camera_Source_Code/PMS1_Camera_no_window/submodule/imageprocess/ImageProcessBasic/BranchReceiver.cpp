#include "BranchReceiver.h"

BranchReceiver::BranchReceiver()
{
	m_class_name = "BranchReceiver";
	LOG_TRACE(m_class_name, "Constructor");
}

BranchReceiver::~BranchReceiver()
{	
	LOG_TRACE(m_class_name, "Destroyed");
}

void BranchReceiver::onStart()
{
	LOG_TRACE(m_class_name, "OnStart");
	m_receiver->onStart();
	for (vector<IReceiver*>::iterator it = branchList.begin(); it != branchList.end(); ++it){
		IReceiver* branch = *it;
		branch->onStart();
	}
}

void BranchReceiver::onStop()
{
	LOG_TRACE(m_class_name, "onStop");
	m_receiver->onStop();
	for (vector<IReceiver*>::iterator it = branchList.begin(); it != branchList.end(); ++it){
		IReceiver* branch = *it;
		branch->onStop();
	}
}

void BranchReceiver::imgInput(cv::Mat* img, std::string* metadata)
{
	//此處代表，所有人都會用同一張圖片，後面的使用者要特別注意
	LOG_TRACE(m_class_name, "imgInput");
	m_receiver->imgInput(img, metadata);
	for (vector<IReceiver*>::iterator it = branchList.begin(); it != branchList.end(); ++it){
		IReceiver* branch = *it;
		branch->imgInput(img, metadata);
	}
}

void BranchReceiver::addBranch(IReceiver* branch)
{
	LOG_TRACE(m_class_name, "addBranch");
	branchList.push_back(branch);
}

vector<IReceiver*>* BranchReceiver::getBranches(){
	return &branchList;
}
