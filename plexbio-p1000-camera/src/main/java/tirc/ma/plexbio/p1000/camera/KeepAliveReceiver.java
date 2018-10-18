package tirc.ma.plexbio.p1000.camera;

import java.util.Timer;
import java.util.TimerTask;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class KeepAliveReceiver {
	
	private static Logger logger = LoggerFactory.getLogger(KeepAliveReceiver.class) ;
	
	private int time_out; // send interval time and time out
	private int check_interval;
	private long last_read_time = 0;
	
	private boolean b_isOnline = false;
	
	private IOnlineListener listener;
	private Timer timer = new Timer();
	private String m_name;
	
	public KeepAliveReceiver(String name, int check_interval, int time_out){
		this.time_out = time_out;
		this.check_interval = check_interval;
		this.m_name = name.toUpperCase();
	}
	
	public void open(){
		logger.debug("[" + m_name + "_KEEPALIVE_RECEIVER] start.");
		last_read_time = 0;
		timer.schedule(new TimerTask(){

			@Override
			public void run() {
				boolean b_receive_within_time = isLastReceiveMsgWithinTime();
				if(b_isOnline == false && b_receive_within_time){
					logger.debug(m_name + " online!");
					b_isOnline = true;
					listener.online();
				}
				if(b_isOnline == true && b_receive_within_time == false){
					logger.debug(m_name + " offline!");
					b_isOnline = false;
					listener.offline();
				}
			}
			
		}, 0, this.check_interval);
	}
	
	public void close(){
		logger.debug("[" + m_name + "_KEEPALIVE_RECEIVER] exit.");
		timer.cancel();
	}
	
	public void reset(){
		last_read_time = System.currentTimeMillis();
	}
	
	public void setListener(IOnlineListener listener){
		this.listener = listener;
	}
	
	public boolean isOnline(){
		return b_isOnline;
	}
	
	public boolean isLastReceiveMsgWithinTime(){
		if(System.currentTimeMillis() - last_read_time <= time_out)
			return true;
		else
			return false;
	}
}
