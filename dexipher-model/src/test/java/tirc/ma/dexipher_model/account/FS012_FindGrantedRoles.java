package tirc.ma.dexipher_model.account;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.junit.Assert.assertThat;

import java.util.Collection;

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
import tirc.ma.dexipher_model.User;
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
@TestFeatureInfo(id="FS012", desc = "findGrantedRoles method")
@Transactional
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.dexipher_model.AccountModelImpl.class, type=TestType.Integration )
public class FS012_FindGrantedRoles extends TestMethodCollector {
	@Resource private AccountModel accountModel ;
	private Session session ;
	
	@Before
	public void init() {
		accountModel.refresh();
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN,  ELicense.RUO, null ) ;
	}

	@TestCaseInfo(input = "user", expected="find roles")
	@Test
	public void TC001()  {
		Collection<Role> roles = accountModel.findGrantedRoles(session, accountModel.findUserByAccount(session, "au1"));
		System.out.println(roles);
		
		assertThat(roles,is(notNullValue()));
		assertThat(roles.size(),is(1));
	}
	
	@TestCaseInfo(input = "null", expected="NullPointerException")
	@Test(expected=NullPointerException.class)
	public void TC002()  {
		Collection<Role> roles = accountModel.findGrantedRoles(session, null);
		System.out.println(roles);
	}
	@TestCaseInfo(input = "new User", expected="find nothing")
	@Test
	public void TC003()  {
		Collection<Role> roles = accountModel.findGrantedRoles(session, new User());
		System.out.println(roles);
		
		assertThat(roles,is(notNullValue()));
		assertThat(roles.size(),is(0));
	}
}
