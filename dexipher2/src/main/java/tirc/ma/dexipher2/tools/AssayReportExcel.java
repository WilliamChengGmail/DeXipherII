package tirc.ma.dexipher2.tools;

import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javafx.collections.ObservableList;
import javafx.collections.transformation.SortedList;
import tirc.ma.dexipher2.ServerManager;
import tirc.ma.dexipher2.views.BeadDist;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher2.views.report.ReportTableItem;
import tirc.ma.dexipher_model.Assay;
import tirc.ma.dexipher_model.AssaySample;
import tirc.ma.dexipher_model.AssayWell;
import tirc.ma.dexipher_model.Bead;
import tirc.ma.dexipher_model.EAnalyzerType;
import tirc.ma.dexipher_model.ERecognitionVersion;
import tirc.ma.dexipher_model.RawAssay;
import tirc.ma.dexipher_model.ReportDataField;
import tirc.ma.dexipher_model.User;
import tirc.ma.reader.CalibrationParameter;
import tirc.ma.reader.Plate96Info;

public class AssayReportExcel {
	
	private static final Logger logger = LoggerFactory.getLogger(AssayReportExcel.class);
	
	private ServerManager server = UICoordinator.getInstance().getServerManager();

	ExcelProduce ExcelProc_Obj;
	
	private String WriteFile_Path = new String();
	
	private CellStyle ct;
	private CellStyle ct_err;
	private CellStyle ct_black;
	
	// raw report
	private int rawReport_StartIdx = 8;
	private int count_origin = 0;
	
	// Summary report
	private int well_num 		= 0;
	private int sample_num 		= 0;
	private int posctrl_num 	= 0;
	private int negctrl_num 	= 0;
	private int control_num 	= 0;
	private int standard_num 	= 0;
	private int cell_idx 		= 2;
	private int item_count 		= 0;
	private List<String> piCodeList = new ArrayList<>();
	
	// Data
	private int radius;
	private ReportDataField ctrlDataField;
	
	private Assay assay = null;
	
	//#362 - scope setting for protocol 
	public AssayReportExcel(File file, int radius) {
		
		// initial the write path of result file
		WriteFile_Path = file.getPath();
		
		// initial
		ExcelProc_Obj = new ExcelProduce();
		
		User loginUser = server.getLoginUser();
		
		//#362 - scope setting for protocol 
		this.radius = radius;
		
		ctrlDataField = loginUser.getReportDataField();
		if(ctrlDataField==null) {
			ctrlDataField = new ReportDataField();
			ctrlDataField.setSampleDesc(true);
			ctrlDataField.setFrameID(true);
			ctrlDataField.setFrameSeq(true);
			ctrlDataField.setMfi_cv(true);
			ctrlDataField.setMfi_sd(true);
			ctrlDataField.setMicroDiscType(true);
			ctrlDataField.setMicroDiscDesc(true);
		}
	}
	
