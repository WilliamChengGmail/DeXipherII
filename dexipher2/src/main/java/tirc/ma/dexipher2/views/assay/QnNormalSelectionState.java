package tirc.ma.dexipher2.views.assay;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import tirc.ma.dexipher2.components.plate.SelectedItem;
import tirc.ma.dexipher2.components.plate.WellTypeDesc;

public class QnNormalSelectionState implements ISelectionState {

	private static final Logger logger = LoggerFactory.getLogger(QnNormalSelectionState.class);
	
	@Override
	public void enter(SelectionContext ctx) {
		logger.debug("enter normal state");
		
		QnSelectionContext qnCtx = (QnSelectionContext)ctx;

		qnCtx.removeDisableProperty.set(false);

		qnCtx.standardDisableProperty.set(false);
		qnCtx.controlDisableProperty.set(false);
		qnCtx.sampleDisableProperty.set(false);
		
		qnCtx.repNumDisableProperty.set(false);
		
		switch(qnCtx.curType) {
		case CONTROL_WELL:
			if (qnCtx.controlLockRepNum>0) {
				qnCtx.repNumDisableProperty.set(true);
			}
			break;
		case STANDARD_WELL:
			if (qnCtx.standardLockRepNum>0) {
				qnCtx.repNumDisableProperty.set(true);
			}
			break;
		case SAMPLE_WELL:
			break;
		default:
			break;
		}
	}
	
	@Override
	public Map<String, List<SelectedItem>> insert(SelectionContext ctx, List<SelectedItem> items) {
		QnSelectionContext qnCtx = (QnSelectionContext)ctx;
		
		WellTypeDesc type = qnCtx.curType;

		int repNum =  qnCtx.repNumValueProperty.get();
		
		switch(type) {
		case STANDARD_WELL:
			if (qnCtx.standardLockRepNum<=0) {
				qnCtx.standardLockRepNum = qnCtx.repNumValueProperty.get();
			}			
			break;
		case CONTROL_WELL:
			if (qnCtx.controlLockRepNum<=0) {
				qnCtx.controlLockRepNum = qnCtx.repNumValueProperty.get();
			}
			break;
		case SAMPLE_WELL:
			break;
		default:
			break;
		}
		
		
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
		QnSelectionContext qnCtx = (QnSelectionContext)ctx;
		
		int stdNum = 0;
		int ctrlNum = 0;
		for (SelectedItem item: plateItems) {
			if (WellTypeDesc.STANDARD_WELL.type() == item.type) stdNum++;
			if (WellTypeDesc.CONTROL_WELL.type() == item.type) ctrlNum++;
		}
		
		
		if (0==stdNum) {
			qnCtx.standardLockRepNum = 0;
			if (WellTypeDesc.STANDARD_WELL==qnCtx.curType) {
				qnCtx.repNumDisableProperty.set(false);
			}
		}
		
		if (0==ctrlNum) {
			qnCtx.controlLockRepNum = 0;
			if (WellTypeDesc.CONTROL_WELL==qnCtx.curType) {
				qnCtx.repNumDisableProperty.set(false);
			}
		} 

	}

	@Override
	public void setType(SelectionContext ctx, WellTypeDesc type) {
		QnSelectionContext qnCtx = (QnSelectionContext)ctx;
		
		qnCtx.curType = type;
		qnCtx.repNumDisableProperty.set(false);
		
		switch(type) {
		case STANDARD_WELL:
			if (qnCtx.standardLockRepNum>0) {
				qnCtx.repNumValueProperty.set(qnCtx.standardLockRepNum);
				qnCtx.repNumDisableProperty.set(true);
			} 
			break;
		case CONTROL_WELL:
			if (qnCtx.controlLockRepNum>0) {
				qnCtx.repNumValueProperty.set(qnCtx.controlLockRepNum);
				qnCtx.repNumDisableProperty.set(true);
			}
			break;
		default:
			break;
			
		}
	}



}
