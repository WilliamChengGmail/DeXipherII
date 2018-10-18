package tirc.ma.dexipher_adapter.account;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
public class FS001_FindUserPrivilege extends TestMethodCollector {
	@Resource private AccountModel accountModel ;
	private Session session ;
	@Before
	public void init() {
		accountModel.refresh();
	}

	private Map<EPrivilege, FunctionPrivilege> findUserPrivilege( Session session, String account ) {
		List<FunctionPrivilege> ups = accountModel.findUserPrivilege(session, account ) ;
		for( FunctionPrivilege fun : ups ) {
			System.out.println( fun );
		}
		Map<EPrivilege, FunctionPrivilege>map = new HashMap<EPrivilege, FunctionPrivilege>() ;
		for( FunctionPrivilege up : ups ) {
			map.put( up.getFunction(), up ) ;
		}
		return map ;
	}

	@Test
	@TestCaseInfo(input = "PLEXBIO_ADMIN account with BASE license by PLEXBIO_ADMIN", expected="all privileges is enabled")
	public void TC001()  {
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN,  ELicense.BASE , null) ;
		User user = accountModel.findUserByAccount(session, AccountModel.PLEXBIO_ADMIN ) ;
		Map<EPrivilege, FunctionPrivilege> ups = findUserPrivilege( session, user.getAccount() ) ;
		assertThat( ups.get(EPrivilege.F_UserManager_Create).isEnabled(), is(true) ) ;
		assertThat( ups.get(EPrivilege.F_RoleManager_Apply).isEnabled(), is(true) ) ;
		assertThat( ups.get(EPrivilege.F_Protocol_NewQualitative).isEnabled(), is(false) ) ;
		assertThat( ups.get(EPrivilege.F_MD_Qualitative_Create).isEnabled(), is(false) ) ;
	}

	@Test
	@TestCaseInfo(input = "PLEXBIO_ADMIN account with RUO license by PLEXBIO_ADMIN", expected="all privileges is enabled")
	public void TC002()  {
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN,  ELicense.RUO, null ) ;
		User user = accountModel.findUserByAccount(session, AccountModel.PLEXBIO_ADMIN ) ;
		Map<EPrivilege, FunctionPrivilege> ups = findUserPrivilege( session, user.getAccount() ) ;
		assertThat( ups.get(EPrivilege.F_UserManager_Create).isEnabled(), is(true) ) ;
		assertThat( ups.get(EPrivilege.F_RoleManager_Apply).isEnabled(), is(true) ) ;
		assertThat( ups.get(EPrivilege.F_Protocol_NewQualitative).isEnabled(), is(true) ) ;
		assertThat( ups.get(EPrivilege.F_MD_Qualitative_Create).isEnabled(), is(true) ) ;
	}

	@Test
	@TestCaseInfo(input = "au1 account with BASE license by PLEXBIO_ADMIN", expected="all User privileges is enabled")
	public void TC003()  {
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN,  ELicense.BASE, null ) ;
		User user = accountModel.findUserByAccount(session, "au1" ) ;
		Map<EPrivilege, FunctionPrivilege> ups = findUserPrivilege( session, user.getAccount() ) ;
		assertThat( ups.get(EPrivilege.F_UserManager_Create).isEnabled(), is(false) ) ;
		assertThat( ups.get(EPrivilege.F_RoleManager_Apply).isEnabled(), is(false) ) ;
		assertThat( ups.get(EPrivilege.F_Protocol_NewQualitative).isEnabled(), is(false) ) ;
		assertThat( ups.get(EPrivilege.F_MD_Qualitative_Create).isEnabled(), is(false) ) ;
	}

	@Test
	@TestCaseInfo(input = "au1 account with RUO license by PLEXBIO_ADMIN", expected="all User privileges is enabled")
	public void TC004()  {
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN,  ELicense.RUO, null ) ;
		User user = accountModel.findUserByAccount(session, "au1" ) ;
		Map<EPrivilege, FunctionPrivilege> ups = findUserPrivilege( session, user.getAccount() ) ;
		assertThat( ups.get(EPrivilege.F_UserManager_Create).isEnabled(), is(false) ) ;
		assertThat( ups.get(EPrivilege.F_RoleManager_Apply).isEnabled(), is(false) ) ;
		assertThat( ups.get(EPrivilege.F_Protocol_NewQualitative).isEnabled(), is(true) ) ;
		assertThat( ups.get(EPrivilege.F_MD_Qualitative_Create).isEnabled(), is(true) ) ;
	}

	@Test
	@TestCaseInfo(input = "am1 account with BASE license by PLEXBIO_ADMIN", expected="")
	public void TC005()  {
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN,  ELicense.BASE, null ) ;
		User user = accountModel.findUserByAccount(session, "am1" ) ;
		Map<EPrivilege, FunctionPrivilege> ups = findUserPrivilege( session, user.getAccount() ) ;
		assertThat( ups.get(EPrivilege.F_UserManager_Create).isEnabled(), is(false) ) ;
		assertThat( ups.get(EPrivilege.F_RoleManager_Apply).isEnabled(), is(false) ) ;
		assertThat( ups.get(EPrivilege.F_Protocol_NewQualitative).isEnabled(), is(false) ) ;
		assertThat( ups.get(EPrivilege.F_MD_Qualitative_Create).isEnabled(), is(false) ) ;
	}

	@Test
	@TestCaseInfo(input = "am1 account with RUO license by PLEXBIO_ADMIN", expected="")
	public void TC006()  {
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN,  ELicense.RUO, null ) ;
		User user = accountModel.findUserByAccount(session, "am1" ) ;
		Map<EPrivilege, FunctionPrivilege> ups = findUserPrivilege( session, user.getAccount() ) ;
		assertThat( ups.get(EPrivilege.F_UserManager_Create).isEnabled(), is(false) ) ;
		assertThat( ups.get(EPrivilege.F_RoleManager_Apply).isEnabled(), is(false) ) ;
		assertThat( ups.get(EPrivilege.F_Protocol_NewQualitative).isEnabled(), is(true) ) ;
		assertThat( ups.get(EPrivilege.F_MD_Qualitative_Create).isEnabled(), is(true) ) ;
	}
	@Test
	@TestCaseInfo(input = "null", expected="find nothing")
	public void TC007()  {
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN,  ELicense.RUO, null ) ;
		Map<EPrivilege, FunctionPrivilege> ups = findUserPrivilege( session, null ) ;
		
		assertThat( ups, is(notNullValue()) ) ;
		assertThat( ups.size(), is(0) ) ;
	}
	@Test
	@TestCaseInfo(input = "invalid string", expected="find nothing")
	public void TC008()  {
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN,  ELicense.RUO, null ) ;
		Map<EPrivilege, FunctionPrivilege> ups = findUserPrivilege( session, "1234" ) ;
		
		assertThat( ups, is(notNullValue()) ) ;
		assertThat( ups.size(), is(0) ) ;
	}
}
