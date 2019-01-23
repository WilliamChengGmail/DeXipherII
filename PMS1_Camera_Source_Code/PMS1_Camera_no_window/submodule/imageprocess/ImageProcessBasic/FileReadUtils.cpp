#include "FileReadUtils.h"

bool FileReadUtils::stringOperate(string left, string right) { return left < right; }

void FileReadUtils::getAllFolderInPath(LPCTSTR path, vector<string>* filePathVector)
{
	TCHAR searchFolderWithStar[2048];
	_tcscpy(searchFolderWithStar, path);
	_tcscat(searchFolderWithStar, _T("*"));

	WIN32_FIND_DATA ffd;
	HANDLE hFind = INVALID_HANDLE_VALUE;

	// Find the first file in the directory.
	//wcout << searchFolder << endl;
	hFind = FindFirstFile(searchFolderWithStar, &ffd);
	if (INVALID_HANDLE_VALUE == hFind) {
		printf("FindFirstFile failed (%d)\n", GetLastError());
		system("pause");
		return;
	}
	// List all the files in the directory with some info about them.	
	do{
		if ((ffd.dwFileAttributes & FILE_ATTRIBUTE_DIRECTORY)){
#ifdef  UNICODE
			wstring folderPathStringW(ffd.cFileName);
			string folderPathString(folderPathStringW.begin(), folderPathStringW.end());//wstring to string
#else
			string folderPathString(ffd.cFileName);
#endif
			filePathVector->push_back(folderPathString);
		}
	} while (FindNextFile(hFind, &ffd) != 0);
	FindClose(hFind);//記得加，否則會memory leak
}

void FileReadUtils::showForlderName(vector<string> *folderPathVector, string log_class){
	//排序
	sort(folderPathVector->begin(), folderPathVector->end(), stringOperate);

	LOG_TRACE(log_class, "====== check sort =======");
	for (size_t i = 0; i < folderPathVector->size(); i++){
		LOG_TRACE(log_class, (*folderPathVector)[i].c_str());
	}
	LOG_TRACE(log_class, "====== check sort end =======");
}

void FileReadUtils::stringToTchar(TCHAR* tcharPtr, size_t tcharSize, string str)
{
#ifdef  UNICODE
	wstring folderPathStringW(str.begin(), str.end());
	//_tcscpy_s(目標位置, 目標位置的元素個數, 來源位置);
	_tcscpy_s(tcharPtr, tcharSize, folderPathStringW.c_str());
#else
	_tcscpy_s(tcharPtr, tcharSize, str.c_str());
#endif
}

void FileReadUtils::readFolderProcess(FileReaderController* myController, LPCTSTR searchFolderNoStar, string log_class, string target){
	int CAPTURE_PER_ROUND = 10;
	//Find all folders in input folder
	vector<string> folderPathVector;
	getAllFolderInPath(searchFolderNoStar, &folderPathVector);

	FileReadUtils::showForlderName(&folderPathVector, log_class);
	int times = folderPathVector.size();
	LOG_TRACE(log_class, "資料夾共有 %d 個", times);

	DWORD dwWaitResult;
	HANDLE workFinishEvent = CreateEvent(
		NULL,	// default security attributes
		FALSE,	// manual-reset event, FALSE-> event 自動重置為down
		FALSE,	// initial state is nonsignaled
		NULL	// object name
		);
	myController->setFileReaderFinishedEvent(&workFinishEvent);

	LOG_TRACE(log_class, "請輸入目標資料夾，all為全部");
	string targetFolder = target;
	if (targetFolder.empty()){
		cin >> targetFolder;
	}
	LOG_TRACE(log_class, "目標為 -- %s --", targetFolder.c_str());
	bool b_all = false;
	if (targetFolder.compare("all") == 0){
		b_all = true;
	}
	for (int i = 2; i < times; i++){
		if (b_all || targetFolder.compare(folderPathVector[i]) == 0){
			//設定資料夾
			TCHAR subFolderPathName[1024];
			stringToTchar(subFolderPathName, sizeof(subFolderPathName) / sizeof(subFolderPathName[0]), folderPathVector[i]);
			myController->setFileReadersubFolder(subFolderPathName);
			myController->setFileReaderImg(std::string());
			//辨識
			myController->checkPicture(CAPTURE_PER_ROUND);
			//wait for previous process done
			dwWaitResult = WaitForSingleObject(
				workFinishEvent, // event handle
				INFINITE);
			Sleep(500);
			if (i == times - 1){
				LOG_TRACE(log_class, "全部完成");
			}
			else {
				LOG_TRACE(log_class, "繼續下一任務");
			}
		}
	}
}

