package tirc.lib.comm.datalink;

import java.util.HashMap;
import java.util.Map;

public enum State {
	Init(1),
	Disconnected(5),
	Connected(0);
	
	private int data;
	private State(int b){
		this.data = b;
	}
	
	public int getData(){
		return data;
	}
	
	public static State getEnumByValue(int b){
		return DataMap.map.get(b);
	}
	
	private static class DataMap{
		private static Map<Integer, State> map = new HashMap<Integer, State>();
	}
}
