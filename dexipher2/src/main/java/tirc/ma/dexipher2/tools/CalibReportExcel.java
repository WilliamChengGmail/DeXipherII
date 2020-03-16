package tirc.ma.dexipher2.tools;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.commons.lang.StringUtils;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import tirc.ma.dexipher2.DeXipherUtil;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.tools.CalibDetail.CalibState;
import tirc.ma.dexipher_model.Calibration;
import tirc.tool.rdbasst.ObjectConverter;

public class CalibReportExcel {
	private static final Logger logger = LoggerFactory.getLogger(CalibReportExcel.class);
	
	private static String TEMPLATE_EXCEL_FILE = "cal_report_sample.xlsx";
	
	private DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
	private DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");;
	
	private enum ColumnEnum {
		DATE(0),
		READER_MODEL(1),
		READER_SN(2),
		FLUOR_RESULT(3),
		A1_RESULT(4),
		CALIB_SW_VER(5),
		D2_SW_VER(6),
		CALIB_KIT_SN(7),
		CALIB_KIT_EXPIRED_DATE(8),
		A1_X(9),
		A1_Y(10),
		A1_Z(11);
		
		private int idx= 0;
		private ColumnEnum(int idx) {
			this.idx = idx;
		}
		public int getIdx() {
			return this.idx;
		}		
	}
	
	
	private XSSFWorkbook xssbook;
	private ExcelProduce excelProc = new ExcelProduce();
	
	private CellStyle cs_normal;
	private CellStyle cs_number;
	private CellStyle cs_pass;
	private CellStyle cs_fail;
	
	private int rowIdx = 1;
	
	public CalibReportExcel() {		
	}
	
	public void setDateTimeFormatter(DateTimeFormatter dateTimeFormatter, DateTimeFormatter dateFormatter) {
		this.dateFormatter = dateFormatter;
		this.dateTimeFormatter = dateTimeFormatter;
	}
	
	
	public void init() {
		InputStream is = getClass().getClassLoader().getResourceAsStream(TEMPLATE_EXCEL_FILE);
		xssbook = excelProc.load(is);
		try { is.close(); } catch (IOException ex) {logger.error("failed to close", ex);}
		
		int[] pos = new int[]{0,1,0};
		cs_normal = xssbook.getSheetAt(pos[0]).getRow(pos[1]).getCell(pos[2]).getCellStyle();
		xssbook.getSheetAt(pos[0]).getRow(pos[1]).createCell(pos[2]);

		pos = new int[]{0,1,9};
		cs_number = xssbook.getSheetAt(pos[0]).getRow(pos[1]).getCell(pos[2]).getCellStyle();
		xssbook.getSheetAt(pos[0]).getRow(pos[1]).createCell(pos[2]);

		pos = new int[]{0,1,3};
		cs_pass = xssbook.getSheetAt(pos[0]).getRow(pos[1]).getCell(pos[2]).getCellStyle();
		xssbook.getSheetAt(pos[0]).getRow(pos[1]).createCell(pos[2]);

		pos = new int[]{0,1,4};
		cs_fail = xssbook.getSheetAt(pos[0]).getRow(pos[1]).getCell(pos[2]).getCellStyle();
		xssbook.getSheetAt(pos[0]).getRow(pos[1]).createCell(pos[2]);	
		
		//#604 - Calibration Report 支援多國語系
		for (ColumnEnum colType: ColumnEnum.values()) {
			int row = 0;
			int col = colType.getIdx();
			String msg = "";
			switch(colType) {
			case A1_RESULT:
				msg = "calib.report.a1_result";
				break;
			case A1_X:
				msg = "calib.report.a1_x";
				break;
			case A1_Y:
				msg = "calib.report.a1_y";
				break;
			case A1_Z:
				msg = "calib.report.a1_z";
				break;
			case CALIB_KIT_EXPIRED_DATE:
				msg = "calib.report.kit_expired_date";				
				break;
			case CALIB_KIT_SN:
				msg = "calib.report.kit_sn";				
				break;
			case CALIB_SW_VER:
				msg = "calib.report.lib_ver";				
				break;
			case D2_SW_VER:
				msg = "calib.report.d2_ver";				
				break;
			case DATE:
				msg = "calib.report.date";
				break;
			case FLUOR_RESULT:
				msg = "calib.report.fluor_result";
				break;
			case READER_MODEL:
				msg = "calib.report.reader_model";
				break;
			case READER_SN:
				msg = "calib.report.reader_sn";
				break;
			default:
				break;	
			}
			setI18nText(xssbook.getSheetAt(0), row, col, msg);
		}
		
	}
	
	//#601 - Raw Data Excel Report 支援多國語系
	private void setI18nText(XSSFSheet sheet, int row, int col, String key, Object...args) {
		CellStyle style = sheet.getRow(row).getCell(col).getCellStyle();
		excelProc.setCellValueasStyle(sheet.getRow(row), col, I18N.get(key, args), style);		
	}	
	
