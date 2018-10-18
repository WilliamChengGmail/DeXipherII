package tirc.ma.dexipher_model.panel;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.Assert.assertThat;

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
import tirc.ma.dexipher_model.ELicense;
import tirc.ma.dexipher_model.Panel;
import tirc.ma.dexipher_model.PanelModel;
import tirc.ma.dexipher_model.TestConfig;
import tirc.tool.test_tool.TestCaseInfo;
import tirc.tool.test_tool.TestFeatureInfo;
import tirc.tool.test_tool.TestMethodCollector;
import tirc.tool.test_tool.TestReportInfo;
import tirc.tool.test_tool.TestType;

@RunWith(SpringRunner.class)
@SpringBootTest
@TestPropertySource("classpath:test.properties")
@EnableAspectJAutoProxy
@ContextConfiguration(classes={DexipherModelConfig.class, TestConfig.class})
@TestFeatureInfo(id="FS002", desc = "findPanelByID method")
@Transactional
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.dexipher_model.PanelModelImpl.class, type=TestType.Integration )
public class FS002_FindPanelByID extends TestMethodCollector {
	@Resource private AccountModel accountModel ;
	@Resource private PanelModel panelModel ;
	private Session session ;

	@Before
	public void init() {
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN,  ELicense.RUO, null ) ;
	}

	@Test
	@TestCaseInfo(input = "existing panelID", expected="find Panel")
	public void TC001() throws Exception {
		Panel panel = panelModel.findByID(session, "panelA1" ) ;
		assertThat( panel, is(notNullValue()) ) ;
		assertThat( panel.getPanelName(), is("panelA1_Name") ) ;
		assertThat( panel.getPanelDesc(), is("panelA1_Desc") ) ;
		assertThat( panel.getPanelBeads().size(), is(4) ) ;
		System.out.println( panel ) ;
	}

	@Test
	@TestCaseInfo(input = "null object", expected="return null")
	public void TC002() {
		Panel panel = panelModel.findByID(session, null) ;
		assertThat( panel, is(nullValue())) ;
	}

	@Test
	@TestCaseInfo(input = "Non-existent panelID", expected="return null")
	public void TC003() {
		Panel panel = panelModel.findByID(session, "panel_xx") ;
		assertThat( panel, is(nullValue())) ;
	}

}
