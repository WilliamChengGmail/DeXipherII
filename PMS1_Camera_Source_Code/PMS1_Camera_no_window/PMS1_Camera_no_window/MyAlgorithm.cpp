#include "MyAlgorithm.h"
#include "CommandBuilder.h"
#include "UIManager.h"

MyAlgorithm::MyAlgorithm()
{
	m_class_name = "MyAlgorithm";
	LOG_TRACE(m_class_name, "Constructor");	
}

MyAlgorithm::~MyAlgorithm()
{
	m_processImg.release();
	LOG_TRACE(m_class_name, "Destroyed");
}

void MyAlgorithm::onStart()
{
	IReceiver::onStart();
	LOG_TRACE(m_class_name, "OnStart");
	m_receiver->onStart();
}

void MyAlgorithm::onStop()
{
	LOG_TRACE(m_class_name, "onStop");
	m_receiver->onStop();
	IReceiver::onStop();
}

void MyAlgorithm::imgInput(cv::Mat* img, std::string* metadata)
{
	LOG_TRACE(m_class_name, "imgInput (channel:%d) type:%d", img->channels(), img->type());
	//for debug
	//resize(*img, *img, Size(img->cols / 8, img->rows / 8), 0, 0, INTER_LINEAR);
	m_processImg.release();
	img->copyTo(m_processImg);
	if (b_show_debug_image)
		UIManager::getInstance()->showImg(&m_processImg, "MyAlgorithm result");
	m_receiver->imgInput(img, metadata);
	return;
	//if (img->channels() == 1){

		if (CommandBuilder::getErrorCode(metadata) == 0) {

			m_processImg.release();
			img->copyTo(m_processImg);
			if (b_show_debug_image)
				UIManager::getInstance()->showImg(&m_processImg, "MyAlgorithm result");
			LOG_TRACE(m_class_name, "do algorithm!");
			//test save image
			stringstream outputCommand;
			if (metadata != NULL)
				outputCommand << *metadata;
			CommandBuilder::build(&outputCommand, SaveImageData); //Àx¦s¹Ï¤ù
			string outputStr = outputCommand.str();
			outputCommand.clear();
			outputCommand.str("");
			m_receiver->imgInput(img, &outputStr);
		}
		//else {
		//	m_receiver->imgInput(img, metadata);
		//}
	//}
}

void MyAlgorithm::showAlgoView(bool b)
{
	b_show_debug_image = b;
	if (!b_show_debug_image){
		//if (b_windowOpened){
			UIManager::getInstance()->closeWindow("MyAlgorithm result");
		//	b_windowOpened = false;
		//}
	}
}
