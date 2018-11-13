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
import tirc.ma.dexipher_model.ELicense;
import tirc.ma.dexipher_model.EProtocolType;
import tirc.ma.dexipher_model.Protocol;
import tirc.ma.dexipher_model.ProtocolBeadDef;
import tirc.ma.dexipher_model.Role;
import tirc.tool.test_tool.TestCaseInfo;
import tirc.tool.test_tool.TestMethodCollector;
import tirc.tool.test_tool.TestReportInfo;
import tirc.tool.test_tool.TestType;

@RunWith(SpringRunner.class)
@SpringBootConfiguration
@EnableAspectJAutoProxy
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.dexipher_server.service.RoleController.class, type=TestType.Integration )
public class FS013_RoleController extends TestMethodCollector{
	private Session session;
	private Gson gson = new Gson();
	private String roleId = "test_role_ID";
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
	@TestCaseInfo(desc="create role")
	public void TC001() throws Exception {
		//create role object
		Role role = new Role();
		role.setID(roleId);
		role.setName("1234");
		
		String method = "POST";
		String url = "api/role";
		Util.sendRequest(session,method,url,null,gson.toJson(role));
	}
	@Test
	@TestCaseInfo(desc="find role by id")
	public void TC002() throws Exception {
		String method = "GET";
		String url = "api/role/" + roleId;
		Role role = null;
		
		String response = Util.sendRequest(session, method, url, null, null);
		
		if(response != null) {
			role = gson.fromJson(response, Role.class);
		}	
		System.out.println("Role : "+gson.toJson(role));
		assertThat(role,is(notNullValue()));
	}
	@Test
	@TestCaseInfo(desc="delete role by id")
	public void TC003() throws Exception {
		String method = "DELETE";
		String url = "api/role/" + roleId;
		
		Util.sendRequest(session, method, url, null, null);
	}
}