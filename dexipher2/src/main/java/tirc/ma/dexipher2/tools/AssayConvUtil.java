package tirc.ma.dexipher2.tools;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;

import tirc.ma.dexipher2.components.plate.SelectedItem;
import tirc.ma.dexipher2.components.plate.WellTypeDesc;
import tirc.ma.dexipher2.views.panel.PanelInfo;
import tirc.ma.dexipher2.views.panel.PanelRecord;
import tirc.ma.dexipher_model.AssaySample;
import tirc.ma.dexipher_model.AssayWell;
import tirc.ma.dexipher_model.Bead;
import tirc.ma.dexipher_model.EAnalyzerType;
import tirc.ma.dexipher_model.EAssayWellType;
import tirc.ma.dexipher_model.EBeadType;
import tirc.ma.dexipher_model.EPanelStatus;
import tirc.ma.dexipher_model.EProtocolType;
import tirc.ma.dexipher_model.ERecognitionVersion;
import tirc.ma.dexipher_model.Panel;
import tirc.ma.dexipher_model.PanelBead;

public class AssayConvUtil {
	
	private static Map<EAnalyzerType, String> assayTypeMapping = new LinkedHashMap<>();
	static {
		assayTypeMapping.put(EAnalyzerType.RAW_ASSAY , "Raw Data");
		//#380: [CR20190104-7#2] DexipherII 程式出現V7字樣改為V8，V6字樣改為V5
		assayTypeMapping.put(EAnalyzerType.RAW_ASSAY_MIX , "Raw Data(V5/V8)");  //#364 - v6/v7 coexistence 
		assayTypeMapping.put(EAnalyzerType.QUALITATIVE_KIT , "Qualitative Kit");
		assayTypeMapping.put(EAnalyzerType.QUANTITATIVE_KIT , "Quantitative Kit");
		assayTypeMapping.put(EAnalyzerType.QUALITATIVE_PROTOCOL , "Qualitative Protocol");
		assayTypeMapping.put(EAnalyzerType.QUANTITATIVE_PROTOCOL , "Quantitative Protocol");
	}

	private static Map<EBeadType, String> panelBeadTypeMapping = new LinkedHashMap<>();
	static {
		panelBeadTypeMapping.put(EBeadType.ANALYTE, "Analyte");
		panelBeadTypeMapping.put(EBeadType.CONTROL, "Control");
		panelBeadTypeMapping.put(EBeadType.BLANK, "Blank");
	}

	private static Map<EProtocolType, String> protocolTypeMapping = new LinkedHashMap<>();
	static {
		protocolTypeMapping.put(EProtocolType.QUALITATIVE, "Qualitative");
		protocolTypeMapping.put(EProtocolType.QUANTITATIVE, "Quantitative");
	}
	
	// Assay Transfer
	public static List<AssaySample> selectedItem2AssaySample(SelectedItem[] selectedList) {
		
		List<AssaySample> sampleList = new ArrayList<>();
		
		HashMap<String, List<Integer>> dict = new HashMap<String, List<Integer>>();
		
		//整理多重覆
		for(int i = 0;i<selectedList.length;i++) {
			if(selectedList[i]!=null) {
				String map_idx = String.join(",", String.valueOf(selectedList[i].sequenceIdx), String.valueOf(selectedList[i].type));
				if(null==dict.get(map_idx)) {
					List<Integer> tmp = new ArrayList<Integer>();
					tmp.add(selectedList[i].wellIdx);
					dict.put(map_idx, tmp);
				} else {
					dict.get(map_idx).add(selectedList[i].wellIdx);
				}
			}
		}
		
		for (Entry<String, List<Integer>> item: dict.entrySet()) {
			String[] keys = item.getKey().split(",");
			List<Integer> wellList = item.getValue();
			String sn_idx = keys[0];
			String type = keys[1];
			
			AssaySample sample = new AssaySample();
			sample.setWellType(WellTypetransfer(Integer.valueOf(type)));
			sample.setWellSN(Integer.valueOf(sn_idx));
			for(int well : wellList) {
				sample.addAssayWells(well);
			}
			sampleList.add(sample);
		}
		
		return sampleList;
		
	}
	
	public static List<SelectedItem> assaySample2SelectedItem(List<AssaySample> sampleList) {
		
		List<SelectedItem> selectedList = new ArrayList<>();
		
		for(int i = 0;i<sampleList.size();i++) {
			for(AssayWell well : sampleList.get(i).getAssayWells()) {
				SelectedItem item = new SelectedItem(
						EAssayWellTypetransfer(sampleList.get(i).getWellType()),
						well.getWellIdx(),
						sampleList.get(i).getWellSN());				
				selectedList.add(item);
			}
		}
		
		return selectedList;
	}
	
	public static int EAssayWellTypetransfer(EAssayWellType type) {
		int well_type = 0;
		
		if(type==EAssayWellType.SAMPLE) {
			well_type = WellTypeDesc.SAMPLE_WELL.type();
		}
		else if(type==EAssayWellType.CONTROL) {
			well_type = WellTypeDesc.CONTROL_WELL.type();
		}
		else if(type==EAssayWellType.STANDARD) {
			well_type = WellTypeDesc.STANDARD_WELL.type();
		}
		else if(type==EAssayWellType.POS_CTRL) {
			well_type = WellTypeDesc.POSTIVE_CONTROL_WELL.type();
		}
		else if(type==EAssayWellType.NEG_CTRL) {
			well_type = WellTypeDesc.NEGATIVE_CONTROL_WELL.type();
		}
		else if(type==EAssayWellType.RAW) {
			well_type = WellTypeDesc.RAW_WELL.type();
		}
		
		return well_type;
	}
	