	//
	private void set_RawReportInfo(XSSFWorkbook book,  int sheetidx, String AssayName, String Time_create) {
		
		XSSFSheet sheet = book.getSheetAt(sheetidx);
		
		ExcelProc_Obj.setCellValueasStyle(sheet.getRow(2), 1, AssayName, ct);
		ExcelProc_Obj.setCellValueasStyle(sheet.getRow(2), 3, Time_create, ct);
		if (radius<0) {
			ExcelProc_Obj.setCellValueasStyle(sheet.getRow(6), 0, "Raw Data(21 Frames)", ct_black);			
		} else {
			ExcelProc_Obj.setCellValueasStyle(sheet.getRow(6), 0, "Raw Data(" + String.valueOf(radius) + "um)", ct_black);
		}
		// select the column appear
		int startIdx = 2;
		CellStyle cs_title = sheet.getRow(7).getCell(0).getCellStyle();

		//#364 - v6/v7 coexistence
		if(ctrlDataField.getScanType()) ExcelProc_Obj.setCellValueasStyle(sheet.getRow(7), startIdx++, "Scan Type", cs_title);
		if(ctrlDataField.getFrameID())	ExcelProc_Obj.setCellValueasStyle(sheet.getRow(7), startIdx++,"Frame ID", cs_title);
		if(ctrlDataField.getFrameSeq()) ExcelProc_Obj.setCellValueasStyle(sheet.getRow(7), startIdx++, "Frame Seq", cs_title);
		ExcelProc_Obj.setCellValueasStyle(sheet.getRow(7), startIdx++, "MFI", cs_title);
		while(true) {
			if(startIdx<5) {
				sheet.getRow(7).createCell(startIdx++);
			}
			else
				break;
		}
	}
	//#364 - v6/v7 coexistence
	private void add_RawReportDataRow(Workbook book, int sheetidx, int row_idx, String well, String picode, int frameid, int frameseq, int mfi, ERecognitionVersion version) {
		
		//
		Row new_row = book.getSheetAt(sheetidx).createRow(row_idx);
		
		//
		int colidx = 0;
		ExcelProc_Obj.setCellValueasStyle(new_row, colidx++, well, ct);
		ExcelProc_Obj.setCellValueasStyle(new_row, colidx++, picode, ct);
		//#364 - v6/v7 coexistence
		if(ctrlDataField.getScanType()) ExcelProc_Obj.setCellValueasStyle(new_row, colidx++, version.name(), ct);
		if(ctrlDataField.getFrameID())	ExcelProc_Obj.setCellValueasStyle(new_row, colidx++, frameid, ct);
		if(ctrlDataField.getFrameSeq())	ExcelProc_Obj.setCellValueasStyle(new_row, colidx++, frameseq, ct);
		ExcelProc_Obj.setCellValueasStyle(new_row, colidx++, mfi, ct);
	}
	
	
	public void RawReport_SingleWell_Create( 
			int wellIdx, 
			String rawAssayId,
			List<BeadDist> beadDistList, 
			Map<String, List<Bead>> filteredResult, 
			ERecognitionVersion wellVersion, 
			CalibrationParameter calibParam) {
		//
		InputStream is = getClass().getClassLoader().getResourceAsStream("Raw_Report_Sample.xlsx");
		XSSFWorkbook new_item = ExcelProc_Obj.load(is);
		
		// initial cell style
		ct = new_item.getSheetAt(0).getRow(2).getCell(1).getCellStyle();
		ct_black = new_item.getSheetAt(0).getRow(0).getCell(0).getCellStyle();
		
		// set report information
		RawAssay rawAssay = server.getRawAssaybyID(rawAssayId);
		set_RawReportInfo(new_item,0, rawAssay.getAssayName(), rawAssay.getCreatedTS());
		
		// Set RawData Sheet Name
		if (radius<0) {
			new_item.setSheetName(0, "Raw Data(21 Frames)");
		} else {
			new_item.setSheetName(0, "Raw Data(" + String.valueOf(radius) + "um)");
		}
		
		//採用streaming方式寫入大量資料
		SXSSFWorkbook sxsswb = new SXSSFWorkbook(new_item);
		
		// fix issue:#320 - 修正輸出格式
		filteredResult.forEach((beadCode,beadList)->{
						
			for (int i=0; i<beadList.size(); i++) {
				Bead bead = beadList.get(i);
				
				String picode = server.bead2PiCode(bead.getBeadCode(), bead.getVersion()); //#364 - v6/v7 coexistence
				String wellName = Plate96Info.Index2Name(wellIdx);
				double mfi = BeadConvUtil.getMfiValue(bead);
				double calib_mfi = calibParam.calibrate(mfi);
				
				add_RawReportDataRow(sxsswb, 
						0,
						rawReport_StartIdx+count_origin, 
						wellName, 
						picode, 
						bead.getFrameIdx(), 
						bead.getBeadIdx(), 
						(int)calib_mfi,
						bead.getVersion()); //#364 - v6/v7 coexistence
				count_origin++;
			}			
		});

		ExcelProc_Obj.writeFile(WriteFile_Path,sxsswb);
	}
	
