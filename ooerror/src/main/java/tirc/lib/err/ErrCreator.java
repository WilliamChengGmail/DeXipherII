package tirc.lib.err;

import java.lang.reflect.Constructor;
import java.util.HashMap;
import java.util.Map;

import tirc.lib.err.BaseErr;
import tirc.lib.err.CommonError;

public class ErrCreator {
	
	private Map<Integer, Class<?>> errcodeToErrMap = new HashMap<Integer, Class<?>>();
	
	public void addErrType(Integer i, Class<?> c) {
		errcodeToErrMap.put(i, c);
	}
	
	public BaseErr getErr(int errcode, String msg) {
		if(errcode == 0)
			return null;
		Class<?> cls = errcodeToErrMap.get(errcode);
		if(cls == null)
			return new CommonError(errcode, msg);
		else {
			try {
				Object object;
				if(msg != null) {
					Constructor<?> ctor = cls.getConstructor(String.class);
					object = ctor.newInstance(new Object[] { msg });
				}else
					object = cls.newInstance();
				return (BaseErr) object;
			} catch (Exception e) {
				e.printStackTrace();
				return new CreateErrorFailError(e.getClass().getSimpleName());
			}
		}
	}
}
