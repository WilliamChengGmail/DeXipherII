package tirc.ma.reader;
/**
 * 描述在plate中的位置 (單位:um)
 */
public class LocationInPlate implements Cloneable{

	private float x;   //unit:um
	private float y;   //unit:um
	
	 public float getX() {
		return x;
	}

	public void setX(float x) {
		this.x = x;
	}

	public float getY() {
		return y;
	}

	public void setY(float y) {
		this.y = y;
	}

	@Override
	 public Object clone() throws CloneNotSupportedException {
		 return super.clone();
	 }
	 
	 @Override
	 public String toString() {
		 return String.format("(%10f,%10f)", x, y);
	 }
}
