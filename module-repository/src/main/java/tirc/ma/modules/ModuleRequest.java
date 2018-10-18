package tirc.ma.modules;

import java.util.function.Function;

import io.reactivex.Observable;
/**
 * 模組命令
 * <BR>
 * 所有的模組命令需繼承至此物件
 */
public abstract class ModuleRequest {
	public abstract Function<ModuleRequest,Observable<ModuleResponse> > getExecuteMethod();
}
