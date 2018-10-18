package tirc.lib.comm.codec;

import java.util.HashMap;
import java.util.Map;

public enum Event {
	ACKTimeout(1),
	PhysicalTimeOut(2),
	ErrorException(3),
	Connection_Established(4),
	Connection_Failed(5),
	NAK(6),
	OutOfMemory(7),
	Physical_Send_Failed(8),
	Physical_Not_Opened(9),
	Client_During_Reset(10),
	Client_Reset_Done(11);
	
	private int data;
	private Event(int b){
		this.data = b;
	}
	
	public int getData(){
		return data;
	}
	
	public static Event getEnumByValue(int b){
		return DataMap.map.get(b);
	}
	
	private static class DataMap{
		private static Map<Integer, Event> map = new HashMap<Integer, Event>();
	}
}
