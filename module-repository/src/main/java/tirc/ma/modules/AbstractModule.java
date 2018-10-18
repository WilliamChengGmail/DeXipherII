package tirc.ma.modules;

import java.util.function.Function;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.reactivex.Observable;
/**
 * 抽象化模組物件
 * <BR>
 * 所有的模組物件需繼承此物件 
 */
public abstract class AbstractModule {
	
	private final Logger logger = LoggerFactory.getLogger(AbstractModule.class);
	/**
	 * 初始化模組
	 * @return
	 */
	public abstract int init();
	/**
	 * 卸載模組
	 * @return
	 */
	public abstract int destroy();
	/**
	 * 執行模組功能
	 * @param request
	 * @return
	 */
	public Observable<ModuleResponse> execute(ModuleRequest request) {
		
		Function<ModuleRequest,Observable<ModuleResponse>> method = request.getExecuteMethod();
		
		if (null != method) {
			return method.apply(request);
		}
		
		throw new RequestExecuteMethodNotAssigned("request("+request.getClass().getName()+") not assigned the execute method");	
	}
}
