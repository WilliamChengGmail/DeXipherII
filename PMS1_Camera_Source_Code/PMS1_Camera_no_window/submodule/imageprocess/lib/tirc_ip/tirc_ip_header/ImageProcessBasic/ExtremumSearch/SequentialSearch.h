#ifndef __SEQUENTIAL_SEARCH_H_
#define __SEQUENTIAL_SEARCH_H_

#include "HolderInterface.h"
#include <cmath>
#include <limits>

class SequentialSearch {

public:
	
	static int doIntSearch(IFunctionHolder& funcHolder, int lowerBound, int upperBound, Target find) {
		
		int result = lowerBound;
		double resultValue;
		if (find == FindMax){
			resultValue = -std::numeric_limits<double>::max();
		}else{
			resultValue = std::numeric_limits<double>::max();
		}

		for (int i = lowerBound; i <= upperBound; i++){
			double ret = funcHolder.func(i);
			if (find == FindMax){
				if (resultValue < ret){
					result = i;
					resultValue = ret;
				}
			} else {
				if (resultValue > ret){
					result = i;
					resultValue = ret;
				}
			}
		}
		
		return result;
	}
};

#endif // __SEQUENTIAL_SEARCH_H_