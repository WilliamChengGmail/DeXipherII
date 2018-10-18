package tirc.ma.dexipher_model;



public class ProtocolAbstract {
	private String id ;
	private String name ;
	private String desc ;
	private EProtocolType type ;
	private String owner ;
	private String dataGroupName ;
	private String createdTS ;
	private String permissionString ;
	private EProtocolStatus status ;
	private boolean writable;
	
	public String toString() {
		return "id=" + id
				+", name=" + name
				+", desc=" +desc
				+", type=" + type
				+", owner=" + owner
				+", dataGroupName=" + dataGroupName
				+", createdTS=" + createdTS
				+", status=" + status
				+", permissionString" + permissionString 
				+", writable=" + writable;
	}
	public boolean isWritable() {
		return writable;
	}
	public void setWritable(boolean writable) {
		this.writable = writable;
	}
	public EProtocolStatus getStatus() {
		return status;
	}
	public void setStatus(EProtocolStatus status) {
		this.status = status;
	}
	public String getCreatedTS() {
		return createdTS;
	}
	public void setCreatedTS(String createdTS) {
		this.createdTS = createdTS;
	}
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getDesc() {
		return desc;
	}
	public void setDesc(String desc) {
		this.desc = desc;
	}
	public EProtocolType getType() {
		return type;
	}
	public void setType(EProtocolType type) {
		this.type = type;
	}
	public String getOwner() {
		return owner;
	}
	public void setOwner(String owner) {
		this.owner = owner;
	}
	public String getDataGroupName() {
		return dataGroupName;
	}
	public void setDataGroupName(String dataGroupName) {
		this.dataGroupName = dataGroupName;
	}
	public String getPermissionString() {
		return permissionString;
	}
	public void setPermissionString(String permissionString) {
		this.permissionString = permissionString;
	}
}
