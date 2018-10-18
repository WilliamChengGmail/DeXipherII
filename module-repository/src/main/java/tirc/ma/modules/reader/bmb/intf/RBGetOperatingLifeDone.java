package tirc.ma.modules.reader.bmb.intf;

import java.util.HashMap;

import tirc.ma.modules.reader.bmb.ReaderBMBResponse;

/**
 * 
 * This class provide a <B>Response</B> object that will be trigger as get the response form platform.<br><br>
 * 
 * This response class will be trigger by <B>RBGetOperatingLifeReq</B>.
 *   
 * Class provide a RBOperLifeType list to get or set information, and the list item as following: <br>
 *  MOTOR_X,<br>
 *  MOTOR_Y,<br>
 *  MOTOR_Z,<br>
 *  FLUOR_SHUTTER,<br>
 *  FLUOR_LED,<br>
 *
 */
public class RBGetOperatingLifeDone extends ReaderBMBResponse {

	public enum RBOperLifeType {
		MOTOR_X,
		MOTOR_Y,
		MOTOR_Z,
		FLUOR_SHUTTER,
		FLUOR_LED
	}
	
	private HashMap<RBOperLifeType, Long> lifeInfo = new HashMap<RBOperLifeType, Long>();
	
	public RBGetOperatingLifeDone() {
	}
	
	/**
	 * The function provide for get the specified type information 
	 * 
	 * @param type the type of information that user want to get. 
	 * @return the type information that user want to get
	 */
	public Long getLifeInfo(RBOperLifeType type) {
		Long v =  lifeInfo.get(type);
		return v;
	}

	/**
	 * The function provide for set the specified type information 
	 * 
	 * @param type the type of information that user want to set. 
	 * @param v the value user want to set
	 */
	public void putLifeInfo(RBOperLifeType type, Long v) {
		lifeInfo.put(type, v);
	}
	
	/**
	 * Get the all information Hash Map
	 * 
	 * @return the hashMap about all information that have set. 
	 */
	public HashMap<RBOperLifeType, Long> getAllLifeInfo() {
		return lifeInfo;
	}

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		
		sb.append("\n===============================\n");
		sb.append(" bmb operating life \n");
		sb.append("===============================\n");
		
		lifeInfo.forEach((type, obj)->{
			sb.append(type.name()+":"+obj+"\n");
		});
		
		return sb.toString();
	}
	
}
