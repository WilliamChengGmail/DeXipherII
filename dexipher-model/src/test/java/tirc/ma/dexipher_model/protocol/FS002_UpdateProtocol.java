package tirc.ma.dexipher_model.protocol;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertThat;

import java.util.ArrayList;
import java.util.List;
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
import tirc.ma.dexipher_model.EBeadType;
import tirc.ma.dexipher_model.ELicense;
import tirc.ma.dexipher_model.EProtocolType;
import tirc.ma.dexipher_model.Protocol;
import tirc.ma.dexipher_model.ProtocolBeadDef;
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

@TestFeatureInfo(id="FS001", desc = "updateProtocol method")
@Transactional
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.dexipher_model.ProtocolModelImpl.class, type=TestType.Integration )
public class FS002_UpdateProtocol extends TestMethodCollector {
	@Resource private ProtocolModel protocolModel ;
	@Resource private AccountModel accountModel ;
	private Session session ;

	@Before
	public void init() {
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN,  ELicense.RUO, null ) ;
	}

	@Test
	@TestCaseInfo(input = "protocol object", expected="update protocol")
	public void TC001() throws Exception {
		String id = UUID.randomUUID().toString();
		Protocol protocol = new Protocol() ;
		protocol.setId(id);
		protocol.setProtocolName("My Protocol");
		protocol.setProtocolType( EProtocolType.QUALITATIVE );
		protocol.setProtocolDesc("Befoo's protocol");
		protocol.setConditions( new String[] {"ZB_2 >= 0","ZB_3 <=1"} );
		List<ProtocolBeadDef> beadDefs = new ArrayList<ProtocolBeadDef>() ;
		protocol.setBeadDefs(beadDefs);

		ProtocolBeadDef pbd1 = new ProtocolBeadDef() ;
		beadDefs.add(pbd1) ;
		pbd1.setMaskId("123456789");
		pbd1.setBeadType( EBeadType.CONTROL );
		pbd1.setStandardUnit("ml");
		pbd1.setControlUnit("ul");
		pbd1.setStandardConcentration( new float[] { 2.3f, 4f, 4.1f } );
		pbd1.setControlConcentration( new float[] { 2.3f, 4f, 4.1f } );
		protocolModel.create(session, protocol);

		Protocol newProtocol = protocolModel.findByID(session, id ) ;
		System.out.println( newProtocol.getCreatedTS() ) ;

		newProtocol.setProtocolDesc("Jim's desc");
		newProtocol.getBeadDefs().get(0).getControlConcentration()[0] = 5.5f ;
		protocolModel.update(session, newProtocol);

		Protocol protocol3 = protocolModel.findByID(session, id ) ;
		assertThat( protocol3, is(notNullValue()) ) ;
		assertThat( protocol3.getProtocolDesc(), is("Jim's desc") ) ;
		assertThat( protocol3.getBeadDefs().size(), is(1) );
		for( float val : protocol3.getBeadDefs().get(0).getControlConcentration() ) {
			System.out.println( val + "," );
		}
		for( String s : protocol3.getConditions() ) {
			System.out.println( s + "," );
		}
	}

}
