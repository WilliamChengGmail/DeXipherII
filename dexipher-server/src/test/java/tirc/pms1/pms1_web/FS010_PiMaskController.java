package tirc.pms1.pms1_web;

import static org.hamcrest.Matchers.greaterThan;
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
import com.google.gson.reflect.TypeToken;

import tirc.authority.Session;
import tirc.ma.dexipher_model.AccountModel;
import tirc.ma.dexipher_model.ELicense;
import tirc.ma.dexipher_model.PiMask;
import tirc.tool.test_tool.TestCaseInfo;
import tirc.tool.test_tool.TestMethodCollector;
import tirc.tool.test_tool.TestReportInfo;
import tirc.tool.test_tool.TestType;

@RunWith(SpringRunner.class)
@SpringBootConfiguration
@EnableAspectJAutoProxy
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.dexipher_server.service.PiMaskController.class, type=TestType.Integration )
public class FS010_PiMaskController extends TestMethodCollector{
	private Session session;
	private Gson gson = new Gson();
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
	@TestCaseInfo(desc="create piMask")
	public void TC001() throws Exception {
		//create piMask object
		PiMask piMask = new PiMask() ;
		piMask.setBeadCode("2");
		piMask.setId("ZA_3");
		piMask.setMaskGroup("ZA");
		
		String method = "POST";
		String url = "api/piMask";
		Util.sendRequest(session,method,url,null,gson.toJson(piMask));
	}
	@Test
	@TestCaseInfo(desc="find all piMask")
	public void TC002() throws Exception {
		String method = "GET";
		String url = "api/piMask";
		List<PiMask> list = new ArrayList<PiMask>();
		
		String response = Util.sendRequest(session,method,url,null,null);
		if(response != null)
			list = gson.fromJson(response, new TypeToken<List<PiMask>>(){}.getType());
				
		System.out.println("PiMask List: "+gson.toJson(list));
		assertThat(list,is(notNullValue()));
		assertThat(list.size(),greaterThan(0));
	}
}