#ifndef __ADAPTIVE_STEP_SIZE_SERACH_H_
#define __ADAPTIVE_STEP_SIZE_SERACH_H_
/**
* 檔案名稱: AdaptiveStepSizeSearch
* 檔案摘要: 極值搜尋，目前僅能搜尋最大值，若是最小值要搜尋，進來前先加個負號。
* 版本編號: 0.0.1
* 作者:	 Jim
* 完成日期: 2017/3/31
* 修改記錄：
*			版號: 0.0.1 修改日期: 2017/3/31
*			修改內容: 初版。
*			修改人: Jim
*/
#include "HolderInterface.h"
#include <cmath>
#include <map>
#include <limits>
#include "log_init.h"

static int findStep = 1;
static double GOLDEN_RATIO = (1 + sqrt(5)) / 2;
static double SMALL_GOLDEN_RATIO = 2 - GOLDEN_RATIO;

class AdaptiveStepSizeSearch {
private:
	double b_debug = false;

	double m_adjust_ratio = -0.28;
	int m_multimodal_step = 17;

	int sign = 1;
	int currStep;
	double currValue;
	double nextValue;
	int currPosition;
	int m_nextPosition;
	int m_lowerBound;
	int m_upperBound;
	IFunctionHolder* m_func;
	std::map<int, double> m_cache;
	std::map<int, double>::iterator it;
	std::string m_class_name = "AdaptiveStepSizeSearch";

	void printLog(std::string str){
		if (!b_debug) return;
		LOG_TRACE(m_class_name, str.c_str());
	}

	bool adjustDirection(double nextValue, double currValue){
		if (nextValue - currValue <= 0){
			sign *= -1;
			LOG_TRACE(m_class_name, "adjustDirection:%d", sign);
			return true;
		}
		return false;
	}

	bool intoFinalStep(int currStep, int position){
		if (currStep <= 3){
			double n1 = getValue(position - 1);
			double c = getValue(position);
			double p1 = getValue(position + 1);
			if (c >= n1 && c >= p1)
				return true;
			else return false;
		}
		return false;
	}

	bool directCheckFinalStep(int posisition) {
		double n1 = getValue(posisition - 1);
		double c = getValue(posisition);
		double p1 = getValue(posisition + 1);
		if (c >= n1 && c >= p1)
			return true;
		else
			return false;

	}

	int checkLeftOrRight(int targetPosition){
		double n1 = getValue(targetPosition - 1);
		double curr = getValue(targetPosition);
		double p1 = getValue(targetPosition + 1);
		if (curr >= n1 && curr >= p1)
			return 0;
		else if (n1 > p1)
			return -1;
		else if (n1 < p1)
			return +1;
		else
			return 2;//還不確定這個要怎麼處理
	}

	double getValue(int position){
		if (position < m_lowerBound || position > m_upperBound)
			return -std::numeric_limits<double>::max();
		
		double ret;
		it = m_cache.find(position);
		if (it == m_cache.end()){
			ret = m_func->func(position);
			m_cache.insert(std::pair<int, double>(position, ret));
		}else {
			ret = it->second;
		}

		return ret;
	}

	int getNextPos(int currPosition, int currStep, int sign){
		int next = currPosition + currStep*sign;
		if (next < m_lowerBound)
			next = m_lowerBound;
		if (next > m_upperBound)
			next = m_upperBound;
		return next;
	}

	//在下一個值比現在的還小的時候，縮小步數讓下一個值比現在的大，有可能是已經超過了peak
	void goIntoFineStep(){
		while (checkNeedIntoFineStep(currValue, nextValue, currStep)) {
			doFindStep();
			doUpdateNextPositionValue();
			LOG_TRACE(m_class_name, "*checkNeedIntoFineMode m_nextPosition:%d nextValue:%.2f, currStep:%d",
				m_nextPosition, nextValue, currStep);
		}
	}

	// 因為正變負，縮小步數
	bool checkNeedIntoFineStep(double currValue, double nextValue, int currStep){
		if (currStep != findStep && nextValue - currValue < 0)
			return true;
		return false;
	}

	void doFindStep(){
		currStep *= SMALL_GOLDEN_RATIO;
		if (currStep < findStep)
			currStep = findStep;
	}

	void setFirstStepAdjustRatio(double adjust_ratio){
		m_adjust_ratio = adjust_ratio;
	}

	double getDefaultRatio(){
		return SMALL_GOLDEN_RATIO + m_adjust_ratio;
	}

	bool processSameValueSituation(){
		if (nextValue == currValue && m_nextPosition != currPosition){
			m_nextPosition = (m_nextPosition + currPosition) / 2;
			currStep = abs(m_nextPosition - currPosition);
			nextValue = getValue(m_nextPosition);
			return true;
		}
		return false;
	}

	void initDirection(){
		if (currPosition == m_lowerBound)
			sign = 1;
		else if (currPosition == m_upperBound)
			sign = -1;
		else
			sign = 1;//先等於1，取到currValue和nextValue後再來檢查
	}

