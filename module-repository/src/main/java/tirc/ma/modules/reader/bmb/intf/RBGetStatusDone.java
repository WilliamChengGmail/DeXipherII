package tirc.ma.modules.reader.bmb.intf;

import java.util.HashMap;

import tirc.ma.modules.reader.bmb.ReaderBMBResponse;

/**
 * 
 * This class provide a <B>Response</B> object that will be trigger as get the response form platform.<br><br>
 * 
 * This response class will be trigger by <B>RBGetStatusReq</B>.
 *   
 * Class provide a RBHealthType list to get or set information, and the list item as following: <br>
 *  SYSTEM_INITIALIZED,<br>
 *  BRIGHT_LED_STATE,<br>
 *  FLUOR_LED_STATE,<br>
 *  CAMERA_STATE,<br>
 *  SERVICE_MODE,<br>
 *  FLUOR_SHUTTER_STATE,<br>
 *  LID_STATE,<br>
 *  FLUOR_LED_BRIGHTNESS,<br>
 *  FLUOR_LED_TEMPERATURE,<br>
 *  SYSTEM_TEMPERATURE,<br>
 *  MASTER_SYSTEM,<br>
 *  BRIGHT_LIGHT_SENSOR_STATE,<br>
 *  FLUOR_LIGHT_SENSOR_STATE,<br>
 *  BRIGHT_LIGHT_SENSOR_VALUE,<br>
 *  FLUOR_LIGHT_SENSOR_VALUE,<br>
 *  STANDBY_LED_STATE,<br>
 *  WARNING_LED_STATE.<br>
 * 
 *
 */
public class RBGetStatusDone extends ReaderBMBResponse {

	public enum RBStatusType {
		SYSTEM_INITIALIZED,				// Integer (0: NOT INITIALIZED, 1:INITIALIZED)
		BRIGHT_LED_STATE, 				// Integer (0: OFF, 1:ON)
		FLUOR_LED_STATE,				// Integer (0: OFF, 1:ON)
		CAMERA_STATE,					// Integer (0: OFF, 1:ON)
		SERVICE_MODE,					// Integer (0: OFF, 1:ON)
		FLUOR_SHUTTER_STATE,			// Integer (0: CLOSE, 1:OPEN)
		LID_STATE,						// Integer (0: CLOSE, 1:OPEN)
		FLUOR_LED_BRIGHTNESS,			// Integer (0~100)
		FLUOR_LED_TEMPERATURE,			// Integer (0~100 C)
		SYSTEM_TEMPERATURE,				// Integer (0~100 C)
		MASTER_SYSTEM,					// Integer (0: IDLE, 1:BUSY)
		BRIGHT_LIGHT_SENSOR_STATE,		// Integer (0: OFF, 1:ON)
		FLUOR_LIGHT_SENSOR_STATE,		// Integer (0: OFF, 1:ON)
		BRIGHT_LIGHT_SENSOR_VALUE,		// Integer 
		FLUOR_LIGHT_SENSOR_VALUE,		// Integer
		STANDBY_LED_STATE,				// Integer (0: OFF, 1:ON)
		WARNING_LED_STATE				// Integer (0: OFF, 1:ON)
	
	}
	
	private HashMap<RBStatusType, Object> statusMap = new HashMap<RBStatusType, Object>();
	
	public RBGetStatusDone() {
	}
	
	@SuppressWarnings("unchecked")
	public <T> T getStatus(RBStatusType type) {
		return (T)statusMap.get(type);
	}

	/**
	 * The function provide for set the specified type information 
	 * 
	 * @param type the type of information that user want to set. 
	 * @param o the value user want to set
	 */
	public void putStatus(RBStatusType type, Object o) {
		statusMap.put(type, o);
	}
	
	/**
	 * Get the all information Hash Map
	 * 
	 * @return the hashMap about all information that have set. 
	 */
	public HashMap<RBStatusType, Object> getAllStatus() {
		return statusMap;
	}

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		
		sb.append("\n===============================\n");
		sb.append(" bmb status \n");
		sb.append("===============================\n");
		
		statusMap.forEach((type, obj)->{
			sb.append(type.name()+":"+obj+"\n");
		});
		
		return sb.toString();
	}

}
