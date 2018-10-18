package tirc.ma.modules;
/**
 * 找不到相關模組例外
 */
@SuppressWarnings("serial")
public class ModuleNotFoundException extends ModuleException {

	public ModuleNotFoundException(String message) {
		super(message);
	}

}
