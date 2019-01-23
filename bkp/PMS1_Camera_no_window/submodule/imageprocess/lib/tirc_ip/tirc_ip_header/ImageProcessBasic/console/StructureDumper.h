#ifndef _STRUCTURE_DUMPER_H_
#define _STRUCTURE_DUMPER_H_
#include <iostream>
#include "log_init.h"
#include "ICapturer.h"
#include "IReceiver.h"

using namespace std;

class StructureDumper {
public:
	static void dump(ICapturer* capturer);
	static void dump(IReceiver* receiver,string indent, bool last);	
};
#endif // _STRUCTURE_DUMPER_H_
