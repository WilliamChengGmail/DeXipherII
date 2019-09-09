#include "log_init.h"
#include "UnitTestExecutor.h"
#include "MemoryShareReader.h"

using namespace std;

class Executor : public UnitTestExecutor {
public:
	Executor(){
		registerUnitTest();
	}
private:
	MemoryShareReader memoryShareReader;
	bool b_exit = false;
	string tag = "UnitTest";
	void registerUnitTest(){
		add("UnitTest", "TC001", "init share memory",
			[&]{ TC001(); });
		add("UnitTest", "TC002", "read memory",
			[&]{ TC002(); });
		add("UnitTest", "TC003", "write data to MemoryShareCreator ( data )",
			[&]{ TC003(); });
		add("UnitTest", "TC004", "deinit",
			[&]{ TC004(); });
		add("UnitTest", "read", "read memory",
			[&]{ doRead(); });
		add("UnitTest", "write", "write data to MemoryShareCreator ( data )",
			[&]{ doWrite(); });
		add("UnitTest", "readByte", "read single byte (idx)",
			[&]{ doReadSingleByte(); });
		add("UnitTest", "writeByte", "write single byte ( data idx )",
			[&]{ doWriteSingleByte(); });
		add("MemoryLeakTest", "MLTC001", "Memory leak test of MemoryShareReader's init, deinit func.",
			[&]{ MLTC001(); });
		add("MemoryLeakTest", "MLTC002", "Memory leak test of MemoryShareReader's readData func.",
			[&]{ MLTC002(); });
		add("Example", "startMonitor", "start monitor memory",
			[&]{ startMonitor(); });
		add("Example", "stopMonitor", "stop monitor memory",
			[&]{ stopMonitor(); });
	}

	void TC001(){
		memoryShareReader.createFileMapping(2048, "MyFileMappingObject");
	}

	void doReadSingleByte(){
		int user_input;
		cin >> user_input;
		char data = 0;
		memoryShareReader.readByte(&data, user_input);
		printf("readByte: %d\n", data);
	}

	void doWriteSingleByte(){
		int user_input_data, user_input_idx;
		cin >> user_input_data;
		cin >> user_input_idx;
		char data = 0;
		memoryShareReader.writeByte(user_input_data, user_input_idx);
		cout << "writeByte" << endl;
	}


	void doRead(){
		char* buffer = new char[2048];
		memoryShareReader.readData(buffer, 0, 2048);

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

	void TC002(){
		doRead();
	}

	void TC003(){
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
		memoryShareReader.writeData(0, buffer, length + 4);
		delete buffer;
	}

	void TC004(){
		memoryShareReader.deinit();
	}

	static void call_from_thread(Executor* me) {
		while (!me->b_exit){
			me->doRead();
			Sleep(1000);
		}
		LOG_TRACE(me->tag, "exit from thread");
	}

	void startMonitor(){
		std::thread t1(call_from_thread, this);
		t1.detach();
	}

	void stopMonitor(){
		b_exit = true;
	}

	void MLTC001(){
		for (int i = 0; i < 100000; i++){
			memoryShareReader.createFileMapping(720378, "pms1_preview_mem");
			memoryShareReader.deinit();
			LOG_INFO(tag, "do %d times done!", i);
		}
	}

	void MLTC002(){
		memoryShareReader.createFileMapping(720378, "pms1_preview_mem");
		for (int i = 0; i < 100000; i++){
			char* buffer = new char[720378];
			memoryShareReader.readData(buffer, 0, 720378);
			delete buffer;
			LOG_INFO(tag, "do %d times done!", i);
		}
		memoryShareReader.deinit();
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
