package tirc.ma.modules.reader.camera.intf;

import java.util.function.Function;

import io.reactivex.Observable;
import tirc.ma.modules.ModuleRequest;
import tirc.ma.modules.ModuleResponse;
import tirc.ma.modules.reader.bmb.ReaderBMBRequest;

public class RCCameraGetResolutionReq extends ReaderBMBRequest {
	public static Function<ModuleRequest,Observable<ModuleResponse>> executeMethod = null;
	
	public RCCameraGetResolutionReq() {
	}

	@Override
	public Function<ModuleRequest, Observable<ModuleResponse>> getExecuteMethod() {
		return executeMethod;
	}

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		sb.append(this.getClass().getSimpleName());
		return sb.toString();
	}
}
