#include <iostream>
#include <map>
#include "CheckTimer.h"
#include "log_init.h"
#include "MenuManager.h"
#include "UnitTestExecutor.h"
#include "TestStaticVar.h"

#define TAG "UnitTest"

using namespace std;

class : public IChecker {
	void doCheck(){
		LOG_TRACE(TAG, "check");
	};
} ichecker;


class Executor : public UnitTestExecutor {
public:
	Executor(){
		checkTimer.setChecker(&ichecker);
		registerUnitTest();
	}
private:
	CheckTimer checkTimer{1000, "UnitTest"};	

	void registerUnitTest(){
		add("UnitTest", "TC001", "Test work flow.",
			[&]{ TC001(); });
		add("MemoryLeakTest", "MLTC001","Memory leak test of open and close operation.",
			[&]{ MLTC001(); });
		add("UnitTest", "TC002", "Test staitc var.",
			[&]{ TC002(); });
	}

	void TC001(){
		checkTimer.setEnable(true);

		this_thread::sleep_for(chrono::seconds(5));

		for (int i = 0; i < 10; i++){
			checkTimer.checkReset();
			LOG_TRACE(TAG, "do reset");
			this_thread::sleep_for(chrono::milliseconds(500));
		}

		this_thread::sleep_for(chrono::seconds(5));
		checkTimer.setEnable(false);

		string func_name = "TC001";
		setPass(func_name, true);
	}

	void TC002(){
		LOG_INFO(TAG, "static var: %d", TestStaticVar::staticVar);
		TestStaticVar* t1 = new TestStaticVar();
		delete t1;
		TestStaticVar::staticVar = 8;
		TestStaticVar* t2 = new TestStaticVar();
		delete t2;
		LOG_INFO(TAG, "static var: %d", TestStaticVar::staticVar);

		string func_name = "TC002";
		if (TestStaticVar::staticVar == 8)
			setPass(func_name, true);
		else
			setPass(func_name, false);
	}

	void MLTC001(){
		checkTimer.close();
		for (int i = 0; i < 10000; i++){
			checkTimer.open();
			checkTimer.close();
		}
		checkTimer.open();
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