package tirc.ma.modules.reader.camera;

import tirc.ma.modules.ModuleRequest;
import tirc.ma.modules.RequestHandler;

/**
 * ReaderCamera抽象命令，所有ReaderCamera命令需繼承至此物件
 */
@RequestHandler(ReaderCameraModule.class)
public abstract class ReaderCameraRequest extends ModuleRequest{
}
