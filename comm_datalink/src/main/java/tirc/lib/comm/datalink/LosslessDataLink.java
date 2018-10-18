package tirc.lib.comm.datalink;

import java.io.ByteArrayOutputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import tirc.lib.comm.codec.ByteQueue;
import tirc.lib.comm.codec.Event;
import tirc.lib.comm.codec.ICmdCodec;
import tirc.lib.comm.codec.IDataLink;
import tirc.lib.comm.codec.IPhysical;

public class LosslessDataLink implements IDataLink, IKeepAliveListener{
	
	protected static final Logger logger = LoggerFactory.getLogger( LosslessDataLink.class ) ;

	protected class DataLinkQueueData {
		public byte[] datas;
		public int priority;
		public boolean allowPacketLoss;
		public byte combine;
		
		public DataLinkQueueData(int p, boolean a, byte c){
			this.priority = p;
			this.allowPacketLoss = a;
			this.combine = c;
		}
		
		public void setData(byte[] src, int offset, int size){
			this.datas = new byte[size];
			System.arraycopy( src, offset, this.datas, 0, size);
		}
	}
	
	protected class ResetData extends DataLinkQueueData{

		public ResetData(){
			this(0, false, (byte)1);
		}
		
		public ResetData(int p, boolean a, byte c) {
			super(p, a, c);
		}
	}
	
	private class EmergencyQueueData {
		public byte ctrlType;
		public int sn;
		public EmergencyQueueData(byte c, int s){
			this.ctrlType = c;
			this.sn = s;
		}
	}
	

	public enum CTRL_FLAG {
		TRANSMISSION((byte)0),
		ACK((byte)1),
		NAK((byte)2),
		RESET((byte)3),
		KEEP_ALIVE((byte)4),
		OUT_OF_MEMORY((byte)5),
		NO_NEED_ACK((byte)10),
		WAIT((byte)11);
		
		private byte data;
		private CTRL_FLAG(byte b){
			this.data = b;
			DataMap.map.put(data, this);
		}	
		public byte getData(){
			return data;
		}	
		public static CTRL_FLAG getEnumByValue(byte b){
			return DataMap.map.get(b);
		}
		
		private static class DataMap{
			private static Map<Byte, CTRL_FLAG> map = new HashMap<Byte, CTRL_FLAG>();
		}
	}
	
	private final static int CHANNEL_SIZE = 4;
	private final static int MAX_MSG_SIZE = 128 ;
	protected final static byte HEADER = (byte) 0xFA ;
	
	private final static int TIME_OUT = 1000;
	private final static int MAX_ERROR = 5;
	
	protected IPhysical physical;
	private ICmdCodec cmdCodec;
	private ByteQueue queue = new ByteQueue(2048);
	
	private Queue<DataLinkQueueData>[] dataQueue = new Queue[CHANNEL_SIZE];
	private ByteArrayOutputStream[] dataBuffer = new ByteArrayOutputStream[CHANNEL_SIZE];
	private Queue<EmergencyQueueData> emergencyQueue = new ConcurrentLinkedQueue<EmergencyQueueData>();
	
	protected int current_sn = 0;
	private int last_sended_sn = -1;
	private CTRL_FLAG receivedFLAG = CTRL_FLAG.NO_NEED_ACK;
	private long lastSendingTime = 0;
	private DataLinkQueueData lastSendingData = null; 
	private int errorCount = 0;
	private int lastReceivedSN = -1;
	private boolean bExit = false;
	private State curr_state = State.Init;
	private boolean isOpened = false ;
	
	protected KeepAliveTimer keepAliveTimer 
		= new KeepAliveTimer( this.getClass().getSimpleName(), TIME_OUT * MAX_ERROR );
	
	public LosslessDataLink () {
		
		for(int i = 0;i<dataQueue.length;i++){
			dataQueue[i] = new ConcurrentLinkedQueue<DataLinkQueueData>();
		}
		
		keepAliveTimer.setListener(this);
	}
	
	@Override
	public int open(){
		if ( isOpened == true ) 
			return 0;
		logger.info("[LOSSLESS_DATALINK] start.");
		curr_state = State.Init;
		current_sn = 0;
		bExit = false;
		
		int ret = this.physical.open();		
		if(ret != 0) return ret;
		
		ResetData rData = new ResetData();
		dataQueue[rData.priority].offer(rData);
		
		startSendingThread();
		isOpened = true ;
		return ret;
	}
	
