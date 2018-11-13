package tirc.pms1.pms1_web;

import static org.hamcrest.Matchers.is;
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
import tirc.ma.dexipher_model.ELicense;
import tirc.ma.dexipher_model.Nickname;
import tirc.tool.test_tool.TestCaseInfo;
import tirc.tool.test_tool.TestMethodCollector;
import tirc.tool.test_tool.TestReportInfo;
import tirc.tool.test_tool.TestType;

@RunWith(SpringRunner.class)
@SpringBootConfiguration
@EnableAspectJAutoProxy
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.dexipher_server.service.NicknameController.class, type=TestType.Integration )
public class FS008_NicknameController extends TestMethodCollector{
	private Session session;
	private Gson gson = new Gson();
	@Before
	public void init() {
		//CREATE SESSION
		Map<String, Object> map = new HashMap<String, Object>();
		map.put("userID", AccountModel.PLEXBIO_ADMIN);
		map.put("password", AccountModel.PLEXBIO_ADMIN);
		map.put("licenseType", ELicense.RUO);
		map.put("sn", "dexipher-sn");
		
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
	@TestCaseInfo(desc="set nickname")
	public void TC001() throws Exception {
		Nickname nickname = new Nickname();
		nickname.setId(session.getSn());
		nickname.setValue("test_nickname");
		
		String method = "POST";
		String url = "api/nickname";
		Util.sendRequest(session,method,url,null,gson.toJson(nickname));
	}
	@Test
	@TestCaseInfo(desc="get nickname")
	public void TC002() throws Exception {
		String method = "GET";
		String url = "api/nickname/"+session.getSn();
		String nickname = null;
		
		String response = Util.sendRequest(session, method, url, null, null);
		
		if(response != null) {
			nickname = gson.fromJson(response, String.class);
		}	
		System.out.println("Nickname : "+gson.toJson(nickname));
		assertThat(nickname,is("test_nickname"));
	}
}