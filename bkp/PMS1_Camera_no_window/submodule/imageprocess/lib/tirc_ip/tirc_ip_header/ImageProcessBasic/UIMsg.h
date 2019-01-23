
#ifndef DISPLAY_MSG_H_
#define DISPLAY_MSG_H_
#include <opencv/cv.h>
#include <opencv2/core/core.hpp>
#include <opencv2/highgui/highgui.hpp>
#include "log_init.h"

using namespace std;
using namespace cv;

namespace tirc {
	enum UIOperation {
		open = 0,
		close,
		display,
		uioperation_move,
		dummy
	};

	class UIMsg {
	public:
		UIMsg(){
			this->operation = dummy;
		}

		UIMsg(const string* window_name, int x, int y, UIOperation operation){
			this->window_name = *window_name;
			this->operation = operation;
			this->x = x;
			this->y = y;
		}

		UIMsg(const string* window_name, Mat* img, UIOperation operation){
			this->window_name = *window_name;
			if (img != NULL)
				this->img = *img;
			this->operation = operation;
		}

		~UIMsg(){
			this->img.release();
			//LOG_TRACE("DisplayMsg", "**************destroyed %d", this->operation);
		}

		string window_name;
		Mat img;
		UIOperation operation;
		int x;
		int y;
	};
}

#endif // end of DISPLAY_MSG_H_