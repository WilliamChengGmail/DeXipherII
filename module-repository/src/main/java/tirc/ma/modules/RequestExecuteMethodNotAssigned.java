package tirc.ma.modules;
/**
 * 此例外表示命令未指定相關的執行方法 
 */
@SuppressWarnings("serial")
public class RequestExecuteMethodNotAssigned extends ModuleException {

	public RequestExecuteMethodNotAssigned(String message) {
		super(message);
	}

}
