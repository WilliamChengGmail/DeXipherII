package tirc.ma.dexipher_adapter.lock;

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
import org.springframework.test.context.junit4.SpringRunner;

import tirc.authority.Session;
import tirc.ma.dexipher_model.AccountModel;
import tirc.ma.dexipher_model.ELicense;
import tirc.ma.dexipher_model.EProtocolType;
import tirc.ma.dexipher_model.LockModel;
import tirc.ma.dexipher_model.Protocol;
import tirc.ma.dexipher_model.ProtocolBeadDef;
import tirc.ma.dexipher_model.ProtocolModel;
import tirc.tool.test_tool.TestCaseInfo;

@RunWith(SpringRunner.class)
@SpringBootTest
@EnableAspectJAutoProxy
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class FS004_Alive {
	@Resource private AccountModel accountModel ;
	@Resource private ProtocolModel protocolModel ;
	@Resource private LockModel lockModel ;
	
	private Session session ;
	@Before
	public void init() {
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN,  ELicense.RUO, null ) ;
	}
	
	@Test
	@TestCaseInfo(input = "send alive after lock delay 10s", expected="unlock success")
	public void TC001() throws Exception {
		String protocolId = UUID.randomUUID().toString();
		
		createProtocol(protocolId);
		
		lockModel.lock(session, protocolId);
		
		//過十秒，發一個alive，防止被系統砍了
		Thread.sleep(10000);
		
		lockModel.alive(session);
		
		boolean result = lockModel.unlock(session, protocolId);
		
		assertThat(result, is(true));
	}
	
	@Test
	@TestCaseInfo(input = "send alive after lock delay 60s", expected="unlock fail")
	public void TC002() throws Exception {
		String protocolId = UUID.randomUUID().toString();
		
		createProtocol(protocolId);
		
		lockModel.lock(session, protocolId);
		
		//過六十秒，發一個alive，但此lock應該被系統砍了，所以unlock失敗
		Thread.sleep(60000);
		
		lockModel.alive(session);
		
		boolean result = lockModel.unlock(session, protocolId);
		
		assertThat(result, is(false));
	}
	
//	@Test
	@TestCaseInfo(input = "another session", expected="lock fail")
	public void TC003() throws Exception {
		String protocolId = UUID.randomUUID().toString();
		
		createProtocol(protocolId);
		
		lockModel.lock(session, protocolId);
		
		Session session2 = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN,  ELicense.RUO, null );
		
		boolean result = lockModel.lock(session2, protocolId);
		
		assertThat(result, is(false));
	}
	
	private void createProtocol(String id) {
		Protocol protocol = new Protocol() ;
		protocol.setId(id);
		protocol.setProtocolName(id+"_name");
		protocol.setPanelId("pid");
		protocol.setProtocolType( EProtocolType.QUALITATIVE );
		protocol.setProtocolDesc("test protocol");
		protocol.setConditions( new String[] {"ZB_2 >= 0","ZB_3 <=1"} );
		protocol.setBeadDefs(new ArrayList<ProtocolBeadDef>());
		protocolModel.create(session, protocol);
	}
}
