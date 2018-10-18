package tirc.ma.modules.reader.bmb.intf;

import java.util.HashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;

import io.reactivex.Observable;
import tirc.ma.modules.ModuleRequest;
import tirc.ma.modules.ModuleResponse;
import tirc.ma.modules.reader.bmb.ReaderBMBRequest;

/**
 * 
 * The <code>RBSetInformationReq</code> class presents a <B>request</B> command to write data into system.<br><br>
 * 
 * After action is completed, the <code>RBSetInformationDone</code> response object will return.<br>
 *
 * @see RBSetInformationDone
 * 
 */
public class RBSetInformationReq extends ReaderBMBRequest {

	public static Function<ModuleRequest,Observable<ModuleResponse>> executeMethod = null;
	
	/**
	 *	Information type definition 
	 */
	public enum RBInfoSetType {
		/**
		 * serial number (string)
		 */
		SERIAL_NUMBER   //String
	}
	
	private HashMap<RBInfoSetType, Object> map = new HashMap<RBInfoSetType, Object>();
	
	public RBSetInformationReq() {
	}

	@Override
	public Function<ModuleRequest, Observable<ModuleResponse>> getExecuteMethod() {
		return executeMethod;
	}

	/**
	 * Set information 
	 * @param type specified information type
	 * @param o the value of the specified information type
	 */
	public void setInfo(RBInfoSetType type, Object o) {
		map.put(type, o);
	}
	
	public  HashMap<RBInfoSetType, Object> getAllInfo() {
		return map;
	}

	@Override
	public String toString() {
		AtomicInteger count = new AtomicInteger(0);
		StringBuilder sb = new StringBuilder();
		sb.append(this.getClass().getSimpleName());
		sb.append(" (");
		map.forEach((k,v)->{
			count.addAndGet(1);
			sb.append(""+k.name()+":"+v);
			if (map.size()!=count.get()) sb.append(", ");
		});
		sb.append(")");
		return sb.toString();
	}	
}
