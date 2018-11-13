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
import tirc.ma.dexipher_model.EBeadType;
import tirc.ma.dexipher_model.ELicense;
import tirc.ma.dexipher_model.Panel;
import tirc.ma.dexipher_model.PanelBead;
import tirc.tool.test_tool.TestCaseInfo;
import tirc.tool.test_tool.TestMethodCollector;
import tirc.tool.test_tool.TestReportInfo;
import tirc.tool.test_tool.TestType;

@RunWith(SpringRunner.class)
@SpringBootConfiguration
@EnableAspectJAutoProxy
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.dexipher_server.service.PanelController.class, type=TestType.Integration )
public class FS009_PanelController extends TestMethodCollector{
	private Session session;
	private Gson gson = new Gson();
	private String panelId = "test_panel_ID";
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
	@TestCaseInfo(desc="create panel")
	public void TC001() throws Exception {
		//create panel object
		Panel panel = new Panel();
		panel.setId( panelId );
		panel.setPanelName( panelId+" Name" );
		panel.setPanelDesc("Panel D2 desc");

		List<PanelBead>panelBeads = new ArrayList<PanelBead>() ;
		panel.setPanelBeads(panelBeads);

		PanelBead pb1 = new PanelBead() ;
		pb1.setMaskId("ZQ_123");
		pb1.setBeadDesc("123 desc");
		pb1.setBeadType( EBeadType.ANALYTE );
		panelBeads.add(pb1) ;

		PanelBead pb2 = new PanelBead() ;
		pb2.setMaskId("ZQ_234");
		pb2.setBeadDesc("234 desc");
		pb2.setBeadType( EBeadType.ANALYTE );
		panelBeads.add(pb2) ;

		String method = "POST";
		String url = "api/panel";
		Util.sendRequest(session,method,url,null,gson.toJson(panel));
	}
	@Test
	@TestCaseInfo(desc="find panel by id")
	public void TC002() throws Exception {
		String method = "GET";
		String url = "api/panel/" + panelId;
		Panel panel = null;
		
		String response = Util.sendRequest(session, method, url, null, null);
		
		if(response != null) {
			panel = gson.fromJson(response, Panel.class);
		}	
		System.out.println("Panel : "+gson.toJson(panel));
		assertThat(panel,is(notNullValue()));
	}
	@Test
	@TestCaseInfo(desc="delete panel by id")
	public void TC003() throws Exception {
		String method = "DELETE";
		String url = "api/panel/" + panelId;
		
		Util.sendRequest(session, method, url, null, null);
	}
}