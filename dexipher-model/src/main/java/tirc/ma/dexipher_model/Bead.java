package tirc.ma.dexipher_model;

import tirc.tool.rdbasst.ValueObject;

public class Bead extends ValueObject {
	private String rawAssayId ;
	private int wellIdx ;
	private int frameIdx ;
	private int beadIdx ;
	private String beadCode ;
	private int x;
	private int y;
	private int fl1;
	private int fl2;
	private boolean front;
	private int distance;
	private ERecognitionVersion version;
	
	public Bead() {
	}
	
	public Bead( int frameIdx, int beadIdx, String beadCode, int fl1, int fl2, int x, int y ) {
		this.frameIdx = frameIdx ;
		this.beadIdx = beadIdx ;
		this.beadCode = beadCode ;
		this.fl1 = fl1 ;
		this.fl2 = fl2 ;
		this.x = x ;
		this.y = y ;
		this.distance = 0;
		this.version = ERecognitionVersion.NONE;
	}
	
	public Bead( int frameIdx, int beadIdx, String beadCode, int fl1, int fl2, int x, int y, int distance) {
		this.frameIdx = frameIdx ;
		this.beadIdx = beadIdx ;
		this.beadCode = beadCode ;
		this.fl1 = fl1 ;
		this.fl2 = fl2 ;
		this.x = x ;
		this.y = y ;
		this.distance = distance;
		this.version = ERecognitionVersion.NONE;
	}

	public Bead( int frameIdx, int beadIdx, String beadCode, int fl1, int fl2, int x, int y, int distance, ERecognitionVersion version) {
		this.frameIdx = frameIdx ;
		this.beadIdx = beadIdx ;
		this.beadCode = beadCode ;
		this.fl1 = fl1 ;
		this.fl2 = fl2 ;
		this.x = x ;
		this.y = y ;
		this.distance = distance;
		this.version = version;
	}
	
	public String getRawAssayId() {
		return rawAssayId;
	}
	public void setRawAssayId(String rawAssayId) {
		this.rawAssayId = rawAssayId;
	}
	public int getWellIdx() {
		return wellIdx;
	}
	public void setWellIdx(int wellIdx) {
		this.wellIdx = wellIdx;
	}
	public int getFrameIdx() {
		return frameIdx;
	}
	public void setFrameIdx(int frameIdx) {
		this.frameIdx = frameIdx;
	}
	public int getBeadIdx() {
		return beadIdx;
	}
	public void setBeadIdx(int beadIdx) {
		this.beadIdx = beadIdx;
	}
	public String getBeadCode() {
		return beadCode;
	}
	public void setBeadCode(String beadCode) {
		this.beadCode = beadCode;
	}
	public int getX() {
		return x;
	}
	public void setX(int x) {
		this.x = x;
	}
	public int getY() {
		return y;
	}
	public void setY(int y) {
		this.y = y;
	}
	public int getFl1() {
		return fl1;
	}
	public void setFl1(int fl1) {
		this.fl1 = fl1;
	}
	public int getFl2() {
		return fl2;
	}
	public void setFl2(int fl2) {
		this.fl2 = fl2;
	}
	public boolean isFront() {
		return front;
	}
	public void setFront(boolean front) {
		this.front = front;
	}
	public int getDistance() {
		return distance;
	}
	public void setDistance(int distance) {
		this.distance = distance;
	}

	public ERecognitionVersion getVersion() {
		return version;
	}

	public void setVersion(ERecognitionVersion version) {
		this.version = version;
	}

}
