#include "PMS1_ImageSaveReporter.h"
#include <sstream>
#include "FileReadUtils.h"

PMS1_ImageSaveReporter::PMS1_ImageSaveReporter(){
	m_class_name = "PMS1_ImageSaveReporter";
	b_captureFolderSet = false;
	LOG_TRACE(m_class_name, "Constructor");
}

PMS1_ImageSaveReporter::~PMS1_ImageSaveReporter(){
	LOG_TRACE(m_class_name, "Destroyed");
}

bool PMS1_ImageSaveReporter::isCaptureFolderSet()
{
	return b_captureFolderSet;
}

bool PMS1_ImageSaveReporter::setCaptureFolder(LPCTSTR folderPath)
{
	//wstring to string 轉換
#ifdef UNICODE
	wstring folderPathStringW(folderPath);
	string folderPathString(folderPathStringW.begin(), folderPathStringW.end());//wstring to string
#else
	string folderPathString(folderPath);
#endif

	m_folderPathString = folderPathString;
	b_captureFolderSet = true;

	if (!FileReadUtils::dirExists(folderPath)){
		BOOL b_success = CreateDirectory(folderPath, NULL);
		if (b_success){
			LOG_DEBUG(m_class_name, " 資料夾不存在，已產生。 %s", folderPath);
		} else {
			DWORD errVal = GetLastError();
			if (errVal == ERROR_PATH_NOT_FOUND){
				LOG_DEBUG(m_class_name, " create folder fail!。 %s", folderPath);
				return false;
			}
		}
		return true;
	}
	else{
		LOG_DEBUG(m_class_name, " 資料夾已存在。 %s", folderPath);
		return true;
	}	
}

void PMS1_ImageSaveReporter::createSubFolder(string folderPath)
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

string PMS1_ImageSaveReporter::saveImage(string* fileName, Mat* img)
{
	//LOG_TRACE(m_class_name, "saveImage");
	String filePath = m_folderPathString + *fileName + m_img_ext;
	imwrite(filePath, *img);
	return filePath;
}

string PMS1_ImageSaveReporter::getSaveImagePath(string* fileName)
{
	String filePath = m_folderPathString + *fileName + m_img_ext;
	return filePath;
}

void PMS1_ImageSaveReporter::onStart()
{
	LOG_TRACE(m_class_name, "onStart");
}

void PMS1_ImageSaveReporter::onStop()
{
	LOG_TRACE(m_class_name, "onStop");
}

void PMS1_ImageSaveReporter::imgInput(cv::Mat* img, std::string* metadata)
{
	string saveImagePath;

	stringstream ss(*metadata);
	int command;
	while (ss >> command){ //先讀command

		string content;
		getline(ss, content, CMD_END_SIGNAL); //再讀內容

		switch (command) {
		case CameraShoot:
		{
			stringstream tmp(content);
			tmp >> saveImagePath;
			LOG_DEBUG(m_class_name, "* CameraShoot path: %s", saveImagePath.c_str());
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

	//need to rotate image
	/*Mat dst(cv::Size(img->rows, img->cols), img->type());
	transpose(*img, dst);
	imwrite(saveImagePath, *img);
	dst.release();*/

	imwrite(saveImagePath, *img);
	LOG_DEBUG(m_class_name, "Image saved");
}
