package tirc.tool.test_tool;

public class HtmlWriter {
	private StringBuilder sb = new StringBuilder(10240) ;

	public String toString() {
		return sb.toString() ;
	}

	public void append( String text ) {
		sb.append( text + "\n" ) ;
	}
}
