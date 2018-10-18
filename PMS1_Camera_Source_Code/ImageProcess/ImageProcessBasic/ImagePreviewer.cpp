#include "ImagePreviewer.h"

ImagePreviewer::ImagePreviewer()
{
	m_class_name = "ImagePreviewer";
	LOG_TRACE(m_class_name, "Constructor");
	m_queue = new BlockQueue<Mat>(60);

	DWORD dwThreadID;
	m_thread = CreateThread(
		NULL,              // default security
		0,                 // default stack size
		(LPTHREAD_START_ROUTINE)previewImg,        // name of the thread function
		(LPVOID)this,              // no thread parameters
		0,                 // default startup flags
		&dwThreadID);
}

ImagePreviewer::~ImagePreviewer()
{
	b_threadExit = true;
	m_queue->releaseAllCV();
	WaitForSingleObject(m_thread, INFINITE);
	CloseHandle(m_thread);
	LOG_TRACE(m_class_name, "Destroyed");
}

void ImagePreviewer::onStart()
{

	LOG_TRACE(m_class_name, "OnStart");
}

void ImagePreviewer::onStop()
{
	LOG_TRACE(m_class_name, "onStop");
	Mat empty;
	m_queue->push(empty);
}

void ImagePreviewer::imgInput(cv::Mat* img, std::string* metadata)
{
	m_queue->push(*img);
	//queue裡面再pop出來的，會是同一張圖片。雖然reference的位址不一樣，但內容是同一張。
}

void ImagePreviewer::previewImg(void* arg)
{
	ImagePreviewer* me = ((ImagePreviewer*)arg);

	boolean b_signal_stop = true;

	while (true) {
		Mat img = me->m_queue->pop();
		String command;

		if (!img.empty()){
			if (b_signal_stop){
				b_signal_stop = false;
			}
			imshow("preview", img);
			cvWaitKey(1);
			img.release();//2015/12/9 Jim: 或許需要清理，短暫實測過加不加並無影響
		}else{
			if (!b_signal_stop){
				b_signal_stop = true;
				cvDestroyWindow("preview");
			}
		}
		if (me->b_threadExit == TRUE && me->m_queue->size() == 0){
			break;
		}
	}
}