	//
	private void set_SummaryReportInfo(XSSFWorkbook book, int sheet_startidx, String AssayName, String Time, String Account, int Min_MicroDisc_Count, float Replicate_mfi) {
		for(int sheetidx=sheet_startidx;sheetidx<(3+sheet_startidx);sheetidx++) {
			ExcelProc_Obj.setCellValueasStyle(book.getSheetAt(sheetidx).getRow(2), 1, AssayName, ct);
			ExcelProc_Obj.setCellValueasStyle(book.getSheetAt(sheetidx).getRow(2), 3, Time, ct);
			ExcelProc_Obj.setCellValueasStyle(book.getSheetAt(sheetidx).getRow(3), 1, Account, ct);
			ExcelProc_Obj.setCellValueasStyle(book.getSheetAt(sheetidx).getRow(3), 3, Min_MicroDisc_Count, ct);
			ExcelProc_Obj.setCellValueasStyle(book.getSheetAt(sheetidx).getRow(4), 1, well_num, ct);
			ExcelProc_Obj.setCellValueasStyle(book.getSheetAt(sheetidx).getRow(4), 3, new String(Replicate_mfi + "%"), ct);
			ExcelProc_Obj.setCellValueasStyle(book.getSheetAt(sheetidx).getRow(5), 1, sample_num, ct);
			
			//
			CellStyle temp_ct = book.getSheetAt(sheetidx).getRow(5).getCell(0).getCellStyle();
			
			if(standard_num>0) {
				ExcelProc_Obj.setCellValueasStyle(book.getSheetAt(sheetidx).getRow(5), 2, "Number of Standard", temp_ct);
				ExcelProc_Obj.setCellValueasStyle(book.getSheetAt(sheetidx).getRow(5), 3, standard_num, ct);
			}
			
			if(posctrl_num>0) {
				ExcelProc_Obj.setCellValueasStyle(book.getSheetAt(sheetidx).getRow(5), 2, "Number of Pos_Ctrl", temp_ct);
				ExcelProc_Obj.setCellValueasStyle(book.getSheetAt(sheetidx).getRow(5), 3, posctrl_num, ct);
			}
			
			if(control_num>0) {
				XSSFRow new_row = book.getSheetAt(sheetidx).createRow(6);
				ExcelProc_Obj.setCellValueasStyle(new_row, 0, "Number of Control", temp_ct);
				ExcelProc_Obj.setCellValueasStyle(new_row, 1, control_num, ct);
			}
			
			if(negctrl_num>0) {
				XSSFRow new_row = book.getSheetAt(sheetidx).createRow(6);
				ExcelProc_Obj.setCellValueasStyle(new_row, 0, "Number of Neg_Ctrl", temp_ct);
				ExcelProc_Obj.setCellValueasStyle(new_row, 1, negctrl_num, ct);
			}
		}
	}
	
	private void set_SummaryReport_SummaryResult_addpiCodelist(XSSFWorkbook book, int sheetidx, List<String> picodelist) {
		CellStyle cs_picode = book.getSheetAt(sheetidx).getRow(10).getCell(1).getCellStyle();
		
		picodelist.forEach(picode->{
			ExcelProc_Obj.setCellValueasStyle(book.getSheetAt(sheetidx).getRow(10), cell_idx, picode, cs_picode);
			ExcelProc_Obj.setCellValueasStyle(book.getSheetAt(sheetidx).getRow(11), cell_idx, "", ct);
			//#371 - excel output performance tunning
			//ExcelProc_Obj.setCellValueasStyle(book.getSheetAt(sheetidx).getRow(14), cell_idx, picode, cs_picode);
			//ExcelProc_Obj.setCellValueasStyle(book.getSheetAt(sheetidx).getRow(15), cell_idx, "", ct);
			cell_idx++;
		});
	}

	//#371 - excel output performance tunning
	/**
	 * create the header rows of "mfi" from coping the header rows of "microdisc count".
	 * @param book
	 * @param sheetidx
	 * @param rowIdx
	 * @return
	 */
	private int set_SummaryReport_SummaryResult_mfi_header(XSSFWorkbook book, int sheetidx, int rowIdx) {

		XSSFSheet sheet = book.getSheetAt(sheetidx);
		
		int srcIdx = 9;
		
		for (int i=0; i<3; i++) {
			ExcelProduce.copyRow(sheet, sheet, srcIdx+i, rowIdx+i, new HashMap<>());
		}
		sheet.getRow(rowIdx).getCell(0).setCellValue("MFI");
		
		return 3;
		
	}

