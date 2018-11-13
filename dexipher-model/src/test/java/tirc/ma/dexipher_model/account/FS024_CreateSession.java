package tirc.ma.dexipher_model.account;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertThat;

import java.util.UUID;

import javax.annotation.Resource;

import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.MethodSorters;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.transaction.annotation.Transactional;

import tirc.authority.Session;
import tirc.ma.dexipher_model.AccountModel;
import tirc.ma.dexipher_model.DexipherModelConfig;
import tirc.ma.dexipher_model.DexipherModelException;
import tirc.ma.dexipher_model.ELicense;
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
@TestFeatureInfo(id="FS023", desc = "createSession method")
@Transactional
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.dexipher_model.AccountModelImpl.class, type=TestType.Integration )
public class FS024_CreateSession extends TestMethodCollector {
	@Resource private AccountModel accountModel ;
	
	@Before
	public void init() {
		accountModel.refresh();
	}

	@TestCaseInfo(input = "account, password and license", expected="create session")
	@Test
	public void TC001()  {
		Session session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN,  ELicense.RUO, null ) ;
		assertThat( session, is(notNullValue()) );
	}
	
	@TestCaseInfo(input = "account, password, licenseType, softwareSn, licenseKey, hardwareSn", expected="create session")
	@Test
	public void TC002()  {
		String softwareSn = UUID.randomUUID().toString();
		String licenseKey = UUID.randomUUID().toString();
		String hardwareSn = UUID.randomUUID().toString(); 
		
		Session session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN,
				ELicense.RUO, softwareSn, licenseKey, hardwareSn ) ;
		
		assertThat( session, is(notNullValue()) );
	}
	
	@TestCaseInfo(input = "account, password, licenseType, softwareSn, licenseKey, hardwareSn", expected="create session failed")
	@Test(expected=DexipherModelException.class)
	public void TC003()  {
		String softwareSn = UUID.randomUUID().toString();
		String licenseKey = UUID.randomUUID().toString();
		String hardwareSn = UUID.randomUUID().toString(); 
		
		Session session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN,
				ELicense.RUO, softwareSn, licenseKey, hardwareSn ) ;
		
		assertThat( session, is(notNullValue()) );
		
		accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN,
				ELicense.RUO, softwareSn, licenseKey, UUID.randomUUID().toString() ) ;
	}
}
