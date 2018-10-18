package tirc.ma.dexipher_model;

import tirc.tool.rdbasst.EnumCode;
import tirc.tool.rdbasst.ValueObject;

public class TransferProcess extends ValueObject{
	private int totalWell;
	private int finishWell;
	private EProcessStatus status = EProcessStatus.PREPARE;
	
	public int getTotalWell() {
		return totalWell;
	}

	public void setTotalWell(int totalWell) {
		this.totalWell = totalWell;
	}

	public int getFinishWell() {
		return finishWell;
	}

	public void setFinishWell(int finishWell) {
		this.finishWell = finishWell;
	}

	public EProcessStatus getStatus() {
		return status;
	}

	public void setStatus(EProcessStatus status) {
		this.status = status;
	}
	public enum EProcessStatus implements EnumCode {
		PREPARE,
		TRANSFER,
		READY_FINISH,
		FINISH,
		ABORT;
	
		@Override
		public int getSN() {
			// TODO Auto-generated method stub
			return 0;
		}
	}

}

