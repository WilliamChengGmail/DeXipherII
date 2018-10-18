#include "FileReader.h"
#include "FileReadUtils.h"
#include "log_init.h"
#include "CommandBuilder.h"

void FileReader::setImageSubFolder(string folderPath){
	m_saveImgSubFolder = folderPath;
}

CaptureErrorType FileReader::startFrameCapture(int num)
{
	SetEvent(m_threadWakeEvent);
	return Success;
}

bool FileReader::isCameraOpend(){
	return true;
}

void FileReader::setImageType(string type) {
	m_img_search_type = type;
}

void FileReader::setReadImage(string img){
	m_img_name = img;
}

void FileReader::captureImageThreadFunc(void *arg) {
	// lpParam not used in this example.	
	FileReader* me = ((FileReader*)arg);
	DWORD dwWaitResult;
	
	while (!me->b_exitThread){

		//printf("Thread %d waiting for event...\n", GetCurrentThreadId());

		dwWaitResult = WaitForSingleObject(
			me->m_threadWakeEvent, // event handle
			INFINITE);
		// indefinite wait

		if (me->b_exitThread)
			break;

		switch (dwWaitResult){
			// Event object was signaled
		case WAIT_OBJECT_0:
		{
			//printf("Thread %d capture image\n", GetCurrentThreadId());
			//
			// capture image
			//	
			if (me->m_receiver)
				me->m_receiver->onStart();

			TCHAR searchFolderPath[2048];
			_tcscpy(searchFolderPath, me->m_folderPath);
			_tcscat(searchFolderPath, me->m_subfolderPath);
			_tcscat(searchFolderPath, _T("\\"));

			//全部都先抓出來排序
			vector<string> fileNameVector;
			//RecognitionUtils::getAllJPGInFolder(searchFolderPath, &fileNameVector);
			FileReadUtils::getAllImageTypeInFolder(me->m_img_search_type.c_str(), searchFolderPath, &fileNameVector);
			sort(fileNameVector.begin(), fileNameVector.end(), FileReadUtils::stringOperate);
			/*cout << "====== check sort =======" << endl;
			for (int i = 0; i < fileNameVector.size(); i++){
			cout << fileNameVector[i] << endl;
			}
			cout << "====== check sort end =======" << endl;*/

			size_t i = 0;
			while (i < fileNameVector.size() && !me->b_exitThread) {
#ifdef  UNICODE
				wstring folderPathStringW(searchFolderPath);
				string folderPathString(folderPathStringW.begin(), folderPathStringW.end());//wstring to string
#else
				string folderPathString(searchFolderPath);
#endif
				if (me->m_img_name.empty() || me->m_img_name.compare(fileNameVector[i]) == 0){
					folderPathString += fileNameVector[i];
					//cout << folderPathString << endl;

					Mat frameCopy = imread(folderPathString, me->m_outputChannel);

					//去掉後面的點
					std::size_t pos = fileNameVector[i].find_last_of(".");
					if (me->m_receiver){
						//傳送檔案位置命令
						stringstream outputCommand;
						if (me->m_saveImgSubFolder.length() != 0)
							CommandBuilder::build(&outputCommand, SaveImageFolder, &(me->m_saveImgSubFolder));
						string saveImageName = fileNameVector[i].substr(0, pos);
						CommandBuilder::build(&outputCommand, SaveImageName, &saveImageName);
						if (me->b_enable_analysis_mode)
							CommandBuilder::build(&outputCommand, AnalysisExtraData, &(saveImageName.substr(5)));
						string command = CommandBuilder::getStrAndClear(outputCommand);
						me->m_receiver->imgInput(&frameCopy, &command);
					}
					//((FileReader*)arg)->m_timeQueue->push(fileNameVector[i].substr(0, pos));
					//((FileReader*)arg)->m_queue->push(frameCopy); //假設 mat對mat是copy一份					

					//cout << typeid(FileReader).name() << ": 加入待處理圖片 BlockQueue.size()=" << ((FileReader*)arg)->m_queue->size() << endl;
					//cout << typeid(FileReader).name() << ": " << i << ": " << ((FileReader*)arg)->captureNum << endl;
					frameCopy.release();
					char c = cvWaitKey(1);
				}
				i++;
			}
			//這邊才是真正的做完了
			//回報以進行下一個處理
			if (me->m_receiver)
				me->m_receiver->onStop();
			LOG_TRACE(me->m_class_name, "完成一個資料夾的讀取了!!");
			if (me->m_workDownEvent){
				SetEvent(*me->m_workDownEvent);
			}
			//
			// end capture image
			//
			break;
		}
			// An error occurred
		default:
			LOG_ERROR(me->m_class_name, "Wait error %d", GetLastError());
			return;
		}
	}

	LOG_TRACE(me->m_class_name, "Thread %d exiting", GetCurrentThreadId());
	return;
}

void FileReader::setFileReaderFinishEvent(HANDLE* workDoneEvent)
{
	m_workDownEvent = workDoneEvent;
}

void FileReader::setReadFolder(LPCTSTR folderPath)
{
	_tcscpy(m_folderPath, folderPath);
	DWORD dwThreadID;
	m_thread = CreateThread(
		NULL,              // default security
		0,                 // default stack size
		(LPTHREAD_START_ROUTINE)captureImageThreadFunc,        // name of the thread function
		(LPVOID)this,              // no thread parameters
		0,                 // default startup flags
		&dwThreadID);
}

void FileReader::setReadSubFolder(LPCTSTR folderPath)
{
	_tcscpy(m_subfolderPath, folderPath);
}

void FileReader::setImageChannel(ImageChannel channel)
{
	m_output_channel = channel;
	if (channel == Binary)
		m_outputChannel = IMREAD_GRAYSCALE;
	else if (channel == Color)
		m_outputChannel = IMREAD_COLOR;
}

FileReader::FileReader()
{
	m_class_name = "FileReader";
	LOG_TRACE(m_class_name, "Constructor");
	m_outputChannel = IMREAD_GRAYSCALE;
	b_exitThread = false;
	m_receiver = NULL;
	m_thread = NULL;
	m_workDownEvent = NULL;
	m_threadWakeEvent = CreateEvent(
		NULL,               // default security attributes
		FALSE,               // manual-reset event, FALSE-> event 自動重置為down
		FALSE,              // initial state is nonsignaled
		NULL  // object name
		);
	
	
}

FileReader::~FileReader()
{
	b_exitThread = true;
	SetEvent(m_threadWakeEvent);	
	if (m_thread){
		WaitForSingleObject(m_thread, INFINITE);
		CloseHandle(m_thread);
		CloseHandle(m_threadWakeEvent);
	}
	LOG_TRACE(m_class_name, "Destroyed");
}
