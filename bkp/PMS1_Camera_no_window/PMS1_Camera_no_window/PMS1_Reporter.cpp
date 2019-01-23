#include "PMS1_Reporter.h"
#include "CommandBuilder.h"

MyReporter::MyReporter()
{
	m_class_name = "MyReporter";
	LOG_TRACE(m_class_name, "Constructor");
	m_capturer = NULL;
	m_saver = new PMS1_ImageSaveReporter();
	//jpg_saver = new ImageSaver();
	//jpg_saver->setImageType(".jpg");
}

MyReporter::~MyReporter()
{
	delete m_saver;
	//delete jpg_saver;
	LOG_TRACE(m_class_name, "Destroyed");
}

void MyReporter::onStart()
{
	LOG_TRACE(m_class_name, "OnStart");
	if (m_receiver)
		m_receiver->onStart();
}

void MyReporter::onStop()
{
	if (m_receiver)
		m_receiver->onStop();
	LOG_TRACE(m_class_name, "onStop");
}

void MyReporter::imgInput(cv::Mat* img, std::string* metadata)
{
	//LOG_TRACE(m_class_name, "cmd: \"%s\"", (*metadata).c_str());
	stringstream ss(*metadata);
	int command;
	string saveImageName;
	while (ss >> command){ //先讀command

		string content;
		getline(ss, content, CMD_END_SIGNAL); //再讀內容

		switch (command) {
		case OutputInt:
		{
			stringstream tmp(content);
			int data;
			tmp >> data;
			tmp.clear();
			tmp.str("");
			LOG_DEBUG(m_class_name, "* Get result! int = %d", data);
			break;
		}
		case OutputDouble:
		{
			stringstream tmp(content);
			double data;
			tmp >> data;
			tmp.clear();
			tmp.str("");
			//send to zmq
			if (m_commController)
				m_commController->outputResult("CAMERA.getEdgeValue", data);
			//sendCommandWithOneData(m_sender, "getEdgeValue", data);

			if (b_one_time_debug){
				LOG_DEBUG(m_class_name, "name:%s edgeValue:%.0f", saveImageName.c_str(), data);
				b_one_time_debug = false;
			}
			break;
		}
		case OutputDoubleDebug:
		{
			stringstream tmp(content);
			string name;
			double data;
			tmp >> name;
			tmp >> data;
			tmp.clear();
			tmp.str("");
			//LOG_DEBUG(m_class_name, "* filaName: %s Get result! double = %.2f", saveImageName.c_str(), data);
			LOG_DEBUG(m_class_name, "name:%s edgeValue:%.0f", name.c_str(), data);
			break;
		}
		case OutputString:
		{
			stringstream tmp(content);
			string data;
			tmp >> data;
			tmp.clear();
			tmp.str("");
			LOG_DEBUG(m_class_name, "* Get result! string = %s", data.c_str());
			break;
		}
		case StopCapturer:
		{
			LOG_DEBUG(m_class_name, "* Stop capturer");
			if (m_capturer)
				m_capturer->stopFrameCapture();
			break;
		}
		case StopNonStopCapture:
		{
			LOG_DEBUG(m_class_name, "* Stop nonstop capture");
			if (m_capturer)
				m_capturer->stopNonStopMode();
			break;
		}
		case RestartCapturer:
		{
			LOG_DEBUG(m_class_name, "* RestartCapturer capturer");
			if (m_capturer)
				m_capturer->startFrameCapture(30);
			break;
		}
		case SaveImageName:{
			stringstream tmp(content);
			tmp >> saveImageName;
			tmp.clear();
			tmp.str("");
			break;
		}
		case SaveImageData:
		{
			//LOG_DEBUG(class_name, "Image Data Save");
			if (m_saver->isCaptureFolderSet()){
				m_saver->saveImage(&saveImageName, img);
			}
			break;
		}
		case CameraShoot:
		{
			string fileFullPath;
			if (m_saver->isCaptureFolderSet()){
				//fileFullPath = m_saver->saveImage(&saveImageName, img);
				//img->convertTo(*img, CV_8UC1, 0.0625);
				//jpg_saver->saveImage(&saveImageName, img);
				fileFullPath = m_saver->getSaveImagePath(&saveImageName);
			}
			//send to zmq
			if (m_commController)
				m_commController->outputResult("CAMERA.shoot", fileFullPath);
			LOG_INFO(m_class_name, "CameraShoot path:%s", fileFullPath.c_str());
			
			//sendCommandWithOneData(m_sender, "shoot", fileFullPath);
			if (m_capturer && m_capturer->getCameraShootNum() == 0){
				if (m_capturer->getImageChannel() != m_origin_channel)
					m_capturer->setImageChannel(m_origin_channel);
			}

			//傳送檔案位置命令
			stringstream saveImageCommand;
			CommandBuilder::build(&saveImageCommand, CameraShoot, &fileFullPath);
			string command = saveImageCommand.str();
			saveImageCommand.clear();
			saveImageCommand.str("");
			if (m_receiver)
				m_receiver->imgInput(img, &command);

		}
		default:
			break;
		}
	}
	ss.clear();
	ss.str("");

	//LOG_DEBUG(class_name, "finish command");
}

/*
void MyReporter::dataInput(ReceiverData* data)
{
LOG_TRACE(class_name, "dataInput");
switch (data->code) {
case OutputResult:
{
LOG_DEBUG(class_name, "Get result! y=%d", *(int*)data->data0);
break;
}
case StopCapturer:
{
LOG_DEBUG(class_name, "Stop capturer");
if (m_capturer)
m_capturer->stopFrameCapture();
break;
}
case SaveImageData:
{
LOG_DEBUG(class_name, "Image Data Save");
if (m_saver->isCaptureFolderSet()){
string* fileName = (string*)data->data0;
Mat* img = (Mat*)data->data1;
m_saver->saveImage(fileName, img);
}
break;
}
default:
break;
}
}
*/

void MyReporter::setICapturer(ICapturer* capturer)
{
	m_capturer = capturer;
}

CaptureErrorType MyReporter::setReportDataPath(LPCTSTR folderPath)
{
	if (m_saver->setCaptureFolder(folderPath))
		return Success;
	else
		return CreateFolderFail;
	//jpg_saver->setCaptureFolder(folderPath);
}

void MyReporter::setReportDataExt(string type){
	m_saver->setImageType(type);
}