package tirc.ma.dexipher2.tools;

import java.io.File;
import java.io.InputStream;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import io.reactivex.Observable;
import io.reactivex.schedulers.Schedulers;
import javafx.collections.ObservableList;
import tirc.ma.dexipher2.ServerManager;
import tirc.ma.dexipher2.views.BeadDist;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher2.views.report.ReportTableItem;
import tirc.ma.dexipher_model.Assay;
import tirc.ma.dexipher_model.AssaySample;
import tirc.ma.dexipher_model.AssayWell;
import tirc.ma.dexipher_model.Bead;
import tirc.ma.dexipher_model.EAssayWellType;
import tirc.ma.dexipher_model.ERecognitionVersion;
import tirc.ma.dexipher_model.EViewType;
import tirc.ma.dexipher_model.RawAssay;
import tirc.ma.dexipher_model.ReportDataField;
import tirc.ma.dexipher_model.User;
import tirc.ma.reader.CalibrationParameter;
import tirc.ma.reader.Plate96Info;

public class AssayReportExcel {
	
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
	
	public AssayReportExcel(File file) {
		
		// initial the write path of result file
		WriteFile_Path = file.getPath();
		
		// initial
		ExcelProc_Obj = new ExcelProduce();
		
		//
		User loginUser = server.getLoginUser();
		EViewType viewType = loginUser.getViewType();
		if (EViewType.TWENTY_ONE_FRAME==viewType) {
			radius = -1;
		} else {
			radius = loginUser.getRadius();
		}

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
	private void set_RawReportInfo(XSSFWorkbook book, String AssayName, String Time_create) {
		ExcelProc_Obj.setCellValueasStyle(book.getSheetAt(0).getRow(2), 1, AssayName, ct);
		ExcelProc_Obj.setCellValueasStyle(book.getSheetAt(0).getRow(2), 3, Time_create, ct);
		if (radius<0) {
			ExcelProc_Obj.setCellValueasStyle(book.getSheetAt(0).getRow(6), 0, "Raw Data(21 Frames)", ct_black);			
		} else {
			ExcelProc_Obj.setCellValueasStyle(book.getSheetAt(0).getRow(6), 0, "Raw Data(" + String.valueOf(radius) + "um)", ct_black);
		}
		// select the column appear
		int startIdx = 2;
		CellStyle cs_title = book.getSheetAt(0).getRow(7).getCell(0).getCellStyle();
		String[] titleList = new String[] {"Frame ID", "Frame Seq", "MFI"};
		if(ctrlDataField.getFrameID())	ExcelProc_Obj.setCellValueasStyle(book.getSheetAt(0).getRow(7), startIdx++, titleList[0], cs_title);
		if(ctrlDataField.getFrameSeq()) ExcelProc_Obj.setCellValueasStyle(book.getSheetAt(0).getRow(7), startIdx++, titleList[1], cs_title);
		ExcelProc_Obj.setCellValueasStyle(book.getSheetAt(0).getRow(7), startIdx++, titleList[2], cs_title);
		while(true) {
			if(startIdx<5) {
				book.getSheetAt(0).getRow(7).createCell(startIdx++);
			}
			else
				break;
		}
	}
	/*
	private void add_WellReportSummaryRow(XSSFWorkbook book, int row_idx, String picode, int count, int mfi) {
		//
		XSSFRow new_row = book.getSheetAt(0).createRow(row_idx);
		
		//
		ExcelProc_Obj.setCellValueasStyle(new_row, 0, picode, ct);
		ExcelProc_Obj.setCellValueasStyle(new_row, 1, count, ct);		
		ExcelProc_Obj.setCellValueasStyle(new_row, 2, mfi, ct);		
	}
	*/
	private void add_RawReportDataRow(XSSFWorkbook book, int row_idx, String well, String picode, int frameid, int frameseq, int mfi) {
		
		//
		XSSFRow new_row = book.getSheetAt(0).createRow(row_idx);
		
		//
		int colidx = 0;
		ExcelProc_Obj.setCellValueasStyle(new_row, colidx++, well, ct);
		ExcelProc_Obj.setCellValueasStyle(new_row, colidx++, picode, ct);
		if(ctrlDataField.getFrameID())	ExcelProc_Obj.setCellValueasStyle(new_row, colidx++, frameid, ct);
		if(ctrlDataField.getFrameSeq())	ExcelProc_Obj.setCellValueasStyle(new_row, colidx++, frameseq, ct);
		ExcelProc_Obj.setCellValueasStyle(new_row, colidx++, mfi, ct);
	}
	
	//
	public void RawReport_Create(Assay assay, ObservableList<ReportTableItem> records) {
		
		//
		//URL url = getClass().getClassLoader().getResource("Raw_Report_Sample.xlsx");
		//XSSFWorkbook new_item = ExcelProc_Obj.copyFile(url.getFile());
		InputStream is = getClass().getClassLoader().getResourceAsStream("Raw_Report_Sample.xlsx");
		XSSFWorkbook new_item = ExcelProc_Obj.copyFile(is);
		
		// initial cell style
		ct = new_item.getSheetAt(0).getRow(2).getCell(1).getCellStyle();
		
		// set report information
		set_RawReportInfo(new_item, assay.getRawAssay().getAssayName(), assay.getCreatedTS());
		
		//
		Map<Integer, List<ReportTableItem>> Data_Sort = new HashMap<Integer, List<ReportTableItem>>();
		
		//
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
		
		//
		for(int idx=0;idx<Plate96Info.TOTAL_NUM;idx++) {
			if(Data_Sort.containsKey(idx)) {
				Data_Sort.get(idx).forEach(item->{
					item.getBeads().forEach(bead->{
						add_RawReportDataRow(new_item, rawReport_StartIdx+count_origin, 
								item.getWellName(), 
								item.getPiCode(), 
								bead.getFrameIdx(), 
								bead.getBeadIdx(), 
								item.getMfi());
						
						count_origin++;
					});
					
				});
			}
		}
		
		//
		DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");
		LocalDateTime now = LocalDateTime.now();
		WriteFile_Path = new String(WriteFile_Path + "/" + assay.getRawAssay().getAssayName() + "-RawReport-" + dtf.format(now) + ".xlsx");
		ExcelProc_Obj.writeFile(WriteFile_Path,new_item);
	}
	
	public void RawReport_SingleWell_Create( 
			int wellIdx, 
			String rawAssayId,
			List<BeadDist> beadDistList, 
			Map<String, List<Bead>> filteredResult, 
			ERecognitionVersion beadVersion, 
			CalibrationParameter calibParam) {
		//
		//URL url = getClass().getClassLoader().getResource("Raw_Report_Sample.xlsx");
		//XSSFWorkbook new_item = ExcelProc_Obj.copyFile(url.getFile());
		InputStream is = getClass().getClassLoader().getResourceAsStream("Raw_Report_Sample.xlsx");
		XSSFWorkbook new_item = ExcelProc_Obj.copyFile(is);
		
		// initial cell style
		ct = new_item.getSheetAt(0).getRow(2).getCell(1).getCellStyle();
		
		// set report information
		RawAssay rawAssay = server.getRawAssaybyID(rawAssayId);
		set_RawReportInfo(new_item, rawAssay.getAssayName(), rawAssay.getCreatedTS());
		
		// Set RawData Sheet Name
		if (radius<0) {
			new_item.setSheetName(0, "Raw Data(21 Frames)");
		} else {
			new_item.setSheetName(0, "Raw Data(" + String.valueOf(radius) + "um)");
		}
		
		// fix issue:#320 - 修正輸出格式
		filteredResult.forEach((beadCode,beadList)->{
			for (int i=0; i<beadList.size(); i++) {
				Bead bead = beadList.get(i);
				
				String picode = server.bead2PiCode(bead.getBeadCode(), beadVersion);
				String wellName = Plate96Info.Index2Name(wellIdx);
				double mfi = BeadConvUtil.getMfiValue(bead);
				double calib_mfi = calibParam.calibrate(mfi);
				
				add_RawReportDataRow(new_item, 
						rawReport_StartIdx+count_origin, 
						wellName, 
						picode, 
						bead.getFrameIdx(), 
						bead.getBeadIdx(), 
						(int)calib_mfi);
				count_origin++;
			}			
		});

		//
		//DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");
		//LocalDateTime now = LocalDateTime.now();
		//WriteFile_Path = new String(WriteFile_Path + "/" + rawAssay.getAssayName() + "-well_" + Plate96Info.Index2Name(wellIdx) + "-RawReport-" + dtf.format(now) + ".xlsx");
		ExcelProc_Obj.writeFile(WriteFile_Path,new_item);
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
			ExcelProc_Obj.setCellValueasStyle(book.getSheetAt(sheetidx).getRow(14), cell_idx, picode, cs_picode);
			ExcelProc_Obj.setCellValueasStyle(book.getSheetAt(sheetidx).getRow(15), cell_idx, "", ct);
			cell_idx++;
		});
	}
	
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
		
		//
		for(int idx=0;idx<Plate96Info.TOTAL_NUM;idx++) {
			if(Data_Sort.containsKey(idx)) {
				
				int last_row = book.getSheetAt(sheetidx).getLastRowNum();
				
				//
				XSSFRow new_row = book.getSheetAt(sheetidx).createRow(last_row-(3+item_count));
				XSSFRow new_row_1 = book.getSheetAt(sheetidx).createRow(last_row+1);
				
				Data_Sort.get(idx).forEach(item->{
					
					int code_idx = piCodeList.indexOf(item.getPiCode());

					ExcelProc_Obj.setCellValueasStyle(new_row, 0, item.getWellName(), ct);
					ExcelProc_Obj.setCellValueasStyle(new_row, 1, item.getWellType(), ct);
					for(int i=2;i<(2+piCodeList.size());i++) {
						if(i==(code_idx+2))
							ExcelProc_Obj.setCellValueasStyle(new_row, i, item.getBeadCount(), ct);
					}
					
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
					if(new_row.getCell(i)==null)
						ExcelProc_Obj.setCellValueasStyle(new_row, i, 0, ct);
					
					if(new_row_1.getCell(i)==null)
						ExcelProc_Obj.setCellValueasStyle(new_row_1, i, 0, ct);
				}
				
				//
				book.getSheetAt(sheetidx).shiftRows(last_row-(2+item_count), last_row+1, 1);
				
				//
				item_count++;
			}
		}
		
	}
	
	private void addSummryReport_Row(XSSFRow row, ReportTableItem item, String type, int Min_MicroDisc_Count, float Replicate_mfi) {
		String empty_mark = new String("-");
		int index = 0;
		
		ExcelProc_Obj.setCellValueasStyle(row, index++, item.getWellType(), ct);
		ExcelProc_Obj.setCellValueasStyle(row, index++, item.getPiCode(), ct);
		ExcelProc_Obj.setCellValueasStyle(row, index++, item.getWellName(), ct);
		// MircoDisc Count
		if(type.equals("Sample"))		ExcelProc_Obj.setCellValueasStyle(row, index++, item.getBeadCount(), ct);
		else if(type.equals("Well"))	ExcelProc_Obj.setCellValueasStyle(row, index++, item.getBeadCount(), item.getBeadCount()>Min_MicroDisc_Count?ct:ct_err);
		ExcelProc_Obj.setCellValueasStyle(row, index++, item.getMfi(), ct);
		if(ctrlDataField.getSpecimenID())		ExcelProc_Obj.setCellValueasStyle(row, index++, item.getSpecimenID(), ct);
		if(ctrlDataField.getCancerType())		ExcelProc_Obj.setCellValueasStyle(row, index++, item.getCancerType(), ct);
		if(ctrlDataField.getPatientName())		ExcelProc_Obj.setCellValueasStyle(row, index++, item.getPatientName(), ct);
		if(ctrlDataField.getPatientDOB())		ExcelProc_Obj.setCellValueasStyle(row, index++, item.getPatientDOB(), ct);
		if(ctrlDataField.getSampleDesc())		ExcelProc_Obj.setCellValueasStyle(row, index++, item.getSampleDesc(), ct);
		if(ctrlDataField.getMicroDiscType())	ExcelProc_Obj.setCellValueasStyle(row, index++, item.getBeadType().isEmpty()?empty_mark:item.getBeadType(), ct);
		if(ctrlDataField.getMicroDiscDesc())	ExcelProc_Obj.setCellValueasStyle(row, index++, item.getBeadDesc().isEmpty()?empty_mark:item.getBeadDesc(), ct);
		if(ctrlDataField.getMfi_sd()) {
			if(type.equals("Sample")) 		ExcelProc_Obj.setCellValueasStyle(row, index++, item.getMfiSD(), ct);
			else if(type.equals("Well"))	ExcelProc_Obj.setCellValueasStyle(row, index++, empty_mark, ct);
		}
		if(ctrlDataField.getMfi_cv()) {
			if(type.equals("Sample")) {
				if(Replicate_mfi==0) 	ExcelProc_Obj.setCellValueasStyle(row, index++, item.getMfiCV(), ct);
				else 	ExcelProc_Obj.setCellValueasStyle(row, index++, item.getMfiCV(), (item.getMfiCV()<Replicate_mfi)?ct:ct_err);
			}
			else if(type.equals("Well"))
				ExcelProc_Obj.setCellValueasStyle(row, index++, empty_mark, ct);
		}
	}
	
	private void set_SummaryReport_SummaryReport_Page(XSSFWorkbook book, int sheetidx, ObservableList<ReportTableItem> records, int Min_MicroDisc_Count, float Replicate_mfi) {
		
		int col_StartCheckIdx = 5;
		String[] titleList = new String[] {"Specimen ID", "Cancer Type", "Patient Name", "Patient DOB", "Sample Description", 
				"MircoDisc Type", "MircoDisc Description", "MFI SD", "MFI CV"};
		
		// select the column appear
		CellStyle cs_title = book.getSheetAt(sheetidx).getRow(9).getCell(0).getCellStyle();
		if(ctrlDataField.getSpecimenID()) ExcelProc_Obj.setCellValueasStyle(book.getSheetAt(sheetidx).getRow(9), col_StartCheckIdx++, titleList[0], cs_title);
		if(ctrlDataField.getCancerType()) ExcelProc_Obj.setCellValueasStyle(book.getSheetAt(sheetidx).getRow(9), col_StartCheckIdx++, titleList[1], cs_title);
		if(ctrlDataField.getPatientName()) ExcelProc_Obj.setCellValueasStyle(book.getSheetAt(sheetidx).getRow(9), col_StartCheckIdx++, titleList[2], cs_title);
		if(ctrlDataField.getPatientDOB()) ExcelProc_Obj.setCellValueasStyle(book.getSheetAt(sheetidx).getRow(9), col_StartCheckIdx++, titleList[3], cs_title);
		if(ctrlDataField.getSampleDesc()) ExcelProc_Obj.setCellValueasStyle(book.getSheetAt(sheetidx).getRow(9), col_StartCheckIdx++, titleList[4], cs_title);
		if(ctrlDataField.getMicroDiscType()) ExcelProc_Obj.setCellValueasStyle(book.getSheetAt(sheetidx).getRow(9), col_StartCheckIdx++, titleList[5], cs_title);
		if(ctrlDataField.getMicroDiscDesc()) ExcelProc_Obj.setCellValueasStyle(book.getSheetAt(sheetidx).getRow(9), col_StartCheckIdx++, titleList[6], cs_title);
		if(ctrlDataField.getMfi_sd()) ExcelProc_Obj.setCellValueasStyle(book.getSheetAt(sheetidx).getRow(9), col_StartCheckIdx++, titleList[7], cs_title);
		if(ctrlDataField.getMfi_cv()) ExcelProc_Obj.setCellValueasStyle(book.getSheetAt(sheetidx).getRow(9), col_StartCheckIdx++, titleList[8], cs_title);
		while(true) {
			if(col_StartCheckIdx<14) {
				book.getSheetAt(sheetidx).getRow(9).createCell(col_StartCheckIdx++);
			}
			else
				break;
		}
		
		//
		item_count = 10;	// start row
		records.forEach(record->{
			XSSFRow new_row = book.getSheetAt(sheetidx).createRow(item_count++);
			addSummryReport_Row(new_row, record, "Sample", Min_MicroDisc_Count, Replicate_mfi);
			
			record.getChildItems().forEach(item->{
				XSSFRow row = book.getSheetAt(sheetidx).createRow(item_count++);
				addSummryReport_Row(row, item, "Well", Min_MicroDisc_Count, Replicate_mfi);
			});
		});
	}
	
	private void set_SummaryReport_SummaryInfo_Page(XSSFWorkbook book, int sheetidx, ObservableList<ReportTableItem> records) {
		item_count = 12;	// start row
		
		if(!ctrlDataField.getSampleDesc()) 
			book.getSheetAt(sheetidx).getRow(11).createCell(2);
		
		records.forEach(record->{
			ReportTableItem item = record.getChildItems().get(0);
			if(item!=null) {
				XSSFRow row = book.getSheetAt(sheetidx).createRow(item_count++);
				ExcelProc_Obj.setCellValueasStyle(row, 0, item.getWellType(), ct);
				ExcelProc_Obj.setCellValueasStyle(row, 1, item.getWellName(), ct);
				if(ctrlDataField.getSampleDesc())	ExcelProc_Obj.setCellValueasStyle(row, 2, item.getSampleDesc(), ct);
			}
		});
	}
	
	//
	public void SummaryReport_Create(Assay assay, ObservableList<ReportTableItem> records, int Min_MicroDisc_Count, float Replicate_mfi) {

		//
		//URL url = getClass().getClassLoader().getResource("Summary_Report_Sample.xlsx");
		//XSSFWorkbook new_item = ExcelProc_Obj.copyFile(url.getFile());
		InputStream is = getClass().getClassLoader().getResourceAsStream("Summary_Report_Sample.xlsx");
		XSSFWorkbook new_item = ExcelProc_Obj.copyFile(is);
		
		// initial cell style
		ct = new_item.getSheetAt(0).getRow(2).getCell(1).getCellStyle();
		ct_err = new_item.getSheetAt(0).getRow(2).getCell(4).getCellStyle();
		
		// clear error style cell
		new_item.getSheetAt(0).getRow(2).createCell(4);
		
		// data collect
		sample_num = 0;
		control_num = 0;
		standard_num = 0;
		posctrl_num = 0;
		negctrl_num = 0;
		assay.getAssaySamples().forEach(sample->{
			
			//
			if(sample.getWellType()==EAssayWellType.SAMPLE)
				sample_num++;
			else if(sample.getWellType()==EAssayWellType.CONTROL)
				control_num++;
			else if(sample.getWellType()==EAssayWellType.STANDARD)
				standard_num++;
			else if(sample.getWellType()==EAssayWellType.POS_CTRL)
				posctrl_num++;
			else if(sample.getWellType()==EAssayWellType.NEG_CTRL)
				negctrl_num++;
			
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
		set_SummaryReport_SummaryResult_Page(new_item, 1, records);
		set_SummaryReport_SummaryReport_Page(new_item, 2, records, Min_MicroDisc_Count, Replicate_mfi);
		set_SummaryReport_SummaryInfo_Page(new_item, 3, records);
		
		//
		DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");
		LocalDateTime now = LocalDateTime.now();
		WriteFile_Path = new String(WriteFile_Path + "/" + assay.getRawAssay().getAssayName() + "-SummaryReport-" + dtf.format(now) + ".xlsx");
		ExcelProc_Obj.writeFile(WriteFile_Path,new_item);
	}
	
	//
	public void Report_Create(Assay assay, ObservableList<ReportTableItem> records, int Min_MicroDisc_Count, float Replicate_mfi) {
		
		//
		//URL url = getClass().getClassLoader().getResource("Report_Sample.xlsx");
		//XSSFWorkbook new_item = ExcelProc_Obj.copyFile(url.getFile());
		InputStream is = getClass().getClassLoader().getResourceAsStream("Report_Sample.xlsx");
		XSSFWorkbook new_item = ExcelProc_Obj.copyFile(is);
		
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
		
		// Set Data to Raw Data Page
		set_RawReportInfo(new_item, assay.getRawAssay().getAssayName(), assay.getCreatedTS());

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
				
		for(int idx=0;idx<Plate96Info.TOTAL_NUM;idx++) {
			if(Data_Sort.containsKey(idx)) {
				Data_Sort.get(idx).forEach(item->{
					item.getBeads().forEach(bead->{
						add_RawReportDataRow(new_item, rawReport_StartIdx+count_origin, 
								item.getWellName(), 
								item.getPiCode(), 
								bead.getFrameIdx(), 
								bead.getBeadIdx(), 
								item.getMfi());
								
						count_origin++;
					});		
				});
			}
		}
		
		// data collect
		sample_num = 0;
		control_num = 0;
		standard_num = 0;
		posctrl_num = 0;
		negctrl_num = 0;
		assay.getAssaySamples().forEach(sample->{
					
			//
			if(sample.getWellType()==EAssayWellType.SAMPLE)
				sample_num++;
			else if(sample.getWellType()==EAssayWellType.CONTROL)
				control_num++;
			else if(sample.getWellType()==EAssayWellType.STANDARD)
				standard_num++;
			else if(sample.getWellType()==EAssayWellType.POS_CTRL)
				posctrl_num++;
			else if(sample.getWellType()==EAssayWellType.NEG_CTRL)
				negctrl_num++;
					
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
		set_SummaryReport_SummaryResult_Page(new_item, 1, records);
		set_SummaryReport_SummaryReport_Page(new_item, 2, records, Min_MicroDisc_Count, Replicate_mfi);
		set_SummaryReport_SummaryInfo_Page(new_item, 3, records);
				
		//
		//DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");
		//LocalDateTime now = LocalDateTime.now();
		//WriteFile_Path = new String(WriteFile_Path + "/" + assay.getRawAssay().getAssayName() + "-Report-" + dtf.format(now) + ".xlsx");
		ExcelProc_Obj.writeFile(WriteFile_Path,new_item);
	}


}
