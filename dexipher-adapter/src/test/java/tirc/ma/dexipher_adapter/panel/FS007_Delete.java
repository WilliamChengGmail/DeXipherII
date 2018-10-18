package tirc.ma.dexipher_adapter.panel;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.Assert.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import javax.annotation.Resource;

import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.MethodSorters;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.transaction.annotation.Transactional;

import com.google.gson.Gson;

import tirc.authority.Session;
import tirc.ma.dexipher_model.AccountModel;
import tirc.ma.dexipher_model.DexipherModelConfig;
import tirc.ma.dexipher_model.EBeadType;
import tirc.ma.dexipher_model.ELicense;
import tirc.ma.dexipher_model.Panel;
import tirc.ma.dexipher_model.PanelBead;
import tirc.ma.dexipher_model.PanelModel;
import tirc.ma.dexipher_model.TestConfig;
import tirc.tool.test_tool.TestCaseInfo;
import tirc.tool.test_tool.TestFeatureInfo;
import tirc.tool.test_tool.TestMethodCollector;
import tirc.tool.test_tool.TestReportInfo;
import tirc.tool.test_tool.TestType;

@RunWith(SpringRunner.class)
@SpringBootTest
@EnableAspectJAutoProxy
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.dexipher_adapter.PanelAdapterModelImpl.class, type=TestType.Integration )
public class FS007_Delete extends TestMethodCollector {
	@Resource private AccountModel accountModel ;
	@Resource private PanelModel panelModel ;
	private Session session ;
	@Before
	public void init() {
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN,  ELicense.RUO , null) ;
	}

	@Test
	@TestCaseInfo(input = "existing panelID", expected="delete successfully")
	public void TC001() throws Exception {
		//create panel
		Panel panel = new Panel() ;
		String panelId = UUID.randomUUID().toString();
		panel.setId( panelId );
		panel.setPanelName( panelId + " name" );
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

		System.out.println("panel : "+new Gson().toJson(panel));
		panelModel.create(session, panel);
		
		panelModel.delete(session, panelId);
		panel = panelModel.findByID(session, panelId);
		assertThat( panel, is(nullValue())) ;
	}

	@Test(expected = NullPointerException.class)
	@TestCaseInfo(input = "null object", expected="delete nothing")
	public void TC002() {
		panelModel.delete(session, null);
	}

	@Test
	@TestCaseInfo(input = "Non-existent panelID", expected="delete nothing")
	public void TC003() {
		panelModel.delete(session, "panel_xx") ;
	}

}
