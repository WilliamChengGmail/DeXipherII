package tirc.ma.dexipher_adapter;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertNotNull;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.Timer;
import java.util.TimerTask;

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

import com.google.gson.Gson;

import tirc.authority.Session;
import tirc.ma.dexipher_model.AccountModel;
import tirc.ma.dexipher_model.Assay;
import tirc.ma.dexipher_model.AssayAbstract;
import tirc.ma.dexipher_model.AssayModel;
import tirc.ma.dexipher_model.AssaySample;
import tirc.ma.dexipher_model.Bead;
import tirc.ma.dexipher_model.EAnalyzerType;
import tirc.ma.dexipher_model.EAssayStatus;
import tirc.ma.dexipher_model.EAssayWellStatus;
import tirc.ma.dexipher_model.ELicense;
import tirc.ma.dexipher_model.ERecognitionVersion;
import tirc.ma.dexipher_model.ProtocolModel;
import tirc.ma.dexipher_model.RawAssay;
import tirc.ma.dexipher_model.RawAssayModel;

@RunWith(SpringRunner.class)
@SpringBootTest
@Transactional
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@ContextConfiguration(classes={TestConfig.class})
public class AssayModelTest {
	private static final Logger logger = LoggerFactory.getLogger( AssayModelTest.class ) ;
	@Resource private AccountModel accountModel ;
	@Resource private AssayModel assayModel ;
	@Resource private RawAssayModel rawAssayModel ;
	@Resource private ProtocolModel protocolModel ;

	private Session session ;

	@Before
	public void init() {
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN, ELicense.valueOf("RUO"), "48d5427c-6bfe-4efc-b9a0-96405084ee1c" ) ;
	}
	
//	@Test
	public void TC001() {

		logger.warn("*** findAssayResult ***");
		Assay newAssay = assayModel.findAssayResult(session, "assay_A12",-1,4 ) ;
		assertNotNull( newAssay) ;
		logger.debug(newAssay.toString());
	}
//	@Test
	public void TC002() {
		logger.warn("*** findAssayAbstract ***");
		List<AssayAbstract> list = assayModel.findAssayAbstract(session, "assay_A1 assayName", LocalDate.now().plusDays(-2), LocalDate.now(),
				EAnalyzerType.RAW_ASSAY, "au1", "A", "a", "assay_A11") ;
//		for( AssayAbstract aa : list ) {
//			System.out.println( aa.toString() ) ;
//		}
		System.out.println( new Gson().toJson(list)) ;
		assertNotNull(list);
	}
//	@Test
	public void TC003() {
		String assayId = "assay_A11";
		Assay assay = assayModel.findAssayByID(session, assayId);
		RawAssay rawAssay = assay.getRawAssay();
		rawAssay.setAssayName( "assay_A1 assayName 12345" );
		
		assayModel.updateAssayInfo(session, rawAssay);
		
		assay = assayModel.findAssayByID(session, assayId);
		assertThat( assay, is(notNullValue()) ) ;
		assertThat( assay.getRawAssay().getAssayName(), is("assay_A1 assayName 12345" )) ;
	}
//	@Test
	public void TC004() {
		String assayId = "assay_A11";
		assayModel.updateAssayStatus(session, assayId, EAssayStatus.FINISHED);
	}
//	@Test
	public void TC005() {
		String assayId = "assay_A11";
		Assay assay = assayModel.findAssayByID(session, assayId);
		AssaySample sample = assay.getAssaySamples().get(0);
		sample.setPatientName("testABC");
		assayModel.updateAssaySample(session, assayId, sample);
	}
//	@Test
	public void TC006() {
		logger.warn("*** setWell ***");
		String assayId = "assay_B11";
		
		assayModel.updateAssayWell(session, assayId, 3, "scan failure !!", new ArrayList<Bead>() , EAssayWellStatus.FOCUS_ERROR, ERecognitionVersion.V6);
		
		Collection<Bead> beads = new ArrayList<Bead>() ;
		Bead bead = new Bead() ;
		bead.setFrameIdx(10);
		bead.setBeadIdx(1);
		bead.setBeadCode("008");
		bead.setX(0);
		bead.setY(0);
		bead.setFl1(100);
		bead.setFl2(32);
		bead.setFront(true);
		beads.add(bead) ;

		bead = new Bead();
		bead.setFrameIdx(10);
		bead.setBeadIdx(2);
		bead.setBeadCode("008");
		bead.setX(0);
		bead.setY(0);
		bead.setFl1(100);
		bead.setFl2(32);
		bead.setFront(true);
		beads.add(bead) ;

		assayModel.updateAssayWell(session, assayId, 3, "", beads, EAssayWellStatus.RECOGNITION_SUCCESS, ERecognitionVersion.V6);
	}
//	@Test
	public void TC007() throws Exception{
		logger.warn("get export file");
		
		protocolModel.exportProtocol(session,"D:\\DeXipher2\\Export","protocol_A1");
	}
//	@Test
	public void TC008() throws Exception{
		logger.warn("get export file");
		new Timer().schedule(  
			    new TimerTask() {
			        @Override
			        public void run() {
			        	assayModel.abortProcess();
			        }
			    },
			    10000
			);
		assayModel.exportAssay(session, true, "D:\\DeXipher2\\Export","assay_A11","assay_A12");	
	}	
//	@Test
	public void TC009() throws Exception{
		logger.warn("import file");
		new Timer().schedule(  
			    new TimerTask() {
			        @Override
			        public void run() {
			        	assayModel.abortProcess();
			        }
			    },
			    10000
			);
		assayModel.importAssay(session,"D:\\DeXipher2\\Export\\test_assay_20180517184604.zip");
	}
	@Test
	public void TC010() throws Exception{
		Set<String> cancerTypes = assayModel.findAllCancerTypes(session);
		System.out.println(new Gson().toJson(cancerTypes));
	}
}