void FileReadUtils::readFolderSingleImgProcess(FileReaderController* myController, LPCTSTR searchFolderNoStar, string log_class, string target_folder, string target_img){
	int CAPTURE_PER_ROUND = 10;
	//Find all folders in input folder
	vector<string> folderPathVector;
	getAllFolderInPath(searchFolderNoStar, &folderPathVector);

	FileReadUtils::showForlderName(&folderPathVector, log_class);
	int times = folderPathVector.size();
	LOG_TRACE(log_class, "資料夾共有 %d 個", times);

	DWORD dwWaitResult;
	HANDLE workFinishEvent = CreateEvent(
		NULL,	// default security attributes
		FALSE,	// manual-reset event, FALSE-> event 自動重置為down
		FALSE,	// initial state is nonsignaled
		NULL	// object name
		);
	myController->setFileReaderFinishedEvent(&workFinishEvent);

	LOG_TRACE(log_class, "請輸入目標資料夾，all為全部");
	string targetFolder = target_folder;
	if (targetFolder.empty())
		cin >> targetFolder;

	LOG_TRACE(log_class, "目標為 -- %s --", targetFolder.c_str());
	bool b_all = false;
	if (targetFolder.compare("all") == 0){
		b_all = true;
	}
	LOG_TRACE(log_class, "請輸入目標圖片，all為全部");
	string targetImg = target_img;
	if (targetImg.empty())
		cin >> targetImg;

	if (targetImg.compare("all") == 0){
		targetImg.clear();
	}

	LOG_TRACE(log_class, targetImg.empty() ? "Process all img!" : "Process single img!");

	for (int i = 2; i < times; i++){
		if (b_all || targetFolder.compare(folderPathVector[i]) == 0){
			//設定資料夾
			TCHAR subFolderPathName[1024];
			stringToTchar(subFolderPathName, sizeof(subFolderPathName) / sizeof(subFolderPathName[0]), folderPathVector[i]);
			myController->setFileReadersubFolder(subFolderPathName);
			myController->setFileReaderImg(targetImg);
			//辨識
			myController->checkPicture(CAPTURE_PER_ROUND);
			//wait for previous process done
			dwWaitResult = WaitForSingleObject(
				workFinishEvent, // event handle
				INFINITE);
			Sleep(500);
			if (i == times - 1){
				LOG_TRACE(log_class, "全部完成");
			}
			else {
				LOG_TRACE(log_class, "繼續下一任務");
			}
		}
	}
}

void FileReadUtils::getAllJPGInFolder(LPCTSTR path, vector<string>* filePathVector)
{
	TCHAR searchFolderWithStar[2048];
	_tcscpy(searchFolderWithStar, path);
	_tcscat(searchFolderWithStar, _T("*.jpg"));

	WIN32_FIND_DATA ffd;
	HANDLE hFind = INVALID_HANDLE_VALUE;

	// Find the first file in the directory.
	//wcout << searchFolder << endl;
	hFind = FindFirstFile(searchFolderWithStar, &ffd);
	if (INVALID_HANDLE_VALUE == hFind) {
		printf("FindFirstFile failed (%d)\n", GetLastError());
		system("pause");
		return;
	}
	// List all the files in the directory with some info about them.	
	do{
		if (!(ffd.dwFileAttributes & FILE_ATTRIBUTE_DIRECTORY)){
#ifdef  UNICODE
			wstring folderPathStringW(ffd.cFileName);
			string folderPathString(folderPathStringW.begin(), folderPathStringW.end());//wstring to string
#else
			string folderPathString(ffd.cFileName);
#endif
			filePathVector->push_back(folderPathString);
		}
	} while (FindNextFile(hFind, &ffd) != 0);
	FindClose(hFind);//記得加，否則會memory leak
}

