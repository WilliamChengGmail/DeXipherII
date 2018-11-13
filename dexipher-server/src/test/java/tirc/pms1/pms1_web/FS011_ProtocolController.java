package tirc.pms1.pms1_web;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertThat;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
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
import tirc.ma.dexipher_model.EBeadType;
import tirc.ma.dexipher_model.ELicense;
import tirc.ma.dexipher_model.EProtocolType;
import tirc.ma.dexipher_model.Panel;
import tirc.ma.dexipher_model.PanelBead;
import tirc.ma.dexipher_model.Protocol;
import tirc.ma.dexipher_model.ProtocolBeadDef;
import tirc.tool.test_tool.TestCaseInfo;
import tirc.tool.test_tool.TestMethodCollector;
import tirc.tool.test_tool.TestReportInfo;
import tirc.tool.test_tool.TestType;

@RunWith(SpringRunner.class)
@SpringBootConfiguration
@EnableAspectJAutoProxy
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.dexipher_server.service.ProtocolController.class, type=TestType.Integration )
public class FS011_ProtocolController extends TestMethodCollector{
	private Session session;
	private Gson gson = new Gson();
	private String protocolId = "test_protocol_ID";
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
	@TestCaseInfo(desc="create protocol")
	public void TC001() throws Exception {
		//create protocol object
		Protocol protocol = new Protocol() ;
		protocol.setId(protocolId);
		protocol.setProtocolName("My Protocol");
		protocol.setPanelId("panelA1");
		protocol.setProtocolType( EProtocolType.QUALITATIVE );
		protocol.setProtocolDesc("Befoo's protocol");
		protocol.setConditions( new String[] {"ZB_2 >= 0","ZB_3 <=1"} );
		List<ProtocolBeadDef> beadDefs = new ArrayList<ProtocolBeadDef>() ;
		protocol.setBeadDefs(beadDefs);

		String method = "POST";
		String url = "api/protocol";
		Util.sendRequest(session,method,url,null,gson.toJson(protocol));
	}
	@Test
	@TestCaseInfo(desc="find protocol by id")
	public void TC002() throws Exception {
		String method = "GET";
		String url = "api/protocol/" + protocolId;
		Protocol protocol = null;
		
		String response = Util.sendRequest(session, method, url, null, null);
		
		if(response != null) {
			protocol = gson.fromJson(response, Protocol.class);
		}	
		System.out.println("Protocol : "+gson.toJson(protocol));
		assertThat(protocol,is(notNullValue()));
	}
	@Test
	@TestCaseInfo(desc="delete protocol by id")
	public void TC003() throws Exception {
		String method = "DELETE";
		String url = "api/protocol/" + protocolId;
		
		Util.sendRequest(session, method, url, null, null);
	}
}