package tirc.ma.dexipher2.views.analyze;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import com.sun.media.jfxmedia.logging.Logger;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.components.plate.WellTypeDesc;
import tirc.ma.dexipher2.tools.AssayConvUtil;
import tirc.ma.dexipher_model.ERecognitionVersion;
import tirc.ma.dexipher_model.KitEnc;
import tirc.ma.dexipher_model.KitEncCandidate;
import tirc.ma.reader.Plate96Info;

public class KitEncChoiceItem {
	private StringProperty name = new SimpleStringProperty();
	private StringProperty wells = new SimpleStringProperty();
	private IntegerProperty index = new SimpleIntegerProperty(-1);
	private StringProperty version = new SimpleStringProperty();  //#364 - v6/v7 coexistence

	private List<String> options = new ArrayList<>();	
	private List<KitEnc> kitEncList = new ArrayList<>();
	
	private StringProperty lotNumber = new SimpleStringProperty();
	
	private String id;
	
	//for sort
	private WellTypeDesc wellTypeDesc;
	private int sn; 
	
	public StringProperty nameProperty() {
		return name;
	}
	
	public StringProperty wellsProperty() {
		return wells;
	}
	
	public IntegerProperty indexProperty() {
		return index;
	}
	//#364 - v6/v7 coexistence
	public StringProperty versionProperty() {
		return version;
	}
	public List<String> getOptions() {
		return options;
	}

	public void setOptions(List<String> options) {
		this.options = options;
	}

	public KitEnc getKitEncList(int idx) {
		return kitEncList.get(idx);
	}

	public List<KitEnc> getKitEncList() {
		return kitEncList;
	}

	public void load(KitEncCandidate data) {
		//ServerManager server = UICoordinator.getInstance().getServerManager();
		
		id = data.getId();
		
		int wellType = AssayConvUtil.EAssayWellTypetransfer(data.getWellType());
		
		this.wellTypeDesc = WellTypeDesc.findByType(wellType);
		this.sn = data.getWellSN();
		
		String prefix = wellTypeDesc.prefix();
		
		//#417 - [CR20190417-1.6.1] 置換 Sample 列欄位改為Specimen ID列欄位，Sample Type欄位顯示Specimen ID資訊,其餘保留原type name
		if (WellTypeDesc.SAMPLE_WELL == wellTypeDesc) {
			name.set(data.getSpecimenId());
		} else {
			String sampleName = String.format("%s%d", prefix, sn);		
			name.set(sampleName);
		}
		
		kitEncList = data.getKitEncList();
		options.clear();
		
		//根據順序，加入至清單中
		if ("UNKNOWN".equalsIgnoreCase(this.id)) {
			this.options.add(I18N.get("kit_confirm.unknown"));
		} else if ("ERROR".equalsIgnoreCase(this.id)) {
			this.options.add(I18N.get("kit_confirm.error"));  //#389: [CR20190104-8#5] Analyze Workspace畫面-MD type Assay， Submit規則改變
		} else if (null==kitEncList || kitEncList.isEmpty()) {
			this.options.add(I18N.get("kit_confirm.unknown"));
		} else {
			kitEncList.forEach(enc->{
				//#418 - [CR20190417-1.6.2] 移除 Version列欄位
				//String piCode = server.bead2PiCode(enc.getKitId(), data.getVersion());				
				//this.options.add(String.format("%s(%s-%s)",
				//		enc.getKitName(), 
				//		piCode,
				//		enc.getLotNumber()));
				
				//#514 - [CR20190417-1.6.4] Kit – Lot Number 拆為二個欄位，分別為Kit Name欄位 和lot number欄位
				this.options.add(checkDupName(enc.getKitName(), this.options));
			});
			//#594 - KitConfirm畫面，在非多選kit的well，沒有顯示lot number
			if (1==kitEncList.size()) {
				KitEnc enc = kitEncList.get(0);
				this.lotNumber.set(enc.getLotNumber());
			}
		}
		
		
		List<String> wellList = data.getWellIdxSet().stream().sorted()
		.map(idx->Plate96Info.Index2Name(idx))
		.collect(Collectors.toList());
		
		wells.set(String.join(",", wellList));
		
		 //#364 - v6/v7 coexistence
		if (null==data.getVersion() || ERecognitionVersion.V7 != data.getVersion()) {
			version.set(AssayConvUtil.getMicroDiscVersion(ERecognitionVersion.V6)); //#380: [CR20190104-7#2] DexipherII 程式出現V7字樣改為V8，V6字樣改為V5
		} else {
			version.set(AssayConvUtil.getMicroDiscVersion(ERecognitionVersion.V7)); //#380: [CR20190104-7#2] DexipherII 程式出現V7字樣改為V8，V6字樣改為V5
		}
	}
	
	public String toString() {
		StringBuilder sb = new StringBuilder();
		//sb.append("id:"+this.getId()+"\n");
		sb.append("name:"+this.name.get()+"\n");
		//sb.append("lotNumbers:"+String.join(",", this.lotNumbers)+"\n");  
		sb.append("lotNumber idx:"+this.index.get()+"\n");
		sb.append("wells:"+wells.get()+"\n");
		return sb.toString();		
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}
	
	public StringProperty lotNumberProperty() {
		return lotNumber;
	}
	
	//避免名稱相同
	private String checkDupName(String origName, List<String> list) {
		String retName = origName;
		int idx = 1;
		while(list.contains(retName)) {
			retName = String.format("%s~%d", origName, idx);
			idx++;
		}		
		return retName;		
	}

	public static int compare(KitEncChoiceItem item1, KitEncChoiceItem item2) {
		
		final ArrayList<WellTypeDesc> WELL_TYPE_ORDER_DEF = new ArrayList<>(Arrays.asList(new WellTypeDesc[] {
				WellTypeDesc.SAMPLE_WELL, 
				WellTypeDesc.POSTIVE_CONTROL_WELL,
				WellTypeDesc.NEGATIVE_CONTROL_WELL,
				WellTypeDesc.STANDARD_WELL,
				WellTypeDesc.CONTROL_WELL}));
		
		//WellTypeDesc w1 = item1.wellTypeDesc;
		//WellTypeDesc w2 = item2.wellTypeDesc;
				
		int type1 = WELL_TYPE_ORDER_DEF.indexOf(item1.wellTypeDesc);
		int type2 = WELL_TYPE_ORDER_DEF.indexOf(item2.wellTypeDesc);
		int sn1 = item1.sn;
		int sn2 = item2.sn;

		
		if (type1 != type2) {
			return (type1-type2); 
		} else {		
			return (sn1-sn2);
		}
		
	}
	
}