	@Override
	public int close(){
		if ( isOpened == false )
			return 0;
		bExit = true;
		cleanBuffer();
		this.keepAliveTimer.close();
		int ret = this.physical.close();
		curr_state = State.Disconnected;
		isOpened = false;
		return ret;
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
		try {
			queue.append(packet, offset, size) ;
		}catch(Exception e){
			logger.warn(e.getMessage());
			logger.warn("== queue.append exception") ;
			return;
		}
		while( queue.getCount() > 2 ) {
			byte[] dropData = queue.dropBefore( new byte[] { HEADER } ) ;
			if ( dropData != null ) {
				logger.warn("== drop data : {}", ByteUtils.dumpBytes(dropData, 0, dropData.length ) ) ;
			}
			if ( queue.getCount() < 2 ) 
				return ;
			byte[] header = new byte[4] ;
			queue.peek(header) ;
			
			//int length = ((header[2]&0x000000ff)<<8) | (header[2]&0x000000ff) ;
			int length = (header[3]&0x000000ff) ;
			if ( length > MAX_MSG_SIZE ) {
				logger.warn("== exceed MAX_MSG_SIZE") ;
				queue.remove(1) ;
				continue ;
			}
			if ( queue.getCount() >= length+5 ) {
				byte[] cmdMsg = new byte[length+5] ;
				queue.peek(cmdMsg) ;
				
				//checksum
				byte checksum = getCheckSum(cmdMsg, 1, length + 3);//size + ctrl(1) + sn(1) + size(1)
				if ( checksum != cmdMsg[4+length] ) {
					logger.warn(String.format("== checksum error (0x%02X compare to 0x%02X)", checksum, cmdMsg[4+length])) ;
					queue.remove(1) ;
					continue ;
				}

				queue.remove(cmdMsg.length) ;
				
				// send ACK back
				this.processPacket(cmdMsg, length);
				
			} else {
				return ;
			}
		}
		
	}

	@Override
	public int write(byte[] payload, int offset, int size, int priority, boolean allowPacketLoss) {
		
		if(curr_state == State.Disconnected)
			return State.Disconnected.getData();
		
		if(size <= MAX_MSG_SIZE){
			DataLinkQueueData dlData = new DataLinkQueueData(priority, allowPacketLoss, (byte) 1);
			dlData.setData(payload, offset, size);
			dataQueue[priority].offer(dlData);
		}else{
			int needSendCount = (int) Math.ceil((double)size/MAX_MSG_SIZE);
			int residue = size%MAX_MSG_SIZE;
			for(int i = 0;i<needSendCount;i++){
				DataLinkQueueData dlData = null;
				if(i == needSendCount-1){
					dlData = new DataLinkQueueData(priority, allowPacketLoss, (byte) 1);
					dlData.setData(payload, offset + i*MAX_MSG_SIZE, residue);
				}else{
					dlData = new DataLinkQueueData(priority, allowPacketLoss, (byte) 0);
					dlData.setData(payload, offset + i*MAX_MSG_SIZE, MAX_MSG_SIZE);
				}
				dataQueue[priority].offer(dlData);
			}
		}
		
		return 0;
	}

	@Override
	public void onPhysicalEvent(Event event) {
		if(this.cmdCodec != null)
			this.cmdCodec.onDataLinkEvent(event);
		if(event == Event.PhysicalTimeOut)
			intoConnectionFailedState();
	}
	
	//private method
	protected byte[] quickBuild(byte ctrlType, int sn){
		byte[] ack = new byte[5] ;
		ack[0] = HEADER ;
		ack[1] = (byte) (ctrlType & 0b00000111) ;
		ack[1] = (byte) (ack[1] | (1 << 6)) ; //set combine flag
		if(ctrlType == CTRL_FLAG.RESET.getData()){
			ack[1] = (byte) (ack[1] | (1 << 5)) ; //set ack flag is true
		}
		ack[2] = (byte) (sn & 0xFF) ;
		ack[3] = 0 ;
		ack[4] = getCheckSum(ack, 1, 3) ;
		return ack ;
	}
	
	protected byte getCheckSum(byte[] buf, int offset, int size){
		int checksum = 0;
		for( int i=offset; i<(offset+size) ; i++) {
			checksum ^= buf[i] ;
		}
		return (byte)(checksum & 0xFF) ;
	}
	
	protected void increseSN(){
		current_sn++;
		if(current_sn >= 256)
			current_sn = 0;
	}
	
	protected int directSend(byte ctrlType, int sn) {
		if(emergencyQueue.offer(new EmergencyQueueData(ctrlType, sn)))
			return 0;
		else return -1;
	}
	
