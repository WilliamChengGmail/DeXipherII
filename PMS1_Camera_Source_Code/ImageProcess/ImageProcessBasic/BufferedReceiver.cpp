#include "BufferedReceiver.h"

BufferedReceiver::BufferedReceiver()
{
	m_class_name = "BufferedReceiver";
	LOG_TRACE(m_class_name, "Constructor");
	m_queue = new BlockQueue<shared_ptr<ImgParcel>>(QUEUE_DEFAULT_CAPACITY);

	DWORD dwThreadID;
	m_thread = CreateThread(
		NULL,              // default security
		0,                 // default stack size
		(LPTHREAD_START_ROUTINE)passImg,        // name of the thread function
		(LPVOID)this,              // no thread parameters
		0,                 // default startup flags
		&dwThreadID);
}

BufferedReceiver::~BufferedReceiver()
{
	b_threadExit = true;
	m_queue->releaseAllCV();
	WaitForSingleObject(m_thread, INFINITE);
	CloseHandle(m_thread);
	delete m_queue;
	LOG_TRACE(m_class_name, "Destroyed");
}

void BufferedReceiver::onStart()
{
	//LOG_TRACE(m_class_name, "OnStart");
}

void BufferedReceiver::onStop()
{
	//LOG_TRACE(m_class_name, "onStop");
	//Mat empty;
	//m_queue->push(empty);
	shared_ptr<ImgParcel> parcel;
	m_queue->push(parcel);
	if (m_queue->isStartByCall()){
		m_queue->startPop();
	}
}

void BufferedReceiver::imgInput(cv::Mat* img, std::string* metadata)
{
	//LOG_TRACE(m_class_name, "imgInput");
	//m_command_queue.push(*metadata);
	//m_queue->push(*img);
	shared_ptr<ImgParcel> parcel(new ImgParcel(img, metadata));
	m_queue->push(parcel);
	//queue裡面再pop出來的，會是同一張圖片。雖然reference的位址不一樣，但內容是同一張。
}

void BufferedReceiver::setDelayConsume(int delayNum)
{
	LOG_TRACE(m_class_name, "setDelayConsume:%d", delayNum);
	m_queue->setDelayConsume(delayNum); //設定要延遲幾張開始處理影像
}

void BufferedReceiver::passImg(void* arg)
{
	BufferedReceiver* me = ((BufferedReceiver*)arg);

	boolean b_signal_stop = true;

	while (true) {
		shared_ptr<ImgParcel> parcel = me->m_queue->pop();
		//String command;
		//if (me->m_command_queue.size() > 0){
		//	command = me->m_command_queue.pop();
		//}

		if (parcel != NULL){
			if (b_signal_stop){
				if (me->m_receiver)
					me->m_receiver->onStart();
				b_signal_stop = false;
			}
			if (me->m_receiver){
				me->m_receiver->imgInput(&parcel->img, &parcel->metadata);
			}

			//img.release();//2015/12/9 Jim: 或許需要清理，短暫實測過加不加並無影響
		}else{
			if (!b_signal_stop){
				if (me->m_receiver)
					me->m_receiver->onStop();
				b_signal_stop = true;
			}
		}
		if (me->b_threadExit == TRUE && me->m_queue->size() == 0){
			break;
		}
	}
}
