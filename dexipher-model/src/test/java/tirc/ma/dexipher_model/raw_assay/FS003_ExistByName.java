package tirc.ma.dexipher_model.raw_assay;

import static org.hamcrest.CoreMatchers.is;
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
import tirc.ma.dexipher_model.RawAssayModel;
import tirc.ma.dexipher_model.TestConfig;
import tirc.tool.test_tool.TestCaseInfo;
import tirc.tool.test_tool.TestMethodCollector;
import tirc.tool.test_tool.TestReportInfo;
import tirc.tool.test_tool.TestType;

@RunWith(SpringRunner.class)
@SpringBootTest
@EnableAspectJAutoProxy
@ContextConfiguration(classes={DexipherModelConfig.class, TestConfig.class})
@TestPropertySource("classpath:test.properties")
@Transactional
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.dexipher_model.RawAssayModelImpl.class, type=TestType.Integration )
public class FS003_ExistByName extends TestMethodCollector {
	@Resource private RawAssayModel rawAssayModel ;
	@Resource private AccountModel accountModel ;
	private Session session ;
	
	@Before
	public void init() {
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN,  ELicense.RUO, null ) ;
	}

	@TestCaseInfo(input = "rawAssay name", expected="find exist name")
	@Test
	public void TC001()  {
		boolean result = rawAssayModel.existsByName(session, "assay_A2 assayName");	
		assertThat( result, is(true) )  ;
	}
	@TestCaseInfo(input = "invalid rawAssay name", expected="find nothing")
	@Test
	public void TC002()  {
		boolean result = rawAssayModel.existsByName(session, "assay_A123 assayName");
		assertThat( result, is(false) )  ;
	}
}