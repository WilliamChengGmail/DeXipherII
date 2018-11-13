package tirc.pms1.pms1_web;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertThat;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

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
import tirc.ma.dexipher_model.Calibration;
import tirc.ma.dexipher_model.ELicense;
import tirc.tool.test_tool.TestCaseInfo;
import tirc.tool.test_tool.TestMethodCollector;
import tirc.tool.test_tool.TestReportInfo;
import tirc.tool.test_tool.TestType;

@RunWith(SpringRunner.class)
@SpringBootConfiguration
@EnableAspectJAutoProxy
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.dexipher_server.service.CalibrationController.class, type=TestType.Integration )
public class FS002_CalibrationController extends TestMethodCollector{
	private Session session;
	private Gson gson = new Gson();
	private String calibrationId = "test_calibration_ID";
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
	@TestCaseInfo(desc="create calibration ")
	public void TC001() throws Exception {
		String kitId = "kit_id";
		String model = "Plex100";
		Calibration calibration = new Calibration() ;
		calibration.setId(calibrationId);
		calibration.setKitId(kitId);
		calibration.setInstrumentModel(model);
		calibration.setInstrumentSN("12354") ;
		calibration.setCalibrationFactor( 0.5f ) ;
		calibration.setCalibrationBlank(123);
		calibration.setCreatorId("123");
		calibration.setCreatorName("befoo");
		calibration.setLotId("lot_id_12356");
		
		String method = "POST";
		String url = "api/calibration" ;
		Util.sendRequest(session, method, url, null, gson.toJson(calibration));
	}
	@Test
	@TestCaseInfo(desc="find calibration by id")
	public void TC002() throws Exception {
		String method = "GET";
		String url = "api/calibration/"+calibrationId ;
		String response = Util.sendRequest(session, method, url, null, null);
		Calibration c = null;
		
		if(response != null) {
			c = gson.fromJson(response, Calibration.class);
		}	
		System.out.println("Calibration : "+gson.toJson(c));
		assertThat(c,is(notNullValue()));
	}
}
