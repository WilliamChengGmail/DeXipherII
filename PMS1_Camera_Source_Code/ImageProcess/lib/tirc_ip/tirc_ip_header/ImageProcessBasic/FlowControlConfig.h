/**
* 檔案名稱: FlowControlConfig.h
* 檔案摘要: 快速控制FlowController
* 版本編號: 0.0.1
* 作者:	 Jim
* 完成日期: 2016.1.18
* 修改記錄：
*			版號: 0.0.1 修改日期: 2016.1.18 修改人: Jim
*			修改內容: 初版建立 
*/

#ifndef __FLOW_CONTROL_CONFIG_H_
#define __FLOW_CONTROL_CONFIG_H_

#include <string>
#include "ICapturer.h"
#include "log_init.h"

#define BACKUP_FOLDER_PATH_LENGTH 2048
enum CapturerType{
	Type_ImageCapturer = 0,
	Type_FileReader
};

#define CameraTypeOpenCV "CameraTypeOpenCV"
#define CameraTypeOpenCVTimer "CameraTypeOpenCVTimer"
#define CameraTypeIDS "CameraTypeIDS"
#define CameraTypeVimba "CameraTypeVimba"
#define CameraTypeFileReader "CameraTypeFileReader"

enum ConfigProfile {			//快速設定 名字很明顯
	Capturer_algorithm = 0,		//讀取攝影機單獨演算法傳遞
	Capturer_backup,			//讀取攝影機單獨備份傳遞
	Capturer_algorithm_backup,	//讀取攝影機演算法與備份傳遞 
	FileReader_algorithm,		//讀取圖片單獨演算法傳遞
	Capturer_algorithm_no_buffer,//讀取攝影機單獨演算法傳遞，無緩存
	Not_support_config_Profile
};

using namespace std;

class FlowControlConfig{
public:
	FlowControlConfig();
	static void getSameLevelFolder(LPCTSTR path, TCHAR* forTest, const char* folderName);
	int setBaseFolderPath(LPCTSTR folderPath);
	int setImageBackupEnable(boolean b);
	int setCapturerType(CapturerType ct);
	static ConfigProfile str2ConfigProfile(string newConfig);
	boolean getImageBackupEnable();
	CapturerType getCapturerType();
	int setConfigProfile(ConfigProfile cp);
	ImageChannel image_channel;
	int algo_delay_num;
	boolean algo_enable;	
	LPCTSTR folderPath;
	boolean b_need_buffer = true;
	TCHAR backupPath[BACKUP_FOLDER_PATH_LENGTH];
	std::string algorithm_class_name;
	std::string captureCameraType;
	std::string	camera_setting_folder;
private:
	string class_name = "FlowControlConfig";
	boolean image_backup_enable;
	CapturerType capturer_type;
};
#endif // __FLOW_CONTROL_CONFIG_H_