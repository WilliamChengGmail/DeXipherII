package tirc.ma.modules.reader.camera.intf;

import java.io.Serializable;

/**
 * The <code>BeadInfo</code> class presents the experiment result of a bead
 *
 */
public class BeadInfo implements Serializable{
	
	private static final long serialVersionUID = 1L;
	private long id;
	private long cx;
	private long cy;
	private long ang;
	private long sumFluorescence[] = new long[4];
	private int  pos;
	private int distance;
	private int frameIdx;
	
	//#364 - v6/v7 coexistence
	private BeadVersionEnum version = BeadVersionEnum.V6;
	
	/**
	 * Get the bead id
	 * 
	 * @return the bead id
	 */
	public long getId() {
		return id;
	}
	public void setId(long id) {
		this.id = id;
	}
	
	/**
	 * Get the x position of the bead
	 * 
	 * @return the x position
	 */
	public long getCx() {
		return cx;
	}
	public void setCx(long cx) {
		this.cx = cx;
	}
	/**
	 * Get the y position of the bead
	 * 
	 * @return the y position
	 */
	public long getCy() {
		return cy;
	}
	public void setCy(long cy) {
		this.cy = cy;
	}
	/**
	 * Get the angle of the rotation of the the bead
	 * 
	 * @return the angle of the rotation
	 */
	public long getAng() {
		return ang;
	}
	public void setAng(long ang) {
		this.ang = ang;
	}
	/**
	 * Get the fluorescence values of the bead.
	 * 
	 * @return the fluorescence values
	 */
	public long[] getSumFluorescence() {
		return sumFluorescence;
	}
	public void setSumFluorescence(long[] sumFluorescence) {
		this.sumFluorescence = sumFluorescence;
	}
	public void setSumFluorescence(int idx, long sumFluorescence) {
		this.sumFluorescence[idx] = sumFluorescence;
	}
	/**
	 * Get the bead index in a frame
	 * @return
	 */
	public int getPos() {
		return pos;
	}
	/**
	 * Set the bead index in a frame 
	 * @param pos the index for the position
	 */
	public void setPos(int pos) {
		this.pos = pos;
	}
	/**
	 * get the distance form bead center to well center
	 * @return
	 */
	public int getDistance() {
		return distance;
	}
	/**
	 * set the distance from bead center to well center
	 * @param distance
	 */
	public void setDistance(int distance) {
		this.distance = distance;
	}
	public int getFrameIdx() {
		return frameIdx;
	}
	public void setFrameIdx(int frameIdx) {
		this.frameIdx = frameIdx;
	}
	public String toString(){
		return id+","+cx+","+cy+","+ang+","+sumFluorescence[0]+","+sumFluorescence[1]+","+sumFluorescence[2]+","+sumFluorescence[3];
	}
	//#364 - v6/v7 coexistence
	public BeadVersionEnum getVersion() {
		return version;
	}
	public void setVersion(BeadVersionEnum version) {
		this.version = version;
	}
}