	public static EAssayWellType WellTypetransfer(int type) {
		EAssayWellType return_type = EAssayWellType.SAMPLE;
		
		if(type==WellTypeDesc.SAMPLE_WELL.type()) {
			return_type = EAssayWellType.SAMPLE;
		}
		else if(type==WellTypeDesc.CONTROL_WELL.type()) {
			return_type = EAssayWellType.CONTROL;
		}
		else if(type==WellTypeDesc.STANDARD_WELL.type()) {
			return_type = EAssayWellType.STANDARD;
		}
		else if(type==WellTypeDesc.POSTIVE_CONTROL_WELL.type()) {
			return_type = EAssayWellType.POS_CTRL;
		}
		else if(type==WellTypeDesc.NEGATIVE_CONTROL_WELL.type()) {
			return_type = EAssayWellType.NEG_CTRL;
		}
		else if(type==WellTypeDesc.RAW_WELL.type()) {
			return_type = EAssayWellType.RAW;
		}
		
		return return_type;
	}
	
	
	public static EAnalyzerType getAnalyzerType(String type) {	
		if (null==type) return null;
		
		Optional<EAnalyzerType> optional = assayTypeMapping.entrySet().stream()
		.filter(entry->type.equals(entry.getValue()))
		.map(entry->entry.getKey())
		.findFirst();
		
		return optional.isPresent()?optional.get():null;
	}
	
	public static String getAnalyzerTypeName(EAnalyzerType type) {
		return assayTypeMapping.getOrDefault(type,"");
	}
	
	public static String[] getAnalyzerTypeNames() {
		return assayTypeMapping.values().stream().toArray(String[]::new);
	}
	
	public static void PanelTransferRecord(Panel Info, PanelRecord record) {
		record.setName(Info.getPanelName());
		record.setID(Info.getId());
		record.setCreateTime(Info.getCreatedTS());
		record.setDescription(Info.getPanelDesc());
		record.setStatus(Info.getStatus());
		record.setStatusInfo((Info.getStatus()==EPanelStatus.READ_ONLY)?new String("Used"):new String(""));
		for(PanelBead item : Info.getPanelBeads()) {
			PanelInfo new_info = new PanelInfo();
			new_info.setCode(item.getMaskId());
			new_info.setType(getPanelBeadTypeName(item.getBeadType()));
			new_info.setTypeCode(item.getBeadType());
			new_info.setDescription(item.getBeadDesc());
			record.insertInfo(new_info);
		}
 	}
	
	public static String getPanelBeadTypeName(EBeadType type) {
		return panelBeadTypeMapping.getOrDefault(type, "");
	}
	
	public static String getProtocolTypeName(EProtocolType type) {
		return protocolTypeMapping.getOrDefault(type, "");
	}
	
	//#364 - v6/v7 coexistence 
	//同一個beadcode可能代表不同版本的bead, 建立不同的key值區分
	public static String buildBeadVersionKey(String beadcode, ERecognitionVersion version) {
		return String.format("%s@@%s", beadcode, version.name());
	}
	//#364 - v6/v7 coexistence
	public static String[] splitBeadVersionKey(String key) {
		return key.split("@@");
	}
	
	//#364 - v6/v7 coexistence
	//根據bead版本分類
	public static Map<ERecognitionVersion, List<Bead>> categorizeBeadByVersion(List<Bead> result, ERecognitionVersion wellVersion) {
		Map<ERecognitionVersion, List<Bead>> retMap = new HashMap<>();
		List<Bead> list = null;
		for (Bead bead: result) {
			//若well有明確指定版本，先以well版本為主，若為MIXED則以bead自身版本為主
			switch(wellVersion)  {  
			case MIXED:
				ERecognitionVersion version = bead.getVersion();
				if (null==version) {
					version = ERecognitionVersion.V6;   //若此欄位為null，給予預設值v6
					bead.setVersion(version);
				}
				list = retMap.get(version);
				if (null==list) {
					list = new ArrayList<>();
					retMap.put(version, list);
				}
				list.add(bead);
				break;
			case V6:
			case V7:
				list = retMap.get(wellVersion);
				if (null==list) {
					list = new ArrayList<>();
					retMap.put(wellVersion, list);
				}
				bead.setVersion(wellVersion); //避免此欄位為null
				list.add(bead);
				break;
			default:
				break;  			
			}
		}
		return retMap;
	}
	
	//#380: [CR20190104-7#2] DexipherII 程式出現V7字樣改為V8，V6字樣改為V5
	public static String getMicroDiscVersion(ERecognitionVersion ver) {
		if (null==ver) return "";
		
		String ret = ver.name();
		switch (ver) {
		case V6:
			ret = "V5";
			break;
		case V7:
			ret = "V8";
			break;
		}
		return ret;
	}
}
