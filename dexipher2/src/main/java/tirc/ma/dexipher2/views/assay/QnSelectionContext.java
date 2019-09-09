package tirc.ma.dexipher2.views.assay;

import java.util.List;
import java.util.Map;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import tirc.ma.dexipher2.components.plate.SelectedItem;
import tirc.ma.dexipher2.components.plate.WellTypeDesc;

public class QnSelectionContext extends SelectionContext {
	

	public BooleanProperty repNumDisableProperty;
	public ObjectProperty<Integer> repNumValueProperty;
	
	public BooleanProperty sampleDisableProperty;
	public BooleanProperty standardDisableProperty;
	public BooleanProperty controlDisableProperty;
	
	public BooleanProperty removeDisableProperty;
	
	
	
	//public PlateUI plateUI;
	
	public int standardLockRepNum = 0;
	public int controlLockRepNum = 0;
	public WellTypeDesc curType = WellTypeDesc.SAMPLE_WELL;
	
	
	public static QnNormalSelectionState normalState = new QnNormalSelectionState();
	public static QnLockSelectionState lockState = new QnLockSelectionState();
	
	public QnSelectionContext() {
		super();
	}

	@Override
	public Map<String, List<SelectedItem>> insert(List<SelectedItem> items) {
		return this.getCurState().insert(this, items);
	}

	@Override
	public void delete(List<SelectedItem> deletedItems, List<SelectedItem> plateItems) {
		this.getCurState().delete(this, deletedItems, plateItems);		
		
	}

	@Override
	public void setType(WellTypeDesc type) {
		this.getCurState().setType(this, type);
	}


	@Override
	public void init() {
		super.init();
		
		
		repNumDisableProperty.set(false);
		sampleDisableProperty.set(false);
		standardDisableProperty.set(false);
		controlDisableProperty.set(false);
		removeDisableProperty.set(false);
		
		standardLockRepNum = 0;
		controlLockRepNum = 0;
		
		setCurState(normalState);	

	}
	

	
}
