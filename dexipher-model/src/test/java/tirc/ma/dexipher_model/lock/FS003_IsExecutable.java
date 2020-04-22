package tirc.ma.dexipher_model.lock;

import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertThat;

import java.util.ArrayList;
import java.util.UUID;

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
import tirc.ma.dexipher_model.EProtocolType;
import tirc.ma.dexipher_model.LockModel;
import tirc.ma.dexipher_model.Protocol;
import tirc.ma.dexipher_model.ProtocolBeadDef;
import tirc.ma.dexipher_model.ProtocolModel;
import tirc.ma.dexipher_model.TestConfig;
import tirc.tool.test_tool.TestCaseInfo;
import tirc.tool.test_tool.TestFeatureInfo;

@RunWith(SpringRunner.class)
@SpringBootTest
@EnableAspectJAutoProxy
@ContextConfiguration(classes={DexipherModelConfig.class, TestConfig.class})
@TestPropertySource("classpath:test.properties")
@TestFeatureInfo(id="FS003", desc = "alive method")
@Transactional
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class FS003_IsExecutable {
	@Resource private AccountModel accountModel ;
	@Resource private ProtocolModel protocolModel ;
	@Resource private LockModel lockModel ;
	
	private Session session ;
	@Before
	public void init() {
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN,  ELicense.RUO, null ) ;
	}
	
	@Test
	@TestCaseInfo(input = "now session and another session", expected="executable")
	public void TC001() throws Exception {
		String protocolId = UUID.randomUUID().toString();
		
		createProtocol(protocolId);
		
		boolean result = lockModel.isExecutable(session, protocolId);
	
		assertThat(result, is(true));
		
		Session session2 = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN,  ELicense.RUO, null );
		
		result = lockModel.isExecutable(session2, protocolId);
		
		assertThat(result, is(true));
	}
	
	@Test
	@TestCaseInfo(input = "protocol id", expected="executable")
	public void TC002() throws Exception {
		String protocolId = UUID.randomUUID().toString();
		
		createProtocol(protocolId);
		
		lockModel.lock(session, protocolId);
		
		boolean result = lockModel.isExecutable(session, protocolId);
	
		assertThat(result, is(true));
	}
	
	@Test
	@TestCaseInfo(input = "another session", expected="unexecutable")
	public void TC003() throws Exception {
		String protocolId = UUID.randomUUID().toString();
		
		createProtocol(protocolId);
		
		lockModel.lock(session, protocolId);
		
		Session session2 = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN,  ELicense.RUO, null );
		
		boolean result = lockModel.isExecutable(session2, protocolId);
	
		assertThat(result, is(false));
	}
	
	private void createProtocol(String id) {
		Protocol protocol = new Protocol() ;
		protocol.setId(id);
		protocol.setProtocolName(id+"_name");
		protocol.setPanelId("pid");
		protocol.setProtocolType( EProtocolType.QUALITATIVE );
		protocol.setProtocolDesc("Befoo's protocol");
		protocol.setConditions( new String[] {"ZB_2 >= 0","ZB_3 <=1"} );
		protocol.setBeadDefs(new ArrayList<ProtocolBeadDef>());
		protocolModel.create(session, protocol);
	}
}
