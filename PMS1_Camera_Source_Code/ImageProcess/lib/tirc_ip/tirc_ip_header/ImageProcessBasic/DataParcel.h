#ifndef DATA_PARCEL_H_
#define DATA_PARCEL_H_
#include "log_init.h"

using namespace std;

class DataParcel {
public:
	DataParcel(){
		LOG_TRACE("DataParcel", "init");
	}

	DataParcel(string cmd){
		this->cmd = cmd;
		LOG_TRACE("DataParcel", "init cmd: %s", this->cmd.c_str());
	}

	DataParcel(string cmd, string metadata){
		this->cmd = cmd;
		this->metadata = metadata;
		LOG_TRACE("DataParcel", "init cmd: %s extra: %s", this->cmd.c_str(), this->metadata.c_str());
	}

	void addExtra(string metadata){
		this->metadata = metadata;
	}

	~DataParcel(){
		LOG_TRACE("DataParcel", "destroyed cmd: %s", this->cmd.c_str());
	}

	string metadata;
	string cmd;
};

#endif // end of DATA_PARCEL_H_