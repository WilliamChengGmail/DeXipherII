package tirc.ma.modules.reader.bmb;

import tirc.ma.modules.ModuleRequest;
import tirc.ma.modules.RequestHandler;
/**
 * ReaderBMB抽象命令，所有ReaderBMB命令需繼承至此物件
 */
@RequestHandler(ReaderBMBModule.class)
public abstract class ReaderBMBRequest extends ModuleRequest{
}