	//#371 - excel output performance tunning
	private void set_SummaryReport_SummaryResult_Page(XSSFWorkbook book, int sheetidx, ObservableList<ReportTableItem> records) {
		
		//
		set_SummaryReport_SummaryResult_addpiCodelist(book, sheetidx, piCodeList);

		//
		Map<Integer, List<ReportTableItem>> Data_Sort = new HashMap<Integer, List<ReportTableItem>>();
		
		records.forEach(record->{
			record.getChildItems().forEach(well_reocrd->{
				int wellidx = well_reocrd.getAssayWell().getWellIdx();
				if(Data_Sort.containsKey(wellidx)) {
					Data_Sort.get(wellidx).add(well_reocrd);
				}
				else {
					List<ReportTableItem> list = new ArrayList<>();
					list.add(well_reocrd);
					Data_Sort.put(wellidx, list);
				}
			});
		});

		//#371 - excel output performance tunning
		int curRowIdx = 12;
		
		//MicroDisc Count
		for(int idx=0;idx<Plate96Info.TOTAL_NUM;idx++) {
			if(Data_Sort.containsKey(idx)) {
				//
				XSSFRow new_row = book.getSheetAt(sheetidx).createRow(curRowIdx);
				Data_Sort.get(idx).forEach(item->{
					
					int code_idx = piCodeList.indexOf(item.getPiCode());
					
					ExcelProc_Obj.setCellValueasStyle(new_row, 0, item.getWellName(), ct);
					ExcelProc_Obj.setCellValueasStyle(new_row, 1, item.getWellType(), ct);
					for(int i=2;i<(2+piCodeList.size());i++) {
						if(i==(code_idx+2))
							ExcelProc_Obj.setCellValueasStyle(new_row, i, item.getBeadCount(), ct);
					}
					
				});
				
				//
				for(int i=2;i<(2+piCodeList.size());i++) {
					if(new_row.getCell(i)==null)
						ExcelProc_Obj.setCellValueasStyle(new_row, i, 0, ct);
				}
				
				curRowIdx++;
			}
		}
		
		//MFI		
		curRowIdx++;
		curRowIdx += set_SummaryReport_SummaryResult_mfi_header(book, sheetidx, curRowIdx);
		for(int idx=0;idx<Plate96Info.TOTAL_NUM;idx++) {
			if(Data_Sort.containsKey(idx)) {

				//
				XSSFRow new_row_1 = book.getSheetAt(sheetidx).createRow(curRowIdx);
				
				Data_Sort.get(idx).forEach(item->{
					
					int code_idx = piCodeList.indexOf(item.getPiCode());
					//
					ExcelProc_Obj.setCellValueasStyle(new_row_1, 0, item.getWellName(), ct);
					ExcelProc_Obj.setCellValueasStyle(new_row_1, 1, item.getWellType(), ct);
					for(int i=2;i<(2+piCodeList.size());i++) {
						if(i==(code_idx+2))
							ExcelProc_Obj.setCellValueasStyle(new_row_1, i, item.getMfi(), ct);
					}
				});
				
				//
				for(int i=2;i<(2+piCodeList.size());i++) {
					if(new_row_1.getCell(i)==null)
						ExcelProc_Obj.setCellValueasStyle(new_row_1, i, 0, ct);
				}
								
				//
				curRowIdx++;
			}
		}
	}
	
	private String getDescText(String text) {
		if (null==text || text.isEmpty()) 
			return "-";
		else 
			return text;
	}
	
