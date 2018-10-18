package tirc.tool.linker;

public abstract class EventHandler {
	public boolean beforeNodeStop( Node node ) {
		return false ;
	}
	public boolean beforeLinkStop( Link link ) {
		return false ;
	}
	public abstract boolean event( int level, Link link, Node node ) ;
}
