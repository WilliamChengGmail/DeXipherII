#include <iostream>
#include <fstream>
#include "log_init.h"
#include "UnitTestExecutor.h"
#include "ExampleJsonConfig.h"

#define TAG "UnitTest"

using namespace std;

class Executor : public UnitTestExecutor {
public:
	Executor(){
		registerUnitTest();
	}
private:

	void registerUnitTest(){
		add("UnitTest", "TC001", "Read and create file",
			[&]{ TC001(); });
		add("UnitTest", "TC002", "Test staitc var.",
			[&]{ TC002(); });
		add("MemoryLeakTest", "MLTC001", "Memory leak test of reload operation.",
			[&]{ MLTC001(); });
		add("MemoryLeakTest", "MLTC002", "Memory leak test of save operation.",
			[&]{ MLTC002(); });
	}

	void TC001(){
		ExampleJsonConfig* config = ExampleJsonConfig::getInstance();
		LOG_TRACE(TAG, "config->getAbc() %d", config->getAbc());
		if (config->getAbc() == 8)
			setPass("TC001", true);
		else
			setPass("TC001", false);
	}

	void TC002(){
		ExampleJsonConfig* config = ExampleJsonConfig::getInstance();
		LOG_TRACE(TAG, "config->getMyStr() %s", config->getMyStr());
		if (config->getMyStr().compare("YA!") == 0)
			setPass("TC002", true);
		else
			setPass("TC002", false);
	}

	void MLTC001(){
		ExampleJsonConfig* config = ExampleJsonConfig::getInstance();
		LOG_TRACE(TAG, "Start");
		for (int i = 0; i < 1000000; i++){
			LOG_TRACE(TAG, "do %d", i);
			config->reload();
		}
		LOG_TRACE(TAG, "Done");
	}

	void MLTC002(){
		ExampleJsonConfig* config = ExampleJsonConfig::getInstance();
		LOG_TRACE(TAG, "Start");
		for (int i = 0; i < 1000000; i++){
			LOG_TRACE(TAG, "do %d", i);
			config->save();
		}
		LOG_TRACE(TAG, "Done");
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
