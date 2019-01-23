#include "PMS1_CmdExecutor.h"

CmdExecutor::command_map * CmdExecutor::m_map; // error LNK2001 //放在cpp檔中，否則會多重定義
CmdExecutor::checker_map * CmdExecutor::m_checker;