package tirc.tool.rdbasst;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public class ValueObject implements Serializable {

	public static Object deepClone(Object object) {
		   try {
		     ByteArrayOutputStream baos = new ByteArrayOutputStream();
		     ObjectOutputStream oos = new ObjectOutputStream(baos);
		     oos.writeObject(object);
		     ByteArrayInputStream bais = new ByteArrayInputStream(baos.toByteArray());
		     ObjectInputStream ois = new ObjectInputStream(bais);
		     return ois.readObject();
		   }
		   catch (Exception e) {
		     e.printStackTrace();
		     return null;
		   }
	}

	 /**
	 *
	 */
	private static final long serialVersionUID = 1L;
	@Override
	public Object clone() throws CloneNotSupportedException {
	  return super.clone();
	}
	public String toString() {
		StringBuilder sb = new StringBuilder() ;
		sb.append( this.hashCode() + " " ) ;
		Method[] methods = this.getClass().getMethods() ;
		for( Method method : methods ) {
			if ( ( method.getName().startsWith("get") || method.getName().startsWith("is") ) && method.getParameterCount() == 0 ) {
				if ( method.getName().equals("getClass") ) {
					continue ;
				}
				try {
					Object val = method.invoke(this) ;
					if ( method.getName().startsWith("get") ) {
						String columnName = method.getName() ;
						sb.append( columnName + "[" + val + "] ") ;
					} else {
						String columnName = method.getName() ;
						sb.append( columnName + "[" + val + "] ") ;
					}
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		}
		return sb.toString() ;
	}
}
