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
import tirc.ma.dexipher_model.DexipherModelException;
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
@EnableAspectJAutoProxy
@ContextConfiguration(classes={DexipherModelConfig.class, TestConfig.class})
@TestPropertySource("classpath:test.properties")
@TestFeatureInfo(id="FS001", desc = "createProtocol method")
@Transactional
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.dexipher_model.ProtocolModelImpl.class, type=TestType.Integration )
public class FS001_CreateProtocol extends TestMethodCollector {
	@Resource private ProtocolModel protocolModel ;
	@Resource private AccountModel accountModel ;
	private Session session ;

	@Before
	public void init() {
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN,  ELicense.RUO, null ) ;
	}

	@Test
	@TestCaseInfo(input = "protocol object", expected="adds new protocol")
	public void TC001() throws Exception {
		String id = UUID.randomUUID().toString();
		Protocol protocol = new Protocol() ;
		protocol.setId(id);
		protocol.setProtocolName("My Protocol");
		protocol.setPanelId("panelA1");
		protocol.setProtocolType( EProtocolType.QUALITATIVE );
		protocol.setProtocolDesc("Befoo's protocol");
		protocol.setConditions( new String[] {"ZB_2 >= 0","ZB_3 <=1"} );
		List<ProtocolBeadDef> beadDefs = new ArrayList<ProtocolBeadDef>() ;
		protocol.setBeadDefs(beadDefs);

		ProtocolBeadDef pbd1 = new ProtocolBeadDef() ;
		beadDefs.add(pbd1) ;
		pbd1.setMaskId("1015");
		pbd1.setBeadType( EBeadType.CONTROL );
		pbd1.setStandardUnit("ml");
		pbd1.setControlUnit("ul");
		pbd1.setStandardConcentration( new float[] { 2.3f, 4f, 4.1f } );
		pbd1.setControlConcentration( new float[] { 2.3f, 4f, 4.1f } );

		ProtocolBeadDef pbd2 = new ProtocolBeadDef() ;
		beadDefs.add(pbd2) ;
		pbd2.setMaskId("1015");
		pbd2.setBeadType( EBeadType.CONTROL );
		pbd2.setStandardUnit("ml");
		pbd2.setControlUnit("ul");
		pbd2.setStandardConcentration( new float[] { 2.3f, 4f, 4.1f } );
		pbd2.setControlConcentration( new float[] { 2.3f, 4f, 4.1f } );
		protocolModel.create(session, protocol);

		Protocol newProtocol = protocolModel.findByID(session, id ) ;
		assertThat( newProtocol, is(notNullValue()) ) ;
		assertThat( newProtocol.getProtocolName(), is(newProtocol.getProtocolName()) ) ;
		assertThat( newProtocol.getBeadDefs().size(), is(2) );
		for( float val : newProtocol.getBeadDefs().get(0).getControlConcentration() ) {
			System.out.println( val + "," );
		}
		for( String s : newProtocol.getConditions() ) {
			System.out.println( s + "," );
		}
	}
	@Test(expected=DexipherModelException.class)
	@TestCaseInfo(input = "protocol object with null protocol name", expected="DexipherModelException")
	public void TC002() throws Exception {
		String id = UUID.randomUUID().toString();
		Protocol protocol = new Protocol() ;
		protocol.setId(id);
		protocol.setPanelId("pid");
		protocol.setProtocolType( EProtocolType.QUALITATIVE );
		protocol.setProtocolDesc("Befoo's protocol");
		protocol.setConditions( new String[] {"ZB_2 >= 0","ZB_3 <=1"} );

		protocolModel.create(session, protocol);
	}

