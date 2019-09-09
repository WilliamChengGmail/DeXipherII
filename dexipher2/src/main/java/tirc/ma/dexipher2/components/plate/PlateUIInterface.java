package tirc.ma.dexipher2.components.plate;

import java.util.List;

import javafx.scene.image.Image;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;

public interface PlateUIInterface {
	
	/** UI初始化，回傳最底層ui
	 * @return
	 */
	public AnchorPane initUI();
	
	/**設定well底圖資訊
	 * @param idx
	 * @param img 底圖
	 * @param Text 文字
	 * @param enableInsert 是否可以放東西
	 */
	void setBackgroundIcon(int idx, Image img, String Text, boolean enableInsert);
	
	/** 設定變淡的程度
	 * @param idx
	 * @param percent 0.0~1.0, 1.0 代表最淡
	 */
	void setBackgroundOpacity(int idx, double percent);
	
	/** 設定背景圖指定顏色的邊框
	 * @param idx
	 * @param color
	 */
	void setBackgroundBorderColor(int idx, Color color);
	
	/** 設定well前景圖
	 * @param type 哪一種type的idx
	 * @param typeInfo
	 */
	void setTypeInfo(int type, PlateUITypeInfo typeInfo);
	
	/** 設定動畫內容
	 * @param idx
	 * @param durationMillis
	 * @param img
	 */
	void setupAnimation(int durationMillis, Image img);
	
	/**
	 *  設定完動畫進行打包
	 */
	void buildAnimation();
	
	/** 開始進行動畫於某一well
	 * @param wellIdx
	 */
	void startAnimation(int wellIdx);
	
	/**
	 * 停止動畫
	 */
	void stopAnimation();
	
	/** 設定選擇時idx重覆的次數
	 * @param number
	 */
	void setSelectionRepeatNumber(int number);
	
	/** 設定目前的選擇加入哪種類型
	 * @param type type 哪一種type的idx
	 */
	void setInsertType(int type);
	
	/** 依照type取得目前的選擇
	 * @param type
	 * @return
	 */
	public List<SelectedItem> getInsertedItemByType(int type);
	
	/** 取得目前的選擇依照well的排列，若某well上為空則以null值表示
	 * @return
	 */
	public SelectedItem[] getInsertedItemByWellSequence();
	
	/** 取得目前的擇選依照wellIdx
	 * @param wellIdx
	 * @return
	 */
	public SelectedItem getInsertedItemByWellIdx(int wellIdx);
	
	/** 設定是多選還是單選
	 * @param mode 單選或多選
	 */
	void setSelectionMode(SelectionMode mode);
	
	/** 輸入insert時是橫的先還是直的先
	 * @param dir 橫的或直的
	 */
	void setInsertDirection(InsertDirection dir);
	
	
	/** 刪除目前選擇的well
	 * @return
	 */
	boolean deleteCurrSelection();
	
	/** 刪除目前選擇的well，外加選擇內同樣id的item
	 * @return
	 */
	boolean deleteCurrSelectionPlusSameID();
	
	/** 移除所有已插入的well
	 * @return
	 */
	public boolean deleteAll();
	
	/** 移除位於指定的wellIdx上的已插入well
	 * @param wellIdx
	 * @return
	 */
	public boolean deleteByWellIdx(int wellIdx);
	
	/** 加入well的內容並自動縮放字型
	 * @param wellIdx 加入在哪個well裡
	 * @param insertType 加入的類型
	 */
	public boolean insertAndBindSize(int wellIdx, int insertType);
	
	/** 設定事件監聽
	 * @param listener
	 */
	public void setEventListener(PlateUIEventListener listener);	
	
	/** 依照idx增加選擇
	 * @param idx
	 */
	public void addSelection(int idx);
	
	/**
	 * 取消目前的選擇
	 */
	public void cancelSelection();
	
	public void reloadSelectedItem(List<SelectedItem> list);

	void setTypeLimit(int type, int limit);

	void cancelTypeLimit(int type);
	
	
	/** Ryan專屬功能
	 * @param wellIdx
	 * @param image
	 */
	public void setSuperFront(int wellIdx, Image image);
	
	/** Ryan專屬功能
	 * @param wellIdx
	 */
	public void removeSuperFront(int wellIdx);
	
	/** Ryan專屬功能
	 * @param wellIdx
	 * @param image
	 */
	public void changeFrontViewImage(int wellIdx, Image image);
}
