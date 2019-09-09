package tirc.ma.dexipher2.unit_test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import tirc.ma.dexipher2.tools.CalibDetail;
import tirc.ma.dexipher2.tools.JsonUtil;
import tirc.ma.dexipher2.tools.CalibDetail.CalibState;
import tirc.ma.dexipher2.tools.CalibReportExcel;
import tirc.ma.dexipher_model.Calibration;

@RunWith(SpringRunner.class)
@SpringBootTest
public class CalibReportExcelTest {

	private static final Logger logger = LoggerFactory.getLogger(CalibReportExcelTest.class);

	@Test 
	public void generateExcelTest_001() {
		
		Calibration record = new Calibration();
		
		record.setCreatedTS("2019-07-15 14:29:23.477");
		record.setInstrumentModel("Plex100_v1.5");
		record.setInstrumentSN("12346789");
		record.setLotId("CAL-00092-0");
		
		CalibDetail detail = new CalibDetail();
		detail.setA1CalibState(CalibState.SUCCESS);
		detail.setA1HomeX(12000);
		detail.setA1HomeY(24000);
		detail.setA1HomeZ(36000);
		
		detail.setFluorCalibState(CalibState.FAIL);
		detail.setCalibKitExpiredDate("2019-12-15");
		detail.setCalibSwVer("v0.0.1");
		detail.setDexipherVer("v1.0.0");
		
		record.setDetail(JsonUtil.toJsonString(detail));
		
		CalibReportExcel calibReport = new CalibReportExcel();
		calibReport.init();
		calibReport.addCalibRecord(record);
		calibReport.save2File("D:\\My_Temp\\generateExcelTest_001.xlsx");		
	}
	
	@Test 
	public void generateExcelTest_002() {
		
		Calibration record = new Calibration();
		
		record.setCreatedTS("2019-07-15 14:29:23.477");
		record.setInstrumentModel("Plex100_v1.5");
		record.setInstrumentSN("12346789");
		record.setLotId("CAL-00092-0");
				
		CalibReportExcel calibReport = new CalibReportExcel();
		calibReport.init();
		calibReport.addCalibRecord(record);
		calibReport.save2File("D:\\My_Temp\\generateExcelTest_002.xlsx");		
	}
	
	@Test
	public void filterRecordTest_001() {
		
		List<Calibration> list = new ArrayList<>();
		
		Calibration record = new Calibration();		
		record.setCreatedTS("2019-07-15 14:29:23.477");
		list.add(record);
		record = new Calibration();		
		record.setCreatedTS("2019-07-14 14:29:23.477");
		list.add(record);		
		record = new Calibration();		
		record.setCreatedTS("2019-07-13 14:29:23.477");
		list.add(record);

		LocalDate from = LocalDate.parse("2019-07-15");
		LocalDate to = LocalDate.parse("2019-07-15");
		
		List<Calibration> result = CalibReportExcel.filterRecords(list, from, to);
		Assert.assertSame(result.size(),1);
		
		from = LocalDate.parse("2019-07-12");
		to = LocalDate.parse("2019-07-16");
		result = CalibReportExcel.filterRecords(list, from, to);
		Assert.assertSame(result.size(),3);

		from = LocalDate.parse("2019-07-16");
		to = LocalDate.parse("2019-07-12");
		result = CalibReportExcel.filterRecords(list, from, to);
		Assert.assertSame(result.size(),0);
		
		from = LocalDate.parse("2019-07-12");
		to = LocalDate.parse("2019-07-14");
		result = CalibReportExcel.filterRecords(list, from, to);
		Assert.assertSame(result.size(),2);

		from = LocalDate.parse("2019-07-14");
		to = LocalDate.parse("2019-07-15");
		result = CalibReportExcel.filterRecords(list, from, to);
		Assert.assertSame(result.size(),2);

	}
	
}
