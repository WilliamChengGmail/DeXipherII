package tirc.ma.dexipher_model.raw_assay;

import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.Matchers.greaterThan;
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
import tirc.ma.dexipher_model.ClientInfo;
import tirc.ma.dexipher_model.ClientInfo.RunningStatus;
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
public class FS002_UpdateClientInfo extends TestMethodCollector {
	@Resource private AccountModel accountModel ;
	@Resource private RawAssayModel rawAssayModel ;
	private Session session ;
	@Before
	public void init() {
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN,  ELicense.RUO, "dexipher_sn_123" ) ;
	}

	@Test
	@TestCaseInfo(input = "client info", expected="")
	public void TC001() throws Exception {
		ClientInfo info = new ClientInfo();
		info.setClientId("dexipher - serial ID");
		info.setClientName("dexipher sw 1.0");
		info.setInstrumentSN("dexipher local machine");
		info.setMessage("SCAN");
		info.setUser("evan");
		info.setRawAssayId("d82241cd-1f1f-4f0a-867d-33dc15de76f8");
		info.setRunningStatus(RunningStatus.Running);
		info.setTimestamp(System.currentTimeMillis());
		rawAssayModel.updateClientInfo(session, info);
		
		List<ClientInfo> infos = rawAssayModel.getAllClientInfo(session);
		assertThat(infos, notNullValue());
		assertThat(infos.size() , greaterThan(0));
		System.out.println("infos : "+infos);
	}
}
