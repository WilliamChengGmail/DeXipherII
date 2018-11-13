package tirc.ma.dexipher2.tools;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map.Entry;

import tirc.ma.dexipher2.components.plate.SelectedItem;
import tirc.ma.dexipher2.components.plate.WellTypeDesc;
import tirc.ma.dexipher2.views.panel.PanelInfo;
import tirc.ma.dexipher2.views.panel.PanelRecord;
import tirc.ma.dexipher_model.AssaySample;
import tirc.ma.dexipher_model.AssayWell;
import tirc.ma.dexipher_model.EAnalyzerType;
import tirc.ma.dexipher_model.EAssayWellType;
import tirc.ma.dexipher_model.EBeadType;
import tirc.ma.dexipher_model.EPanelStatus;
import tirc.ma.dexipher_model.EProtocolType;
import tirc.ma.dexipher_model.Panel;
import tirc.ma.dexipher_model.PanelBead;

public class AssayConvUtil {
	
	public static String[] Assay_type = new String[] {"Raw Data",
    		"Qualitative Kit", "Quantitative Kit", "Qualitative Protocol", "Quantitative Protocol"};
	
	public static String[] Panel_BeadType = new String[] {"Analyte", "Control", "Blank"};
	
	public static String[] Protocol_Type = new String[] {"Qualitative", "Quantitative"};
	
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
		
		//
		/**
		Dictionary<String, List<Integer>> dict = new Hashtable<String, List<Integer>>();
		for(int i = 0;i<selectedList.length;i++) {
			if(selectedList[i]!=null) {
				String map_idx = new String(String.valueOf(selectedList[i].sequenceIdx) + String.valueOf(selectedList[i].type));
				System.out.println("$$$"+map_idx);
				if(dict.get(map_idx)==null) {
					List<Integer> tmp = new ArrayList<Integer>();
					tmp.add(selectedList[i].wellIdx);
					dict.put(map_idx, tmp);
				}
				else {
					dict.get(map_idx).add(selectedList[i].wellIdx);
				}
			}
		}
				
		for(int type_idx=0;type_idx<7;type_idx++) {											// well type from WellTypeDesc (normal 1~6)
			for(int sn_idx=1;sn_idx<=Plate96Info.TOTAL_NUM;sn_idx++) {						// sequence number (1 ~ 96(max))
				String map_idx = new String(String.valueOf(sn_idx) + String.valueOf(type_idx));
				System.out.println("###"+map_idx);
				if(dict.get(map_idx)!=null) {
					AssaySample sample = new AssaySample();
					sample.setWellType(WellTypetransfer(type_idx));
					sample.setWellSN(sn_idx);
					for(int well : dict.get(map_idx)) {
						sample.addAssayWells(well);
					}
					sampleList.add(sample);
				}
			}
		}
		
		*/
		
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
	
	
	public static EAnalyzerType AssayTypetransfer(String type) {
		if(type==Assay_type[0]) {
			return EAnalyzerType.RAW_ASSAY;
		}
		else if(type==Assay_type[1]) {
			return EAnalyzerType.QUALITATIVE_KIT;
		}
		else if(type==Assay_type[2]) {
			return EAnalyzerType.QUANTITATIVE_KIT;
		}
		else if(type==Assay_type[3]) {
			return EAnalyzerType.QUALITATIVE_PROTOCOL;
		}
		else if(type==Assay_type[4]) {
			return EAnalyzerType.QUANTITATIVE_PROTOCOL;
		}
		else {
			return null;
		}
	}

	
	public static String EAnalyzerTypetransfer(EAnalyzerType type) {
		if(type==EAnalyzerType.RAW_ASSAY)
			return Assay_type[0];
		else if(type==EAnalyzerType.QUALITATIVE_KIT)
			return Assay_type[1];
		else if(type==EAnalyzerType.QUANTITATIVE_KIT)
			return Assay_type[2];
		else if(type==EAnalyzerType.QUALITATIVE_PROTOCOL)
			return Assay_type[3];
		else if(type==EAnalyzerType.QUANTITATIVE_PROTOCOL)
			return Assay_type[4];
		else 
			return null;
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
			//new_info.setCode(server.bead2PiCode(item.getBeadCode()));
			new_info.setCode(item.getMaskId());
			new_info.setType(EBeadTypeTransferString(item.getBeadType()));
			new_info.setTypeCode(item.getBeadType());
			new_info.setDescription(item.getBeadDesc());
			record.insertInfo(new_info);
		}
 	}
	
	public static String EBeadTypeTransferString(EBeadType type) {
		if(type==EBeadType.ANALYTE)
			return Panel_BeadType[0];
		else if(type==EBeadType.CONTROL)
			return Panel_BeadType[1];
		else if(type==EBeadType.BLANK)
			return Panel_BeadType[2];
		else
			return null;
	}
	
	public static String EProtocolTypeTranserferString(EProtocolType type) {
		if(type==EProtocolType.QUALITATIVE)
			return Protocol_Type[0];
		else if(type==EProtocolType.QUANTITATIVE)
			return Protocol_Type[1];
		else
			return null;
	}
}
