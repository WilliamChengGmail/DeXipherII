package tirc.ma.modules.reader.bmb.intf;

import java.util.HashMap;

import tirc.ma.modules.reader.bmb.ReaderBMBResponse;

/**
 * 
 * This class provide a <B>Response</B> object that will be trigger as get the response form platform.<br><br>
 * 
 * This response class will be trigger by <B>RBGetInformationReq</B>.
 *   
 * Class provide a RBInfoGetType list to get or set information, and the list item as following: <br>
 *  SERIAL_NUMBER,<br>
 *  PCB_VERSION.<br>
 *
 */
public class RBGetInformationDone extends ReaderBMBResponse {
	
	public enum ReaderModel {
		VER_1_0 ("1.0"),
		VER_1_5 ("1.5");
		
		private String desc;
		private ReaderModel(String desc) {
			this.desc = desc;
		}
		public String getDesc() {
			return desc;
		}
		
	}
	
	public enum RBInfoGetType {
		SERIAL_NUMBER,  //String
		PCB_VERSION,	//Integer
		READER_MODEL    //READER_MODEL
	}
	
	private HashMap<RBInfoGetType, Object> map = new HashMap<RBInfoGetType, Object>();
	
	public RBGetInformationDone() {
	}
	
	@SuppressWarnings("unchecked")
	public <T> T getInfo(RBInfoGetType type) {
		return (T) map.get(type);
	}

	/**
	 * The function provide for set the specified type information 
	 * 
	 * @param type the type of information that user want to set. 
	 * @param o the value user want to set
	 */
	public void putInfo(RBInfoGetType type, Object o) {
		map.put(type, o);
	}
	
	/**
	 * Get the all information Hash Map
	 * 
	 * @return the hashMap about all information that have set. 
	 */
	public HashMap<RBInfoGetType, Object> getAllInfo() {
		return map;
	}

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		
		sb.append("\n===============================\n");
		sb.append(" bmb information \n");
		sb.append("===============================\n");
		
		map.forEach((type, obj)->{
			sb.append(type.name()+":"+obj+"\n");
		});
		
		return sb.toString();
	}
	
}
