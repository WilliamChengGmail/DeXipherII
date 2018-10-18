#include "UIManager.h"

// c++ 11 single instance pattern;
UIManager* UIManager::instance = NULL;
// end of c++ 11 single instance pattern;

UIManager::UIManager()
{
	LOG_TRACE(class_name, "Constructor");
	m_queue = new BlockQueue<shared_ptr<UIMsg>>();

	DWORD dwThreadID;
	m_thread = CreateThread(
		NULL,              // default security
		0,                 // default stack size
		(LPTHREAD_START_ROUTINE)uiThread,        // name of the thread function
		(LPVOID)this,              // no thread parameters
		0,                 // default startup flags
		&dwThreadID);
}

UIManager::~UIManager()
{
	b_threadExit = true;
	m_queue->releaseAllCV();
	WaitForSingleObject(m_thread, INFINITE);
	CloseHandle(m_thread);
	delete m_queue;
	LOG_TRACE(class_name, "Destroyed");
}

int UIManager::openWindow(const string& window_name)
{
	//每一次的操作都會複製出五個物件並消除
	//1. 此function內的物件
	//2. push function內的物件 [藉由將function內物件改為reference減少一次]
	//3. queue內的物件
	//4. pop function內的物件
	//5. 最終取用者(uiFunc)內的物件
	//DisplayMsg displayMsg(window_name, NULL, open);
	//m_queue->push(displayMsg);
	//LOG_TRACE(class_name, "openWindow");
	//改用share_ptr
	shared_ptr<UIMsg> msg(new UIMsg(&window_name, NULL, open));
	m_queue->push(msg);
	return 0;
}

int UIManager::closeWindow(const string& window_name)
{
	//DisplayMsg displayMsg(window_name, NULL, close);
	//m_queue->push(displayMsg);
	shared_ptr<UIMsg> msg(new UIMsg(&window_name, NULL, close));
	m_queue->push(msg);
	//LOG_TRACE(class_name, "closeWindow");
	return 0;
}

int UIManager::showImg(cv::Mat* img, const string& window_name)
{
	//DisplayMsg displayMsg(window_name, img, display);
	//m_queue->push(displayMsg);
	shared_ptr<UIMsg> msg(new UIMsg(&window_name, img, display));
	m_queue->push(msg);
	//qLOG_TRACE(class_name, "showImg");
	return 0;
}

int UIManager::moveWindow(const string& window_name, int x, int y)
{
	//DisplayMsg displayMsg(window_name, img, display);
	//m_queue->push(displayMsg);
	shared_ptr<UIMsg> msg(new UIMsg(&window_name, x, y, uioperation_move));
	m_queue->push(msg);
	//qLOG_TRACE(class_name, "showImg");
	return 0;
}

void UIManager::uiFunc()
{
	while (true) {
		shared_ptr<UIMsg> msg = m_queue->pop();
		
		if (msg){
			switch (msg->operation){
			case open:
				cvNamedWindow(msg->window_name.c_str(), WINDOW_AUTOSIZE);
				//LOG_TRACE(class_name, "true openWindow");
				break;
			case close:
				cvDestroyWindow(msg->window_name.c_str());
				//LOG_TRACE(class_name, "true closeWindow");
				break;
			case display:
				imshow(msg->window_name.c_str(), msg->img);
				cvWaitKey(1);
				//LOG_TRACE(class_name, "true showImg");
				break;
			case uioperation_move:
				cvMoveWindow(msg->window_name.c_str(), msg->x, msg->y);
				break;
			default:
				break;
			}
		}
		else{
			LOG_TRACE(class_name, "receive empty msg...");
		}

		if (b_threadExit == TRUE && m_queue->size() == 0){
			break;
		}
	}
}

	
