package tirc.ma.dexipher2.views.analyze;

import java.util.ArrayList;
import java.util.List;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.ServerManager;
import tirc.ma.dexipher2.components.plate.WellTypeDesc;
import tirc.ma.dexipher2.tools.AssayConvUtil;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher_model.ERecognitionVersion;
import tirc.ma.dexipher_model.KitEnc;
import tirc.ma.dexipher_model.KitEncCandidate;
import tirc.ma.reader.Plate96Info;

public class KitEncChoiceItem {
	private StringProperty name = new SimpleStringProperty();
	private StringProperty wells = new SimpleStringProperty();
	private IntegerProperty index = new SimpleIntegerProperty(0);
	private StringProperty version = new SimpleStringProperty();  //#364 - v6/v7 coexistence

	private List<String> options = new ArrayList<>();	
	private List<KitEnc> kitEncList = new ArrayList<>();
	
	private String id;
	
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
		ServerManager server = UICoordinator.getInstance().getServerManager();
		
		id = data.getId();
		
		int wellType = AssayConvUtil.EAssayWellTypetransfer(data.getWellType());
		WellTypeDesc wellTypeDesc = WellTypeDesc.findByType(wellType);
		String prefix = wellTypeDesc.prefix();
		int sn = data.getWellSN();		

		String sampleName = String.format("%s%d", prefix, sn);		
		name.set(sampleName);
		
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
				String piCode = server.bead2PiCode(enc.getKitId(), data.getVersion());				
				this.options.add(String.format("%s(%s-%s)",
						enc.getKitName(), 
						piCode,
						enc.getLotNumber()));
			});
		}
		
		StringBuilder sb = new StringBuilder();		
		data.getWellIdxSet().forEach(idx->{
			if (!sb.toString().isEmpty()) {
				sb.append(",");
			}
			sb.append(Plate96Info.Index2Name(idx));
		});
		wells.set(sb.toString());
		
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
		//sb.append("lotNumbers:"+String.join(",", this.lotNumbers)+"\n");  //TODO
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
}
