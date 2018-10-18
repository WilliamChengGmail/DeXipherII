package tirc.lib.comm.codec;

import tirc.lib.comm.codec.Command;
import tirc.lib.comm.codec.Event;
import tirc.lib.comm.codec.ICmdReceiver;

public interface IDispatcher extends ICmdReceiver {

	public void onReceive(Command command) ;

	public void onEvent(Event evt) ;

	public int send(Command cmd) ;

	public int open() ;

	public int close() ;

}


