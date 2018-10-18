#include "FlowControlConfig.h"

FlowControlConfig::FlowControlConfig()
{
	//預設參數
	image_channel = Binary;
	algo_delay_num = 0;
	algo_enable = true;
	image_backup_enable = false;
	capturer_type = Type_ImageCapturer;
}

void FlowControlConfig::getSameLevelFolder(LPCTSTR path, TCHAR* dst, const char* folderName){
	const char* pch;
	pch = strrchr(path, '/');
	//去除最尾端資料夾符號
	//printf("%s\n", path);
	memcpy(dst, path, pch - path);
	dst[pch - path] = '\0'; //把 "/"換成停止符號
	//去除最尾端資料夾名稱
	//printf("%s\n", dst);
	pch = strrchr(dst, '/');
	dst[pch - dst + 1] = '\0'; //把"/"的下一個位置換成停止符號
	//加入新資料夾名稱
	//printf("%s\n", dst);
	strcat(dst, folderName);
	//printf("%s\n", dst);
}

int FlowControlConfig::setBaseFolderPath(LPCTSTR folderPath)
{
	int ret = 0;
	this->folderPath = folderPath;
	ret = setImageBackupEnable(image_backup_enable);
	ret = setCapturerType(capturer_type);
	return ret;
}

int FlowControlConfig::setImageBackupEnable(boolean b){
	int ret = 0;
	image_backup_enable = b;
	if (b){
		if (capturer_type == Type_FileReader){
			getSameLevelFolder(folderPath, this->backupPath, "FileReaderBackup/");
			//this->backupPath = folderPath;//不能跟讀的資料夾一樣 換成同一層的FileReaderBackup資料夾
		} else {
			size_t len = strlen(folderPath);
			if (len > BACKUP_FOLDER_PATH_LENGTH){
				LOG_FATAL(class_name, "輸入檔案名稱長度超過限制(%d)", BACKUP_FOLDER_PATH_LENGTH);
				ret = -1;
			} else {
				memcpy(this->backupPath, folderPath, len);
			}
		}
	}
	return ret;
}

int FlowControlConfig::setCapturerType(CapturerType ct){
	capturer_type = ct;
	if (ct == Type_FileReader){
		if (image_backup_enable){
			getSameLevelFolder(folderPath, this->backupPath, "FileReaderBackup/");
			//this->backupPath = folderPath; //不能跟讀的資料夾一樣 換成同一層的FileReaderBackup資料夾
		}
	}
	return 0;
}

boolean FlowControlConfig::getImageBackupEnable(){
	return image_backup_enable;
}

CapturerType FlowControlConfig::getCapturerType(){
	return capturer_type;
}

int FlowControlConfig::setConfigProfile(ConfigProfile cp)
{
	int ret = 0;
	switch (cp){
	case Capturer_algorithm: //讀取攝影機單獨演算法傳遞
		algo_enable = true;
		ret = setImageBackupEnable(false);
		ret = setCapturerType(Type_ImageCapturer);
		break;
	case Capturer_algorithm_backup: //讀取攝影機演算法與備份傳遞 
		algo_enable = true;
		ret = setImageBackupEnable(true);
		ret = setCapturerType(Type_ImageCapturer);
		break;
	case Capturer_backup: //讀取攝影機單獨備份傳遞
		algo_enable = false;
		ret = setImageBackupEnable(true);
		ret = setCapturerType(Type_ImageCapturer);
		break;
	case FileReader_algorithm: //讀取圖片單獨演算法傳遞
		algo_enable = true;
		ret = setImageBackupEnable(false);
		ret = setCapturerType(Type_FileReader);
		break;
	case Capturer_algorithm_no_buffer:
		algo_enable = true;
		b_need_buffer = false;
		ret = setImageBackupEnable(false);
		ret = setCapturerType(Type_ImageCapturer);
		break;
	}
	return ret;
}

ConfigProfile FlowControlConfig::str2ConfigProfile(string newConfig){
	if (newConfig.compare("Capturer_algorithm") == 0)
		return Capturer_algorithm;
	else if (newConfig.compare("Capturer_backup") == 0)
		return Capturer_backup;
	else if (newConfig.compare("Capturer_algorithm_backup") == 0)
		return Capturer_algorithm_backup;
	else if (newConfig.compare("FileReader_algorithm") == 0)
		return FileReader_algorithm;
	else if (newConfig.compare("Capturer_algorithm_no_buffer") == 0)
		return Capturer_algorithm_no_buffer;
	else
		return Not_support_config_Profile;
}
