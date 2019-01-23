#include "log_init.h"
#include "UnitTestExecutor.h"
#include "MemoryShareCreator.h"
#include "ImageShareWriter.h"
#if _WIN64
#include <opencv2/opencv.hpp>
#include <opencv2/highgui.hpp>      //for imshow
#elif _WIN32
#include <opencv/cv.h>
#include <opencv2/core/core.hpp>
#include <opencv2/highgui/highgui.hpp>
#endif

using namespace std;
using namespace cv;

class Executor : public UnitTestExecutor {
public:
	Executor(){
		registerUnitTest();
	}
private:
	MemoryShareCreator memoryShareCreator;
	ImageShareWriter imageShareWriter;
	string tag = "UnitTest";
	void registerUnitTest(){
		add("UnitTest", "TC001", "init MemoryShareCreator",
			[&]{ TC001(); });
		add("UnitTest", "TC002", "write data to MemoryShareCreator ( data )",
			[&]{ TC002(); });
		add("UnitTest", "TC003", "deinit MemoryShareCreator",
			[&]{ TC003(); });
		add("UnitTest", "TC004", "init ImageShareWriter and write img data",
			[&]{ TC004(); });
		add("UnitTest", "TC005", "deinit ImageShareWriter",
			[&]{ TC005(); });
		add("MemoryLeakTest", "MLTC001", "Memory leak test of ImageShareWriter's init, deinit func.",
			[&]{ MLTC001(); });
		add("MemoryLeakTest", "MLTC002", "Memory leak test of ImageShareWriter's writeImage func.",
			[&]{ MLTC002(); });
	}

	void TC001(){
		memoryShareCreator.createFileMapping(2048, "MyFileMappingObject");
	}

	void TC002(){
		string user_input;
		cin >> user_input;
		int length = user_input.length();
		char* buffer = new char[2048];
		buffer[0] = length & 0x000000ff;
		buffer[1] = (length & 0x0000ff00) >> 8;
		buffer[2] = (length & 0x00ff0000) >> 16;
		buffer[3] = (length & 0xff000000) >> 24;
		CopyMemory(buffer + 4, user_input.c_str(), length);
		memoryShareCreator.writeData(0, buffer, length + 4);
		delete buffer;
	}

	void TC003(){
		memoryShareCreator.deinit();
	}

	void TC004(){
		Mat img = imread("test.jpg", IMREAD_GRAYSCALE);
		LOG_INFO(tag, "test img info, channels:%d, type:%d", img.channels(), img.type());
		imageShareWriter.init(694, 519, "pms1_preview_mem");
		imageShareWriter.writeImage(img);
	}

	void TC005(){
		imageShareWriter.deinit();
	}

	void MLTC001(){
		for (int i = 0; i < 100000; i++){
			imageShareWriter.init(694, 519, "pms1_preview_mem");
			imageShareWriter.deinit();
			LOG_INFO(tag, "do %d times done!", i);
		}
	}

	void MLTC002(){
		Mat img = imread("test.jpg", IMREAD_GRAYSCALE);
		LOG_INFO(tag, "test img info, channels:%d, type:%d", img.channels(), img.type());
		imageShareWriter.init(694, 519, "pms1_preview_mem");
		for (int i = 0; i < 100000; i++){
			imageShareWriter.writeImage(img);
			LOG_INFO(tag, "do %d times done!", i);
		}
		imageShareWriter.deinit();
	}
};

int main(){
	LOG_INIT();
	Executor* executor = new Executor();
	executor->doMainThread();
	delete executor;
	system("pause");
	return 0;
}
