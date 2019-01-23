#ifndef AVT_VMBAPI_EXAMPLES_EVENTOBSERVER
#define AVT_VMBAPI_EXAMPLES_EVENTOBSERVER

#include "VimbaCPP/Include/VimbaCPP.h"
#include <iostream>

namespace AVT {
namespace VmbAPI {
namespace Examples {

class EventObserver : public IFeatureObserver
{	
public:
	void FeatureChanged(const FeaturePtr &feature)
	{
		if (feature != NULL)
		{
			VmbError_t res;
			std::string strName("");
			res = feature->GetDisplayName(strName);
			std::cout << "Event " << strName << " occurred " << std::endl;
		}
	}
};

}}} // namespace AVT::VmbAPI::Examples

#endif