#include "Base.h"

class DerivedB: public Base {
public:
	DerivedB(){
		b = "DerivedB";
		printf("%s constructor\n", b.c_str());
	}
private:
	static DerivedRegister<DerivedB> reg;
};

// in derivedb.cpp:
DerivedRegister<DerivedB> DerivedB::reg("DerivedB");