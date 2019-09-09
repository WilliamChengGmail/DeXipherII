package tirc.ma.dexipher2.views.assay;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import tirc.ma.dexipher2.components.plate.SelectedItem;
import tirc.ma.dexipher2.components.plate.WellTypeDesc;

public abstract class SelectionContext {
	private ISelectionState curState;
	
	private Map<String, List<SelectedItem>> insertSampleMap = new HashMap<>();
	private Map<String, List<SelectedItem>> validSampleMap = new HashMap<>();
	
	private int insertItemType = -1;

	public SelectionContext() {
	}
	
	public ISelectionState getCurState() {
		return curState;
	}

	public void setCurState(ISelectionState curState) {
		this.curState = curState;
		this.curState.enter(this);
	}

	public void init() {
		insertSampleMap.clear();
		validSampleMap.clear();
		insertItemType = -1;
		curState = null;
	}
	
	public abstract Map<String, List<SelectedItem>> insert(List<SelectedItem> items);

	public abstract void delete(List<SelectedItem> deletedItems, List<SelectedItem> plateItems);

	public abstract void setType(WellTypeDesc type);
	

	public void updateInsertSampleMap(List<SelectedItem> items) {
		
		//Error Check
		if (-1==insertItemType) {
			insertItemType = items.get(0).type;
		} else {
			if (insertItemType != items.get(0).type) {
				throw new RuntimeException("insert type mismatched");
			}
		}
		
		groupItems(insertSampleMap, items);

	}
	
	public void analyzeInsertSampleMap(int repNum) {
		validSampleMap.clear();
		
		insertSampleMap.entrySet()
		.removeIf(entry->{			
			if (entry.getValue().size()<repNum) return false;
			
			validSampleMap.put(entry.getKey(), entry.getValue());
			return true;			
		});	
		
		//Error Check
		if (insertSampleMap.isEmpty()) {
			insertItemType = -1;
		}
	}
	
	public Map<String, List<SelectedItem>> getInsertSampleMap() {
		return insertSampleMap;
	}

	public Map<String, List<SelectedItem>> getValidSampleMap() {
		return validSampleMap;
	}

	public static void groupItems(Map<String, List<SelectedItem>> map, List<SelectedItem> newItems) {
		
		newItems.forEach(item->{
			String key = String.format("%d##%d", item.type, item.sequenceIdx);
			List<SelectedItem> value = map.get(key);
			if (null==value) {
				value = new ArrayList<>();
				map.put(key, value);
			}
			value.add(item);			
		});

	}

}
