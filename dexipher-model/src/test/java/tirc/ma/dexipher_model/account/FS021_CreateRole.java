package tirc.ma.dexipher_model.account;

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
import tirc.ma.dexipher_model.Role;
import tirc.ma.dexipher_model.TestConfig;
import tirc.tool.linker.DuplicateException;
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
@TestFeatureInfo(id="FS021", desc = "createRole method")
@Transactional
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.dexipher_model.AccountModelImpl.class, type=TestType.Integration )
public class FS021_CreateRole extends TestMethodCollector {
	@Resource private AccountModel accountModel ;
	private Session session ;
	
	@Before
	public void init() {
		accountModel.refresh();
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN,  ELicense.RUO, null ) ;
	}

	@TestCaseInfo(input = "null object", expected="create fail and get NullPointerException")
	@Test(expected=NullPointerException.class)
	public void TC001() {
		accountModel.createRole(session,null);
	}
	@TestCaseInfo(input = "null object", expected="create fail and get IllegalArgumentException")
	@Test(expected=IllegalArgumentException.class)
	public void TC002() {
		accountModel.createRole(session,new Role());
	}
	@TestCaseInfo(input = "role", expected="create role" )
	@Test
	public void TC003() {
		Role role = new Role();
		role.setName("1234");
		accountModel.createRole(session, role);
		
		Role foundRole = accountModel.findRoleByID(session, role.getID());
		assertThat( foundRole, is(notNullValue()) ) ;
	}
	@TestCaseInfo(input = "role", expected="create fail and get DuplicateException" )
	@Test(expected=DuplicateException.class)
	public void TC004() {
		Role role = new Role();
		role.setName("1234");
		accountModel.createRole(session, role);
		accountModel.createRole(session, role);
	}
}
