package tirc.pms1.pms1_web;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertThat;

import java.time.LocalDate;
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

import tirc.authority.DataObject;
import tirc.authority.Session;
import tirc.ma.dexipher_model.AccountModel;
import tirc.ma.dexipher_model.ELicense;
import tirc.ma.dexipher_model.KitEnc;
import tirc.tool.rdbasst.ObjectConverter;
import tirc.tool.test_tool.TestCaseInfo;
import tirc.tool.test_tool.TestMethodCollector;
import tirc.tool.test_tool.TestReportInfo;
import tirc.tool.test_tool.TestType;

@RunWith(SpringRunner.class)
@SpringBootConfiguration
@EnableAspectJAutoProxy
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.dexipher_server.service.KitEncController.class, type=TestType.Integration )
public class FS006_KitEncController extends TestMethodCollector{
	private Session session;
	private Gson gson = new Gson();
	private String kitEncId = "test_kit_enc_ID";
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
	@TestCaseInfo(desc="create kit enc")
	public void TC001() throws Exception {
		//create kitEnc object
		KitEnc kitEnc = new KitEnc();
		kitEnc.setId(kitEncId);
		kitEnc.setKitId("114");
		kitEnc.setLotNumber("11325");
		kitEnc.setKitName("Kit D");
		kitEnc.setAppName("App D");
		kitEnc.setAppMajor1(1);
		kitEnc.setAppMinor1(3);
		kitEnc.setAppMinor2(4);
		kitEnc.setAppBranch(7);
		kitEnc.setLotId1(879);
		kitEnc.setLotId2(973);
		kitEnc.setLotIdV2("1");
		kitEnc.setExpirationDate(ObjectConverter.convert(LocalDate.now(), String.class));
		
		String method = "POST";
		String url = "api/kitEnc";
		Util.sendRequest(session,method,url,null,gson.toJson(kitEnc));
	}
	@Test
	@TestCaseInfo(desc="find kit enc by id")
	public void TC002() throws Exception {
		String method = "GET";
		String url = "api/kitEnc/" + kitEncId;
		KitEnc kitEnc = null;
		
		String response = Util.sendRequest(session, method, url, null, null);
		
		if(response != null) {
			kitEnc = gson.fromJson(response, KitEnc.class);
		}	
		System.out.println("KitEnc : "+gson.toJson(kitEnc));
		assertThat(kitEnc,is(notNullValue()));
	}
	@Test
	@TestCaseInfo(desc="delete kit enc by id")
	public void TC003() throws Exception {
		String method = "DELETE";
		String url = "api/kitEnc/" + kitEncId;
		
		Util.sendRequest(session, method, url, null, null);
	}
}