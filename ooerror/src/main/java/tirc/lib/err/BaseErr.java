package tirc.lib.err;

import java.util.ArrayList;
import java.util.List;

public class BaseErr {	
	
	List<Object> params;
	String errmsg;
	
	public BaseErr(String errmsg) {
		this.errmsg = errmsg;
	}
	public String getErrmsg() {
		return errmsg;
	}
	public void setErrmsg(String errmsg) {
		this.errmsg = errmsg;
	}
	public String toString() {
		if( getParams() == null )
			return errmsg;
		else
			return String.format(errmsg, getParams());
	}
	public Object[] getParams() {
		if(params == null)
			return null;
		else
			return params.toArray(new Object[params.size()]);
	}
	
	public void addParams(Object o) {
		if(params == null) {
			params = new ArrayList<Object>();
		}
		params.add(o);
	}
}
