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
		add("UnitTest", "TC003", "read memory",
			[&]{ TC003(); });
		add("UnitTest", "TC004", "deinit MemoryShareCreator",
			[&]{ TC004(); });
		add("UnitTest", "TC005", "init ImageShareWriter and write img data",
			[&]{ TC005(); });
		add("UnitTest", "TC006", "deinit ImageShareWriter",
			[&]{ TC006(); });
		add("UnitTest", "read", "read memory",
			[&]{ doRead(); });
		add("UnitTest", "write", "write data to MemoryShareCreator ( data )",
			[&]{ doWrite(); });
		add("UnitTest", "readByte", "read single byte (idx)",
			[&]{ doReadSingleByte(); });
		add("UnitTest", "writeByte", "write single byte ( data idx )",
			[&]{ doWriteSingleByte(); });
		add("MemoryLeakTest", "MLTC001", "Memory leak test of ImageShareWriter's init, deinit func.",
			[&]{ MLTC001(); });
		add("MemoryLeakTest", "MLTC002", "Memory leak test of ImageShareWriter's writeImage func.",
			[&]{ MLTC002(); });
	}

	void TC001(){
		memoryShareCreator.createFileMapping(2048, "MyFileMappingObject");
	}

	void doReadSingleByte(){
		int user_input;
		cin >> user_input;
		char data = 0;
		memoryShareCreator.readByte(&data, user_input);
		printf("readByte: %d\n", data);
	}

	void doWriteSingleByte(){
		int user_input_data, user_input_idx;
		cin >> user_input_data;
		cin >> user_input_idx;
		char data = 0;
		memoryShareCreator.writeByte(user_input_data, user_input_idx);
		cout << "writeByte" << endl;
	}

	void TC002(){
		doWrite();
	}

	void doWrite(){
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

	void doRead(){
		char* buffer = new char[2048];
		memoryShareCreator.readData(buffer, 0, 2048);

		int length = buffer[0] & 0xff
			| (buffer[1] & 0xff) << 8
			| (buffer[2] & 0xff) << 16
			| (buffer[3] & 0xff) << 24;
		LOG_TRACE(tag, "length: %d", length);
		char* realData = new char[length + 1];
		CopyMemory(realData, buffer + 4, length);
		realData[length] = 0;
		LOG_TRACE(tag, "read length:%d data:%s", length, realData);
		delete buffer;
		delete realData;
	}

	void TC003(){
		doRead();
	}

	void TC004(){
		memoryShareCreator.deinit();
	}

	void TC005(){
		Mat img = imread("test.jpg", IMREAD_GRAYSCALE);
		LOG_INFO(tag, "test img info, channels:%d, type:%d", img.channels(), img.type());
		imageShareWriter.init(694, 519, "pms1_preview_mem");
		imageShareWriter.writeImage(img);
	}

	void TC006(){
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
