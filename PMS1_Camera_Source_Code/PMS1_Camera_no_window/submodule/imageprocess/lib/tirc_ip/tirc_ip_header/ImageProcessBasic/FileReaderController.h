#ifndef _FILE_READER_CONTROLLER_
#define _FILE_READER_CONTROLLER_
#include "iCapturer.h"

class FileReaderController{
public:
	virtual CaptureErrorType checkPicture(int num) = 0;

	virtual void setFileReaderFolder(LPCTSTR folderPath) = 0;
	virtual void setFileReadersubFolder(LPCTSTR subFolderPath) = 0;
	virtual void setFileReaderFinishedEvent(HANDLE* workDoneEvent) = 0;
	virtual void setFileReaderImg(std::string imgName) = 0;
};
#endif //_FILE_READER_CONTROLLER_