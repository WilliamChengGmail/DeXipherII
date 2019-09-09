package tirc.ma.dexipher2.views.assay;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import tirc.ma.dexipher2.components.plate.SelectedItem;
import tirc.ma.dexipher2.components.plate.WellTypeDesc;

public class QnLockSelectionState implements ISelectionState {

	private static final Logger logger = LoggerFactory.getLogger(QnLockSelectionState.class);

	@Override
	public void enter(SelectionContext ctx) {
		
		logger.debug("enter lock state");

		QnSelectionContext qnCtx = (QnSelectionContext)ctx;

		qnCtx.removeDisableProperty.set(true);
		qnCtx.repNumDisableProperty.set(true);

		qnCtx.standardDisableProperty.set(true);
		qnCtx.controlDisableProperty.set(true);
		qnCtx.sampleDisableProperty.set(true);

		switch(qnCtx.curType) {
		case CONTROL_WELL:
			qnCtx.controlDisableProperty.set(false);
			break;
		case STANDARD_WELL:
			qnCtx.standardDisableProperty.set(false);
			break;
		case SAMPLE_WELL:
			qnCtx.sampleDisableProperty.set(false);
			break;
		default:
			break;
		}
	}

	@Override
	public Map<String, List<SelectedItem>> insert(SelectionContext ctx, List<SelectedItem> items) {
		QnSelectionContext qnCtx = (QnSelectionContext)ctx;

		int repNum = qnCtx.repNumValueProperty.get();
		
		//檢查重複數是否合乎規則
		qnCtx.updateInsertSampleMap(items);
		qnCtx.analyzeInsertSampleMap(repNum);
		
		if (qnCtx.getInsertSampleMap().isEmpty()) {
			qnCtx.setCurState(QnSelectionContext.normalState);
		} else {
			qnCtx.setCurState(QnSelectionContext.lockState);
		}
		
		return qnCtx.getValidSampleMap();
	}

	@Override
	public void delete(SelectionContext ctx, List<SelectedItem> deletedItems, List<SelectedItem> plateItems) {
		throw new RuntimeException("incorrect opertion");
	}

	@Override
	public void setType(SelectionContext ctx, WellTypeDesc type) {
		QnSelectionContext qnCtx = (QnSelectionContext)ctx;
		if (qnCtx.curType!=type) throw new RuntimeException("incorrect opertion");
	}

}
