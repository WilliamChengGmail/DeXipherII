package tirc.ma.modules.reader.camera.intf;

import tirc.ma.modules.reader.bmb.ReaderBMBResponse;

public class RCCameraGetResolutionDone  extends ReaderBMBResponse {
	
	private float width;
	private float height;	
	private float um_per_pixel;
	
	public RCCameraGetResolutionDone() {
		
	}

	public float getWidth() {
		return width;
	}

	public void setWidth(float width) {
		this.width = width;
	}

	public float getHeight() {
		return height;
	}

	public void setHeight(float height) {
		this.height = height;
	}

	public float getUm_per_pixel() {
		return um_per_pixel;
	}

	public void setUm_per_pixel(float um_per_pixel) {
		this.um_per_pixel = um_per_pixel;
	}
	
}
