package tirc.ma.dexipher_model.panel;

import static org.hamcrest.CoreMatchers.nullValue;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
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
@TestFeatureInfo(id="FS005", desc = "findByName method")
@Transactional
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.dexipher_model.PanelModelImpl.class, type=TestType.Integration )
public class FS005_FindByName extends TestMethodCollector {
	@Resource private AccountModel accountModel ;
	@Resource private PanelModel panelModel ;
	private Session session ;

	@Before
	public void init() {
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN,  ELicense.RUO, null ) ;
	}

	@Test
	@TestCaseInfo(input = "existing panel name", expected="find panel")
	public void TC001()  {
		Panel panel= panelModel.findByName( session, "panelA1_Name" ) ;
		assertThat( panel, is(notNullValue()) ) ;
		assertThat( panel.getPanelDesc(), is("panelA1_Desc") ) ;
		assertThat( panel.getPanelBeads().size(), is(4) ) ;
	}
	@Test
	@TestCaseInfo(input = "non-existing panel name", expected="find nothing")
	public void TC002()  {
		Panel panel= panelModel.findByName( session, "panelA1_Name_XX" ) ;
		assertThat( panel, is(nullValue()) ) ;
	}
}
