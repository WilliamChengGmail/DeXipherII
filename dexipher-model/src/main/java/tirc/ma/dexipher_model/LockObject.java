package tirc.ma.dexipher_model;

public class LockObject{
	private String userId;
	private String objectId;
	private long timestamp;
	
	public LockObject(String userId, String objectId, long timestamp) {
		this.userId = userId;
		this.objectId = objectId;
		this.timestamp = timestamp;
	}
	
	public long getTimestamp() {
		return timestamp;
	}
	public String getUserId() {
		return userId;
	}
	public void setUserId(String userId) {
		this.userId = userId;
	}
	public String getObjectId() {
		return objectId;
	}
	public void setObjectId(String objectId) {
		this.objectId = objectId;
	}
	public void setTimestamp(long timestamp) {
		this.timestamp = timestamp;
	}
}