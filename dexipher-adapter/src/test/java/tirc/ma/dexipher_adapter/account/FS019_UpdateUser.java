package tirc.ma.dexipher_adapter.account;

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
public class FS019_UpdateUser extends TestMethodCollector {
	@Resource
	private AccountModel accountModel ;
	private Session session ;

	@Before
	public void init() {
		accountModel.refresh();
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN, ELicense.RUO, null ) ;
	}

	@Test
	@TestCaseInfo(input = "user", expected="update user")
	public void TC001() throws Exception {
		User user = accountModel.findUserByAccount(session, "au1");
		String tmpData = user.getEmail();
		user.setEmail("xxx@mail.com");

		//update user
		accountModel.updateUser(session,user);
		
		user = accountModel.findUserByAccount(session, "au1");
		assertThat(user.getEmail(),is("xxx@mail.com"));
		
		//rollback
		user.setEmail(tmpData);
		accountModel.updateUser(session,user);
	}


}
