//package tirc.lib.comm.physical;
//
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.zeromq.ZMQ;
//import org.zeromq.ZMQ.Poller;
//
//import tirc.lib.comm.codec.Event;
//import tirc.lib.comm.codec.IDataLink;
//import tirc.lib.comm.codec.IPhysical;
//
//public class ZMQPhysical implements IPhysical {
//	
//	private static Logger logger = LoggerFactory.getLogger(ZMQPhysical.class) ;
//	
//	private String pubUrl = "", pullUrl = "";
//	private boolean bExit = true;
//	private ZMQ.Socket pubSocket = null;
//	private ZMQ.Context context;
//	private boolean b_during_reset = false;
//	private IDataLink dataLink;
//	
//	public ZMQPhysical(){}
//	
//	public void setPubUrl(String url){
//		this.pubUrl = url;
//	}
//	
//	public void setPullUrl(String url){
//		this.pullUrl = url;
//	}
//	
//	private boolean initPubSocket(){
//		
//		if(pubUrl == null || pubUrl.length() == 0){
//			logger.error("Init fail: pubUrl not set!");
//			return false;
//		}
//		
//		context = ZMQ.context(1);
//		pubSocket = context.socket(ZMQ.PUB);
//        pubSocket.bind(pubUrl);
//        pubSocket.setLinger(0);
//        return true;
//	}
//	
//	private ZMQ.Socket initPullSocket(){
//		if(pullUrl == null || pullUrl.length() == 0){
//			logger.error("Init fail: pullUrl not set!");
//			return null;
//		}
//		ZMQ.Socket pullSocket = context.socket(ZMQ.PAIR);
//        pullSocket.bind(pullUrl);
//        return pullSocket;
//	}
//	
//	private void closeAllSocket(ZMQ.Socket pullSocket){
//		pullSocket.close();
//        pullSocket = null;
//        pubSocket.close();
//        pubSocket = null;
//        context.term();
//        context = null;
//        logger.debug("[ZMQ_PHYSICAL] exit.");
//	}
//	
//	private boolean checkInitState(){
//		if(bExit == false){
//			logger.debug("Dispatcher already opened! Please close first!");		
//			return false;
//		}
//
//		bExit = false;
//		return true;
//	}
//	
//	private void init(){
//		
//		if(!checkInitState())
//			return;
//		
//		if(!initPubSocket())
//			return;
//        
//		new Thread(){
//			public void run(){
//				ZMQ.Socket pullSocket = initPullSocket();
//				if( pullSocket == null )
//					return;
//				logger.debug("[ZMQ_PHYSICAL] start.");
//		        
//		        Poller poller = new ZMQ.Poller(1);
//		        poller.register(pullSocket, Poller.POLLIN);
//
//		        int i = 0;
//		        while(!bExit) {
//		        	//receive
//		        	poller.poll(2500);
//		            if(poller.pollin(0)){
//		            	byte[] msg = pullSocket.recv(0);
//		            	
//		            	String msgStr = new String(msg);
//		            	if(msgStr.indexOf("DURING_RESET") != -1){
//		            		logger.debug(msgStr);
//		            		b_during_reset = true;
//		            		dataLink.onPhysicalEvent(Event.Client_During_Reset);
//		            	}else if(msgStr.indexOf("RESET_DONE") != -1){
//		            		logger.debug(msgStr);
//		            		b_during_reset = false;
//		            		dataLink.onPhysicalEvent(Event.Client_Reset_Done);
//		            	}else {
//		            		if(dataLink != null)
//		                    	dataLink.read(msg, 0, msg.length);
//		            	}
//		            }
//		            i++;		            
//		        }
//		        closeAllSocket(pullSocket);
//			}
//		}.start();
//	}
//
//	@Override
//	public int open() {
//		//logger.trace("== open ZMQ physical ==");
//		init();
//		return 0;
//	}
//
//	@Override
//	public int close() {
//		//logger.trace("== close ZMQ physical ==");
//		bExit = true;
//		return 0;
//	}
//
//	@Override
//	public void setDataLink(IDataLink dataLink) {
//		this.dataLink = dataLink;
//		
//	}
//
//	@Override
//	public int write(byte[] buf, int offset, int size) {
//		if(b_during_reset){ 
//			logger.debug("Remote during reset...");
//			if(dataLink != null)
//				dataLink.onPhysicalEvent(Event.Client_During_Reset);
//			return -1; // remote off line
//		}
//		if(pubSocket == null) return 0;
//		if(buf != null && buf.length > 0){
//    		String sendData = new String(buf, offset, size);
//    		logger.debug("send data:" + sendData);
//    		if(!pubSocket.send(sendData)){
//    			if(dataLink != null)
//					dataLink.onPhysicalEvent(Event.Physical_Send_Failed);
//    		}
//    	}
//		return 0 ;
//	}
//}
