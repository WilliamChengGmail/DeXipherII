package tirc.lib.comm.datalink;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import tirc.lib.comm.codec.Event;
import tirc.lib.comm.codec.ICmdCodec;
import tirc.lib.comm.codec.IDataLink;
import tirc.lib.comm.codec.IPhysical;

public class ByPassDataLink implements IDataLink{
	
	protected static final Logger logger = LoggerFactory.getLogger( ByPassDataLink.class ) ;
	
	private IPhysical physical;
	private ICmdCodec cmdCodec;
	
	public ByPassDataLink () {}
	
	@Override
	public int open(){
		return this.physical.open();
	}
	
	@Override
	public int close(){
		return this.physical.close();
	}
	
	@Override
	public void setPhysical(IPhysical physical) {
		this.physical = physical;
	}

	@Override
	public void setCmdCodec(ICmdCodec cmdCodec) {
		this.cmdCodec = cmdCodec;
	}

	@Override
	public void read(byte[] packet, int offset, int size) {
		this.cmdCodec.read(packet, offset, size);
	}

	@Override
	public int write(byte[] payload, int offset, int size, int priority, boolean allowPacketLoss) {
		return this.physical.write(payload, offset, size);
	}

	@Override
	public void onPhysicalEvent(Event event) {
		if(this.cmdCodec != null)
			this.cmdCodec.onDataLinkEvent(event);		
	}
}
