package tirc.ma.dexipher2.views.analyze;

import java.util.List;

import tirc.ma.dexipher2.components.plate.SelectedItem;
import tirc.ma.dexipher_model.Assay;

public class AnalyzeViewData {
	public enum EAnalyzeViewDataType {
		PREPARE_ASSAY_DATA,
		PREPARE_CALIB, 
		PREPARE_A1_HOME
	}
	
	private EAnalyzeViewDataType type; 
	
	private Assay assay;
	private List<SelectedItem> plateSelectedItems;
	private boolean writable = true;
	
	public AnalyzeViewData(EAnalyzeViewDataType type) {
		this.type = type;
	}
	
	public AnalyzeViewData(EAnalyzeViewDataType type, Assay assay, List<SelectedItem> items, boolean writable) {
		this.type = type;
		this.assay = assay;
		this.plateSelectedItems = items;
		this.writable = writable;
	}
	
	public AnalyzeViewData(EAnalyzeViewDataType type, Assay assay, List<SelectedItem> items) {
		this.type = type;
		this.assay = assay;
		this.plateSelectedItems = items;
		this.writable = true;
	}
	
	public EAnalyzeViewDataType getType() {
		return type;
	}

	public Assay getAssay() {
		return assay;
	}

	public void setAssay(Assay assay) {
		this.assay = assay;
	}

	public List<SelectedItem> getPlateSelectedItems() {
		return plateSelectedItems;
	}

	public void setPlateSelectedItems(List<SelectedItem> plateSelectedItems) {
		this.plateSelectedItems = plateSelectedItems;
	}

	public boolean isWritable() {
		return writable;
	}

	public void setWritable(boolean writable) {
		this.writable = writable;
	}	
	
}
