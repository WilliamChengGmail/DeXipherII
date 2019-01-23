#include "StructureDumper.h"

void StructureDumper::dump(ICapturer* capturer)
{
	printf("\n===== Structure Graph =====\n\n");
	printf("+- Capturer %s\n", capturer->getName().c_str());
	string indent = "   ";
	dump(capturer->getReceiver(), indent, true);
	printf("\n===========================\n");
}

void StructureDumper::dump(IReceiver* receiver, string indent, bool last)
{
	while (receiver != NULL){
		printf("%s", indent.c_str());
		printf("+- ");
		if (last){
			indent += "   ";
		} else {
			indent += "|  ";
		}
		printf("%s\n", receiver->getName().c_str());
		if (receiver->getName().compare("BranchReceiver") == 0){
			vector<IReceiver*>* branches = receiver->getBranches();
			for (vector<IReceiver*>::iterator it = branches->begin(); it != branches->end(); ++it){
				IReceiver* branch = *it;
				dump(branch, indent, it == branches->end());
			}
		}
		receiver = receiver->getReceiver();
	}
}
