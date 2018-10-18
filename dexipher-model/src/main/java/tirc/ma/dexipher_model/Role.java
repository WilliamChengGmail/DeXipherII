package tirc.ma.dexipher_model;

import java.time.LocalDateTime;

import tirc.tool.rdbasst.ObjectConverter;

public class Role extends tirc.authority.Role {

	private static final long serialVersionUID = 1L;
	private String desc ;
	private String createTS ;
	public Role() {
		super() ;
		createTS = ObjectConverter.convert( LocalDateTime.now(), String.class) ;
	}
	public String getDesc() {
		return desc;
	}
	public void setDesc(String desc) {
		this.desc = desc;
	}
	public String getCreateTS() {
		return createTS;
	}
	public void setCreateTS(String createTS) {
		this.createTS = createTS;
	}

}
