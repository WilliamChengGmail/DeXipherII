package tirc.lib.err;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class BaseErrInterpreter {
	public static Map<Class<?>, Integer> errcodeMap = new HashMap<Class<?>, Integer>();
	public static Map<Class<?>, String> errmsgMap = new HashMap<Class<?>, String>();
	
	public static void addErrcode(Class<?> clz, Integer i) {
		errcodeMap.put(clz, i);
	}
	
	public static void addErrmsg(Class<?> clz, String s) {
		errmsgMap.put(clz,  s);
	}
	
	public static int getErrCode(BaseErr err) {
		if(err == null)
			return 0;
		if(err instanceof CommonError) {
			return ((CommonError) err).getErrcode();
		}
		Integer errcode =  errcodeMap.get(err.getClass());
		if(errcode == null)
			return -1;
		else
			return errcode;
	}
	
	public static String getErrMsg(BaseErr err) {
		if(err == null)
			return "";
		if(err instanceof CommonError) {
			return err.getErrmsg();
		}
		String errMsg =  errmsgMap.get(err.getClass());
		if(errMsg == null)
			errMsg = err.getErrmsg();
		
		if(err.getParams() != null)
			return String.format(errMsg, err.getParams());
		else
			return errMsg;
	}
	
	public static String toString(BaseErr err) {
		if(err instanceof CommonError) {
			return err.toString();
		}
		int errcode = getErrCode(err);
		if(errcode != 0 && errcode != -1) { // 0 is success -1 is unknown
			return "[" + errcode + "] " + getErrMsg(err);
		}else if(errcode == 0) {
			return "[0] Success";
		}else 
			return "[" + errcode + "] Uncoded error! Original msg: " + getErrMsg(err);
	}
	
	private static class PrintErr{
		String keyName;
		int errcode;
		public PrintErr(String keyName, int errcode) {
			this.keyName = keyName;
			this.errcode = errcode;
		}
	}
	public static String getAllErrorTypeInString() {
		StringBuilder sb = new StringBuilder();
		sb.append("\n================ ErrType ===================\n\n");
		Set<Class<?>> keyset = errcodeMap.keySet();
		List<PrintErr> list = new ArrayList<PrintErr>();
		for(Class<?> cls:keyset) {
			list.add(new PrintErr(cls.getSimpleName(), errcodeMap.get(cls)));
		}
		Collections.sort(list, new Comparator<PrintErr>() {
		    public int compare(PrintErr o1, PrintErr o2) {
		        int i1 = o1.errcode;
		        int i2 = o2.errcode;
		        return (i1 > i2 ? 1 : (i1 == i2 ? 0 : -1));
		    }
		});
		for(PrintErr pe:list) {
			sb.append(pe.errcode);
			sb.append(" ");
			sb.append(pe.keyName);
			sb.append("\n");
		}
		sb.append("\n============================================\n");
		return sb.toString();
	}
}