	public void addCalibRecord(Calibration record) {
		
		XSSFSheet sheet = xssbook.getSheetAt(0);
		XSSFRow row = sheet.createRow(rowIdx);
		
		CalibDetail detail = JsonUtil.fromJsonString(record.getDetail(), CalibDetail.class);
		
		//#551 - 所有時區統顯示格式
		String createdTs = StringUtils.defaultIfBlank(record.getCreatedTS(),"");
		if (!createdTs.isEmpty()) {
			LocalDateTime dateTime = ObjectConverter.convert(createdTs, LocalDateTime.class);
			createdTs = dateTime.format(dateTimeFormatter);
		}
		excelProc.setCellValueasStyle(row, ColumnEnum.DATE.getIdx(), createdTs , cs_normal);		
		excelProc.setCellValueasStyle(row, ColumnEnum.READER_MODEL.getIdx(), StringUtils.defaultIfBlank(record.getInstrumentModel(),""), cs_normal);
		excelProc.setCellValueasStyle(row, ColumnEnum.READER_SN.getIdx(), StringUtils.defaultIfBlank(record.getInstrumentSN(),""), cs_normal);
		
		String calib_kit_sn = record.getLotId();
		if (null!=calib_kit_sn && !calib_kit_sn.isEmpty()) {
			//#528 - Go to Calibrate頁面左邊資訊欄，"Kit Name"項目去掉，"Lot ID"項目改為"SN","CAL-00172”, 顯示"00172"
			calib_kit_sn = DeXipherUtil.getCalibEncSn(calib_kit_sn); 
		}
		excelProc.setCellValueasStyle(row, ColumnEnum.CALIB_KIT_SN.getIdx(), StringUtils.defaultIfBlank(calib_kit_sn,""), cs_normal);
				
		if (null != detail) {

			if (CalibState.NONE!=detail.getA1CalibState()) {
				if (CalibState.SUCCESS==detail.getA1CalibState()) {
					//#604 - Calibration Report 支援多國語系
					excelProc.setCellValueasStyle(row, ColumnEnum.A1_RESULT.getIdx(), I18N.get("common.pass"), cs_pass);				
				} else {
					//#604 - Calibration Report 支援多國語系
					excelProc.setCellValueasStyle(row, ColumnEnum.A1_RESULT.getIdx(), I18N.get("common.fail"), cs_fail);									
				}
				
				if (detail.getA1HomeX()>0) {
					excelProc.setCellValueasStyle(row, ColumnEnum.A1_X.getIdx(), String.valueOf(detail.getA1HomeX()), cs_number);
				}
				if (detail.getA1HomeY()>0) {
					excelProc.setCellValueasStyle(row, ColumnEnum.A1_Y.getIdx(), String.valueOf(detail.getA1HomeY()), cs_number);
				}
				if (detail.getA1HomeZ()>0) {
					excelProc.setCellValueasStyle(row, ColumnEnum.A1_Z.getIdx(), String.valueOf(detail.getA1HomeZ()), cs_number);
				}				
			}

			if (CalibState.NONE!=detail.getFluorCalibState()) {
				if (CalibState.SUCCESS==detail.getFluorCalibState()) {
					//#604 - Calibration Report 支援多國語系
					excelProc.setCellValueasStyle(row, ColumnEnum.FLUOR_RESULT.getIdx(), I18N.get("common.pass"), cs_pass);				
				} else {
					//#604 - Calibration Report 支援多國語系
					excelProc.setCellValueasStyle(row, ColumnEnum.FLUOR_RESULT.getIdx(), I18N.get("common.fail"), cs_fail);									
				}
			}
			
			excelProc.setCellValueasStyle(row, ColumnEnum.CALIB_SW_VER.getIdx(),  StringUtils.defaultIfBlank(detail.getCalibSwVer(),""), cs_normal);
			excelProc.setCellValueasStyle(row, ColumnEnum.D2_SW_VER.getIdx(),  StringUtils.defaultIfBlank(detail.getDexipherVer(),""), cs_normal);
			//#551 - 所有時區統顯示格式
			String expiredDate = StringUtils.defaultIfBlank(detail.getCalibKitExpiredDate(),"");
			if (!expiredDate.isEmpty()) {
				int pos = expiredDate.indexOf(" ");
				if (pos>=0) {
					expiredDate = expiredDate.substring(0, pos);
				}
				LocalDate date = ObjectConverter.convert(expiredDate, LocalDate.class);
				expiredDate = date.format(dateFormatter);
			}
			excelProc.setCellValueasStyle(row, ColumnEnum.CALIB_KIT_EXPIRED_DATE.getIdx(), expiredDate, cs_normal);			
			
		}		
		
		rowIdx++;
	}
	
	public void save2File(String path) {
		this.excelProc.writeFile(path, this.xssbook);
	}
	
	public static List<Calibration> filterRecords(List<Calibration> records, LocalDate from, LocalDate to) {
		
		return records.stream()
		.filter(item->{
			LocalDate date = ObjectConverter.convert(item.getCreatedTS(), LocalDateTime.class).toLocalDate();
			if (date.isEqual(from)) return true;
			if (date.isEqual(to)) return true;
			if (date.isAfter(from) && date.isBefore(to)) {
				return true;
			}
			return false;
		})
		.collect(Collectors.toList());
		
	}
}
