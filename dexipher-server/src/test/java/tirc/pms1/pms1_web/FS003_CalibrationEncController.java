package tirc.pms1.pms1_web;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertThat;

import java.util.HashMap;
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
import tirc.ma.dexipher_model.CalibrationEnc;
import tirc.ma.dexipher_model.ELicense;
import tirc.tool.test_tool.TestCaseInfo;
import tirc.tool.test_tool.TestMethodCollector;
import tirc.tool.test_tool.TestReportInfo;
import tirc.tool.test_tool.TestType;

@RunWith(SpringRunner.class)
@SpringBootConfiguration
@EnableAspectJAutoProxy
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.dexipher_server.service.CalibrationEncController.class, type=TestType.Integration )
public class FS003_CalibrationEncController extends TestMethodCollector{
	private Session session;
	private Gson gson = new Gson();
	private String calibrationEncId = "test_calibration_Enc_ID";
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
	@TestCaseInfo(desc="create calibration enc")
	public void TC001() throws Exception {
		String kitId = "kit_id";
		String lotNumber = "lotNumber";
		CalibrationEnc ce = new CalibrationEnc() ;
		ce.setId(calibrationEncId);
		ce.setKitId(kitId);
		ce.setLotNumber(lotNumber);
		ce.setInstrumentModel("Plex100") ;
		ce.setLotId1(3346);
		ce.setLotId2(7789);
		ce.setSignalValue(new double[]{12,12,51,65,84,32} );
		ce.setUpperLimit(new double[]{12,12,51,65,84,32} );
		ce.setLowerLimit(new double[]{12,12,51,65,84,32} );
		ce.setExpirationDate("2017-12-30 12:45:00.000");
		
		String method = "POST";
		String url = "api/calibrationEnc" ;
		Util.sendRequest(session,method,url,null,gson.toJson(ce));
	}
	@Test
	@TestCaseInfo(desc="find calibrationEnc by id")
	public void TC002() throws Exception {
		String method = "GET";
		String url = "api/calibrationEnc/"+calibrationEncId ;
		String response = Util.sendRequest(session, method, url, null, null);
		CalibrationEnc ce = null;
		
		if(response != null) {
			ce = gson.fromJson(response, CalibrationEnc.class);
		}	
		System.out.println("CalibrationEnc : "+gson.toJson(ce));
		assertThat(ce,is(notNullValue()));
	}
}
