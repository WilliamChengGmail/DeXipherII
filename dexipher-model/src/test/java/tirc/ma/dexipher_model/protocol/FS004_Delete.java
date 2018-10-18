package tirc.ma.dexipher_model.protocol;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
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
import tirc.ma.dexipher_model.DexipherModelException;
import tirc.ma.dexipher_model.ELicense;
import tirc.ma.dexipher_model.Protocol;
import tirc.ma.dexipher_model.ProtocolModel;
import tirc.ma.dexipher_model.TestConfig;
import tirc.tool.test_tool.TestCaseInfo;
import tirc.tool.test_tool.TestFeatureInfo;
import tirc.tool.test_tool.TestMethodCollector;
import tirc.tool.test_tool.TestReportInfo;
import tirc.tool.test_tool.TestType;

@RunWith(SpringRunner.class)
@SpringBootTest
@TestPropertySource("classpath:test.properties")
@EnableAspectJAutoProxy
@ContextConfiguration(classes={DexipherModelConfig.class, TestConfig.class})
@TestFeatureInfo(id="FS004", desc = "delete method")
@Transactional
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.dexipher_model.ProtocolModelImpl.class, type=TestType.Integration )
public class FS004_Delete extends TestMethodCollector {
	@Resource private ProtocolModel protocolModel ;
	@Resource private AccountModel accountModel ;
	private Session session ;

	@Before
	public void init() {
		session = accountModel.createSession( "root", "root",  ELicense.RUO, null ) ;
		assertThat( session, is(notNullValue())) ;
	}

	@Test(expected=DexipherModelException.class)
	@TestCaseInfo(input = "the protocolID(protocol_A1) status=APPLIED ", expected="delete fail")
	public void TC001() throws Exception {
		String protocolID = "protocol_A1" ;
		Protocol protocol = protocolModel.findByID(session, protocolID ) ;
		assertThat( protocol, is(notNullValue())) ;
		protocolModel.delete(session, protocolID );
	}
	@Test
	@TestCaseInfo(input = "the protocolID(protocol_A2) ", expected="delete success")
	public void TC002() throws Exception {
		String protocolID = "protocol_A2" ;
		Protocol protocol = protocolModel.findByID(session, protocolID ) ;
		assertThat( protocol, is(notNullValue())) ;
		protocolModel.delete(session, protocolID );
		protocol = protocolModel.findByID(session, protocolID ) ;
		assertThat( protocol, is(nullValue())) ;
	}
}
