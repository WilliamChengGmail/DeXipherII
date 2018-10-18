#ifndef __FILEREAD_UTILS_
#define __FILEREAD_UTILS_

#include <tchar.h>
#include "log_init.h"
#include "FileReaderController.h"

using namespace std;

class FileReadUtils {
public:

	static bool stringOperate(string left, string right);

	static void getAllFolderInPath(LPCTSTR path, vector<string>* filePathVector);

	static void showForlderName(vector<string> *folderPathVector, string log_class);

	static void stringToTchar(TCHAR* tcharPtr, size_t tcharSize, string str);

	static void readFolderProcess(FileReaderController* myController, LPCTSTR searchFolderNoStar, string log_class, string target);

	static void readFolderSingleImgProcess(FileReaderController* myController, LPCTSTR searchFolderNoStar, string log_class, string target_folder, string target_img);

	static void getAllJPGInFolder(LPCTSTR path, vector<string>* filePathVector);

	static void getAllImageTypeInFolder(const char* type, LPCTSTR path, vector<string>* filePathVector);

	static int getFileCount(LPCTSTR searchFolder);

	static int getFolderCount(LPCTSTR searchFolder);

	static bool dirExists(LPCTSTR folderPath);
};
#endif //__FILEREAD_UTILS_