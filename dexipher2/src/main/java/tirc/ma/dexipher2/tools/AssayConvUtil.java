package tirc.ma.dexipher2.tools;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import io.reactivex.Observable;

import java.util.Optional;
import java.util.Set;

import tirc.ma.dexipher2.components.plate.SelectedItem;
import tirc.ma.dexipher2.components.plate.WellTypeDesc;
import tirc.ma.dexipher2.views.UICoordinator.WorkspaceID;
import tirc.ma.dexipher2.views.panel.PanelInfo;
import tirc.ma.dexipher2.views.panel.PanelRecord;
import tirc.ma.dexipher_model.AssaySample;
import tirc.ma.dexipher_model.AssayWell;
import tirc.ma.dexipher_model.Bead;
import tirc.ma.dexipher_model.EAnalyzerType;
import tirc.ma.dexipher_model.EAssayWellType;
import tirc.ma.dexipher_model.EBeadType;
import tirc.ma.dexipher_model.ECreateType;
import tirc.ma.dexipher_model.EPanelStatus;
import tirc.ma.dexipher_model.EProtocolType;
import tirc.ma.dexipher_model.ERecognitionVersion;
import tirc.ma.dexipher_model.Panel;
import tirc.ma.dexipher_model.PanelBead;
import tirc.ma.reader.FramePattern;
import tirc.tool.rdbasst.ObjectConverter;

public class AssayConvUtil {
	
	//#416: CR2-7 新增 Formula功能
	public static String FORMULA_RESULT_POS = "Positive";
	public static String FORMULA_RESULT_NEG = "Negative";
	public static String FORMULA_RESULT_DELIMITER = ":";
	
