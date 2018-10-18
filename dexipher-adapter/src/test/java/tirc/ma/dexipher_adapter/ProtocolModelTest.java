package tirc.ma.dexipher_adapter;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import javax.annotation.Resource;

import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.MethodSorters;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.transaction.annotation.Transactional;

import tirc.authority.Session;
import tirc.ma.dexipher_model.AccountModel;
import tirc.ma.dexipher_model.DexipherModelConfig;
import tirc.ma.dexipher_model.EBeadType;
import tirc.ma.dexipher_model.EFrameFormat;
import tirc.ma.dexipher_model.EFrameType;
import tirc.ma.dexipher_model.ELicense;
import tirc.ma.dexipher_model.EProtocolType;
import tirc.ma.dexipher_model.Protocol;
import tirc.ma.dexipher_model.ProtocolAbstract;
import tirc.ma.dexipher_model.ProtocolBeadDef;
import tirc.ma.dexipher_model.ProtocolModel;
import tirc.tool.test_tool.CaseResultCollector;

@RunWith(SpringRunner.class)
@SpringBootTest
@Transactional
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@ContextConfiguration(classes={TestConfig.class})
public class ProtocolModelTest extends CaseResultCollector{
	private static final Logger logger = LoggerFactory.getLogger( PiMaskModelTest.class ) ;
	@Resource private AccountModel accountModel ;
	@Resource private ProtocolModel protocolModel ;
	
	private Session session ;

	@Before
	public void init() {
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN, ELicense.valueOf("RUO"), null ) ;
	}
	
//	@Test
//	public void TC001() throws Exception{
//		
//		//*** find ***
//		List<String> list = protocolModel.find(session, null, null, null, null);
//		for(String id:list) {
//			logger.debug("id : "+id);
//		}
//		assertTrue(list.size() > 0);
//		
//		//*** create ***
//		String id = UUID.randomUUID().toString();
//		Protocol protocol = new Protocol() ;
//		protocol.setID(id);
//		protocol.setProtocolName("My Protocol");
//		protocol.setPanelID("pid");
//		protocol.setType( EProtocolType.QUALITATIVE );
//		protocol.setDesc("Befoo's protocol");
//		protocol.setConditions( new String[] {"ZB_2 >= 0","ZB_3 <=1"} );
//		List<ProtocolBeadDef> beadDefs = new ArrayList<ProtocolBeadDef>() ;
//		protocol.setBeadDefs(beadDefs);
//
//		ProtocolBeadDef pbd1 = new ProtocolBeadDef() ;
//		beadDefs.add(pbd1) ;
//		pbd1.setBeadCode("123456789");
//		pbd1.setBeadType( EBeadType.CONTROL );
//		pbd1.setStandardUnit("ml");
//		pbd1.setControlUnit("ul");
//		pbd1.setStandardConcentration( new float[] { 2.3f, 4f, 4.1f } );
//		pbd1.setControlConcentration( new float[] { 2.3f, 4f, 4.1f } );
//
//		ProtocolBeadDef pbd2 = new ProtocolBeadDef() ;
//		beadDefs.add(pbd2) ;
//		pbd2.setBeadCode("123456789");
//		pbd2.setBeadType( EBeadType.CONTROL );
//		pbd2.setStandardUnit("ml");
//		pbd2.setControlUnit("ul");
//		pbd2.setStandardConcentration( new float[] { 2.3f, 4f, 4.1f } );
//		pbd2.setControlConcentration( new float[] { 2.3f, 4f, 4.1f } );
//		protocolModel.create(session, protocol);
//		
//		//*** findByID ***
//		protocol = protocolModel.findByID(session, protocol.getID());
//		assertNotNull(protocol);
//		
//		//*** update ***
//		protocol.setProtocolName("My Protocol UPDATE");
//		protocolModel.update(session, protocol);
//		protocol = protocolModel.findByID(session, protocol.getID());
//		assertEquals("My Protocol UPDATE",protocol.getProtocolName());
//		
//		//*** findAbstractByID ***
//		ProtocolAbstract pa = protocolModel.findAbstractByID(session, protocol.getID());
//		assertNotNull(pa);
//		
//		//*** delete ***
//		protocolModel.delete(session, protocol.getID());
//		protocol = protocolModel.findByID(session, protocol.getID());
//		assertNull(protocol);
//		
//	}
//	@Test
	public void TC002() throws Exception{
		
//		Protocol p = protocolModel.findByID(session, "protocol_A1");
//		
//		List<String> list = protocolModel.find(session, null, null, null, null, null, null);
//		assertNotNull(list);
//		
		ProtocolAbstract pa = protocolModel.findAbstractByID(session, "protocol_A2");
		System.out.println("pa "+pa.toString());
	}
	@Test
	public void TC003() throws Exception{
		logger.warn("export");
//		protocolModel.exportProtocol(session,"D:\\DeXipher2\\Export","protocol_B1");
		logger.warn("import");
		protocolModel.importProtocol(session, "D:\\DeXipher2\\Export\\protocol_20180518141611.zip");
		
//		logger.warn("save inputstream");
//	    byte[] buffer = new byte[is.available()];
//	    is.read(buffer);
//	    File targetFile = new File("D:\\DeXipher2\\Export\\protocol.zip");
//	    OutputStream outStream = new FileOutputStream(targetFile);
//	    outStream.write(buffer);	
//	    outStream.close();
	    
	    
//	    is = new FileInputStream(targetFile);
//		
//	    logger.warn("import protocol");
//	    protocolModel.importProtocol(session, is);
	}
}