	private void addSummryReport_Row(XSSFRow row, ReportTableItem item, int minMicroDiscCount, float maxMfiCV, boolean bSummaryRow) {

		int index = 0;
		
		ExcelProc_Obj.setCellValueasStyle(row, index++, item.getWellType(), ct);
		ExcelProc_Obj.setCellValueasStyle(row, index++, item.getPiCode(), ct);
		//#364 - v6/v7 coexistence
		if (ctrlDataField.getScanType()) {
			Bead bead = item.getBeads().get(0);
			ExcelProc_Obj.setCellValueasStyle(row, index++, Objects.toString(bead.getVersion(), ""), ct);
		}
		
		ExcelProc_Obj.setCellValueasStyle(row, index++, item.getWellName(), ct);

		// MircoDisc Count
		ExcelProc_Obj.setCellValueasStyle(row, index++, item.getBeadCount(), item.getBeadCount()>minMicroDiscCount?ct:ct_err);

		ExcelProc_Obj.setCellValueasStyle(row, index++, item.getMfi(), ct);
		
		if(ctrlDataField.getSpecimenID())		ExcelProc_Obj.setCellValueasStyle(row, index++, getDescText(item.getSpecimenID()), ct);
		if(ctrlDataField.getCancerType())		ExcelProc_Obj.setCellValueasStyle(row, index++, getDescText(item.getCancerType()), ct);
		if(ctrlDataField.getPatientName())		ExcelProc_Obj.setCellValueasStyle(row, index++, getDescText(item.getPatientName()), ct);
		if(ctrlDataField.getPatientDOB())		ExcelProc_Obj.setCellValueasStyle(row, index++, getDescText(item.getPatientDOB()), ct);
		if(ctrlDataField.getSampleDesc())		ExcelProc_Obj.setCellValueasStyle(row, index++, getDescText(item.getSampleDesc()), ct);
		
		//#360 -  dilution for RUO/MD quantitative
		if(ctrlDataField.getDilution() && isQuantitativeAssay()) {
			double dilution = item.getSample().getDilution();
			ExcelProc_Obj.setCellValueasStyle(row, index++, String.valueOf(dilution), ct);
		}
		
		if(ctrlDataField.getMicroDiscType())	ExcelProc_Obj.setCellValueasStyle(row, index++, getDescText(item.getBeadType()), ct);
		if(ctrlDataField.getMicroDiscDesc())	ExcelProc_Obj.setCellValueasStyle(row, index++, getDescText(item.getBeadDesc()), ct);
		if(ctrlDataField.getMfi_sd()) {
			if(bSummaryRow) {
				ExcelProc_Obj.setCellValueasStyle(row, index++, item.getMfiSD(), ct);
			} else {
				ExcelProc_Obj.setCellValueasStyle(row, index++, "-", ct);
			}
		}
		if(ctrlDataField.getMfi_cv()) {
			if(bSummaryRow) {
				if(maxMfiCV==0) {
					ExcelProc_Obj.setCellValueasStyle(row, index++, item.getMfiCV(), ct);
				} else {
					ExcelProc_Obj.setCellValueasStyle(row, index++, item.getMfiCV(), (item.getMfiCV()<maxMfiCV)?ct:ct_err);
				}
			} else {
				ExcelProc_Obj.setCellValueasStyle(row, index++, "-", ct);
			}
		}
	}
	
