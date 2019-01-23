#ifndef __GOLDEN_SEARCH_H_
#define __GOLDEN_SEARCH_H_

#include "HolderInterface.h"
#include <cmath>

static double goldenRatio = (1 + sqrt(5)) / 2;

class GoldenSearch {

public:
	/**
	* @param lowerBound 下界
	* @param upperBound 上界
	* @param tolerance 可容忍與function的最佳解的差距
	* @return
	*/
	static double doSearch(FunctionHolder& holder, double lowerBound, double upperBound, double tolerance, Target find) {
		double sectionValue = (upperBound - lowerBound) / goldenRatio;
		double lowerCenterSection = upperBound - sectionValue;
		double upperCenterSection = lowerBound + sectionValue;

		while (abs(lowerCenterSection - upperCenterSection) > tolerance){
			if (find == FindMin){
				if (holder.func(lowerCenterSection) < holder.func(upperCenterSection))
					upperBound = upperCenterSection;
				else
					lowerBound = lowerCenterSection;
			}
			else{
				if (holder.func(lowerCenterSection) > holder.func(upperCenterSection))
					upperBound = upperCenterSection;
				else
					lowerBound = lowerCenterSection;
			}

			sectionValue = (upperBound - lowerBound) / goldenRatio;
			lowerCenterSection = upperBound - sectionValue;
			upperCenterSection = lowerBound + sectionValue;
		}
		return (upperBound + lowerBound) / 2;
	}


	static int doIntSearch(IFunctionHolder& funcHolder, int lowerBound, int upperBound, Target find){
		return doIntSearch(funcHolder, lowerBound, upperBound, 2, find);
	}

	/**
	* @param lowerBound 下界
	* @param upperBound 上界
	* @param tolerance 可容忍與function的最佳解的差距，Int版的精度不得小於2
	* @return 回傳被搜尋到的參數，在目標值接近上下界的時候會有誤差
	*/
	static int doIntSearch(IFunctionHolder& funcHolder, int lowerBound, int upperBound, int tolerance, Target find) {
		if (tolerance < 2){
			printf("Int版的精度不得小於2!\n");
			return 0;
		}
		//Int邊界搜尋不到，因此自動把他擴大邊界，還需測試看看會不會有Side effect 
		lowerBound -= 1;
		upperBound += 2;
		//LOG_TRACE("GoldenSearch", "start");
		double sectionValue = (upperBound - lowerBound) / goldenRatio;
		int intLowerCenter = (int)floor(upperBound - sectionValue);
		int intUpperCenter = (int)ceil(lowerBound + sectionValue);

		while (abs(intLowerCenter - intUpperCenter) >= tolerance){

			if (find == FindMin){
				if (funcHolder.func(intLowerCenter) < funcHolder.func(intUpperCenter))
					upperBound = intUpperCenter;
				else
					lowerBound = intLowerCenter;
			}
			else{
				if (funcHolder.func(intLowerCenter) > funcHolder.func(intUpperCenter))
					upperBound = intUpperCenter;
				else
					lowerBound = intLowerCenter;
			}
			//System.out.print(lowerBound + "," + intLowerCenter + "," + intUpperCenter + "," + upperBound + "=>");
			sectionValue = (upperBound - lowerBound) / goldenRatio;
			intLowerCenter = (int)floor(upperBound - sectionValue);
			intUpperCenter = (int)ceil(lowerBound + sectionValue);
			//System.out.println(intLowerCenter + "," + intUpperCenter + "," + (Math.abs(intLowerCenter-intUpperCenter) >= tolerance));
		}
		int center = upperBound + lowerBound;
		if (center > 0)
			return center / 2;
		else{
			return (int)floor(center / 2.0);
		}
	}
};

#endif // __GOLDEN_SEARCH_H_
