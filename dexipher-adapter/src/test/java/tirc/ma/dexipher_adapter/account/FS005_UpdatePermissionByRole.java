package tirc.ma.dexipher_adapter.account;

import static org.hamcrest.Matchers.is;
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
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.dexipher_adapter.AccountAdapterModelImpl.class, type=TestType.Integration )
public class FS005_UpdatePermissionByRole extends TestMethodCollector {
	@Resource private AccountModel accountModel ;
	private Session session ;
	
	@Before
	public void init() {
		accountModel.refresh();
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN,  ELicense.RUO, null ) ;
	}

	@TestCaseInfo(input = "permission updated", expected="update permission successfully")
	@Test
	public void TC001()  {
		List<FunctionPrivilege> ups = accountModel.findRolePrivilege(session, "USER" ) ;
		assertThat( ups.size(), is(50) ) ;
		
		for( FunctionPrivilege up : ups ) {
			if ( up.getMainMenu() == EPrivilege.M_Setting && up.getSubMenu() == EPrivilege.S_User && up.getFunction() == EPrivilege.F_User_ChangePasswd)
				assertThat( up.isEnabled(), is(true) ) ;
			if ( up.getMainMenu() == EPrivilege.M_Setting && up.getSubMenu() == EPrivilege.S_RoleManager && up.getFunction() == EPrivilege.F_RoleManager_Apply ) {
				assertThat( up.isEnabled(), is(false) ) ;
				up.setEnabled(true);
			}
			if ( up.getMainMenu() == EPrivilege.M_Setting && up.getSubMenu() == EPrivilege.S_UserManager && up.getFunction() == EPrivilege.F_UserManager_Delete ) {				
				assertThat( up.isEnabled(), is(false) ) ;
				up.setEnabled(true);
			}
			System.out.println( up.toString() ) ;
		}
		accountModel.updatePermissionByRole(session, accountModel.findRoleByName(session,"USER"), ups);
		ups = accountModel.findRolePrivilege(session, "USER" ) ;
		
		for( FunctionPrivilege up : ups ) {
			if ( up.getMainMenu() == EPrivilege.M_Setting && up.getSubMenu() == EPrivilege.S_User && up.getFunction() == EPrivilege.F_User_ChangePasswd)
				assertThat( up.isEnabled(), is(true) ) ;
			if ( up.getMainMenu() == EPrivilege.M_Setting && up.getSubMenu() == EPrivilege.S_RoleManager && up.getFunction() == EPrivilege.F_RoleManager_Apply ) {
				assertThat( up.isEnabled(), is(true) ) ;
			}
			if ( up.getMainMenu() == EPrivilege.M_Setting && up.getSubMenu() == EPrivilege.S_UserManager && up.getFunction() == EPrivilege.F_UserManager_Delete ) {				
				assertThat( up.isEnabled(), is(true) ) ;
			}
			System.out.println( up.toString() ) ;
		}
		
		//rollback
		for( FunctionPrivilege up : ups ) {
			if ( up.getMainMenu() == EPrivilege.M_Setting && up.getSubMenu() == EPrivilege.S_RoleManager && up.getFunction() == EPrivilege.F_RoleManager_Apply ) {
				up.setEnabled(false);
			}
			if ( up.getMainMenu() == EPrivilege.M_Setting && up.getSubMenu() == EPrivilege.S_UserManager && up.getFunction() == EPrivilege.F_UserManager_Delete ) {				
				up.setEnabled(false);
			}
		}
		accountModel.updatePermissionByRole(session, accountModel.findRoleByName(session,"USER"), ups);
	}
}