	private void set_SummaryReport_SummaryReport_Page(XSSFWorkbook book, int sheetidx, ObservableList<ReportTableItem> records, int minMicroDiscCount, float maxMfiCV) {
		
		//=================================================
		// header 
		//=================================================
		int col_StartCheckIdx = 2;
		// select the column appear
		CellStyle cs_title = book.getSheetAt(sheetidx).getRow(9).getCell(0).getCellStyle();
		//#364 - v6/v7 coexistence
		if(ctrlDataField.getScanType()) ExcelProc_Obj.setCellValueasStyle(book.getSheetAt(sheetidx).getRow(9), col_StartCheckIdx++, "Scan Type", cs_title);		
		ExcelProc_Obj.setCellValueasStyle(book.getSheetAt(sheetidx).getRow(9), col_StartCheckIdx++, "Well", cs_title);
		ExcelProc_Obj.setCellValueasStyle(book.getSheetAt(sheetidx).getRow(9), col_StartCheckIdx++, "MicroDisc Count", cs_title);
		ExcelProc_Obj.setCellValueasStyle(book.getSheetAt(sheetidx).getRow(9), col_StartCheckIdx++, "MFI", cs_title);
		if(ctrlDataField.getSpecimenID()) ExcelProc_Obj.setCellValueasStyle(book.getSheetAt(sheetidx).getRow(9), col_StartCheckIdx++, "Specimen ID", cs_title);
		if(ctrlDataField.getCancerType()) ExcelProc_Obj.setCellValueasStyle(book.getSheetAt(sheetidx).getRow(9), col_StartCheckIdx++, "Cancer Type", cs_title);
		if(ctrlDataField.getPatientName()) ExcelProc_Obj.setCellValueasStyle(book.getSheetAt(sheetidx).getRow(9), col_StartCheckIdx++, "Patient Name", cs_title);
		if(ctrlDataField.getPatientDOB()) ExcelProc_Obj.setCellValueasStyle(book.getSheetAt(sheetidx).getRow(9), col_StartCheckIdx++,  "Patient DOB", cs_title);
		if(ctrlDataField.getSampleDesc()) ExcelProc_Obj.setCellValueasStyle(book.getSheetAt(sheetidx).getRow(9), col_StartCheckIdx++, "Sample Description", cs_title);
		//#360 -  dilution for RUO/MD quantitative
		if(ctrlDataField.getDilution() && isQuantitativeAssay()) {
			ExcelProc_Obj.setCellValueasStyle(book.getSheetAt(sheetidx).getRow(9), col_StartCheckIdx++, "Dilution", cs_title);
		}
		if(ctrlDataField.getMicroDiscType()) ExcelProc_Obj.setCellValueasStyle(book.getSheetAt(sheetidx).getRow(9), col_StartCheckIdx++, "MircoDisc Type", cs_title);
		if(ctrlDataField.getMicroDiscDesc()) ExcelProc_Obj.setCellValueasStyle(book.getSheetAt(sheetidx).getRow(9), col_StartCheckIdx++, "MircoDisc Description", cs_title);
		if(ctrlDataField.getMfi_sd()) ExcelProc_Obj.setCellValueasStyle(book.getSheetAt(sheetidx).getRow(9), col_StartCheckIdx++,"MFI SD", cs_title);
		if(ctrlDataField.getMfi_cv()) ExcelProc_Obj.setCellValueasStyle(book.getSheetAt(sheetidx).getRow(9), col_StartCheckIdx++, "MFI CV", cs_title);
		while(true) {
			if(col_StartCheckIdx<14) {
				book.getSheetAt(sheetidx).getRow(9).createCell(col_StartCheckIdx++);
			}
			else
				break;
		}
		
		//=================================================
		// data 
		//=================================================
		
		SortedList<ReportTableItem> sortedRecords = records.sorted((item1, item2) -> {
			int cmp = 0;
			cmp = item1.getWellType().compareTo(item2.getWellType());
			if (0!=cmp) return cmp;
			cmp = item1.getPiCode().compareTo(item2.getPiCode());
			if (0!=cmp) return cmp;
			cmp = item1.getWellName().compareTo(item2.getWellName());
			if (0!=cmp) return cmp;
			
			return 0;    	
	    });
		
		int itemRow = 10;	// start row
		for (ReportTableItem record: sortedRecords) {
			
			// #370： Report excel report中，在raw sheet中mfi值應該是各bead的原始值;在summary report sheet中，一重複只需顯示一筆資料
			if (record.getChildItems().size()>=2) {
				XSSFRow new_row = book.getSheetAt(sheetidx).createRow(itemRow++);
				addSummryReport_Row(new_row, record, minMicroDiscCount, maxMfiCV, true);
			}
			
			for (ReportTableItem item: record.getChildItems()) {
				XSSFRow row = book.getSheetAt(sheetidx).createRow(itemRow++);
				addSummryReport_Row(row, item, minMicroDiscCount, maxMfiCV, false);
			}
		};
	}
	
