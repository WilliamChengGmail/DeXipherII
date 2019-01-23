#ifndef UNIT_TEST_EXECUTOR_H_
#define UNIT_TEST_EXECUTOR_H_

#include <map>
#include <sstream>
#include <iomanip>
#include <thread>
#include "MainExecutor.h"

class TestInfo {
public:
	bool pass;
	float time;
	TestInfo(bool pass, float time){
		this->pass = pass;
		this->time = time;
	}
};

using namespace chrono;

class UnitTestExecutor : public MainExecutor {
public:
	UnitTestExecutor(){		
		add("UnitTest", "showResult", "Show test result.",
			[&]{ printTestResult(); });
		add("UnitTest", "do", "Test All program by name. ( name )",
			[&]()-> void { executeTaskWithSequence();  });
	}

	~UnitTestExecutor(){
		map<string, TestInfo*>::iterator iter;
		for (iter = testResultMap.begin(); iter != testResultMap.end(); iter++){
			delete iter->second;
		}
		testResultMap.clear();
		LOG_TRACE(m_cls_name, "Release map memory");
	}

	void executeTaskWithSequence(){
		string keyword;
		cin >> keyword;
		map<string, MenuItem*>::iterator iter;
		int i = 1;
		while (true) {
			string key = keyword + buildString(i);
			if (getMenuManager()->findItems(key, iter) == MENU_MANGER_SUCCESS){
				printf("\n");
				LOG_INFO(m_cls_name, "== start %s ==", key);
				steady_clock::time_point start_time = steady_clock::now();
				iter->second->execution();
				long long pass_time = duration_cast<milliseconds>(steady_clock::now() - start_time).count();
				setExecutionTime(key, pass_time);
				findTestInfoAndShowPass(key);
			}else
				break;
			i++;
		}
		printf("\n");
		printTestResult();
	}

	string buildString(int i){
		std::stringstream ss;
		ss << std::setw(3) << std::setfill('0') << i;
		std::string seq = ss.str();
		ss.clear();
		ss.str("");
		return seq;
	}

	void setPass(string name, bool b){		
		map<string, TestInfo*>::iterator iter = testResultMap.find(name);
		if (iter != testResultMap.end())
			delete iter->second;
		testResultMap.insert(pair<string, TestInfo*>(name, new TestInfo(b,0)));
	}

	void setExecutionTime(string name, long long second){
		map<string, TestInfo*>::iterator iter = testResultMap.find(name);
		if (iter != testResultMap.end())
			iter->second->time = (float)second/1000.f;
	}

	void findTestInfoAndShowPass(string name){
		map<string, TestInfo*>::iterator iter = testResultMap.find(name);
		TestInfo* ti = NULL;
		if (iter != testResultMap.end())
			ti = iter->second;
		showPass(name, ti);
	}

	void showPass(string name, TestInfo* ti){
		if (ti != NULL){
			if (ti->pass)
				LOG_INFO(m_cls_name, "== %s pass, execution time: %fs ==", name.c_str(), ti->time);
			else
				LOG_INFO(m_cls_name, "== %s fail, execution time: %fs ==", name.c_str(), ti->time);
		} else
			LOG_INFO(m_cls_name, "== %s no result ==", name.c_str());
	}

private:
	map<string, TestInfo*> testResultMap;
	string m_cls_name = "UnitTestExecutor";

	void printTestResult(){
		printf(" ---------------------------------------------------------------\n");
		map<string, TestInfo*>::iterator iter;
		for (iter = testResultMap.begin(); iter != testResultMap.end(); iter++){
			showPass(iter->first, iter->second);
		}
		printf(" ---------------------------------------------------------------\n");
	}
};

#endif // UNIT_TEST_EXECUTOR_H_