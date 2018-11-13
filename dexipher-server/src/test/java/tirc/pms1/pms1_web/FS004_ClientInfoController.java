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
import tirc.ma.dexipher_model.CalibrationEnc;
import tirc.ma.dexipher_model.ClientInfo;
import tirc.ma.dexipher_model.ELicense;
import tirc.ma.dexipher_model.ClientInfo.RunningStatus;
import tirc.tool.test_tool.TestCaseInfo;
import tirc.tool.test_tool.TestMethodCollector;
import tirc.tool.test_tool.TestReportInfo;
import tirc.tool.test_tool.TestType;

@RunWith(SpringRunner.class)
@SpringBootConfiguration
@EnableAspectJAutoProxy
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.dexipher_server.service.ClientInfoController.class, type=TestType.Integration )
public class FS004_ClientInfoController extends TestMethodCollector{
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
	@TestCaseInfo(desc="update client info")
	public void TC001() throws Exception {
		ClientInfo info = new ClientInfo();
		info.setClientId("dexipher - serial ID");
		info.setClientName("dexipher sw 1.0");
		info.setInstrumentSN("dexipher local machine");
		info.setMessage("SCAN");
		info.setUser("evan");
		info.setRawAssayId("d82241cd-1f1f-4f0a-867d-33dc15de76f8");
		info.setRunningStatus(RunningStatus.Running);
		info.setTimestamp(System.currentTimeMillis());
		
		
		String method = "POST";
		String url = "api/clientInfo" ;
		Util.sendRequest(session,method,url,null,gson.toJson(info));
	}
	@Test
	@TestCaseInfo(desc="find all client info")
	public void TC002() throws Exception {
		String method = "GET";
		String url = "api/clientInfo" ;
		String response = Util.sendRequest(session,method,url,null,null);
		
		List<ClientInfo> list = new ArrayList<ClientInfo>();
		if(response != null) {
			list = gson.fromJson(response, new TypeToken<List<ClientInfo>>(){}.getType());
		}	
		System.out.println("ClientInfos : "+gson.toJson(list));
		
		assertThat(list,is(notNullValue()));
		assertThat(list.size(),greaterThan(0));
	}
}
