package tirc.authority;

import java.lang.reflect.Method;
import java.util.Set;

import tirc.tool.linker.NodeHold;
import tirc.tool.rdbasst.ValueObject;

public class DataObject extends ValueObject {

	private static final long serialVersionUID = 1L;
	private String id ;
	private String type ;
	private String account ;
	private String groupName ;
	private boolean u_0 = false ;
	private boolean g_0 = false ;
	private boolean o_0 = false ;
	private boolean u_1 = false ;
	private boolean g_1 = false ;
	private boolean o_1 = false ;
	private boolean u_2 = false ;
	private boolean g_2 = false ;
	private boolean o_2 = false ;
	private boolean u_3 = false ;
	private boolean g_3 = false ;
	private boolean o_3 = false ;
	private boolean u_4 = false ;
	private boolean g_4 = false ;
	private boolean o_4 = false ;
	private boolean u_5 = false ;
	private boolean g_5 = false ;
	private boolean o_5 = false ;
	private boolean u_6 = false ;
	private boolean g_6 = false ;
	private boolean o_6 = false ;
	private boolean u_7 = false ;
	private boolean g_7 = false ;
	private boolean o_7 = false ;
	private boolean u_8 = false ;
	private boolean g_8 = false ;
	private boolean o_8 = false ;
	private boolean u_9 = false ;
	private boolean g_9 = false ;
	private boolean o_9 = false ;

	public DataObject() {
	}



	public String getId() {
		return id;
	}



	public void setId(String id) {
		this.id = id;
	}



	public String getType() {
		return type;
	}



	public void setType(String type) {
		this.type = type;
	}



	public String getAccount() {
		return account;
	}



	public void setAccount(String account) {
		this.account = account;
	}



	public String getGroupName() {
		return groupName;
	}



	public void setGroupName(String groupName) {
		this.groupName = groupName;
	}



	public boolean isU_0() {
		return u_0;
	}



	public void setU_0(boolean u_0) {
		this.u_0 = u_0;
	}



	public boolean isG_0() {
		return g_0;
	}



	public void setG_0(boolean g_0) {
		this.g_0 = g_0;
	}



	public boolean isO_0() {
		return o_0;
	}



	public void setO_0(boolean o_0) {
		this.o_0 = o_0;
	}



	public boolean isU_1() {
		return u_1;
	}



	public void setU_1(boolean u_1) {
		this.u_1 = u_1;
	}



	public boolean isG_1() {
		return g_1;
	}



	public void setG_1(boolean g_1) {
		this.g_1 = g_1;
	}



	public boolean isO_1() {
		return o_1;
	}



	public void setO_1(boolean o_1) {
		this.o_1 = o_1;
	}



	public boolean isU_2() {
		return u_2;
	}



	public void setU_2(boolean u_2) {
		this.u_2 = u_2;
	}



	public boolean isG_2() {
		return g_2;
	}



	public void setG_2(boolean g_2) {
		this.g_2 = g_2;
	}



	public boolean isO_2() {
		return o_2;
	}



	public void setO_2(boolean o_2) {
		this.o_2 = o_2;
	}



	public boolean isU_3() {
		return u_3;
	}



	public void setU_3(boolean u_3) {
		this.u_3 = u_3;
	}



	public boolean isG_3() {
		return g_3;
	}



	public void setG_3(boolean g_3) {
		this.g_3 = g_3;
	}



	public boolean isO_3() {
		return o_3;
	}



	public void setO_3(boolean o_3) {
		this.o_3 = o_3;
	}



	public boolean isU_4() {
		return u_4;
	}



	public void setU_4(boolean u_4) {
		this.u_4 = u_4;
	}



	public boolean isG_4() {
		return g_4;
	}



	public void setG_4(boolean g_4) {
		this.g_4 = g_4;
	}



	public boolean isO_4() {
		return o_4;
	}



	public void setO_4(boolean o_4) {
		this.o_4 = o_4;
	}



