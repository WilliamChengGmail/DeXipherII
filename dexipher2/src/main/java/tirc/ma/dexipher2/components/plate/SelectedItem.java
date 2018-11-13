package tirc.ma.dexipher2.components.plate;

public class SelectedItem {
	public int wellIdx;
	public int sequenceIdx;
	public int type;
	
	/**
	 * @param type 哪一種type
	 * @param wellIdx 在well的哪一個位置
	 * @param sequenceIdx ui顯示時的序列數字
	 */
	public SelectedItem(int type, int wellIdx, int sequenceIdx ){
		this.type = type;
		this.wellIdx = wellIdx;
		this.sequenceIdx = sequenceIdx;
	}
	
	public String toString(){
		return "(type:" + type + ", wellIdx:" + wellIdx + ", sequenceIdx:"+sequenceIdx+")";
	}
}
