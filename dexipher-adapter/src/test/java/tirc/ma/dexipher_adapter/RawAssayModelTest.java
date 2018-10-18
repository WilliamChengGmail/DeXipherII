package tirc.ma.dexipher_adapter;

import static org.junit.Assert.assertNotNull;

import java.io.File;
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
import tirc.ma.dexipher_model.AssayModel;
import tirc.ma.dexipher_model.Bead;
import tirc.ma.dexipher_model.ClientInfo;
import tirc.ma.dexipher_model.EAssayWellStatus;
import tirc.ma.dexipher_model.EFrameFormat;
import tirc.ma.dexipher_model.EFrameType;
import tirc.ma.dexipher_model.ELicense;
import tirc.ma.dexipher_model.ERecognitionVersion;
import tirc.ma.dexipher_model.RawAssayModel;
import tirc.tool.test_tool.CaseResultCollector;
import tirc.tool.test_tool.TestCaseInfo;

@RunWith(SpringRunner.class)
@SpringBootTest
@Transactional
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@ContextConfiguration(classes={TestConfig.class})
public class RawAssayModelTest extends CaseResultCollector{
	private static final Logger logger = LoggerFactory.getLogger( RawAssayModelTest.class ) ;
	@Resource private AccountModel accountModel ;
	@Resource private RawAssayModel rawAssayModel ;
	@Resource private AssayModel assayModel ;
	private Session session ;

	@Before
	public void init() {
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN, ELicense.valueOf("RUO"), null ) ;
	}
	
//	@Test
	public void TC001() throws Exception{
//		
//		logger.warn("createRawAssay");
//		String id = UUID.randomUUID().toString();
//		RawAssay rawAssay = new RawAssay() ;
//		rawAssay.setId( id );
//		rawAssay.setAssayName( "befoo's test assay" );
//		rawAssay.setCategory("test");
//		rawAssay.setPlateID("PLATE_ID_003");
//		rawAssay.setCalibrationFactor( 1 );
//		rawAssay.setCalibrationBlank( 3 );
//		rawAssay.setCalibrationTS( ObjectConverter.convert( LocalDateTime.now(), String.class) );
//		rawAssay.setInstrumentSN("Plex100_103");
//		rawAssay.setSoftwareVersion("1.0");
//		rawAssay.setImageLibVersion("1.3");
//		rawAssay.setFirmwareVersion("1.2");
//		rawAssay.setStatus( ERawAssayStatus.EDIT_COMPLETED );
//		List<AssayWell> wells = new ArrayList<AssayWell>()  ;
//		rawAssay.setWells(wells);
//		AssayWell well_1 = new AssayWell() ;
//		well_1.setWellIdx(1);
//		well_1.setWellType(EAssayWellType.SAMPLE);
//		well_1.setWellSN(1);
//		well_1.setSampleDesc("234");
//		wells.add(well_1) ;
//		rawAssayModel.createRawAssay(session, rawAssay);
//
//		logger.warn("findRawAssayByID");
//		RawAssay newRawAssay = rawAssayModel.findRawAssayByID(session, id ) ;
//		assertThat( newRawAssay, is(notNullValue()) ) ;
//		assertThat( newRawAssay.getAssayName(), is(rawAssay.getAssayName()) ) ;
//		assertThat( newRawAssay.getWells().size(), is(1) );
//		
//		logger.warn("setBeadsByWell");
////		Collection<Bead> beads = new ArrayList<Bead>() ;
////		Bead bead = new Bead() ;
////		bead.setFrameIdx(10);
////		bead.setBeadIdx(1);
////		bead.setBeadCode("008");
////		bead.setX(0);
////		bead.setY(0);
////		bead.setFl1(100);
////		bead.setFl2(32);
////		bead.setFront(true);
////		beads.add(bead) ;
////
////		bead = new Bead();
////		bead.setFrameIdx(10);
////		bead.setBeadIdx(2);
////		bead.setBeadCode("008");
////		bead.setX(0);
////		bead.setY(0);
////		bead.setFl1(100);
////		bead.setFl2(32);
////		bead.setFront(true);
////		beads.add(bead) ;
////		
////		rawAssayModel.setBeadsByWell(session, "raw_assay_01", 1, beads);
//		
//		logger.warn("deleteRawAssay");
//		rawAssayModel.deleteRawAssay(session, id);
//		
//		logger.warn("existsByName");
//		boolean bExistence = rawAssayModel.existsByName(session, "RawAssayName_004");
//		assertTrue(bExistence);
	}
	@Test
	public void TC002() throws Exception{
		logger.warn("setFrame");
		
		EFrameFormat format = EFrameFormat.JPEG_80 ;
		String rawAssayID = "d1945f" ;
		int wellIdx = 5 ;
		int frameIdx = 78 ;
		EFrameType type = EFrameType.F1 ;
		
//	    File file = new File("D:\\PMS1\\dexipher-adapter\\src\\test\\resources\\may.jpg");
//	    InputStream is = new FileInputStream(file);
//		rawAssayModel.setFrame(session, rawAssayID, format, wellIdx, frameIdx, type, is);

		logger.warn("getFrame");
		
		InputStream is = rawAssayModel.getFrame(session, rawAssayID, format, wellIdx, frameIdx, type);
		assertNotNull(is);
		
//		logger.warn("save inputstream");
//	    byte[] buffer = new byte[is.available()];
//	    is.read(buffer);
//	    File targetFile = new File("D:\\PMS1\\dexipher-adapter\\src\\test\\resources\\fileFromServer.jpg");
//	    OutputStream outStream = new FileOutputStream(targetFile);
//	    outStream.write(buffer);	
//	    outStream.close();
	}
	
//	@Test
	public void TC003() throws Exception{
		logger.warn("findAllCategories");
		List<String> list = rawAssayModel.findAllCategories(session);
		assertNotNull(list);	
		logger.warn("findAllRawAssays");
		list = rawAssayModel.findAllRawAssays(session);
		assertNotNull(list);
	}
//	@Test
	public void TC004() throws Exception{
		logger.warn("setWellFailure");
		rawAssayModel.updateAssayWell(session, "1234", 5, "scan fail", new ArrayList<Bead>() , EAssayWellStatus.FOCUS_ERROR, ERecognitionVersion.V6);

	}
//	@Test
	public void TC005() throws Exception{
		boolean result = rawAssayModel.existsByName(session, "李俊毅");
		System.out.println("result:"+result);
	}
//	@Test
	public void TC06() {
		logger.debug("*** FIND ALL*** "+rawAssayModel.getAllClientInfo(session));
		ClientInfo info = new ClientInfo();
		info.setClientId(UUID.randomUUID().toString());
		info.setClientName("name 3");
		info.setInstrumentSN("sn 6");
		info.setMessage("Good");
		info.setUser("Ryan");
		rawAssayModel.updateClientInfo(session, info);
		logger.debug("*** FIND ALL*** "+rawAssayModel.getAllClientInfo(session));
		info.setClientName("name 778");
		rawAssayModel.updateClientInfo(session, info);
		logger.debug("*** FIND ALL*** "+rawAssayModel.getAllClientInfo(session));
		info.setClientId(UUID.randomUUID().toString());
		info.setClientName("name 8514");
		info.setInstrumentSN("sn 125");
		rawAssayModel.updateClientInfo(session, info);
		logger.debug("*** FIND ALL*** "+rawAssayModel.getAllClientInfo(session));
		
	}	
}
