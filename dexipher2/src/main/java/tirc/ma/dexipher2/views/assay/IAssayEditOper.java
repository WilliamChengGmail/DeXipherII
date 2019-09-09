package tirc.ma.dexipher2.views.assay;

import io.reactivex.Observable;

public interface IAssayEditOper {
	public Observable<?> editRx(String assayId, String protocolId);
	public void reset();  //#537
}
