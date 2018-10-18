//package tirc.lib.test.cma1;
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
//public class ZMQPhysicalForCMA1 implements IPhysical {
//	
//	private static Logger logger = LoggerFactory.getLogger(ZMQPhysicalForCMA1.class) ;
//	
//	private String pushUrl = "", subUrl = "";
//	private boolean bExit = true;
//	private ZMQ.Socket pushSocket = null;
//	private ZMQ.Context context;
//	private IDataLink dataLink;
//	
//	public ZMQPhysicalForCMA1(){}
//	
//	public void setPushUrl(String url){
//		this.pushUrl = url;
//	}
//	
//	public void setSubUrl(String url){
//		this.subUrl = url;
//	}
//	
//	private boolean initPushSocket(){
//		
//		if(pushUrl == null || pushUrl.length() == 0){
//			logger.error("Init fail: pubUrl not set!");
//			return false;
//		}
//		
//		context = ZMQ.context(1);
//		pushSocket = context.socket(ZMQ.PUSH);
//        pushSocket.connect(pushUrl);
//        pushSocket.setLinger(0);
//        return true;
//	}
//	
//	private ZMQ.Socket initSubSocket(){
//		if(subUrl == null || subUrl.length() == 0){
//			logger.error("Init fail: url not set!");
//			return null;
//		}
//		ZMQ.Socket subSocket = context.socket(ZMQ.SUB);
//        subSocket.connect(subUrl);
//        subSocket.subscribe("".getBytes());
//        return subSocket;
//	}
//	
//	private void closeAllSocket(ZMQ.Socket subSocket){
//		subSocket.close();
//        subSocket = null;
//        pushSocket.close();
//        pushSocket = null;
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
//		if(!initPushSocket())
//			return;
//        
//		new Thread(){
//			public void run(){
//				ZMQ.Socket subSocket = initSubSocket();
//				if( subSocket == null )
//					return;
//				logger.debug("[ZMQ_PHYSICAL] start.");
//		        
//		        Poller poller = new ZMQ.Poller(1);
//		        poller.register(subSocket, Poller.POLLIN);
//
//		        int i = 0;
//		        while(!bExit) {
//		        	//receive
//		        	poller.poll(2500);
//		            if(poller.pollin(0)){
//		            	byte[] msg = subSocket.recv(0);
//		            	
//		            	String msgStr = new String(msg);
//		            	if(dataLink != null)
//		                    dataLink.read(msg, 0, msg.length);
//		            }
//		            i++;		            
//		        }
//		        closeAllSocket(subSocket);
//			}
//		}.start();
//	}
//
//	@Override
//	public int open() {
//		logger.trace("== open ZMQ physical ==");
//		init();
//		return 0;
//	}
//
//	@Override
//	public int close() {
//		logger.trace("== close ZMQ physical ==");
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
//	public int sendMore(String cmdID){
//		if(pushSocket == null) return 0;
//		pushSocket.sendMore(cmdID);
//		return 0;
//	}
//
//	@Override
//	public int write(byte[] buf, int offset, int size) {
//		if(pushSocket == null) return 0;
//		if(buf != null && buf.length > 0){
//    		String sendData = new String(buf, offset, size);
//    		logger.debug("send data:" + sendData);
//    		if(!pushSocket.send(sendData)){
//    			if(dataLink != null)
//					dataLink.onPhysicalEvent(Event.Physical_Send_Failed);
//    		}
//    	}
//		return 0 ;
//	}
//}
