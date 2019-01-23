#include "ImageSaver.h"
#include <sstream>
#include "FileReadUtils.h"

ImageSaver::ImageSaver(){
	m_class_name = "ImageSaver";
	b_captureFolderSet = false;
	LOG_TRACE(m_class_name, "Constructor");
}

ImageSaver::~ImageSaver(){
	LOG_TRACE(m_class_name, "Destroyed");
}

bool ImageSaver::isCaptureFolderSet()
{
	return b_captureFolderSet;
}

void ImageSaver::setCaptureFolder(LPCTSTR folderPath)
{
	//wstring to string 轉換
#ifdef UNICODE
	wstring folderPathStringW(folderPath);
	string folderPathString(folderPathStringW.begin(), folderPathStringW.end());//wstring to string
#else
	string folderPathString(folderPath);
#endif

	m_folderPathString = folderPathString;

	if (!FileReadUtils::dirExists(folderPath)){
		CreateDirectory(folderPath, NULL);
		LOG_DEBUG(m_class_name, " 資料夾不存在，已產生。 %s", folderPath);
	} else{
		LOG_DEBUG(m_class_name, " 資料夾已存在。 %s", folderPath);
	}

	b_captureFolderSet = true;
}

void ImageSaver::createSubFolder(string folderPath)
{
#ifdef UNICODE
	wstring folderPathStringW(folderPath.begin(), folderPath.end());
	wstring rootFolderPathString(m_folderPathString.begin(), m_folderPathString.end());
	CreateDirectory((rootFolderPathString + folderPathStringW).c_str(), NULL);	
#else	
	CreateDirectory((m_folderPathString + folderPath).c_str(), NULL);
#endif
	LOG_DEBUG(m_class_name, " 資料夾...%s ", (m_folderPathString + folderPath).c_str());
}

string ImageSaver::saveImage(string* fileName, Mat* img)
{
	//LOG_TRACE(m_class_name, "saveImage");
	String filePath = m_folderPathString + *fileName + m_img_ext;
	imwrite(filePath, *img);
	return filePath;
}

void ImageSaver::onStart()
{
	LOG_TRACE(m_class_name, "onStart");
}

void ImageSaver::onStop()
{
	LOG_TRACE(m_class_name, "onStop");
}

void ImageSaver::imgInput(cv::Mat* img, std::string* metadata)
{
	string saveImageFolder;
	string saveImageName;

	stringstream ss(*metadata);
	int command;
	while (ss >> command){ //先讀command

		string content;
		getline(ss, content, CMD_END_SIGNAL); //再讀內容
		
		switch (command) {
		case SaveImageFolder:
		{
			stringstream tmp(content);
			tmp >> saveImageFolder;
			//LOG_DEBUG(class_name, "* SaveImagePath! string = %s", saveImageFolder.c_str());
			tmp.clear();
			tmp.str("");
			break;
		}
		case SaveImageName:
		{
			stringstream tmp(content);
			tmp >> saveImageName;
			//LOG_DEBUG(class_name, "* SaveImageName! string = %s", saveImageName.c_str());
			tmp.clear();
			tmp.str("");
			break;
		}
		default:
			break;
		}
	}
	ss.clear();
	ss.str("");

	string saveFilePath;
	saveFilePath = saveImageFolder + "//" + saveImageName;
	saveImage(&saveFilePath, img);
}
