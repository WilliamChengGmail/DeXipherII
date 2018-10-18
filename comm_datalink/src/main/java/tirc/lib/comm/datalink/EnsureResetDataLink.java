package tirc.lib.comm.datalink;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import tirc.lib.comm.codec.Event;
import tirc.lib.comm.codec.ICmdCodec;
import tirc.lib.comm.codec.IDataLink;
import tirc.lib.comm.codec.IPhysical;

public class EnsureResetDataLink implements IDataLink{
	
	protected static final Logger logger = LoggerFactory.getLogger( EnsureResetDataLink.class ) ;
	
	private IPhysical physical;
	private ICmdCodec cmdCodec;
	
	private boolean b_client_reset = false;
	
	public EnsureResetDataLink () {}
	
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
		while(b_client_reset){ // reset中把命令Block住，使的恢復後，能夠繼續處理工作。
			try {
				Thread.sleep(100);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
		}
		return this.physical.write(payload, offset, size);
	}

	@Override
	public void onPhysicalEvent(Event event) {
		if(this.cmdCodec != null)
			this.cmdCodec.onDataLinkEvent(event);		
		if(event == Event.Client_During_Reset)
			b_client_reset = true;
		if(event == Event.Client_Reset_Done)
			b_client_reset = false;
	}
}
