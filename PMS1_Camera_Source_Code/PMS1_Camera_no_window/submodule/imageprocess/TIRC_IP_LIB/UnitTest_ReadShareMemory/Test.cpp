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
		add("UnitTest", "TC003", "deinit",
			[&]{ TC003(); });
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