	void initParameter(IFunctionHolder& funcHolder, int lowerBound, int upperBound, int startPoint, bool b_clean_cache){
		m_func = &funcHolder;
		m_lowerBound = lowerBound;
		m_upperBound = upperBound;
		if (b_clean_cache)
			m_cache.clear();
		currStep = (int)((upperBound - lowerBound) * getDefaultRatio()); //如何決定這個數字;

		initDirection();

		currPosition = startPoint;
		currValue = getValue(currPosition);
		m_nextPosition = getNextPos(currPosition, currStep, sign);
		nextValue = getValue(m_nextPosition);

		if (currPosition != m_lowerBound && currPosition != m_upperBound)
			confirmRealDirection(); //一開始就出去好像太果斷了。
	}

	void adjustStepAndDirection(){
		// 如果變成負成長，先縮小步數
		goIntoFineStep();

		// 如果變小還是負的，則往向反方向前進 
		if (adjustDirection(nextValue, currValue))
			doUpdateNextPositionValue();
	}

	bool confirmRealDirection(){
		//先用左右來確定方向再縮小
		if (checkNeedIntoFineStep(currValue, nextValue, currStep)){
			int confirmSign = checkLeftOrRight(currPosition);
			if(confirmSign == 0){
				return true;
			} else if (confirmSign != 2 && confirmSign * sign < 0){
				LOG_TRACE(m_class_name, "confirm change sign:%d", confirmSign);
				sign = confirmSign;
				doUpdateNextPositionValue();
				return false;
			}
		}
		return false;
	}

	void processBorderSituation(int lastPosition){
		if (m_nextPosition == currPosition){ //在邊界的時候會遇到的情況
			sign *= -1;
			m_nextPosition = getNextPos(currPosition, currStep, sign);
			if ((sign < 0 && m_nextPosition < lastPosition)
				|| (sign > 0 && m_nextPosition > lastPosition)){
				doFindStep();
				m_nextPosition = getNextPos(currPosition, currStep, sign);
				LOG_TRACE(m_class_name, "!!!nextPosition::%d,%d", m_nextPosition, currStep);
			}

		}
	}

	void doUpdateNextPositionValue(){
		m_nextPosition = getNextPos(currPosition, currStep, sign);
		nextValue = getValue(m_nextPosition);
	}

public:
	AdaptiveStepSizeSearch(){};

	void enableDebugMsg(){
		b_debug = true;
	}

	void disableDebugMsg(){
		b_debug = false;
	}

	//此演算法需給可能輸出值的上界減下界，才能知道比例是多少
	int doIntSearch(IFunctionHolder& funcHolder, int lowerBound, int upperBound, int startPoint, Target find, bool b_clean_cache) {

		initParameter(funcHolder, lowerBound, upperBound, startPoint, b_clean_cache);
		int lastPosition = 0;

		if (processSameValueSituation()){
			if (directCheckFinalStep(m_nextPosition))
				return m_nextPosition;
		}

		adjustStepAndDirection();
		LOG_TRACE(m_class_name, "init:%d currValue:%.2f nextValue:%.2f currStep:%d sign:%d"
			, currPosition, currValue, nextValue, currStep, sign);

		while (!intoFinalStep(currStep, m_nextPosition)){

			lastPosition = currPosition;
			currPosition = m_nextPosition;
			currValue = nextValue;
			m_nextPosition = getNextPos(currPosition, currStep, sign);
			processBorderSituation(lastPosition);

			nextValue = getValue(m_nextPosition);
			LOG_TRACE(m_class_name, "---%d,%.2f,%d,%.2f", currPosition, currValue, m_nextPosition, nextValue);

			if (processSameValueSituation()){
				if (directCheckFinalStep(m_nextPosition))
					return m_nextPosition;
			}

			if(confirmRealDirection())
				return currPosition;
			adjustStepAndDirection();

			LOG_TRACE(m_class_name, "cp:%d currValue:%.2f nextValue:%2f currStep:%d sign:%d"
				, currPosition, currValue, nextValue, currStep, sign);
		}
		return getNextPos(currPosition, currStep, sign);
	}

	int doIntSearch(IFunctionHolder& funcHolder, int lowerBound, int upperBound, int startPoint, Target find) {
		return doIntSearch(funcHolder, lowerBound, upperBound, startPoint, find, true);
	}

	int doMultimodalSearch(IFunctionHolder& funcHolder, int lowerBound, int upperBound, int startPoint, Target find){
		
		m_func = &funcHolder;
		m_lowerBound = lowerBound;
		m_upperBound = upperBound;
		m_cache.clear();
		currStep = m_multimodal_step ;

		int maxPoint = -1;
		double maxValue = -std::numeric_limits<double>::max();
		for (int cp = startPoint; cp <= upperBound; cp += currStep){
			double cv = getValue(cp);
			if (cv>maxValue){
				maxValue = cv;
				maxPoint = cp;
			}
		}
		printLog("maxPoint:" + maxPoint);
		//return doIntSearch(funcHolder, lowerBound, upperBound, maxPoint, find, false);
		return doIntSearch(funcHolder,
			max(maxPoint - m_multimodal_step, lowerBound),
			min(maxPoint + m_multimodal_step, upperBound),
			maxPoint, find, false);
	}

	double getMultimodalStep() {
		return m_multimodal_step;
	}

	void setMultimodalStep( int multimodal_step ) {
		this->m_multimodal_step = multimodal_step;
	}
};
#endif // __ADAPTIVE_STEP_SIZE_SERACH_H_
