package tirc.ma.dexipher_model.account;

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
@TestFeatureInfo(id="FS025", desc = "findSessionByID method")
@Transactional
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.dexipher_model.AccountModelImpl.class, type=TestType.Integration )
public class FS025_FindSessionByID extends TestMethodCollector {
	@Resource private AccountModel accountModel ;
	
	@Before
	public void init() {
		accountModel.refresh();
	}

	@TestCaseInfo(input = "session id", expected="find session")
	@Test
	public void TC001()  {
		Session session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN,  ELicense.RUO, null ) ;
		Session foundSession = accountModel.findSessionByID(session.getId());
		assertThat( foundSession, is(notNullValue()) );
	}
	@TestCaseInfo(input = "invalid session id", expected="find nothing")
	@Test
	public void TC002()  {
		Session foundSession = accountModel.findSessionByID("1234");
		assertThat( foundSession, is(nullValue()) );
	}
}