	protected int send(DataLinkQueueData dlData){
		byte[] packet;
		if(dlData instanceof ResetData){
//			logger.debug("==>  RESET sn:" + current_sn) ;
			packet = quickBuild(CTRL_FLAG.RESET.getData(), current_sn);
		}else{
//			logger.debug("==>  TRANSMISSION sn:" + current_sn) ;
			packet = new byte[ dlData.datas.length + 5 ] ;
			packet[0] = HEADER ;
			packet[1] = 0 ;
			if(dlData.allowPacketLoss)
				packet[1] = (byte) (packet[1] | (0 << 5)) ; //set ack flag is false
			else
				packet[1] = (byte) (packet[1] | (1 << 5)) ; //set ack flag is true
			packet[1] = (byte) (packet[1] | (dlData.combine << 6)) ; //set combine flag
			packet[1] = (byte) (packet[1] | (dlData.priority << 3 & 0b00011000));
			
			packet[2] = (byte) (current_sn & 0xFF) ;
			packet[3] = (byte) (dlData.datas.length & 0xFF) ;
			System.arraycopy( dlData.datas, 0, packet, 4, dlData.datas.length);
			packet[packet.length-1] = getCheckSum(packet, 1, dlData.datas.length + 3); // size + ctrl(1) + sn(1) + size(1)
		}
		return writeToPhysical(packet, 0, packet.length);
	}
	
	protected int writeToPhysical(byte[] packet, int offset, int size){
		//send msg, reset send timer
		keepAliveTimer.send_reset();
		
		return physical.write(packet, offset, size);
	}
	
	protected void receiveCtrl_flag(CTRL_FLAG flag, byte[] cmdMsg){
		// for debug
	}
	
	private void processPacket(byte[] cmdMsg, int length){
		byte ctrlType = (byte)ByteUtils.getBitsToInt(cmdMsg[1], 0, 2);
		CTRL_FLAG ctrl_flag = CTRL_FLAG.getEnumByValue(ctrlType);
		int retSn = cmdMsg[2] & 0xFF;
		
		CTRL_FLAG cf = CTRL_FLAG.getEnumByValue(ctrlType);
//		logger.debug(String.format(" <== %s sn:%d", cf, retSn));
		receiveCtrl_flag(cf, cmdMsg);
		intoConnectedState();
		
		switch(ctrl_flag){
		case TRANSMISSION:
			{
				int needAck = ByteUtils.getBit(cmdMsg[1], 5);
				if(needAck == 1){
					directSend(CTRL_FLAG.ACK.getData(), retSn);
				}
				
				if(lastReceivedSN != retSn){
					lastReceivedSN = retSn;
					
					int combine = ByteUtils.getBit(cmdMsg[1], 6);
					int priority = ByteUtils.getBitsToInt(cmdMsg[1], 3, 4);
					//System.out.println("combine:" + combine +", proiroty:"+ priority + ", payload size:"+ length);
					if ( combine == 1 ){
						if(dataBuffer[priority] == null){
							cmdCodec.read(cmdMsg, 4, length);
						}else{
							dataBuffer[priority].write(cmdMsg, 4, length);
							byte[] buf = dataBuffer[priority].toByteArray();
							cmdCodec.read(buf, 0, buf.length);
							dataBuffer[priority] = null;
						}
					} else {
						if(dataBuffer[priority] == null)
							dataBuffer[priority] = new ByteArrayOutputStream();
						dataBuffer[priority].write(cmdMsg, 4, length);
					}
				}else{
//					logger.debug("Received package with the same SN! Drop data!");
				}
				break;
			}
		case ACK:
			{
				if(last_sended_sn == retSn){ //連續收到兩個一樣號碼的ACK，在一去一回的情況下，可無視後者
					last_sended_sn = -1;
					waitACKEnd();
				}else{
//					logger.debug("Already got #" + retSn + " ACK, ignore this one!");
				}
				break;
			}
		case RESET:
			{
				lastReceivedSN = retSn;
				directSend(CTRL_FLAG.ACK.getData(), retSn);
				break;
			}
		case NAK:
			{
				receivedFLAG = CTRL_FLAG.NAK;
				cmdCodec.onDataLinkEvent(Event.NAK);
				break;
			}
		case OUT_OF_MEMORY:
			{
				receivedFLAG = CTRL_FLAG.OUT_OF_MEMORY;
				cmdCodec.onDataLinkEvent(Event.OutOfMemory);
				break;
			}
		case KEEP_ALIVE:
			{
				break;
			}
		}
	}
	
