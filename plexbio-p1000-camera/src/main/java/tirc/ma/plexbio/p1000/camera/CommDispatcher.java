package tirc.ma.plexbio.p1000.camera;

import java.util.ArrayList;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import tirc.lib.comm.codec.Command;
import tirc.lib.comm.codec.Event;
import tirc.lib.comm.codec.ICmdCodec;
import tirc.lib.comm.codec.ICmdReceiver;
import tirc.lib.comm.codec.IDataLink;
import tirc.lib.comm.codec.IPhysical;

public abstract class CommDispatcher implements ICmdReceiver {
	
	private final static Logger logger = LoggerFactory.getLogger(CommDispatcher.class);
	
	protected ICmdCodec cmdCodec;
	protected IDataLink dataLink;
	protected IPhysical physical;

	public CommDispatcher(ICmdCodec cmdCodec, IDataLink dataLink, IPhysical physical) {
		this.cmdCodec = cmdCodec ;
		this.dataLink = dataLink ;
		this.physical = physical ;
		
		this.physical.setDataLink(this.dataLink);
		this.dataLink.setPhysical(this.physical);
		this.dataLink.setCmdCodec(this.cmdCodec);
		this.cmdCodec.setDataLink(this.dataLink);
		
		this.cmdCodec.setCmdReceiver(this);
	}
	
	private ArrayList<ICmdReceiver> listeners = new ArrayList<ICmdReceiver>();
	
	public void addListener(ICmdReceiver listener) {
		listeners.add(listener);
	}
	public void removeListener(ICmdReceiver listener) {
		listeners.remove(listener);
	}
	
	protected void broadcastRecvEvent(Command data) {
		for (ICmdReceiver listener : listeners) {
			listener.onReceive( data );
		}
	}
	
	protected void broadcastEvent(Event evt) {
		for (ICmdReceiver listener : listeners) {
			listener.onEvent( evt );
		}
	}
	
	public void onReceive(Command command){
		broadcastRecvEvent(command);
	}
	
	public void onEvent(Event evt){
		broadcastEvent( evt );
	}
	
	public int send(Command cmd) {
		return cmdCodec.write(cmd) ;
	}
	
	public abstract int open();
	public abstract int close();
	
}


