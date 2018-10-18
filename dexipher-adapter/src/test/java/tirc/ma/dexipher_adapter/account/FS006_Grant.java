package tirc.ma.dexipher_adapter.account;

import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertThat;

import java.util.Collection;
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
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.dexipher_adapter.AccountAdapterModelImpl.class, type=TestType.Integration )
public class FS006_Grant extends TestMethodCollector {
	@Resource private AccountModel accountModel ;
	private Session session ;
	
	@Before
	public void init() {
		accountModel.refresh();
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN,  ELicense.RUO, null ) ;
	}

	@TestCaseInfo(input = "Role and Privilege", expected="grant successfully")
	@Test
	public void TC001()  {
		List<FunctionPrivilege> rps = accountModel.findRolePrivilege(session, "USER" ) ;
		Role role = accountModel.findRoleByName(session, "USER");
		
		for( FunctionPrivilege up : rps ) {
			if ( up.getMainMenu() == EPrivilege.M_Setting && up.getSubMenu() == EPrivilege.S_RoleManager && up.getFunction() == EPrivilege.F_RoleManager_Apply ) 
				assertThat( up.isEnabled(), is(false) ) ;
			
			if ( up.getMainMenu() == EPrivilege.M_Setting && up.getSubMenu() == EPrivilege.S_UserManager && up.getFunction() == EPrivilege.F_UserManager_Delete ) 				
				assertThat( up.isEnabled(), is(false) ) ;
		}
		accountModel.grant(session, role , EPrivilege.F_RoleManager_Apply);
		accountModel.grant(session, role, EPrivilege.F_UserManager_Delete);
		
		rps = accountModel.findRolePrivilege(session, role.getName() ) ;
		
		for( FunctionPrivilege up : rps ) {
			if ( up.getMainMenu() == EPrivilege.M_Setting && up.getSubMenu() == EPrivilege.S_RoleManager && up.getFunction() == EPrivilege.F_RoleManager_Apply ) 
				assertThat( up.isEnabled(), is(true) ) ;
			
			if ( up.getMainMenu() == EPrivilege.M_Setting && up.getSubMenu() == EPrivilege.S_UserManager && up.getFunction() == EPrivilege.F_UserManager_Delete ) 				
				assertThat( up.isEnabled(), is(true) ) ;
		}
		//rollback
		accountModel.revoke(session, role , EPrivilege.F_RoleManager_Apply);
		accountModel.revoke(session, role, EPrivilege.F_UserManager_Delete);
		
	}
	@TestCaseInfo(input = "Role and User", expected="grant successfully")
	@Test
	public void TC002()  {
		User au1 = accountModel.findUserByAccount(session, "au1");
		Role manager = accountModel.findRoleByName(session, "MANAGER");
		Collection<Role> roles = accountModel.findGrantedRoles(session,au1 );
		assertThat(roles.contains(manager),is(false));
		
		accountModel.grant(session, au1, manager);
		roles = accountModel.findGrantedRoles(session,au1 );
		assertThat(roles.contains(manager),is(true));
		
		//rollback
		accountModel.revoke(session, au1, manager);;
	}
}
