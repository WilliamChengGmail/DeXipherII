package tirc.ma.dexipher_model.account;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertThat;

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
import tirc.ma.dexipher_model.ELicense;
import tirc.ma.dexipher_model.EPrivilege;
import tirc.ma.dexipher_model.FunctionPrivilege;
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
@TestFeatureInfo(id="FS004", desc = "findRolePrivilege method" )
@Transactional
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.dexipher_model.AccountModelImpl.class, type=TestType.Integration )
public class FS004_FindRolePrivilege extends TestMethodCollector {
	@Resource private AccountModel accountModel ;
	private Session session ;
	@Before
	public void init() {
		accountModel.refresh();
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN,  ELicense.MD, null) ;
	}

	@Test
	public void test() {
	}

	@Test
	@TestCaseInfo(input = "user group", expected="privilege menu of user")
	public void TC001()  {
		long t1 = System.currentTimeMillis() ;
		List<FunctionPrivilege> ups = accountModel.findRolePrivilege(session, "USER" ) ;
		long t2 = System.currentTimeMillis() ;
		System.out.println( (t2-t1)/1000 );
		assertThat( ups.size(), is(50) ) ;
		for( FunctionPrivilege up : ups ) {
			if ( up.getMainMenu()== EPrivilege.M_Setting && up.getSubMenu() == EPrivilege.S_RoleManager && up.getFunction() == EPrivilege.F_RoleManager_Apply )
				assertThat( up.isEnabled(), is(false) ) ;
			if ( up.getMainMenu().equals("MM_Setting") && up.getSubMenu() == EPrivilege.S_User && up.getFunction() == EPrivilege.F_User_ChangePasswd)
				assertThat( up.isEnabled(), is(true) ) ;
			if ( up.getMainMenu().equals("MM_Setting") && up.getSubMenu() == EPrivilege.S_UserManager && up.getFunction() == EPrivilege.F_UserManager_Delete )
				assertThat( up.isEnabled(), is(false) ) ;
			System.out.println( up.toString() ) ;
		}
	}

	@Test
	@TestCaseInfo(input = "manager group", expected="privilege menu of manager")
	public void TC002()  {
		List<FunctionPrivilege> ups = accountModel.findRolePrivilege(session, "MANAGER" ) ;
		assertThat( ups.size(), is(50) ) ;
		for( FunctionPrivilege up : ups ) {
			if ( up.getMainMenu().equals("MM_Setting") && up.getSubMenu()== EPrivilege.S_RoleManager && up.getFunction() == EPrivilege.F_RoleManager_Apply )
				assertThat( up.isEnabled(), is(false) ) ;
			if ( up.getMainMenu().equals("MM_Setting") && up.getSubMenu()== EPrivilege.S_User && up.getFunction() == EPrivilege.F_User_ChangePasswd )
				assertThat( up.isEnabled(), is(true) ) ;
			if ( up.getMainMenu().equals("MM_Setting") && up.getSubMenu()== EPrivilege.S_UserManager && up.getFunction() == EPrivilege.F_UserManager_Delete )
				assertThat( up.isEnabled(), is(true) ) ;
			System.out.println( up.toString() ) ;
		}
	}
	@Test
	@TestCaseInfo(input = "invalid role name", expected="find nothing")
	public void TC003()  {
		List<FunctionPrivilege> ups = accountModel.findRolePrivilege(session, "1234" ) ;
		assertThat( ups, is(notNullValue()) ) ;
		assertThat( ups.size(), is(0) ) ;
	}
	@Test
	@TestCaseInfo(input = "null", expected="find nothing")
	public void TC004()  {
		List<FunctionPrivilege> ups = accountModel.findRolePrivilege(session, null ) ;
		assertThat( ups, is(notNullValue()) ) ;
		assertThat( ups.size(), is(0) ) ;
	}
}
