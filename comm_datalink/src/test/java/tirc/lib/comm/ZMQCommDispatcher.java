//package tirc.lib.comm;
//
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//
//import tirc.lib.comm.codec.CommDispatcher;
//import tirc.lib.comm.codec.ICmdCodec;
//import tirc.lib.comm.codec.IDataLink;
//import tirc.lib.comm.physical.ZMQPhysical;
//
//public class ZMQCommDispatcher extends CommDispatcher {
//
//	private static Logger logger = LoggerFactory.getLogger(ZMQCommDispatcher.class) ;
//
//	public ZMQCommDispatcher(ICmdCodec cmdCodec, IDataLink dataLink){
//		super(cmdCodec, dataLink, new ZMQPhysical());
//	}
//
//	public void setPubUrl(String url){
//		ZMQPhysical zmqPhysical = (ZMQPhysical)this.physical;
//		zmqPhysical.setPubUrl(url);
//	}
//
//	public void setPullUrl(String url){
//		ZMQPhysical zmqPhysical = (ZMQPhysical)this.physical;
//		zmqPhysical.setPullUrl(url);
//	}
//
//}
