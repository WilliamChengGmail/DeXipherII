package tirc.ma.plexbio.p1000.camera;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import tirc.lib.comm.codec.ICmdCodec;
import tirc.lib.comm.codec.IDataLink;

public class ZMQCommDispatcher extends CommDispatcher {
	
	private static Logger logger = LoggerFactory.getLogger(ZMQCommDispatcher.class) ;
	
	public ZMQCommDispatcher(ICmdCodec cmdCodec, IDataLink dataLink){
		super(cmdCodec, dataLink, new ZMQPhysical());
	}
	
	public void setPubUrl(String url){
		ZMQPhysical zmqPhysical = (ZMQPhysical)this.physical;
		zmqPhysical.setPubUrl(url);
	}
	
	public void setPullUrl(String url){
		ZMQPhysical zmqPhysical = (ZMQPhysical)this.physical;
		zmqPhysical.setPullUrl(url);
	}

	@Override
	public int open(){
		return this.dataLink.open();
	}
	
	@Override
	public int close(){
		return this.dataLink.close();
	}
}