void FileReadUtils::getAllImageTypeInFolder(const char* type, LPCTSTR path, vector<string>* filePathVector)
{
	TCHAR searchFolderWithStar[2048];
	_tcscpy(searchFolderWithStar, path);
	_tcscat(searchFolderWithStar, _T(type));

	WIN32_FIND_DATA ffd;
	HANDLE hFind = INVALID_HANDLE_VALUE;

	// Find the first file in the directory.
	//wcout << searchFolder << endl;
	hFind = FindFirstFile(searchFolderWithStar, &ffd);
	if (INVALID_HANDLE_VALUE == hFind) {
		printf("FindFirstFile failed (%d)\n", GetLastError());
		system("pause");
		return;
	}
	// List all the files in the directory with some info about them.	
	do{
		if (!(ffd.dwFileAttributes & FILE_ATTRIBUTE_DIRECTORY)){
#ifdef  UNICODE
			wstring folderPathStringW(ffd.cFileName);
			string folderPathString(folderPathStringW.begin(), folderPathStringW.end());//wstring to string
#else
			string folderPathString(ffd.cFileName);
#endif
			filePathVector->push_back(folderPathString);
		}
	} while (FindNextFile(hFind, &ffd) != 0);
	FindClose(hFind);//記得加，否則會memory leak
}

int FileReadUtils::getFileCount(LPCTSTR searchFolder)
{
	WIN32_FIND_DATA ffd;
	HANDLE hFind = INVALID_HANDLE_VALUE;

	// Find the first file in the directory.
	//wcout << searchFolder << endl;

	hFind = FindFirstFile(searchFolder, &ffd);

	if (INVALID_HANDLE_VALUE == hFind) {
		printf("FindFirstFile failed (%d)\n", GetLastError());
		return 0;
	}

	// List all the files in the directory with some info about them.
	int count = 0;
	do{
		if (!(ffd.dwFileAttributes & FILE_ATTRIBUTE_DIRECTORY)){
			count++;
		}
	} while (FindNextFile(hFind, &ffd) != 0);
	//cout << count << endl;
	FindClose(hFind);//記得加，否則會memory leak
	return count;
}

int FileReadUtils::getFolderCount(LPCTSTR searchFolder)
{
	WIN32_FIND_DATA ffd;
	HANDLE hFind = INVALID_HANDLE_VALUE;

	// Find the first file in the directory.
	//wcout << searchFolder << endl;
	hFind = FindFirstFile(searchFolder, &ffd);

	if (INVALID_HANDLE_VALUE == hFind) {
		wcout << searchFolder << endl;
		printf("FindFirstFile failed (%d)\n", GetLastError());
		return 0;
	}
	// List all the files in the directory with some info about them.
	int count = 0;
	do{
		if ((ffd.dwFileAttributes & FILE_ATTRIBUTE_DIRECTORY)){
			count++;
		}
	} while (FindNextFile(hFind, &ffd) != 0);
	cout << count << endl;
	FindClose(hFind);//記得加，否則會memory leak
	return count;
}

bool FileReadUtils::dirExists(LPCTSTR folderPath)
{
	DWORD ftyp = GetFileAttributes(folderPath);
	if (ftyp == INVALID_FILE_ATTRIBUTES)
		return false;  //something is wrong with your path!

	if (ftyp & FILE_ATTRIBUTE_DIRECTORY)
		return true;   // this is a directory!

	return false;    // this is not a directory!
}