package tirc.ma.dexipher2.views.assay;

import io.reactivex.Observable;

public interface IAssayApplyOper {
	public Observable<?> applyRx(String rawAssayId, String protocolId);
}