//	@Test(expected=DexipherModelException.class)
//	@TestCaseInfo(input = "protocol object with non-existent bead code ", expected="DexipherModelException")
//	public void TC003() throws Exception {
//		String id = UUID.randomUUID().toString();
//		Protocol protocol = new Protocol() ;
//		protocol.setId(id);
//		protocol.setProtocolName("My Protocol");
//		protocol.setPanelId("pid");
//		protocol.setProtocolType( EProtocolType.QUALITATIVE );
//		protocol.setProtocolDesc("Befoo's protocol");
//		protocol.setConditions( new String[] {"ZB_2 >= 0","ZB_3 <=1"} );
//		List<ProtocolBeadDef> beadDefs = new ArrayList<ProtocolBeadDef>() ;
//		protocol.setBeadDefs(beadDefs);
//
//		ProtocolBeadDef pbd1 = new ProtocolBeadDef() ;
//		beadDefs.add(pbd1) ;
//		pbd1.setMaskId("123456789");
//		pbd1.setBeadType( EBeadType.CONTROL );
//		pbd1.setStandardUnit("ml");
//		pbd1.setControlUnit("ul");
//		pbd1.setStandardConcentration( new float[] { 2.3f, 4f, 4.1f } );
//		pbd1.setControlConcentration( new float[] { 2.3f, 4f, 4.1f } );
//
//		protocolModel.create(session, protocol);
//	}
//	@Test(expected=IllegalArgumentException.class)
//	@TestCaseInfo(input = "protocol object with incorrect bead code ", expected="IllegalArgumentException")
//	public void TC004() throws Exception {
//		String id = UUID.randomUUID().toString();
//		Protocol protocol = new Protocol() ;
//		protocol.setId(id);
//		protocol.setProtocolName("My Protocol");
//		protocol.setPanelId("pid");
//		protocol.setProtocolType( EProtocolType.QUALITATIVE );
//		protocol.setProtocolDesc("Befoo's protocol");
//		protocol.setConditions( new String[] {"ZB_2 >= 0","ZB_3 <=1"} );
//		List<ProtocolBeadDef> beadDefs = new ArrayList<ProtocolBeadDef>() ;
//		protocol.setBeadDefs(beadDefs);
//
//		ProtocolBeadDef pbd1 = new ProtocolBeadDef() ;
//		beadDefs.add(pbd1) ;
//		pbd1.setMaskId("1009");
//		pbd1.setBeadType( EBeadType.CONTROL);
//		pbd1.setStandardUnit("ml");
//		pbd1.setControlUnit("ul");
//		pbd1.setStandardConcentration( new float[] { 2.3f, 4f, 4.1f } );
//		pbd1.setControlConcentration( new float[] { 2.3f, 4f, 4.1f } );
//
//		protocolModel.create(session, protocol);
//	}
//	@Test(expected=IllegalArgumentException.class)
//	@TestCaseInfo(input = "protocol object with ANALYTE bead type ", expected="IllegalArgumentException")
//	public void TC005() throws Exception {
//		String id = UUID.randomUUID().toString();
//		Protocol protocol = new Protocol() ;
//		protocol.setId(id);
//		protocol.setProtocolName("My Protocol");
//		protocol.setPanelId("pid");
//		protocol.setProtocolType( EProtocolType.QUALITATIVE );
//		protocol.setProtocolDesc("Befoo's protocol");
//		protocol.setConditions( new String[] {"ZB_2 >= 0","ZB_3 <=1"} );
//		List<ProtocolBeadDef> beadDefs = new ArrayList<ProtocolBeadDef>() ;
//		protocol.setBeadDefs(beadDefs);
//
//		ProtocolBeadDef pbd1 = new ProtocolBeadDef() ;
//		beadDefs.add(pbd1) ;
//		pbd1.setMaskId("1015");
//		pbd1.setBeadType( EBeadType.ANALYTE);
//		pbd1.setStandardUnit("ml");
//		pbd1.setControlUnit("ul");
//		pbd1.setStandardConcentration( new float[] { 2.3f, 4f, 4.1f } );
//		pbd1.setControlConcentration( new float[] { 2.3f, 4f, 4.1f } );
//
//		protocolModel.create(session, protocol);
//	}

}
