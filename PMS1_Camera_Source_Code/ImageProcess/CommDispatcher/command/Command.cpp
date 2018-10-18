#include "Command.h"

CommandFactory::command_map * CommandFactory::m_map; // error LNK2001 //放在cpp檔中，否則會多重定義