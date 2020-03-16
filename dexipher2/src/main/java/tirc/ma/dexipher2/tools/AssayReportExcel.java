package tirc.ma.dexipher2.tools;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Collectors;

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
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.ServerManager;
import tirc.ma.dexipher2.views.BeadDist;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher2.views.report.ReportTableItem;
import tirc.ma.dexipher_model.Assay;
import tirc.ma.dexipher_model.AssaySample;
import tirc.ma.dexipher_model.AssayWell;
import tirc.ma.dexipher_model.Bead;
import tirc.ma.dexipher_model.EAnalyzerType;
import tirc.ma.dexipher_model.EAssayWellType;
import tirc.ma.dexipher_model.EExpiredFlag;
import tirc.ma.dexipher_model.EProtocolType;
import tirc.ma.dexipher_model.ERecognitionVersion;
import tirc.ma.dexipher_model.Protocol;
import tirc.ma.dexipher_model.RawAssay;
import tirc.ma.dexipher_model.User;
import tirc.ma.reader.CalibrationParameter;
import tirc.ma.reader.Plate96Info;
import tirc.tool.rdbasst.ObjectConverter;

public class AssayReportExcel {
	
	private static final Logger logger = LoggerFactory.getLogger(AssayReportExcel.class);
	
	private ServerManager server = UICoordinator.getInstance().getServerManager();

	ExcelProduce ExcelProc_Obj;
	
	private String WriteFile_Path = new String();
	
	private CellStyle ct;
	private CellStyle ct_align_center;
	private CellStyle ct_black;

	private CellStyle ct_header1;
	private CellStyle ct_header2;
	
	private CellStyle ct_pass;
	private CellStyle ct_fail;
	private CellStyle ct_err;
	private CellStyle ct_alert;
	
	
	// Summary report
	private int well_num 		= 0;
	private int sample_num 		= 0;
	private int posctrl_num 	= 0;
	private int negctrl_num 	= 0;
	private int control_num 	= 0;
	private int standard_num 	= 0;

	private List<String> piCodeList = new ArrayList<>();
	
	// Data
	private int radius;
	//private ReportDataField ctrlDataField;
	
	private Assay assay = null;
	//#474 - [CR20190417-2.7.7] 增Export Excel-Summary Result Tab formula欄位，若為定性Assay資訊
	private Protocol protocol;
	//#551 - 所有時區統一美式顯示:”月/日/年,時間
	private DateTimeFormatter dateTimeFormatter;
	private DateTimeFormatter dateFormatter;
	
	private boolean fullColumnMode = false;
	
	private List<ESummaryReportColumn> summaryReportColumns = new ArrayList<>();
 	private List<ESampleInfoColumn> sampleInfoColumns = new ArrayList<>();
	
	//#362 - scope setting for protocol 
	public AssayReportExcel(File file, int radius) {
		
		// initial the write path of result file
		WriteFile_Path = file.getPath();
		
		// initial
		ExcelProc_Obj = new ExcelProduce();
		
		//User loginUser = server.getLoginUser();
		
		//#362 - scope setting for protocol 
		this.radius = radius;
		
		/*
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
		*/
	}
	
	public void setDateTimeFormatter(DateTimeFormatter dateTimeFormatter, DateTimeFormatter dateFormatter) {
		this.dateFormatter = dateFormatter;
		this.dateTimeFormatter = dateTimeFormatter;
	}
	
	public void setfullColumnMode(boolean b) {
		this.fullColumnMode = b;
	}
	
	//
	private void set_RawReportInfo(XSSFWorkbook book,  int sheetidx, String AssayName, LocalDateTime createdTime) {
		
		XSSFSheet sheet = book.getSheetAt(sheetidx);
		
		//#601 - Raw Data Excel Report 支援多國語系		
		setI18nText(sheet,0,0,"report.report_information");
		setI18nText(sheet,2,0,"report.assay_name");
		setI18nText(sheet,2,2,"report.assay_time");		
						
		ExcelProc_Obj.setCellValueasStyle(sheet.getRow(2), 1, AssayName, ct);
		ExcelProc_Obj.setCellValueasStyle(sheet.getRow(2), 3, createdTime.format(dateTimeFormatter), ct); //#551 - 所有時區統一美式顯示:”月/日/年,時間
		
		if (radius<0) {
			//#601 - Raw Data Excel Report 支援多國語系		
			setI18nText(sheet,6,0,ct_header1,"report.raw_data");
		} else {
			//#601 - Raw Data Excel Report 支援多國語系
			setI18nText(sheet,6,0,ct_header1,"report.raw_data_with_radius", String.valueOf(radius) + "um");			
		}
		// select the column appear
		int startIdx = 0;
		CellStyle cs_title = sheet.getRow(7).getCell(0).getCellStyle();
		
		//#364 - v6/v7 coexistence
		//#601 - Raw Data Excel Report 支援多國語系
		setI18nText(sheet,7,startIdx++,cs_title,"assays.report.well_tablecolumn");			
		setI18nText(sheet,7,startIdx++,cs_title,"assays.report.ncode_number_tablecolumn");
		setI18nText(sheet,7,startIdx++,cs_title,"assays.report.frame_id");			
		setI18nText(sheet,7,startIdx++,cs_title,"assays.report.frame_seq");			
		setI18nText(sheet,7,startIdx++,cs_title,"assays.report.mfi_tablecolumn");			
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
		//if(ctrlDataField.getScanType()) ExcelProc_Obj.setCellValueasStyle(new_row, colidx++, AssayConvUtil.getMicroDiscVersion(version), ct); //#380: [CR20190104-7#2] DexipherII 程式出現V7字樣改為V8，V6字樣改為V5
		ExcelProc_Obj.setCellValueasStyle(new_row, colidx++, frameid, ct);
		ExcelProc_Obj.setCellValueasStyle(new_row, colidx++, frameseq, ct);
		ExcelProc_Obj.setCellValueasStyle(new_row, colidx++, mfi, ct);
	}
	