	private void set_SummaryReport_SampleInfo_Page(XSSFWorkbook book, int sheetidx, ObservableList<ReportTableItem> records) {
		// =================================================
		// header
		// =================================================
		int headerRow = 11;
		int headerCol = 2;
		CellStyle cs_title = book.getSheetAt(sheetidx).getRow(headerRow).getCell(0).getCellStyle();

		// clear orig. sample description field
		book.getSheetAt(sheetidx).getRow(11).createCell(headerCol);

		if (ctrlDataField.getSampleDesc()) {
			ExcelProc_Obj.setCellValueasStyle(book.getSheetAt(sheetidx).getRow(headerRow), headerCol++,
					"Sample Description", cs_title);
		}
		// #360 - dilution for RUO/MD quantitative
		if (ctrlDataField.getDilution() && isQuantitativeAssay()) {
			ExcelProc_Obj.setCellValueasStyle(book.getSheetAt(sheetidx).getRow(headerRow), headerCol++, "Dilution",
					cs_title);
		}

		// =================================================
		// data
		// =================================================
		
		// #366 - 修正excel報告中，sample information sheet中，sample well表格內容不正確
		List<AssaySample> checkedSample = new ArrayList<>();

		int itemRow = headerRow + 1; // start row
		for (ReportTableItem record : records) {

			AssaySample sample = record.getSample();
			
			// 一個sample只需處理一次
			if (checkedSample.contains(sample)) continue;
			checkedSample.add(sample); 

			int col = 0;
			XSSFRow row = book.getSheetAt(sheetidx).createRow(itemRow++);
			ExcelProc_Obj.setCellValueasStyle(row, col++, record.getWellType(), ct);

			String wellList = "";
			for (AssayWell well : sample.getAssayWells()) {
				if (!wellList.isEmpty()) wellList += ",";
				wellList += Plate96Info.Index2Name(well.getWellIdx());
			}

			ExcelProc_Obj.setCellValueasStyle(row, col++, wellList, ct);

			if (ctrlDataField.getSampleDesc()) {
				ExcelProc_Obj.setCellValueasStyle(row, col++, record.getSampleDesc(), ct);
			}
			// #360 - dilution for RUO/MD quantitative
			if (ctrlDataField.getDilution() && isQuantitativeAssay()) {
				double dilution = sample.getDilution();
				ExcelProc_Obj.setCellValueasStyle(row, col++, String.valueOf(dilution), ct);
			}
		}
	}
	
	private SXSSFWorkbook set_SummaryReport_RawData_Page(XSSFWorkbook new_item,  int sheetidx, Assay assay, ObservableList<ReportTableItem> records) {
		// Set Data to Raw Data Page
		set_RawReportInfo(new_item, sheetidx, assay.getRawAssay().getAssayName(), assay.getCreatedTS());

		Map<Integer, List<ReportTableItem>> wellData = new HashMap<Integer, List<ReportTableItem>>();
		records.forEach(record->{
			record.getChildItems().forEach(well_reocrd->{
				int wellidx = well_reocrd.getAssayWell().getWellIdx();
				if(wellData.containsKey(wellidx)) {
					wellData.get(wellidx).add(well_reocrd);
				}
				else {
					List<ReportTableItem> list = new ArrayList<>();
					list.add(well_reocrd);
					wellData.put(wellidx, list);
				}
			});
		});
		
		//採用streaming方式寫入大量資料
		SXSSFWorkbook sxsswb = new SXSSFWorkbook(new_item);
		// #370： Report excel report中，在raw sheet中mfi值應該是各bead的原始值;在summary report sheet中，一重複只需顯示一筆資料
		// 還原Assay的校正值		
    	CalibrationParameter calibParam = new CalibrationParameter();
    	calibParam.setSlope(assay.getRawAssay().getCalibrationFactor());
    	calibParam.setIntercept(assay.getRawAssay().getCalibrationBlank());
		
		for(int idx=0;idx<Plate96Info.TOTAL_NUM;idx++) {
			if(wellData.containsKey(idx)) {
				wellData.get(idx).forEach(item->{
					item.getBeads().forEach(bead->{
						
						// #370： Report excel report中，在raw sheet中mfi值應該是各bead的原始值;在summary report sheet中，一重複只需顯示一筆資料
						double mfi = BeadConvUtil.getMfiValue(bead);
						double calib_mfi = calibParam.calibrate(mfi);
						
						add_RawReportDataRow(sxsswb, sheetidx, rawReport_StartIdx+count_origin, 
								item.getWellName(), 
								item.getPiCode(), 
								bead.getFrameIdx(), 
								bead.getBeadIdx(), 
								(int)calib_mfi, // #370： Report excel report中，在raw sheet中mfi值應該是各bead的原始值;在summary report sheet中，一重複只需顯示一筆資料
								bead.getVersion()); //#364 - v6/v7 coexistence
								
						count_origin++;
					});		
				});
			}
		}
		
		return sxsswb;

	}
	