	private void waitACKStart(DataLinkQueueData data){
		lastSendingData = data;
		lastSendingTime = System.currentTimeMillis();
		last_sended_sn = current_sn;
		if(data.allowPacketLoss)
			increseSN();
	}
	
	private void waitACKEnd(){
		errorCount = 0;
		receivedFLAG = CTRL_FLAG.ACK;
		increseSN();
	}
	
	private void intoConnectedState(){
		if(curr_state != State.Connected){
//			logger.debug("Connection Established!");
			keepAliveTimer.open();
			cmdCodec.onDataLinkEvent(Event.Connection_Established);
			//20170905 Jim: 解另一端斷線後開始時，馬上又timeout的問題
			errorCount = 0;
		}
		//receive msg, reset timer.
		keepAliveTimer.read_reset();
		curr_state = State.Connected;
	}
	
	private void intoConnectionFailedState(){
		curr_state = State.Disconnected;
		cmdCodec.onDataLinkEvent(Event.Connection_Failed);
		cleanBuffer();
		this.keepAliveTimer.close();
	}
	
	private void cleanBuffer(){
		for(int i = 0;i < dataQueue.length;i++){
			dataQueue[i].clear();
		}
		for(int i = 0;i < dataBuffer.length;i++){
			if(dataBuffer[i] != null){
				dataBuffer[i].reset();
				dataBuffer[i] = null;
			}
		}
		emergencyQueue.clear();
		queue.clear();
	}
	
	private void sendEmegercyData(){
		while(!emergencyQueue.isEmpty()){
			EmergencyQueueData eData = emergencyQueue.poll();
//			logger.debug(String.format("==>  %s sn:%d", CTRL_FLAG.getEnumByValue(eData.ctrlType), eData.sn));
			byte[] b = quickBuild(eData.ctrlType, eData.sn);
			writeToPhysical(b, 0, b.length);
		}
	}
	
	private void sendData(){
		for(int i = 0;i < CHANNEL_SIZE;i++){
			if(!dataQueue[i].isEmpty()){
				DataLinkQueueData dlData = dataQueue[i].poll();
				if(dlData.allowPacketLoss)
					receivedFLAG = CTRL_FLAG.NO_NEED_ACK;
				else
					receivedFLAG = CTRL_FLAG.WAIT;
				
				send(dlData);
				waitACKStart(dlData);
				
				break;
			}
		}
	}
	
	private void resendData(){
		if(System.currentTimeMillis() - lastSendingTime >= TIME_OUT){
			logger.warn("Time out! resend data!") ;
			cmdCodec.onDataLinkEvent(Event.ACKTimeout);
			send(lastSendingData);
			waitACKStart(lastSendingData);
			errorCount++;
			if(errorCount >= MAX_ERROR){
				logger.warn("Exceed MAX_ERROR! pause the process!") ;
				intoConnectionFailedState();
			}
		}
	}
	
	private void resendDataWithoutCount(){
		if(System.currentTimeMillis() - lastSendingTime >= TIME_OUT){
			logger.warn("NAK or out of memory! Resend data!") ;
			send(lastSendingData);
			waitACKStart(lastSendingData);
		}
	}
	
	private void startSendingThread(){
		new Thread(){
			public void run(){
				while(!bExit){
					
					if(curr_state == tirc.lib.comm.datalink.State.Disconnected){ //wait for recovery
						try {
							Thread.sleep(500);
						} catch (InterruptedException e) {
							e.printStackTrace();
						}
						continue;
					}
					
					sendEmegercyData();
					
					switch(receivedFLAG){
					case NO_NEED_ACK:
					case ACK:
						sendData();
						break;
					case NAK:
					case OUT_OF_MEMORY:
						resendDataWithoutCount();
						break;
					case WAIT:
					default:
						resendData();
						break;
					}
					
					try {
						Thread.sleep(10);
					} catch (InterruptedException e) {
						e.printStackTrace();
					}
				}
				logger.info("[LOSSLESS_DATALINK] exit.");
			}
		}.start();
	}
	
	//keep alive timer interface
	@Override
	public void onReadTimeout() {
		logger.warn("No msg for too long! -> signal Event.Connection_Failed");
		intoConnectionFailedState();
	}

	@Override
	public void onNeedSend() {
		directSend(CTRL_FLAG.KEEP_ALIVE.getData(), current_sn);
		increseSN();
	}
}
