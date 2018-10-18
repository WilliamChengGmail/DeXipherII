package tirc.ma.modules.reader.bmb.intf;

import tirc.ma.modules.reader.bmb.ReaderBMBResponse;

public class RBMotorGetUnitResp  extends ReaderBMBResponse {
	private float um_per_step;
		
	public float getUm_per_step() {
		return um_per_step;
	}
	public void setUm_per_step(float um_per_step) {
		this.um_per_step = um_per_step;
	}
}