	//
	public void Report_Create(Assay assay, ObservableList<ReportTableItem> records, int Min_MicroDisc_Count, float Replicate_mfi) {
		
		this.assay = assay;
		
		InputStream is = getClass().getClassLoader().getResourceAsStream("Report_Sample.xlsx");
		XSSFWorkbook new_item = ExcelProc_Obj.load(is);
		
		// initial cell style
		ct = new_item.getSheetAt(1).getRow(2).getCell(1).getCellStyle();
		ct_err = new_item.getSheetAt(1).getRow(2).getCell(4).getCellStyle();
		ct_black = new_item.getSheetAt(0).getRow(0).getCell(0).getCellStyle();
		
		// clear error style cell
		new_item.getSheetAt(1).getRow(2).createCell(4);
		
		// Set RawData Sheet Name
		if (radius<0) {
			new_item.setSheetName(0, "Raw Data(21 Frames)");
		} else {
			new_item.setSheetName(0, "Raw Data(" + String.valueOf(radius) + "um)");
		}

		// data collect
		sample_num = 0;
		control_num = 0;
		standard_num = 0;
		posctrl_num = 0;
		negctrl_num = 0;
		assay.getAssaySamples().forEach(sample->{
				
			switch(sample.getWellType()) {
			case RAW:
			case SAMPLE:
				sample_num++;
				break;
			case CONTROL:
				control_num++;
				break;
			case STANDARD:
				standard_num++;
				break;
			case POS_CTRL:
				posctrl_num++;
				break;
			case NEG_CTRL:
				negctrl_num++;
				break;
			default:
				break;
			}
			
			//
			well_num += sample.getAssayWells().size();
		});

		records.forEach(record->{
			record.getChildItems().forEach(item->{
				if(!piCodeList.contains(item.getPiCode())) {
					piCodeList.add(item.getPiCode());
				}
			});
		});
		Collections.sort(piCodeList,
			new Comparator<String>() {
				public int compare(String o1, String o2) {
			    	return o1.compareTo(o2);
			    }
		});
				
		//
		User login_user = server.getLoginUser();
		set_SummaryReportInfo(new_item, 1, assay.getRawAssay().getAssayName(), assay.getCreatedTS(),
				login_user.getAccount(), Min_MicroDisc_Count, Replicate_mfi);
				
		// set information to page
		logger.info("begin to fill SummaryResult ");
		set_SummaryReport_SummaryResult_Page(new_item, 1, records);
		logger.info("end to fill SummaryResult ");
		set_SummaryReport_SummaryReport_Page(new_item, 2, records, Min_MicroDisc_Count, Replicate_mfi);
		set_SummaryReport_SampleInfo_Page(new_item, 3, records);
		
		logger.info("begin to fill raw data");
		SXSSFWorkbook fastwb = set_SummaryReport_RawData_Page(new_item, 0, assay, records);
		logger.info("end to fill raw data");
				

		logger.info("begin to write file");
		ExcelProc_Obj.writeFile(WriteFile_Path,fastwb);
		logger.info("end to write file");
	}

	//#360 -  dilution for RUO/MD quantitative
	private boolean isQuantitativeAssay() {
		EAnalyzerType type = this.assay.getAnalyzerType();
		switch(type) {
		case QUANTITATIVE_KIT:
		case QUANTITATIVE_PROTOCOL:
			return true;
		default:
			break;
		
		}
		return false;
	}

}
