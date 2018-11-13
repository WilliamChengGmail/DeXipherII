package tirc.pms1.pms1_web;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertThat;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.MethodSorters;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.test.context.junit4.SpringRunner;

import com.google.gson.Gson;

import tirc.authority.Session;
import tirc.ma.dexipher_model.AccountModel;
import tirc.ma.dexipher_model.Assay;
import tirc.ma.dexipher_model.AssaySample;
import tirc.ma.dexipher_model.EAnalyzerType;
import tirc.ma.dexipher_model.EAssayWellType;
import tirc.ma.dexipher_model.ELicense;
import tirc.ma.dexipher_model.RawAssay;
import tirc.tool.test_tool.TestCaseInfo;
import tirc.tool.test_tool.TestMethodCollector;
import tirc.tool.test_tool.TestReportInfo;
import tirc.tool.test_tool.TestType;

@RunWith(SpringRunner.class)
@SpringBootConfiguration
@EnableAspectJAutoProxy
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.dexipher_server.service.AssayController.class, type=TestType.Integration )
public class FS001_AssayController extends TestMethodCollector{
	private Session session;
	private Gson gson = new Gson();
	private String assayId = "test_assay_ID";
	@Before
	public void init() {
		//CREATE SESSION
		Map<String, Object> map = new HashMap<String, Object>();
		map.put("userID", AccountModel.PLEXBIO_ADMIN);
		map.put("password", AccountModel.PLEXBIO_ADMIN);
		map.put("licenseType", ELicense.RUO);
		map.put("sn", null);
		
		try {
			String response = Util.sendRequest(null,"POST","common/session",null,gson.toJson(map));
			if(response != null) {
				session = gson.fromJson(response, Session.class);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	@Test
	@TestCaseInfo(desc="create assay")
	public void TC001() throws Exception {
		//create assay object
		RawAssay rawAssay = new RawAssay() ;
		rawAssay.setAssayName( assayId + " name" );
		rawAssay.setCategory("test");
		rawAssay.setPlateID("PLATE_ID_003");
		rawAssay.setCalibrationFactor( 1 );
		rawAssay.setCalibrationBlank( 3 );
		rawAssay.setCalibrationTS( "2017-11-01 12:01:01" );
		rawAssay.setInstrumentSN("Plex100_103");
		rawAssay.setSoftwareVersion("1.0");
		rawAssay.setImageLibVersion("1.3");
		rawAssay.setFirmwareVersion("1.2");

		List<AssaySample> assaySamples = new ArrayList<AssaySample>()  ;
		AssaySample assaySample = new AssaySample() ;
		assaySample.setWellType(EAssayWellType.SAMPLE);
		assaySample.setWellSN(1);
		assaySample.setSampleDesc("12");
		assaySample.addAssayWells(1,2);
		assaySamples.add(assaySample) ;

		assaySample = new AssaySample() ;
		assaySample.setWellType(EAssayWellType.SAMPLE);
		assaySample.setWellSN(2);
		assaySample.setSampleDesc("34");
		assaySample.addAssayWells(3,4);
		assaySamples.add(assaySample) ;

		Assay assay = new Assay() ;
		assay.setAssaySamples(assaySamples);
		assay.setId( assayId );
		assay.setRawAssay(rawAssay);
		assay.setAnalyzerType( EAnalyzerType.RAW_ASSAY );
		
		String method = "POST";
		String url = "api/assay";
		Util.sendRequest(session,method,url,null,gson.toJson(assay));
	}
	@Test
	@TestCaseInfo(desc="find assay by id")
	public void TC002() throws Exception {
		String method = "GET";
		String url = "api/assay/" + assayId;
		Assay assay = null;
		
		String response = Util.sendRequest(session, method, url, null, null);
		
		if(response != null) {
			assay = gson.fromJson(response, Assay.class);
		}	
		System.out.println("Assay : "+gson.toJson(assay));
		assertThat(assay,is(notNullValue()));
	}
	@Test
	@TestCaseInfo(desc="delete assay by id")
	public void TC003() throws Exception {
		String method = "DELETE";
		String url = "api/assay/" + assayId;
		
		String response = Util.sendRequest(session, method, url, null, null);
	}
}