	public void RawReport_SingleWell_Create( 
			int wellIdx, 
			//String rawAssayId,
			Assay assay,
			List<BeadDist> beadDistList, 
			Map<String, List<Bead>> filteredResult, 
			ERecognitionVersion wellVersion, 
			CalibrationParameter calibParam) {
		//
		InputStream is = getClass().getClassLoader().getResourceAsStream("Raw_Report_Sample.xlsx");
		XSSFWorkbook new_item = ExcelProc_Obj.load(is);
		try { 
			is.close(); 
		} catch (IOException ex) {
			logger.error("faile to close", ex);
		}
		
		// initial cell style
		ct = new_item.getSheetAt(0).getRow(2).getCell(1).getCellStyle();
		ct_header1 = new_item.getSheetAt(0).getRow(0).getCell(0).getCellStyle();
		
		// set report information
		RawAssay rawAssay = assay.getRawAssay();//server.getRawAssaybyID(rawAssayId);
		set_RawReportInfo(new_item,0, rawAssay.getAssayName(), ObjectConverter.convert(rawAssay.getCreatedTS(), LocalDateTime.class));
				
		// Set RawData Sheet Name
		if (radius<0) {
			//#601 - Raw Data Excel Report 支援多國語系
			new_item.setSheetName(0, I18N.get("report.raw_data"));
		} else {
			//#601 - Raw Data Excel Report 支援多國語系
			new_item.setSheetName(0, I18N.get("report.raw_data_with_radius", String.valueOf(radius) + "um"));
		}
		
		//採用streaming方式寫入大量資料
		SXSSFWorkbook sxsswb = new SXSSFWorkbook(new_item);
		
		AtomicInteger rowIdx = new AtomicInteger(8);
		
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
						rowIdx.get(), 
						wellName, 
						picode, 
						bead.getFrameIdx(), 
						bead.getBeadIdx(), 
						(int)calib_mfi,
						bead.getVersion()); //#364 - v6/v7 coexistence
				rowIdx.incrementAndGet();
			}			
		});

		ExcelProc_Obj.writeFile(WriteFile_Path,sxsswb);
	}
	
	//
	private void set_SummaryReportInfo(XSSFWorkbook book, int sheet_startidx, String AssayName, LocalDateTime time, String Account, int Min_MicroDisc_Count, float Replicate_mfi) {
		for(int sheetidx=sheet_startidx;sheetidx<(3+sheet_startidx);sheetidx++) {
			
			//#601 - Raw Data Excel Report 支援多國語系
			this.setI18nText(book.getSheetAt(sheetidx), 0, 0, "report.report_information");
			this.setI18nText(book.getSheetAt(sheetidx), 2, 0, "report.assay_name");
			this.setI18nText(book.getSheetAt(sheetidx), 2, 2, "report.assay_time");
			this.setI18nText(book.getSheetAt(sheetidx), 3, 0, "setting.usermanager.account_tablecolumn");
			this.setI18nText(book.getSheetAt(sheetidx), 3, 2, "report.min_count_per_picode");
			this.setI18nText(book.getSheetAt(sheetidx), 4, 0, "report.number_of_wells");
			this.setI18nText(book.getSheetAt(sheetidx), 4, 2, "report.max_replicate_mfi_cv");
			this.setI18nText(book.getSheetAt(sheetidx), 5, 0, "report.number_of_samples");
			
			
			ExcelProc_Obj.setCellValueasStyle(book.getSheetAt(sheetidx).getRow(2), 1, AssayName, ct);
			ExcelProc_Obj.setCellValueasStyle(book.getSheetAt(sheetidx).getRow(2), 3, time.format(dateTimeFormatter), ct);
			ExcelProc_Obj.setCellValueasStyle(book.getSheetAt(sheetidx).getRow(3), 1, Account, ct);
			ExcelProc_Obj.setCellValueasStyle(book.getSheetAt(sheetidx).getRow(3), 3, Min_MicroDisc_Count, ct);
			ExcelProc_Obj.setCellValueasStyle(book.getSheetAt(sheetidx).getRow(4), 1, well_num, ct);
			ExcelProc_Obj.setCellValueasStyle(book.getSheetAt(sheetidx).getRow(4), 3, new String(Replicate_mfi + "%"), ct);
			ExcelProc_Obj.setCellValueasStyle(book.getSheetAt(sheetidx).getRow(5), 1, sample_num, ct);
			
			//
			CellStyle temp_ct = book.getSheetAt(sheetidx).getRow(5).getCell(0).getCellStyle();
			
			if(standard_num>0) {
				//#601 - Raw Data Excel Report 支援多國語系
				this.setI18nText(book.getSheetAt(sheetidx), 5, 2, temp_ct, "report.number_of_standard");
				ExcelProc_Obj.setCellValueasStyle(book.getSheetAt(sheetidx).getRow(5), 3, standard_num, ct);
			}
			
			if(posctrl_num>0) {
				//#601 - Raw Data Excel Report 支援多國語系
				this.setI18nText(book.getSheetAt(sheetidx), 5, 2, temp_ct, "report.number_of_pos_ctrl");
				ExcelProc_Obj.setCellValueasStyle(book.getSheetAt(sheetidx).getRow(5), 3, posctrl_num, ct);
			}
			
			if(control_num>0) {
				XSSFRow new_row = book.getSheetAt(sheetidx).createRow(6);
				//#601 - Raw Data Excel Report 支援多國語系
				this.setI18nText(book.getSheetAt(sheetidx), 6, 0, temp_ct, "report.number_of_control");
				ExcelProc_Obj.setCellValueasStyle(new_row, 1, control_num, ct);
			}
			
			if(negctrl_num>0) {
				XSSFRow new_row = book.getSheetAt(sheetidx).createRow(6);
				//#601 - Raw Data Excel Report 支援多國語系
				this.setI18nText(book.getSheetAt(sheetidx), 6, 0, temp_ct, "report.number_of_neg_ctrl");
				ExcelProc_Obj.setCellValueasStyle(new_row, 1, negctrl_num, ct);
			}
		}
	}
	
	/*==================================
	 * 
	 * SummaryResult Sheet Functions 
	 * 
	 =================================*/
	//#381: [CR20190104-7#3] DexipherII 程式和Excel資料輸出欄位排序，依照Well Type 順序顯示
	private Function<ReportTableItem, String> groupKey_sampleType_sampleSn_wellIdx = (item)->{	
    	String type = item.getSample().getWellType().name();
    	int sn = item.getSample().getWellSN();
    	int wellIdx = item.getAssayWell().getWellIdx();
    	return type+"##"+sn+"##"+wellIdx;
    };
    //#381: [CR20190104-7#3] DexipherII 程式和Excel資料輸出欄位排序，依照Well Type 順序顯示
    private Comparator<String> cmp_sampleType_sampleSN_wellIdx = (item1, item2) -> {
		
		final List<String> typeOrderDef = Arrays.asList(
				EAssayWellType.SAMPLE.name(),
				EAssayWellType.STANDARD.name(),
				EAssayWellType.CONTROL.name(),
				EAssayWellType.POS_CTRL.name(),
				EAssayWellType.NEG_CTRL.name(),
				EAssayWellType.RAW.name());

		int cmp = 0;
		
		String[] keys1 = item1.split("##");
		String[] keys2 = item2.split("##");
		
		// compare sample type
		int type1 = typeOrderDef.indexOf(keys1[0]);
		int type2 = typeOrderDef.indexOf(keys2[0]);
		cmp = type1 - type2;
		if (0!=cmp) return cmp;
		
		// compare sample sn
		int sn1 = Integer.valueOf(keys1[1]);
		int sn2 = Integer.valueOf(keys2[1]);
		cmp = sn1 - sn2;
		if (0!=cmp) return cmp;
		
		// compare well idx
		int idx1 = Integer.valueOf(keys1[2]);
		int idx2 = Integer.valueOf(keys2[2]);
		cmp = idx1 - idx2;
		if (0!=cmp) return cmp;
		
		return 0;    	
    };
    
	//#590 - 在Summary Report中，增加SpecimenID及PICODE TYPE/Desc欄位，公式顏色修正(true:灰底，false:白底)

    private static int SUMMARY_REPORT_PICODE_BEGIN_COL_IDX = 3;
	private static int SUMMARY_REPORT_DISC_COUNT_HEADER_ROW_IDX = 9;
    	
	private static int SUMMARY_REPORT_WELL_NAME_COL_IDX = 0;
	private static int SUMMARY_REPORT_SPECIMEN_ID_COL_IDX = 1;
	private static int SUMMARY_REPORT_WELL_TYPE_COL_IDX = 2;
	
	private static int SUMMARY_REPORT_MFI_TEMPLATE_ROW_IDX = 15;
	private static int SUMMARY_REPORT_MFI_TEMPLATE_ROW_SIZE =5;
	private static int SUMMARY_REPORT_MFI_TEMPLATE_COL_IDX = 0;
	private static int SUMMARY_REPORT_MFI_TEMPLATE_COL_SIZE = 3;
	
	private static int SUMMARY_REPORT_HEADER_SIZE = 5;
    private static int SUMMARY_REPORT_HEADER_PICODE_TYPE_ROW_OFFSET = 1;
    private static int SUMMARY_REPORT_HEADER_PICODE_DESC_ROW_OFFSET = 2;
    private static int SUMMARY_REPORT_HEADER_PICODE_ID_ROW_OFFSET = 3;
    
    //#381: [CR20190104-7#3] DexipherII 程式和Excel資料輸出欄位排序，依照Well Type 順序顯示
    //#590 - 在Summary Report中，增加SpecimenID及PICODE TYPE/Desc欄位，公式顏色修正(true:灰底，false:白底)
	private void summaryResult_create_header(XSSFSheet sheet, List<String> picodelist, int discCountHeaderRow, int mfiHeaderRow, int headerSize, int piCodeBeginCol) {
		
		AtomicInteger piCodeIdx = new AtomicInteger(piCodeBeginCol);
		
		
		CellStyle cs_picode = sheet.getRow(discCountHeaderRow+3).getCell(1).getCellStyle();
		
		picodelist.forEach(picode->{
			ExcelProc_Obj.setCellValueasStyle(sheet.getRow(discCountHeaderRow+SUMMARY_REPORT_HEADER_PICODE_ID_ROW_OFFSET), piCodeIdx.get(), picode, cs_picode);
			ExcelProc_Obj.setCellValueasStyle(sheet.getRow(discCountHeaderRow+SUMMARY_REPORT_HEADER_PICODE_ID_ROW_OFFSET+1), piCodeIdx.get(), "", ct);
			piCodeIdx.incrementAndGet();
		});
				
		
		for (int i=0; i<headerSize; i++) {
			ExcelProduce.copyRow(sheet, sheet, discCountHeaderRow+i, mfiHeaderRow+i, new HashMap<>());
		}
			
		//#601 - Raw Data Excel Report 支援多國語系
		this.setI18nText(sheet, mfiHeaderRow, 0, "assays.report.mfi_tablecolumn");
	
	}

	private void summaryResult_clear_mfi_template(XSSFSheet sheet, int beginRow, int rowSize, int beginCol, int colSize) {

		for (int r=beginRow; r<beginRow+rowSize; r++) {
			for (int c=beginCol; c<beginCol+colSize; c++) {
				sheet.getRow(r).createCell(c);
			}
		}		
	}
	
	//#371: excel output performance tunning
	//#381: [CR20190104-7#3] DexipherII 程式和Excel資料輸出欄位排序，依照Well Type 順序顯示
	//#590 - 在Summary Report中，增加SpecimenID及PICODE TYPE/Desc欄位，公式顏色修正(true:灰底，false:白底)
	private void set_SummaryReport_SummaryResult_Page(XSSFWorkbook book, int sheetidx, ObservableList<ReportTableItem> records) {
		
		XSSFSheet sheet = book.getSheetAt(sheetidx);

		//#601 - Raw Data Excel Report 支援多國語系
		book.setSheetName(sheetidx, I18N.get("report.summary_result"));
		
		Map<String, List<ReportTableItem>> map = records.stream()
			.flatMap(record->record.getChildItems().stream())
			.collect(Collectors.groupingBy(groupKey_sampleType_sampleSn_wellIdx));
		
		TreeMap<String, List<ReportTableItem>> sortedMap = new TreeMap<>(cmp_sampleType_sampleSN_wellIdx);
		sortedMap.putAll(map);

		final int mfiHeaderBeginRowIdx = SUMMARY_REPORT_DISC_COUNT_HEADER_ROW_IDX+SUMMARY_REPORT_HEADER_SIZE+sortedMap.size()+1;
		
		//#601 - Raw Data Excel Report 支援多國語系
		this.setI18nText(sheet, 8, 0, "report.result");
		this.setI18nText(sheet, 9, 0, "report.microdisc_count");
		this.setI18nText(sheet,10, 2, "assays.report.microdisc_type_tablecolumn");
		this.setI18nText(sheet,11, 2, "assays.report.microdisc_description_tablecolumn");
		this.setI18nText(sheet,12, 2, "assays.report.ncode_number_tablecolumn");
		this.setI18nText(sheet,13, 0, "assays.report.well_tablecolumn");
		this.setI18nText(sheet,13, 1, "run.sample_table_specimen_id");
		this.setI18nText(sheet,13, 2, "assays.report.well_type_tablecolumn");
		
		summaryResult_clear_mfi_template(sheet, 
				SUMMARY_REPORT_MFI_TEMPLATE_ROW_IDX, SUMMARY_REPORT_MFI_TEMPLATE_ROW_SIZE, 
				SUMMARY_REPORT_MFI_TEMPLATE_COL_IDX, SUMMARY_REPORT_MFI_TEMPLATE_COL_SIZE);
		summaryResult_create_header(sheet, piCodeList, SUMMARY_REPORT_DISC_COUNT_HEADER_ROW_IDX, mfiHeaderBeginRowIdx, SUMMARY_REPORT_HEADER_SIZE, SUMMARY_REPORT_PICODE_BEGIN_COL_IDX);
		
		int discCountDataBeginRowIdx = SUMMARY_REPORT_DISC_COUNT_HEADER_ROW_IDX+SUMMARY_REPORT_HEADER_SIZE;
		int mfiDataBeginRowIdx = mfiHeaderBeginRowIdx+SUMMARY_REPORT_HEADER_SIZE;
		
		AtomicInteger dataRowIdx = new AtomicInteger(0);
		
		sortedMap.forEach((key, list)->{
			
			XSSFRow countRow = sheet.createRow(discCountDataBeginRowIdx + dataRowIdx.get());
			XSSFRow mfiRow = sheet.createRow(mfiDataBeginRowIdx + dataRowIdx.get());
			
			for(int i=0;i<(SUMMARY_REPORT_PICODE_BEGIN_COL_IDX+piCodeList.size());i++) {
				ExcelProc_Obj.setCellValueasStyle(countRow, i, 0, ct);
				ExcelProc_Obj.setCellValueasStyle(mfiRow, i, 0, ct);
			}
			
			for(int i=0;i<list.size();i++) {
				ReportTableItem item = list.get(i);
				if (0==i) {
					ExcelProc_Obj.setCellValueasStyle(countRow, SUMMARY_REPORT_WELL_NAME_COL_IDX, item.getWellName(), ct);
					ExcelProc_Obj.setCellValueasStyle(countRow, SUMMARY_REPORT_SPECIMEN_ID_COL_IDX, getDescText(item.getSpecimenID()), ct);					
					ExcelProc_Obj.setCellValueasStyle(countRow, SUMMARY_REPORT_WELL_TYPE_COL_IDX, item.getWellType(), ct);
					
					ExcelProc_Obj.setCellValueasStyle(mfiRow, SUMMARY_REPORT_WELL_NAME_COL_IDX, item.getWellName(), ct);
					ExcelProc_Obj.setCellValueasStyle(mfiRow, SUMMARY_REPORT_SPECIMEN_ID_COL_IDX, getDescText(item.getSpecimenID()), ct);					
					ExcelProc_Obj.setCellValueasStyle(mfiRow, SUMMARY_REPORT_WELL_TYPE_COL_IDX, item.getWellType(), ct);
				}
				int colIdx = SUMMARY_REPORT_PICODE_BEGIN_COL_IDX + piCodeList.indexOf(item.getPiCode());
				ExcelProc_Obj.setCellValueasStyle(countRow, colIdx, item.getBeadCount(), ct);
				ExcelProc_Obj.setCellValueasStyle(mfiRow, colIdx, item.getMfi(), ct);
				
				//#590 - 在Summary Report中，增加SpecimenID及PICODE TYPE/Desc欄位，公式顏色修正(true:灰底，false:白底)
				XSSFRow piCodeTypeHeaderRow = sheet.getRow(SUMMARY_REPORT_DISC_COUNT_HEADER_ROW_IDX+SUMMARY_REPORT_HEADER_PICODE_TYPE_ROW_OFFSET);
				XSSFRow piCodeDescHeaderRow = sheet.getRow(SUMMARY_REPORT_DISC_COUNT_HEADER_ROW_IDX+SUMMARY_REPORT_HEADER_PICODE_DESC_ROW_OFFSET);
				ExcelProc_Obj.setCellValueasStyle(piCodeTypeHeaderRow, colIdx, getDescText(item.getBeadType()), ct);
				ExcelProc_Obj.setCellValueasStyle(piCodeDescHeaderRow, colIdx, getDescText(item.getBeadDesc()), ct);
				//#590 - 在Summary Report中，增加SpecimenID及PICODE TYPE/Desc欄位，公式顏色修正(true:灰底，false:白底)
				piCodeTypeHeaderRow = sheet.getRow(mfiHeaderBeginRowIdx+SUMMARY_REPORT_HEADER_PICODE_TYPE_ROW_OFFSET);
				piCodeDescHeaderRow = sheet.getRow(mfiHeaderBeginRowIdx+SUMMARY_REPORT_HEADER_PICODE_DESC_ROW_OFFSET);
				ExcelProc_Obj.setCellValueasStyle(piCodeTypeHeaderRow, colIdx, getDescText(item.getBeadType()), ct);
				ExcelProc_Obj.setCellValueasStyle(piCodeDescHeaderRow, colIdx, getDescText(item.getBeadDesc()), ct);

			}
			
			dataRowIdx.incrementAndGet();
		});
		
		//#474 - [CR20190417-2.7.7] 增Export Excel-Summary Result Tab formula欄位，若為定性Assay資訊
		if (null != this.protocol && EProtocolType.QUALITATIVE==this.protocol.getProtocolType()) {
			List<FormulaDesc> formulaList = new ArrayList<>();			
			String[] list = this.protocol.getConditions();
			if (null != list) {
				for (String s: list) {
					FormulaDesc formula = JsonUtil.fromJsonString(s, FormulaDesc.class);
					if (null != formula) formulaList.add(formula);
				}				
			}
			logger.debug("qualitative protocol formula size:{}", formulaList.size());
			
			if (!formulaList.isEmpty()) {
				int formulaBeginRowIdx = mfiHeaderBeginRowIdx+SUMMARY_REPORT_HEADER_SIZE+sortedMap.size()+1;
				summaryResult_write_formula_section(sheet, formulaBeginRowIdx, sortedMap, formulaList);
			}			
		}		
	}
	
		
	private void summaryResult_write_formula_section(XSSFSheet sheet, int beginIdx, Map<String, List<ReportTableItem>> data, List<FormulaDesc> formulaList) {
		
		int headerSize = summaryResult_create_formula_header(sheet, beginIdx, formulaList);		
		summaryResult_create_formula_content(sheet, beginIdx+headerSize, data, formulaList);
	}
	
	private int summaryResult_create_formula_header(XSSFSheet sheet, int beginIdx, List<FormulaDesc> formulaList) {

		int row = 0;
		XSSFRow xssRow = sheet.createRow(beginIdx+row);
		row++;
		//#601 - Raw Data Excel Report 支援多國語系
		this.setI18nText(sheet, xssRow.getRowNum(), 0, this.ct_header2, "protocol_detail.formula_tab");

		xssRow = sheet.createRow(beginIdx+row);
		row++;
		ExcelProc_Obj.setCellValueasStyle(xssRow, 0, "", this.ct_black);
		//#589 - 建立公式時，為每一公式建立一個編號，並在excel中使用此編號當成欄位說明 
		//#601 - Raw Data Excel Report 支援多國語系
		this.setI18nText(sheet, xssRow.getRowNum(), 1, this.ct_black, "protocol_detail.formula_tab.formula_col");

		for (int i=0; i<formulaList.size(); i++) {
			//#589 - 建立公式時，為每一公式建立一個編號，並在excel中使用此編號當成欄位說明 
			ExcelProc_Obj.setCellValueasStyle(xssRow, (2+i), String.valueOf(i+1) , this.ct_black);
		}
		
		xssRow = sheet.createRow(beginIdx+row);
		row++;
		//#601 - Raw Data Excel Report 支援多國語系
		this.setI18nText(sheet, xssRow.getRowNum(), 0, this.ct, "assays.report.well_tablecolumn");
		this.setI18nText(sheet, xssRow.getRowNum(), 1, this.ct, "assays.report.well_type_tablecolumn");
		
		for (int i=0; i<formulaList.size(); i++) {
			ExcelProc_Obj.setCellValueasStyle(xssRow, (2+i), formulaList.get(i).getCompleteFormula(), ct);
		}		
		
		return row;
	}
	
	private void summaryResult_create_formula_content(XSSFSheet sheet, int beginIdx,  Map<String, List<ReportTableItem>> data, List<FormulaDesc> formulaList) {
		Set<Entry<String, List<ReportTableItem>>> set = data.entrySet();
		Iterator<Entry<String, List<ReportTableItem>>> it = set.iterator();
		int row = 0;
		while(it.hasNext()) {
			Entry<String, List<ReportTableItem>> entry = it.next();
			summaryResult_create_formula_row(sheet, (beginIdx+row), entry.getValue(), formulaList);
			row++;
		}		
	}
	
	private void summaryResult_create_formula_row(XSSFSheet sheet, int beginIdx, List<ReportTableItem> itemList, List<FormulaDesc> formulaList) {
		
		if (itemList.isEmpty()) return;
		
		//prepare script runner and put variable in it.
		FormulaEvaluator runner = new FormulaEvaluator();		
		for (int i=0; i<itemList.size(); i++) {
			ReportTableItem item = itemList.get(i);
			runner.setVariable(item.getPiCode(), item.getMfi());
		}		
		
		XSSFRow xssRow = sheet.createRow(beginIdx);				
		ReportTableItem item = itemList.get(0);
		ExcelProc_Obj.setCellValueasStyle(xssRow, 0, item.getWellName(), ct);
		ExcelProc_Obj.setCellValueasStyle(xssRow, 1, item.getWellType(), ct);
		
		for (int i=0; i<formulaList.size();i++) {
			FormulaDesc desc = formulaList.get(i);
			runner.setFormulaDesc(desc);			
			int col = (2+i);			
			try {
				boolean result = runner.evaluate();
				if (result) {
					ExcelProc_Obj.setCellValueasStyle(xssRow, col, desc.getYesMappingMsg(), this.ct_pass);
				} else {
					ExcelProc_Obj.setCellValueasStyle(xssRow, col, desc.getNoMappingMsg(), this.ct_fail);					
				}				
			} catch (Exception ex) {
				ExcelProc_Obj.setCellValueasStyle(xssRow, col, "-", this.ct_align_center);
			}
		}		
	}
	
	/*==================================
	 * 
	 * SummaryReport Sheet Functions 
	 * 
	 =================================*/
	private String getDescText(LocalDate date) {
		if (null==date) {
			return "-";
		} else {
			return date.format(dateFormatter);
		}
	}
	private String getDescText(String text) {
		if (null==text || text.isEmpty()) 
			return "-";
		else 
			return text;
	}
	
	private void addSummryReport_Row(XSSFRow row, ReportTableItem item, int minMicroDiscCount, float maxMfiCV, boolean bSummaryRow) {

		for (int ci=0; ci<summaryReportColumns.size(); ci++) {
			
			CellStyle style = this.ct;
			
			String value = "";
			
			switch(summaryReportColumns.get(ci)) {
			case CancerType:
				value = getDescText(item.getCancerType());
				break;
			case Dilution:
				double dilution = item.getSample().getDilution();
				value = String.valueOf(dilution);				
				break;
			case MFI:
				value = String.valueOf(item.getMfi());
				break;
			case MFI_SD:
				if(bSummaryRow) {
					value = String.valueOf(item.getMfiSD());
				} else {
					value = "-";
				}				
				break;
			case MFI_CV:
				if(bSummaryRow) {
					value = String.valueOf(item.getMfiCV());
					if(maxMfiCV!=0) {
						if (item.getMfiCV()>=maxMfiCV) style = ct_err;
					}
				} else {
					value = "-";
				}
				break;
			case PatientDOB:
				value = getDescText(item.getPatientDOB());
				break;
			case PatientID:
				value = getDescText(item.getSampleDesc());				
				break;
			case PatientName:
				value = getDescText(item.getPatientName());
				break;
			case PiCode:
				value = item.getPiCode();
				break;
			case PiCodeAnalyte:
				value = getDescText(item.getBeadType());
				break;
			case PiCodeCount:
				if (item.getBeadCount() < minMicroDiscCount) style = ct_err;
				value = String.valueOf(item.getBeadCount());
				break;
			case PiCodeDesc:
				value = getDescText(item.getBeadDesc());
				break;
			case SpecimenID:
				value = getDescText(item.getSpecimenID());
				break;
			case Well:
				value = item.getWellName();
				break;
			case WellType:
				value = item.getWellType();
				break;
			default:
				break;			
			}			
			ExcelProc_Obj.setCellValueasStyle(row, ci, value, style);
		}
		
	}
	
	private void set_SummaryReport_SummaryReport_Page(XSSFWorkbook book, int sheetidx, ObservableList<ReportTableItem> records, int minMicroDiscCount, float maxMfiCV) {
		//=================================================
		// header 
		//=================================================
		XSSFSheet sheet = book.getSheetAt(sheetidx);
		
		//#601 - Raw Data Excel Report 支援多國語系
		book.setSheetName(sheetidx, I18N.get("report.summary_report"));
		this.setI18nText(sheet, 8, 0, "report.summary_data");
		
		// select the column appear
		CellStyle cs_title = book.getSheetAt(sheetidx).getRow(9).getCell(0).getCellStyle();
		cs_title.setWrapText(true);		
		
		//#545 - 點擊”Data”，出現的Assay訊息視窗中，表格中Portal功能相關的欄位，應與System中Portal選項開啟與否同步顯現或隱藏
		//#548 - 增加欄位”πCode Analyte”顯示”Blank, Analyte…”，並增加欄位”πCode Description”，拿掉欄位”Scan type”(V8)，Portal功能相關的欄位，與system中Portal選項開啟與否同步顯現或隱藏

		//clear title row
		for (int ci=0; ci<ESummaryReportColumn.values().length; ci++) {
			book.getSheetAt(sheetidx).getRow(9).createCell(ci);
		}

		//create title row
		summaryReportColumns.clear();
		summaryReportColumns.add(ESummaryReportColumn.WellType);
		summaryReportColumns.add(ESummaryReportColumn.PiCode);
		summaryReportColumns.add(ESummaryReportColumn.Well);
		summaryReportColumns.add(ESummaryReportColumn.PiCodeCount);
		summaryReportColumns.add(ESummaryReportColumn.MFI);
		summaryReportColumns.add(ESummaryReportColumn.SpecimenID);
		summaryReportColumns.add(ESummaryReportColumn.PatientID);		
		if (fullColumnMode) {
			summaryReportColumns.add(ESummaryReportColumn.CancerType);
			summaryReportColumns.add(ESummaryReportColumn.PatientName);
			summaryReportColumns.add(ESummaryReportColumn.PatientDOB);			
		} 
		//#577 - 定量assay(AssayKit/RUO)時，Dilution欄位皆顯示
		if (isQuantitativeAssay()) {
			summaryReportColumns.add(ESummaryReportColumn.Dilution);							
		}
		summaryReportColumns.add(ESummaryReportColumn.PiCodeAnalyte);
		summaryReportColumns.add(ESummaryReportColumn.PiCodeDesc);
		summaryReportColumns.add(ESummaryReportColumn.MFI_SD);
		summaryReportColumns.add(ESummaryReportColumn.MFI_CV);
		
		for (int ci=0; ci<summaryReportColumns.size(); ci++) {
			//#601 - Raw Data Excel Report 支援多國語系
			this.setI18nText(sheet,9,ci,cs_title,summaryReportColumns.get(ci).getLangKey());
		}
		
		//=================================================
		// data 
		//=================================================
		int itemRow = 10;	// start row
		for (ReportTableItem record: records) { // #381: [CR20190104-7#3] DexipherII 程式和Excel資料輸出欄位排序，依照Well Type 順序顯示
			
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
	
	/*==================================
	 * 
	 * SampleInfo Sheet Functions 
	 * 
	 =================================*/
	private void set_SummaryReport_SampleInfo_Page(XSSFWorkbook book, int sheetidx, ObservableList<ReportTableItem> records) {
		// =================================================
		// header
		// =================================================
		XSSFSheet sheet = book.getSheetAt(sheetidx);
		
		//#601 - Raw Data Excel Report 支援多國語系
		book.setSheetName(sheetidx, I18N.get("report.sample_information"));
		this.setI18nText(sheet, 10, 0, "report.sample_well");
		
		
		int headerRow = 11;
		//int headerCol = 2;
		CellStyle cs_title = book.getSheetAt(sheetidx).getRow(headerRow).getCell(0).getCellStyle();

		//clear title row
		for (int ci=0; ci<ESampleInfoColumn.values().length; ci++) {
			book.getSheetAt(sheetidx).getRow(11).createCell(ci);
		}
		
		//create title row
		sampleInfoColumns.clear();
		
		sampleInfoColumns.add(ESampleInfoColumn.WellType);
		sampleInfoColumns.add(ESampleInfoColumn.Well);
		sampleInfoColumns.add(ESampleInfoColumn.PatientID);
		
		//#577 - 定量assay(AssayKit/RUO)時，Dilution欄位皆顯示
		if (isQuantitativeAssay()) {
			sampleInfoColumns.add(ESampleInfoColumn.Dilution);				
		}
		
		for (int ci=0; ci<sampleInfoColumns.size(); ci++) {
			//#601 - Raw Data Excel Report 支援多國語系
			this.setI18nText(sheet, headerRow, ci, cs_title, sampleInfoColumns.get(ci).getLangKey());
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

			XSSFRow row = book.getSheetAt(sheetidx).createRow(itemRow++);
			
			for (int ci=0; ci<sampleInfoColumns.size(); ci++) {
				String value = "";
				
				switch (sampleInfoColumns.get(ci)) {
				case Dilution:
					double dilution = sample.getDilution();
					value = String.valueOf(dilution);
					break;
				case PatientID:
					value = record.getSampleDesc();
					break;
				case Well:
					for (AssayWell well : sample.getAssayWells()) {
						if (!value.isEmpty()) value += ",";
						value += Plate96Info.Index2Name(well.getWellIdx());
					}
					break;
				case WellType:
					value = record.getWellType();
					break;
				default:
					break;				
				}
				ExcelProc_Obj.setCellValueasStyle(row, ci, value, ct);
			}
		}
	}
	
	/*==================================
	 * 
	 * RawData Sheet Functions 
	 * 
	 =================================*/
	//#381: [CR20190104-7#3] DexipherII 程式和Excel資料輸出欄位排序，依照Well Type 順序顯示
	private SXSSFWorkbook set_SummaryReport_RawData_Page(XSSFWorkbook new_item,  int sheetidx, Assay assay, ObservableList<ReportTableItem> records) {
		// Set Data to Raw Data Page
		set_RawReportInfo(new_item, sheetidx, assay.getRawAssay().getAssayName(), ObjectConverter.convert(assay.getCreatedTS(), LocalDateTime.class));
		
		//採用streaming方式寫入大量資料
		SXSSFWorkbook sxsswb = new SXSSFWorkbook(new_item);
		// #370： Report excel report中，在raw sheet中mfi值應該是各bead的原始值;在summary report sheet中，一重複只需顯示一筆資料
		// 還原Assay的校正值		
    	CalibrationParameter calibParam = new CalibrationParameter();
    	calibParam.setSlope(assay.getRawAssay().getCalibrationFactor());
    	calibParam.setIntercept(assay.getRawAssay().getCalibrationBlank());
    	
    	AtomicInteger rowIdx = new AtomicInteger(8);
    	
    	records.forEach(sampleRecord->{
    		String piCode = sampleRecord.getPiCode();
    		List<ReportTableItem> list = sampleRecord.getChildItems();
    		list.forEach(wellRecord->{
    			String wellName = wellRecord.getWellName();
    			wellRecord.getBeads().forEach(bead->{
					// #370： Report excel report中，在raw sheet中mfi值應該是各bead的原始值;在summary report sheet中，一重複只需顯示一筆資料
					double mfi = BeadConvUtil.getMfiValue(bead);
					double calib_mfi = calibParam.calibrate(mfi);
					
					add_RawReportDataRow(sxsswb, sheetidx, rowIdx.get(), 
							wellName, 
							piCode, 
							bead.getFrameIdx(), 
							bead.getBeadIdx(), 
							(int)calib_mfi, // #370： Report excel report中，在raw sheet中mfi值應該是各bead的原始值;在summary report sheet中，一重複只需顯示一筆資料
							bead.getVersion()); //#364 - v6/v7 coexistence
							
					rowIdx.incrementAndGet();
    			});
    		});
    	});
		return sxsswb;
	}
	
	//
	public void Report_Create(Assay assay, ObservableList<ReportTableItem> records, int Min_MicroDisc_Count, float Replicate_mfi) {
		
		this.assay = assay;
		
		InputStream is = getClass().getClassLoader().getResourceAsStream("Report_Sample.xlsx");
		XSSFWorkbook new_item = ExcelProc_Obj.load(is);
		try {
			is.close();
		} catch (IOException ex) {
			logger.error("failed to close", ex);
		}
		
		// initial cell style
		this.ct = new_item.getSheetAt(0).getRow(2).getCell(1).getCellStyle();
		this.ct_black = new_item.getSheetAt(0).getRow(1).getCell(0).getCellStyle();

		this.ct_header1 = new_item.getSheetAt(0).getRow(0).getCell(0).getCellStyle();
		this.ct_header2 = new_item.getSheetAt(1).getRow(9).getCell(0).getCellStyle();	
		
		this.ct_align_center = new_item.getSheetAt(1).getRow(1).getCell(4).getCellStyle();
		this.ct_err = new_item.getSheetAt(1).getRow(2).getCell(4).getCellStyle();
		this.ct_pass = new_item.getSheetAt(1).getRow(3).getCell(4).getCellStyle();
		this.ct_fail = new_item.getSheetAt(1).getRow(4).getCell(4).getCellStyle();	
		this.ct_alert = new_item.getSheetAt(1).getRow(0).getCell(4).getCellStyle();
		
		
		// clear style template cells
		new_item.getSheetAt(1).getRow(0).createCell(4);
		new_item.getSheetAt(1).getRow(1).createCell(4); 
		new_item.getSheetAt(1).getRow(2).createCell(4);
		new_item.getSheetAt(1).getRow(3).createCell(4);
		new_item.getSheetAt(1).getRow(4).createCell(4);

		
		//#475 - [CR20190417-2.7.8] 新增 Export Excel-各Tab畫面，若此筆Assay資訊使用超過校正日期時，需在上方顯示紅色字樣 Calibration has been overdue XX day
		if (EExpiredFlag.EXPIRED==assay.getRawAssay().getExpiredFlag()) {
			for (int sheetIdx=0; sheetIdx<=3; sheetIdx++) {
				XSSFSheet sheet = new_item.getSheetAt(sheetIdx);
				//#601 - Raw Data Excel Report 支援多國語系
				setI18nText(sheet, 0, 2, ct_alert, "report.calibration_overdue_warning", assay.getRawAssay().getExpiredDay());
			}
		}
		
		// Set RawData Sheet Name
		if (radius<0) {
			//#601 - Raw Data Excel Report 支援多國語系
			new_item.setSheetName(0, I18N.get("report.raw_data"));
		} else {
			//#601 - Raw Data Excel Report 支援多國語系
			new_item.setSheetName(0, I18N.get("report.raw_data_with_radius", String.valueOf(radius) + "um"));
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
		set_SummaryReportInfo(new_item, 1, assay.getRawAssay().getAssayName(), 
				ObjectConverter.convert(assay.getCreatedTS(), LocalDateTime.class),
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

	//#474 - [CR20190417-2.7.7] 增Export Excel-Summary Result Tab formula欄位，若為定性Assay資訊
	public void setProtocol(Protocol protocol) {
		this.protocol = protocol;		
	}

	
	
	public enum ESummaryReportColumn {
		WellType("Well Type","assays.report.well_type_tablecolumn"),
		PiCode("πCode No.","assays.report.ncode_number_tablecolumn"),
		Well("Well", "assays.report.well_tablecolumn"),
		PiCodeCount("πCode\nCount", "assays.report.microdisc_count_tablecolumn") ,
		MFI("MFI", "assays.report.mfi_tablecolumn"),
		SpecimenID("Specimen ID", "run.sample_table_specimen_id"),
		PatientID("Patient ID", "assays.report.sample_description_tablecolumn"),
		CancerType("Cancer\nType", "run.sample_table_cancer_type"),
		PatientName("Patient\nName", "report.patient_name"),
		PatientDOB("Patient\nDOB", "report.patient_dob"),
		Dilution("Dilution", "assays.report.dilution_tablecolumn"),
		PiCodeAnalyte("πCode\nType", "assays.report.microdisc_type_tablecolumn"),
		PiCodeDesc("πCode\nDescription", "assays.report.microdisc_description_tablecolumn"),
		MFI_SD("MFI SD", "assays.report.mfi_sd_tablecolumn"),
		MFI_CV("MFI CV", "assays.report.mfi_cv_tablecolumn");
		
		private String name;
		private String langKey;
		
		ESummaryReportColumn(String name, String langKey) {
			this.name = name;
			this.langKey = langKey;
		}
		
		public String getName() {
			return name;
		}
		
		public String getLangKey() {
			return langKey;
		}
	}
	
	public enum ESampleInfoColumn {
		WellType("Well Type", "assays.report.well_type_tablecolumn"),
		Well("Well", "assays.report.well_tablecolumn"),
		PatientID("Patient ID", "assays.report.sample_description_tablecolumn"),
		Dilution("Dilution", "assays.report.dilution_tablecolumn");

		private String name;
		private String langKey;
		ESampleInfoColumn(String name, String langKey) {
			this.name = name;
			this.langKey = langKey;
		}
		
		public String getName() {
			return name;
		}	
		
		public String getLangKey() {
			return langKey;
		}		
	}
	
	//#601 - Raw Data Excel Report 支援多國語系
	private void setI18nText(XSSFSheet sheet, int row, int col, String key, Object...args) {
		CellStyle style = sheet.getRow(row).getCell(col).getCellStyle();
		ExcelProc_Obj.setCellValueasStyle(sheet.getRow(row), col, I18N.get(key, args), style);		
	}	
	private void setI18nText(XSSFSheet sheet, int row, int col, CellStyle style, String key, Object...args) {
		ExcelProc_Obj.setCellValueasStyle(sheet.getRow(row), col, I18N.get(key, args), style);		
	}

}
