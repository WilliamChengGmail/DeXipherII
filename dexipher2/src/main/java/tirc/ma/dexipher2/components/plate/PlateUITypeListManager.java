package tirc.ma.dexipher2.components.plate;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PlateUITypeListManager {
	
	private Map<Integer, List<SelectedItem>> typeCount = new HashMap<Integer, List<SelectedItem>>();
	private SelectedItem[] insertedItem = new SelectedItem[PlateUI.plateTotal];
	
	public final static int TYPE_NO_LIMIT = -1;
	
	public PlateUITypeListManager(){}
	
	public final static int NEVER_USE = -1;
	//private int lastRepeatNum = NEVER_USE; //Jim 20181226: 因應客戶要求，修改重覆碼時無條件進入下一號碼。 #374：多重複選擇機制修正，當選擇多重複時，應重新的sample計算起
	private Map<Integer, Integer> lastRepeatNumMap = new HashMap<Integer, Integer>(); //Jim 20191212: last repeat number 改為與 type 綁定
	
	/** 目前輸入的repeat次數會根據最後一個數字的重覆次數來決定下一個數字為何
	 * @param type 哪一種type
	 * @param repeat 重覆次數
	 * @param wellIdx 要放在一個well裡面
	 * @param limit 該type的上限設定 (2018/01/30改為不同的種類上限，重覆視為1種)
	 * @return 帶有目前新增的數的物件
	 */
	public SelectedItem increase(int type, int repeat, int wellIdx, int limit){
		//System.out.println(String.format("%d, %d, %d, %d", type, repeat, wellIdx, limit));
		if(typeCount.get(type) == null)
			typeCount.put(type, new ArrayList<SelectedItem>());
		if(repeat == 0){
			System.err.println("repeat is zero!!");
			return null;
		}
		if(limit == 0) {
			System.err.println("limit is zero!!");
			return null;
		}
		List<SelectedItem> typeList = typeCount.get(type);		
		if(typeList.size() == 0){
			SelectedItem item = new SelectedItem(type, wellIdx, 1);
			typeList.add(item);
 			insertedItem[wellIdx] = item;
 			lastRepeatNumMap.put(type, repeat);
			return item;
		}
		int theSameCount = 1;
		SelectedItem lastItem = typeList.get(typeList.size()-1);
		if( lastRepeatNumMap.get(type) == null || lastRepeatNumMap.get(type) == repeat ) { //Jim 20181226: 因應客戶要求，修改重覆碼時無條件進入下一號碼。 #374：多重複選擇機制修正，當選擇多重複時，應重新的sample計算起
			//System.err.println(String.format("lastRepeatNum == NEVER_USE || lastRepeatNum == repeat %d, %d, %d, %d", lastRepeatNum, NEVER_USE, lastRepeatNum, repeat));
			//System.out.println("lastNum:" + lastNum);
			for(int i = typeList.size()-2;i>=0;i--){
				SelectedItem currItem = typeList.get(i);
				if(currItem.sequenceIdx != lastItem.sequenceIdx)
					break;
				else
					theSameCount++ ;
			}
		}else {
			//System.err.println("repeat number change detected! Entering next number! lastRepeatNum:" + lastRepeatNum + ", input repeat:" + repeat);
			theSameCount = Integer.MAX_VALUE; //Jim 20181226: 因應客戶要求，修改重覆碼時無條件進入下一號碼。 #374：多重複選擇機制修正，當選擇多重複時，應重新的sample計算起
		}
		
		lastRepeatNumMap.put(type, repeat);
		//System.out.println("theSameCount:" + theSameCount);
		
		if(theSameCount >= repeat){
			if(limit != TYPE_NO_LIMIT){
				int diffCount = getDiffCount(typeList);
				if(diffCount >= limit){
					System.err.println("curr type has " + diffCount + " different kind of samples, reach limit("+limit+")! ignore insert cmd!");
					return null;
				}
			}
			SelectedItem item = new SelectedItem(type, wellIdx, lastItem.sequenceIdx+1);
			typeList.add(item);
			insertedItem[wellIdx] = item;
			return item;
		}else{
			SelectedItem item = new SelectedItem(type, wellIdx, lastItem.sequenceIdx);
			typeList.add(item);
			insertedItem[wellIdx] = item;
			return item;
		}
	}
	
	public int getDiffCount(List<SelectedItem> typeList){
		List<Integer> diffCountList = new ArrayList<Integer>();
		for(SelectedItem item:typeList){
			if(!diffCountList.contains(item.sequenceIdx))
				diffCountList.add(item.sequenceIdx);
		}
		return diffCountList.size();
	}
	
	public List<SelectedItem> getInsertedItemByType(int type){
		return typeCount.get(type);
	}
	
	public List<SelectedItem> getInsertedItemByTypeAndSequenceIdx(int type, int sequenceIdx){
		List<SelectedItem> list = typeCount.get(type);
		List<SelectedItem> outputList = new ArrayList<SelectedItem>();
		for(SelectedItem si:list) {
			if(si.sequenceIdx == sequenceIdx) {
				outputList.add(si);
			}
		}
		return outputList;
	}
	
	public SelectedItem[] getInsertedItemByWellSequence(){
		return insertedItem;
	}
	
	public SelectedItem getInsertedItemByWellIdx(int wellIdx){
		return insertedItem[wellIdx];
	}
	
	public List<SelectedItem> getInsertedItemByListOfWellIdx(List<Integer> wellIdxs){
		List<SelectedItem> sis = new ArrayList<SelectedItem>();
		for(Integer i:wellIdxs){
			sis.add(getInsertedItemByWellIdx(i));
		}
		return sis;
	}
	
	
	public boolean removeByWellIdx(int wellIdx){
		if(insertedItem[wellIdx] == null)
			return false;
		List<SelectedItem> typeList = typeCount.get(insertedItem[wellIdx].type);
		if(typeList == null){
			System.err.println("type:" + insertedItem[wellIdx].type + " typeList is null!");
			return false;
		}
		
		SelectedItem item = insertedItem[wellIdx];
		typeList.remove(item);
		clearLastRepeatNumber(item.type); //Jim 20191212: last repeat number 改為與 type 綁定
		insertedItem[wellIdx] = null;
		return true;
	}
	
	public boolean removeByWellIdx(List<Integer> wellIdxs){
		boolean ret = true;
		for(Integer wellIdx:wellIdxs){
			ret = removeByWellIdx(wellIdx);
			if(!ret){
				System.err.println("delete fail!");
				return ret;
			}
		}
		return ret;
	}
	
	public void reloadSelectedItem(List<SelectedItem> list) {
		int maxType = 0;
		for(SelectedItem si:list){
			if(si.type > maxType)
				maxType = si.type;
			if(typeCount.get(si.type) == null)
				typeCount.put(si.type, new ArrayList<SelectedItem>());
			typeCount.get(si.type).add(si);
			
			insertedItem[si.wellIdx] = si;
		}
		
		//sort all data
		for(int type = 0;type<=maxType;type++){
			List<SelectedItem> typeList = typeCount.get(type);
			if(typeList != null){
				Collections.sort(typeList, new Comparator<SelectedItem>() {
				    @Override
				    public int compare(SelectedItem lhs,SelectedItem rhs) {
				        // -1 - less than, 1 - greater than, 0 - equal, all inversed for descending
				        return lhs.sequenceIdx > rhs.sequenceIdx ? 1 : (lhs.sequenceIdx < rhs.sequenceIdx) ? -1 : 0;
				    }
				});	
			}
		}
	}
	
	//fix #568 - 選擇well位置時，隨機出現無法更換well type或重複數的問題依然存在
	public void clearLastRepeatNumber(int type) {		
		lastRepeatNumMap.put(type, Integer.MAX_VALUE); //Jim 20191212: last repeat number 改為與 type 綁定
		//lastRepeatNum = Integer.MAX_VALUE; // Jim 20191113: 加入刪除同號碼時，重置上次選擇號碼為最大值，讓下次加入的無條件加1
		System.out.println("clear last repeat number");
	}
	
	public static void main(String[] args){
		PlateUITypeListManager m = new PlateUITypeListManager();
//		System.out.println(m.increase(0, 1));
//		System.out.println(m.increase(0, 1));
//		System.out.println(m.increase(0, 1));
//		System.out.println(m.increase(0, 3));
//		System.out.println(m.increase(0, 3));
//		System.out.println(m.increase(0, 3));
//		System.out.println(m.increase(0, 1));
		// basic test
//		System.out.println("== insert ==");
//		System.out.println(m.increase(0, 3, 0));
//		System.out.println(m.increase(0, 3, 1));
//		System.out.println(m.increase(0, 3, 2));
//		System.out.println(m.increase(0, 2, 3));
//		System.out.println(m.increase(0, 2, 4));
//		System.out.println(m.increase(0, 2, 5));
//		System.out.println(m.increase(0, 1, 6));
//		System.out.println("== delete ==");
//		System.out.println(m.removeByWellIdx(8));
//		System.out.println(m.removeByWellIdx(2));
//		System.out.println("== output ==");
//		System.out.println(m.getInsertedItemByType(0));
		// reload test
		List<SelectedItem> list = new ArrayList<SelectedItem>();
		list.add(new SelectedItem(0, 20, 3));
		list.add(new SelectedItem(3, 22, 1));
		list.add(new SelectedItem(0, 24, 1));
		list.add(new SelectedItem(3, 28, 3));
		list.add(new SelectedItem(5, 30, 1));
		
		m.reloadSelectedItem(list);
		System.out.println("== output ==");
		System.out.println(m.getInsertedItemByType(0));
		System.out.println(m.getInsertedItemByType(3));
		System.out.println(m.getInsertedItemByType(5));
	}
}
