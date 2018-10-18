package tirc.tool.linker;

public class DuplicateException extends RuntimeException {
	public DuplicateException() {
		super();
	}
	public DuplicateException(String msg) {
		super(msg) ;
	}
}
