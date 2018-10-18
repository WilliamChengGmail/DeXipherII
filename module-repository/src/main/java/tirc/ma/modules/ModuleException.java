package tirc.ma.modules;
/**
 * ModuleException代表module-repository中發生的例外
 */
@SuppressWarnings("serial")
public class ModuleException extends RuntimeException {
	
    public ModuleException(String message) {
        super(message);
    }
    
    public ModuleException(String message, Throwable cause) {
    	super(message, cause);
    }
 
}
