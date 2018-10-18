package tirc.ma.dexipher_model.panel;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertThat;

import java.util.ArrayList;
import java.util.List;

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
@TestFeatureInfo(id="FS006", desc = "update panel method")
@Transactional
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.dexipher_model.PanelModelImpl.class, type=TestType.Integration )
public class FS006_Update extends TestMethodCollector {
	@Resource private AccountModel accountModel ;
	@Resource private PanelModel panelModel ;
	private Session session ;

	@Before
	public void init() {
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN,  ELicense.RUO , null) ;
	}

	@Test
	@TestCaseInfo(input = "panel object", expected="update panel")
	public void TC001() throws Exception {
		Panel panel = panelModel.findByID(session, "panelA2");
		panel.setPanelName( "panelA2_Name_Update" );
		panel.setPanelDesc("panelA2_Desc_Update");
		panelModel.update(session, panel);
		
		panel = panelModel.findByID(session, "panelA2");
		assertThat( panel, is(notNullValue()) ) ;
		assertThat( panel.getPanelName(), is("panelA2_Name_Update") ) ;
		assertThat( panel.getPanelDesc(), is("panelA2_Desc_Update") ) ;
	}
	
	@Test(expected=DexipherModelException.class)
	@TestCaseInfo(input = "panel object with null panel name", expected="DexipherModelException")
	public void TC002() throws Exception {
		Panel panel = new Panel() ;
		panel.setId( "panelA1" );
		panel.setPanelDesc("desc");

		panelModel.update(session, panel);
	}
	
	@Test(expected=DexipherModelException.class)
	@TestCaseInfo(input = "panel object with null bead code ", expected="DexipherModelException")
	public void TC003() throws Exception {
		Panel panel = new Panel() ;
		panel.setId( "panelA1" );
		panel.setPanelName( "Panel Name" );
		panel.setPanelDesc("desc");

		List<PanelBead>panelBeads = new ArrayList<PanelBead>() ;
		panel.setPanelBeads(panelBeads);

		PanelBead pb1 = new PanelBead() ;
		pb1.setBeadDesc("123 desc");
		pb1.setBeadType( EBeadType.ANALYTE );
		panelBeads.add(pb1) ;
		
		panelModel.update(session, panel);
	}
	
	@Test(expected=DexipherModelException.class)
	@TestCaseInfo(input = "panel object with non-existent bead code ", expected="DexipherModelException")
	public void TC004() throws Exception {
		Panel panel = new Panel() ;
		panel.setId( "panelA1"  );
		panel.setPanelName( "Panel Name" );
		panel.setPanelDesc("desc");

		List<PanelBead>panelBeads = new ArrayList<PanelBead>() ;
		panel.setPanelBeads(panelBeads);

		PanelBead pb1 = new PanelBead() ;
		pb1.setMaskId("ZQ_587");
		pb1.setBeadDesc("123 desc");
		pb1.setBeadType( EBeadType.ANALYTE );
		panelBeads.add(pb1) ;
		
		panelModel.update(session, panel);
	}
}
