package tirc.ma.modules.reader.bmb.intf;

import java.util.HashMap;

import tirc.ma.modules.reader.bmb.ReaderBMBResponse;

/**
 * 
 * This class provide a <B>Response</B> object that will be trigger as get the response form platform.<br><br>
 * 
 * This response class will be trigger by <B>RBGetHealthReq</B>.
 *   
 * Class provide a RBHealthType list to get or set information, and the list item as following: <br>
 *  FAN,<br>
 *  FLUOR_SHUTTER,<br>
 *  MOTOR_X,<br>
 *  MOTOR_Y,<br>
 *  MOTOR_Z,<br>
 *  BRIGHT_LED,<br>
 *  FLUOR_LED,<br>
 *  MEMORY,<br>
 *  HEAT_SINK_ISOLATION,<br>
 *  FLUOR_LED_ISOLATION,<br>
 *  FLUOR_LED_TEMPERATURE,<br>
 *  LIGHT_GUIDE,<br>
 *  MOTOR_DC.<br>
 *
 */
public class RBGetHealthDone extends ReaderBMBResponse {

	public enum RBHealthType {
		FAN,						//Integer (0:NORMAL, 1:ERROR)
		FLUOR_SHUTTER,				//Integer (0:NORMAL, 1:ERROR)
		MOTOR_X,					//Integer (0:NORMAL, 1:ERROR)
		MOTOR_Y,					//Integer (0:NORMAL, 1:ERROR)
		MOTOR_Z,					//Integer (0:NORMAL, 1:ERROR)
		BRIGHT_LED,					//Integer (0:NORMAL, 1:ERROR)
		FLUOR_LED,					//Integer (0:NORMAL, 1:ERROR)
		MEMORY,						//Integer (0:NORMAL, 1:ERROR)
		HEAT_SINK_ISOLATION,		//Integer (0:NORMAL, 1:ERROR)
		FLUOR_LED_ISOLATION,		//Integer (0:NORMAL, 1:ERROR)
		FLUOR_LED_TEMPERATURE,		//Integer (0:NORMAL, 1:ERROR)
		LIGHT_GUIDE,				//Integer (0:NORMAL, 1:ERROR)
		MOTOR_DC					//Integer (0:NORMAL, 1:ERROR)
	}
	
	private HashMap<RBHealthType, Integer> statusMap = new HashMap<RBHealthType, Integer>();
	
	public RBGetHealthDone() {
	}
	
	/**
	 * The function provide for get the specified type information 
	 * 
	 * @param type the type of information that user want to get. 
	 * @return the type information that user want to get
	 */
	public Integer getStatus(RBHealthType type) {
		Integer v =  statusMap.get(type);
		return v;
	}

	/**
	 * The function provide for set the specified type information 
	 * 
	 * @param type the type of information that user want to set. 
	 * @param v the value user want to set
	 */
	public void putStatus(RBHealthType type, Integer v) {
		statusMap.put(type, v);
	}
	
	/**
	 * Get the all information Hash Map
	 * 
	 * @return the hashMap about all information that have set. 
	 */
	public HashMap<RBHealthType, Integer> getAllStatus() {
		return statusMap;
	}
	
	/**
	 * Get the Hash Map of Unhealth part
	 * 
	 * @return the Hash Map of Unhealth part that have set. 
	 */
	public HashMap<RBHealthType, Integer> getAllUnhealthStatus() {
		HashMap<RBHealthType, Integer> unhealth = new HashMap<RBHealthType, Integer>();
		statusMap.forEach((type, v) -> {
			if (0!=v) unhealth.put(type, v);
		});
		return unhealth;
	}
	
	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		
		sb.append("\n===============================\n");
		sb.append(" bmb health \n");
		sb.append("===============================\n");
		
		statusMap.forEach((type, obj)->{
			sb.append(type.name()+":"+obj+"\n");
		});
		
		return sb.toString();
	}
	
}
