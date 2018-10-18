package tirc.lib.comm.datalink;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class KeepAliveTimer {
	
	private static Logger logger = LoggerFactory.getLogger(KeepAliveTimer.class) ;
	
	private int time_out; // send interval time and time out
	private int send_time_out;
	private TimeoutThread timeoutThread = null;
//	private AtomicInteger send_counter = new AtomicInteger(0);
//	private AtomicInteger read_counter = new AtomicInteger(0);
	private long last_send_time = 0;
	private long last_read_time = 0;
	
	private IKeepAliveListener listener;
	
	private String owner;
	
	public KeepAliveTimer(String owner, int time_out){
		this.time_out = time_out;
		this.send_time_out = time_out - 500;
		this.owner = owner.toUpperCase();
	}
	
	public void open(){
		logger.debug("[" + owner + "_KEEPALIVE_TIMER] start.");
//		bExit = false;
		this.send_reset();
		this.read_reset();
		
		timeoutThread = new TimeoutThread();
		timeoutThread.start();
		
//		new Thread(){
//			public void run(){
//				while(!bExit){
//					if(System.currentTimeMillis() - last_send_time > send_time_out){
//						//傳送keep_alive資料
//						if(listener!=null)
//							listener.onNeedSend();
//						send_reset();
//					}
//					if(System.currentTimeMillis() - last_read_time > time_out){
//						//回報沒收到資料的錯誤
//						if(listener!=null)
//							listener.onReadTimeout();
//						read_reset();
//					}
//					try {
//						Thread.sleep(100);
//					} catch (InterruptedException e) {
//						e.printStackTrace();
//					}
//				}
//				logger.debug("[" + owner + "_KEEPALIVE_TIMER] exit.");
//			}
//		}.start();
	}
	
	public void close(){
		//bExit = true; //TODO 有可能因設定離開後，因為上面的睡眠需要100ms，若是在100ms之間又開啟，會造成產生兩個thread。
		if(timeoutThread != null){
			logger.debug("[" + owner + "_KEEPALIVE_TIMER] exiting...");
			timeoutThread.bExit = true;
			timeoutThread = null;
		}
	}
	
	class TimeoutThread extends Thread {
		
		public boolean bExit = false;
		
	    public TimeoutThread() {
	        super("TimeoutThread");
	    }
	    
	    public void run() {
	    	while(!bExit){
				if(System.currentTimeMillis() - last_send_time > send_time_out){
					//傳送keep_alive資料
					if(listener!=null)
						listener.onNeedSend();
					send_reset();
				}
				if(System.currentTimeMillis() - last_read_time > time_out){
					//回報沒收到資料的錯誤
					if(listener!=null)
						listener.onReadTimeout();
					read_reset();
				}
				try {
					Thread.sleep(100);
				} catch (InterruptedException e) {
					e.printStackTrace();
				}
			}
			logger.debug("[" + owner + "_KEEPALIVE_TIMER] exit.");
	    }
	}

	
//	public void check(){
//		if(System.currentTimeMillis() - last_send_time > send_time_out){
//			//傳送keep_alive資料
//			if(listener!=null)
//				listener.onNeedSend();
//			send_reset();
//		}
//		if(System.currentTimeMillis() - last_read_time > time_out){
//			//回報沒收到資料的錯誤
//			if(listener!=null)
//				listener.onReadTimeout();
//			read_reset();
//		}
//	}
	
	public void send_reset(){
		last_send_time = System.currentTimeMillis();
	}
	
	public void read_reset(){
		last_read_time = System.currentTimeMillis();
	}
	
	public void setListener(IKeepAliveListener listener){
		this.listener = listener;
	}
}
