package tirc.lib.comm.codec;

import java.io.Serializable;

public abstract class Command implements Serializable {
	private static final long serialVersionUID = 1212901383500526967L;
	protected String cmdID ;
	public Command() {
		ResponseCommand res = this.getClass().getAnnotation(ResponseCommand.class) ;
		if ( res != null ) {
			cmdID = res.cmdID() ;
			return ;
		}
		RequestCommand req = this.getClass().getAnnotation(RequestCommand.class) ;
		if ( req != null ) {
			cmdID = req.cmdID() ;
		}
		if ( cmdID == null ) {
			throw new RuntimeException("Command type is not defined");
		}
	}
	public String getCmdID() {
		return cmdID;
	}
	public void setCmdID( String cmdID ) {
		this.cmdID = cmdID ;
	}
	public abstract byte[] encode() ;
	public abstract void decode( byte[] buf, int offset, int size ) ;
	public abstract String attributeDump();

	public String toString() {
		return String.format("[%s] ", getCmdID() ) + this.getClass().getSimpleName() + " : "+ attributeDump() ;
	}

	public int getPriority() {
		return 0 ;
	}

	public boolean allowPacketLoss() {
		return false ;
	}
}