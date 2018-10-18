package tirc.ma.dexipher_model.panel;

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
import tirc.ma.dexipher_model.DexipherModelException;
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
@ContextConfiguration(classes={DexipherModelConfig.class, TestConfig.class})
@TestPropertySource("classpath:test.properties")
@TestFeatureInfo(id="FS001", desc = "createPanel method")
@Transactional
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.dexipher_model.PanelModelImpl.class, type=TestType.Integration )
public class FS001_CreatePanel extends TestMethodCollector {
	@Resource private AccountModel accountModel ;
	@Resource private PanelModel panelModel ;
	private Session session ;

	@Before
	public void init() {
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN,  ELicense.RUO ,null) ;
	}

	@Test
	@TestCaseInfo(input = "panel object", expected="adds new panel")
	public void TC001() throws Exception {
		Panel panel = new Panel() ;
		panel.setId( "panelD2" );
		panel.setPanelName( "Panel D2 Name" );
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
	}
	
	@Test(expected=DexipherModelException.class)
	@TestCaseInfo(input = "panel object with null panel name", expected="DexipherModelException")
	public void TC002() throws Exception {
		Panel panel = new Panel() ;
		panel.setId( UUID.randomUUID().toString() );
		panel.setPanelDesc("desc");

		panelModel.create(session, panel);
	}
	
	@Test(expected=DexipherModelException.class)
	@TestCaseInfo(input = "panel object with null bead code ", expected="DexipherModelException")
	public void TC003() throws Exception {
		Panel panel = new Panel() ;
		panel.setId( UUID.randomUUID().toString() );
		panel.setPanelName( "Panel Name" );
		panel.setPanelDesc("desc");

		List<PanelBead>panelBeads = new ArrayList<PanelBead>() ;
		panel.setPanelBeads(panelBeads);

		PanelBead pb1 = new PanelBead() ;
		pb1.setBeadDesc("123 desc");
		pb1.setBeadType( EBeadType.ANALYTE );
		panelBeads.add(pb1) ;
		
		panelModel.create(session, panel);
	}
}