	public boolean isU_5() {
		return u_5;
	}



	public void setU_5(boolean u_5) {
		this.u_5 = u_5;
	}



	public boolean isG_5() {
		return g_5;
	}



	public void setG_5(boolean g_5) {
		this.g_5 = g_5;
	}



	public boolean isO_5() {
		return o_5;
	}



	public void setO_5(boolean o_5) {
		this.o_5 = o_5;
	}



	public boolean isU_6() {
		return u_6;
	}



	public void setU_6(boolean u_6) {
		this.u_6 = u_6;
	}



	public boolean isG_6() {
		return g_6;
	}



	public void setG_6(boolean g_6) {
		this.g_6 = g_6;
	}



	public boolean isO_6() {
		return o_6;
	}



	public void setO_6(boolean o_6) {
		this.o_6 = o_6;
	}



	public boolean isU_7() {
		return u_7;
	}



	public void setU_7(boolean u_7) {
		this.u_7 = u_7;
	}



	public boolean isG_7() {
		return g_7;
	}



	public void setG_7(boolean g_7) {
		this.g_7 = g_7;
	}



	public boolean isO_7() {
		return o_7;
	}



	public void setO_7(boolean o_7) {
		this.o_7 = o_7;
	}



	public boolean isU_8() {
		return u_8;
	}



	public void setU_8(boolean u_8) {
		this.u_8 = u_8;
	}



	public boolean isG_8() {
		return g_8;
	}



	public void setG_8(boolean g_8) {
		this.g_8 = g_8;
	}



	public boolean isO_8() {
		return o_8;
	}



	public void setO_8(boolean o_8) {
		this.o_8 = o_8;
	}



	public boolean isU_9() {
		return u_9;
	}



	public void setU_9(boolean u_9) {
		this.u_9 = u_9;
	}



	public boolean isG_9() {
		return g_9;
	}



	public void setG_9(boolean g_9) {
		this.g_9 = g_9;
	}



	public boolean isO_9() {
		return o_9;
	}



	public void setO_9(boolean o_9) {
		this.o_9 = o_9;
	}



	public void setUserPermission( int right, boolean enabled ) {
		try {
			this.getClass().getDeclaredField("u_"+right).set(this, enabled );
		} catch(Exception ex) {
			ex.printStackTrace();
		}
	}

	public void setGroupPermission( int right, boolean enabled ) {
		try {
			this.getClass().getDeclaredField("g_"+right).set(this, enabled );
		} catch(Exception ex) {
			ex.printStackTrace();
		}
	}

	public void setOtherPermission( int right, boolean enabled ) {
		try {
			this.getClass().getDeclaredField("o_"+right).set(this, enabled );
		} catch(Exception ex) {
			ex.printStackTrace();
		}
	}

	public boolean hasUserPermission( int right ) {
		try {
			return (boolean) this.getClass().getDeclaredField("u_"+right).get(this) ;
		} catch(Exception ex) {
			ex.printStackTrace();
			return false ;
		}
	}
	public boolean hasGroupPermission( int right ) {
		try {
			return (boolean) this.getClass().getDeclaredField("g_"+right).get(this) ;
		} catch(Exception ex) {
			return false ;
		}
	}
	public boolean hasOtherPermission( int right ) {
		try {
			return (boolean) this.getClass().getDeclaredField("o_"+right).get(this) ;
		} catch(Exception ex) {
			return false ;
		}
	}

	public boolean hasPermission( String account, Set<String> grantedDataGroup, int right ) {
		boolean others = true ;
		if ( this.account.equals( account ) ) {
			if ( hasUserPermission(right) )
				return true ;
			others=false ;
		}
		if ( grantedDataGroup.contains( this.groupName ) ) {
			if ( hasGroupPermission(right) )
				return true ;
			others=false ;
		}
		if ( others ) {
			if ( hasOtherPermission(right) ) {
				return true ;
			}
		}
		return false ;
	}

}