	private static Map<EAnalyzerType, String> assayTypeMapping = new LinkedHashMap<>();
	static {
		assayTypeMapping.put(EAnalyzerType.RAW_ASSAY , "Raw Data");
		//#380: [CR20190104-7#2] DexipherII 程式出現V7字樣改為V8，V6字樣改為V5
		assayTypeMapping.put(EAnalyzerType.RAW_ASSAY_MIX , "Raw Data(V5/V8)");  //#364 - v6/v7 coexistence 
		assayTypeMapping.put(EAnalyzerType.QUALITATIVE_KIT , "Qualitative Kit");
		assayTypeMapping.put(EAnalyzerType.QUANTITATIVE_KIT , "Quantitative Kit");
		assayTypeMapping.put(EAnalyzerType.QUALITATIVE_PROTOCOL , "Qualitative Protocol");
		assayTypeMapping.put(EAnalyzerType.QUANTITATIVE_PROTOCOL , "Quantitative Protocol");
		//#520 - [CR20190417-4.2.1] Apply Protocol時，Layout可重新分配, 各assay的assay samples資料獨立			
		assayTypeMapping.put(EAnalyzerType.LAYOUT_KIT , "Kit Metadata");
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
	
	//#520 - [CR20190417-4.2.1] Apply Protocol時，Layout可重新分配, 各assay的assay samples資料獨立
	/**
	 * 根據sample的well組成，從sampleIndexedMap中，合併各well的sample資料後，塞回sample中
	 * @param sample
	 * @param sampleIndexedMap key為well的index，value為sample資料
	 */
	public static void fillContent(AssaySample sample, HashMap<Integer, AssaySample> sampleIndexedMap) {
		List<AssaySample> choosedSamples = new ArrayList<>();
		List<AssayWell> wells = sample.getAssayWells();
		for (int i=0; i<wells.size(); i++) {
			int idx = wells.get(i).getWellIdx();
			AssaySample s = sampleIndexedMap.get(idx);
			choosedSamples.add(s);
		}
		
		String[] specimenIdValues = new String[choosedSamples.size()];
		String[] sampleDescValues = new String[choosedSamples.size()];
		String[] patientNameValues = new String[choosedSamples.size()];
		String[] patientDOBValues = new String[choosedSamples.size()];
		String[] cancerTypeValues = new String[choosedSamples.size()];
		
		for (int i=0; i<choosedSamples.size(); i++) {
			AssaySample s = choosedSamples.get(i);
			specimenIdValues[i] = s.getSpecimenId();
			sampleDescValues[i] = s.getSampleDesc();
			patientNameValues[i] = s.getPatientName();
			patientDOBValues[i] = s.getPatientDOB();
			cancerTypeValues[i] = s.getCancerType();			
		}
		
		sample.setSpecimenId(mergeText(specimenIdValues));
		sample.setSampleDesc(mergeText(sampleDescValues));
		sample.setPatientName(mergeText(patientNameValues));
		try {
			String szDate = mergeText(patientDOBValues);
			LocalDate.parse(szDate);
			sample.setPatientDOB(mergeText(szDate));
		} catch (Exception ex) {
			
		}
		sample.setCancerType(mergeText(cancerTypeValues));
		
	}
	
	public static String mergeText(String ...str) {
		List<String> list = new ArrayList<>();
		
		for (int i=0; i<str.length; i++) {
			String tmp = str[i];
			if (null==tmp) continue;
			tmp = tmp.trim();
			if (tmp.isEmpty()) continue;			
			if (list.contains(tmp)) continue;
			list.add(tmp);
		}
		
		return String.join(",", list);		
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
	
	public static WorkspaceID getWorkspaceId(ECreateType createType) {
		switch (createType) {
		case MD_QUALITATIVE:
			return WorkspaceID.MD_QUALITATIVE;
		case MD_QUANTITATIVE:
			return WorkspaceID.MD_QUANTITATIVE;
		case RUO_QUALITATIVE:
			return WorkspaceID.RUO_QUALITATIVE;
		case RUO_QUANTITATIVE:
			return WorkspaceID.RUO_QUANTITATIVE;
		default:
			return WorkspaceID.QUICK_READ;
		}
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
		//#551 - 所有時區統一美式顯示:”月/日/年,時間
		record.createdTimeProperty().set(ObjectConverter.convert(Info.getCreatedTS(), LocalDateTime.class));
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
	public static Map<ERecognitionVersion, List<Bead>> groupBeadByVersion(List<Bead> result, ERecognitionVersion wellVersion) {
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
	
    /**
     * 根據指定條件，過濾beads （不考慮bead code)
     * <br>
     * 過濾順序:
     * 1. 超過指定距離的bead，視為無效
     * 2. 過濾距離後，個數必需大於有效數目
     * 
     * @param beads 需檢查的bead  
     * @param distance 有效距離
     * @param validCount 有效數目
     * @param wellVersion well標註的辨識版本
     * @return
     */
    public static Map<ERecognitionVersion, List<Bead>> filterBeads(FramePattern framePattern, List<Bead> beads, int distance,  int validCount, ERecognitionVersion wellVersion) { 
    	
		List<Bead> result = new ArrayList<>();
		
		beads.stream()
		//check distance
		.filter(bead->{ 
			if (distance<0) return true;  //ignore distance condition
			int beadDistance = BeadConvUtil.getDistance(framePattern, bead);
			if (beadDistance<=distance) return true; 
			return false;
		})
		.forEach(result::add);
    	
		//#364 - v6/v7 coexistence
		//V6,V7 混合時，同一個beadcode可能對應到不同版本的bead，應分別處理
		Map<ERecognitionVersion, List<Bead>> versionMap = groupBeadByVersion(result, wellVersion);
		
		//移除個數不足的bead
		versionMap.entrySet().removeIf(entry->{
			List<Bead> list = entry.getValue();
			if (list.size() < validCount) return true;
			else return false;
		});

		return versionMap;
    }
    /**
     * well中的每一組相同編號的beads，根據過濾條件，排除不合條件的bead，若版本不同，根據版本分組
     * @param framePattern
     * @param well
     * @param distance
     * @param validCount
     * @return 
     */
    public static List<BeadFilterResult> filterWellBeads(AssayWell well, FramePattern framePattern, int distance, int validCount) {
    	 List<BeadFilterResult> result = new ArrayList<>();
    	
    	if (null==well.getBeads()) return result;
    	
    	well.getBeads().forEach((code, beads)->{
    		if (null==well.getBeads()) return;    		
    		Map<ERecognitionVersion, List<Bead>> map = filterBeads(framePattern, beads, distance, validCount, well.getVersion());
    		
    		for (ERecognitionVersion key: map.keySet()) {
    			BeadFilterResult item = new BeadFilterResult(well, code, key, map.get(key));
    			result.add(item);
    		}    		
    	});    	
    	return result;   
    }
    
    public static class BeadFilterResult {
    	private AssayWell well;
    	private String code;
    	private ERecognitionVersion version;
    	private List<Bead> data;
    	    	
		public BeadFilterResult(AssayWell well, String code, ERecognitionVersion version, List<Bead> data) {
			super();
			this.well = well;
			this.code = code;
			this.version = version;
			this.data = data;
		}
		public String getCode() {
			return code;
		}
		public void setCode(String code) {
			this.code = code;
		}
		public ERecognitionVersion getVersion() {
			return version;
		}
		public void setVersion(ERecognitionVersion version) {
			this.version = version;
		}
		public List<Bead> getData() {
			return data;
		}
		public void setData(List<Bead> data) {
			this.data = data;
		}
		public AssayWell getWell() {
			return well;
		}
		public void setWell(AssayWell well) {
			this.well = well;
		}     	
    }
    
    //#597 - CR20200206 - 修改定性畫面，NC/PC必需配對
    public static boolean isLegalQualityAssay(List<AssaySample> samples) {
	
    	int pcCount = 0;
    	int ncCount = 0;
    	// 切換 取消PC/NC檢查  for Sars-Cov2  Kit 取消PC/NC  - 2020/10/05
		return true;
		/*/  
		//保持檢查
		for (int i=0; i<samples.size(); i++) {
			AssaySample sample = samples.get(i);
			EAssayWellType type = sample.getWellType();
			switch (type) {
			case NEG_CTRL:
				ncCount++;
				break;
			case POS_CTRL:
				pcCount++;
				break;
			}
		}
		
		if ((0==pcCount)||(0==ncCount)) {
			return false;
		}
    	return (pcCount==ncCount);
		/**/
    }
}
