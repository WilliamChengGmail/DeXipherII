package tirc.ma.dexipher_model.raw_assay;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import javax.annotation.Resource;

import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.MethodSorters;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.transaction.annotation.Transactional;

import com.google.gson.Gson;

import tirc.authority.Session;
import tirc.ma.dexipher_model.AccountModel;
import tirc.ma.dexipher_model.AssayModel;
import tirc.ma.dexipher_model.Bead;
import tirc.ma.dexipher_model.DexipherModelConfig;
import tirc.ma.dexipher_model.DexipherModelException;
import tirc.ma.dexipher_model.EAnalyzerType;
import tirc.ma.dexipher_model.EAssayWellStatus;
import tirc.ma.dexipher_model.ELicense;
import tirc.ma.dexipher_model.ERecognitionVersion;
import tirc.ma.dexipher_model.KitEncCandidate;
import tirc.ma.dexipher_model.KitEncMappingSummary;
import tirc.ma.dexipher_model.KitEncModel;
import tirc.ma.dexipher_model.PiMaskModel;
import tirc.ma.dexipher_model.RawAssayModel;
import tirc.ma.dexipher_model.TestConfig;
import tirc.tool.rdbasst.GenericsDAO;
import tirc.tool.rdbasst.SQLWhere;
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
//測試的RawAssay不能是Assayed or Finished狀態
@TestReportInfo( target=tirc.ma.dexipher_model.RawAssayModelImpl.class, type=TestType.Integration )
public class FS001_UpdateAssayWell extends TestMethodCollector {
	@Resource private RawAssayModel rawAssayModel ;
	@Resource private AssayModel assayModel ;
	@Resource private PiMaskModel piMaskModel ;
	@Resource private KitEncModel kitEncModel ;
	@Autowired private GenericsDAO assayDAO ;
	@Resource private AccountModel accountModel ;
	private Session session ;	
	private String rawAssayId = "assay_C1";
	@Before
	public void init() {
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN,  ELicense.RUO, null ) ;	
	}

	@Test
	@TestCaseInfo(input = "beads object", expected="adds beads")
	public void TC001() throws Exception {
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

		rawAssayModel.updateAssayWell(session, rawAssayId, 1, "upload beads", beads, EAssayWellStatus.RECOGNITION_SUCCESS, ERecognitionVersion.V6);
	}

	@TestCaseInfo(input = "duplicate object", expected="DuplicateKeyException")
	@Test(expected = org.springframework.dao.DuplicateKeyException.class)
	public void TC002()  {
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
		bead.setBeadIdx(1);
		bead.setBeadCode("008");
		bead.setX(0);
		bead.setY(0);
		bead.setFl1(100);
		bead.setFl2(32);
		bead.setFront(true);
		beads.add(bead) ;

		rawAssayModel.updateAssayWell(session, rawAssayId, 1, "upload beads", beads, EAssayWellStatus.RECOGNITION_SUCCESS, ERecognitionVersion.V6);
	}

	@TestCaseInfo(input = "invalid rawAssayID", expected="DexipherModelException")
	@Test(expected = DexipherModelException.class)
	public void TC003()  {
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
		
		rawAssayModel.updateAssayWell(session, "raw_assay_21", 1, "upload beads", beads, EAssayWellStatus.RECOGNITION_SUCCESS, ERecognitionVersion.V6);
	}

	@TestCaseInfo(input = "2000 beads ", expected="<5 sec")
	@Test
	public void TC004()  {
		Collection<Bead> beads = new ArrayList<Bead>() ;
		for( int i=0; i<1000; i++) {
			Bead bead = new Bead() ;
			bead.setFrameIdx(i);
			bead.setBeadIdx(1);
			bead.setBeadCode("0"+i);
			bead.setX(0);
			bead.setY(0);
			bead.setFl1(100);
			bead.setFl2(32);
			bead.setFront(true);
			beads.add(bead) ;
		}
		long t1 = System.currentTimeMillis() ;
		rawAssayModel.updateAssayWell(session, rawAssayId, 1, "upload beads", beads, EAssayWellStatus.RECOGNITION_SUCCESS, ERecognitionVersion.V6);
		System.out.println( (System.currentTimeMillis()-t1)/1000.0  );
	}
	
//	@Test //FOR UPLOAD BEADS
	public void TC005() throws Exception {
		String rawAssayId = "a6f8a451-4b1a-46b8-aa17-860da9d04cf7";
		int beadIdx = 0;
		//Set Kit A
		Collection<Bead> beads = new ArrayList<Bead>() ;
		// add bead four time
		for(int i=0;i<4;i++) {
			Bead bead = new Bead() ;
			bead.setFrameIdx(10);
			bead.setBeadIdx(beadIdx++);
			bead.setBeadCode("114");
			bead.setX(0);
			bead.setY(0);
			bead.setFl1(100);
			bead.setFl2(32);
			bead.setFront(true);
			beads.add(bead) ;
			
			bead = new Bead();
			bead.setFrameIdx(10);
			bead.setBeadIdx(beadIdx++);
			bead.setBeadCode("906"); 
			bead.setX(0);
			bead.setY(0);
			bead.setFl1(100);
			bead.setFl2(32);
			bead.setFront(true);
			beads.add(bead) ;
			
			bead = new Bead();
			bead.setFrameIdx(10);
			bead.setBeadIdx(beadIdx++);
			bead.setBeadCode("1009"); 
			bead.setX(0);
			bead.setY(0);
			bead.setFl1(100);
			bead.setFl2(32);
			bead.setFront(true);
			beads.add(bead) ;
			
			bead = new Bead();
			bead.setFrameIdx(10);
			bead.setBeadIdx(beadIdx++);
			bead.setBeadCode("1001");
			bead.setX(0);
			bead.setY(0);
			bead.setFl1(100);
			bead.setFl2(32);
			bead.setFront(true);
			beads.add(bead) ;
		} 


		System.out.println("beads: "+new Gson().toJson(beads));
		rawAssayModel.updateAssayWell(session, rawAssayId, 0, "upload beads", beads, EAssayWellStatus.RECOGNITION_SUCCESS, ERecognitionVersion.V6);
		rawAssayModel.updateAssayWell(session, rawAssayId, 2, "upload beads", beads, EAssayWellStatus.RECOGNITION_SUCCESS, ERecognitionVersion.V6);
		rawAssayModel.updateAssayWell(session, rawAssayId, 4, "upload beads", beads, EAssayWellStatus.RECOGNITION_SUCCESS, ERecognitionVersion.V6);
		rawAssayModel.updateAssayWell(session, rawAssayId, 12, "upload beads", beads, EAssayWellStatus.RECOGNITION_SUCCESS, ERecognitionVersion.V6);
		rawAssayModel.updateAssayWell(session, rawAssayId, 14, "upload beads", beads, EAssayWellStatus.RECOGNITION_SUCCESS, ERecognitionVersion.V6);
		rawAssayModel.updateAssayWell(session, rawAssayId, 16, "upload beads", beads, EAssayWellStatus.RECOGNITION_SUCCESS, ERecognitionVersion.V6);
		
		//Set Kit B
		beads = new ArrayList<Bead>() ;
		// add bead four time
		for(int i=0;i<4;i++) {
			Bead bead = new Bead() ;
			bead.setFrameIdx(10);
			bead.setBeadIdx(beadIdx++);
			bead.setBeadCode("14");
			bead.setX(0);
			bead.setY(0);
			bead.setFl1(100);
			bead.setFl2(32);
			bead.setFront(true);
			beads.add(bead) ;
			
			bead = new Bead();
			bead.setFrameIdx(10);
			bead.setBeadIdx(beadIdx++);
			bead.setBeadCode("118");
			bead.setX(0);
			bead.setY(0);
			bead.setFl1(100);
			bead.setFl2(32);
			bead.setFront(true);
			beads.add(bead) ;
			
			bead = new Bead();
			bead.setFrameIdx(10);
			bead.setBeadIdx(beadIdx++);
			bead.setBeadCode("209");
			bead.setX(0);
			bead.setY(0);
			bead.setFl1(100);
			bead.setFl2(32);
			bead.setFront(true);
			beads.add(bead) ;
		} 
		
		rawAssayModel.updateAssayWell(session, rawAssayId, 1, "upload beads", beads, EAssayWellStatus.RECOGNITION_SUCCESS, ERecognitionVersion.V6);
		rawAssayModel.updateAssayWell(session, rawAssayId, 3, "upload beads", beads, EAssayWellStatus.RECOGNITION_SUCCESS, ERecognitionVersion.V6);
		rawAssayModel.updateAssayWell(session, rawAssayId, 13, "upload beads", beads, EAssayWellStatus.RECOGNITION_SUCCESS, ERecognitionVersion.V6);
		rawAssayModel.updateAssayWell(session, rawAssayId, 15, "upload beads", beads, EAssayWellStatus.RECOGNITION_SUCCESS, ERecognitionVersion.V6);
		
		//Set Kit C
		beads = new ArrayList<Bead>() ;
		// add bead four time
		for(int i=0;i<4;i++) {
			Bead bead = new Bead() ;
			bead.setFrameIdx(10);
			bead.setBeadIdx(beadIdx++);
			bead.setBeadCode("161");
			bead.setX(0);
			bead.setY(0);
			bead.setFl1(100);
			bead.setFl2(32);
			bead.setFront(true);
			beads.add(bead) ;
			
			bead = new Bead();
			bead.setFrameIdx(10);
			bead.setBeadIdx(beadIdx++);
			bead.setBeadCode("272");
			bead.setX(0);
			bead.setY(0);
			bead.setFl1(100);
			bead.setFl2(32);
			bead.setFront(true);
			beads.add(bead) ;
			
			bead = new Bead();
			bead.setFrameIdx(10);
			bead.setBeadIdx(beadIdx++);
			bead.setBeadCode("367");
			bead.setX(0);
			bead.setY(0);
			bead.setFl1(100);
			bead.setFl2(32);
			bead.setFront(true);
			beads.add(bead) ;
		} 
		
		rawAssayModel.updateAssayWell(session, rawAssayId, 5, "upload beads", beads, EAssayWellStatus.RECOGNITION_SUCCESS, ERecognitionVersion.V6);
		rawAssayModel.updateAssayWell(session, rawAssayId, 6, "upload beads", beads, EAssayWellStatus.RECOGNITION_SUCCESS, ERecognitionVersion.V6);
		rawAssayModel.updateAssayWell(session, rawAssayId, 17, "upload beads", beads, EAssayWellStatus.RECOGNITION_SUCCESS, ERecognitionVersion.V6);
		rawAssayModel.updateAssayWell(session, rawAssayId, 18, "upload beads", beads, EAssayWellStatus.RECOGNITION_SUCCESS, ERecognitionVersion.V6);
		
		//Set UNKNOWN
		beads = new ArrayList<Bead>() ;
		// add bead four time
		for(int i=0;i<4;i++) {
			Bead bead = new Bead() ;
			bead.setFrameIdx(10);
			bead.setBeadIdx(beadIdx++);
			bead.setBeadCode("669");
			bead.setX(0);
			bead.setY(0);
			bead.setFl1(100);
			bead.setFl2(32);
			bead.setFront(true);
			beads.add(bead) ;
			
			bead = new Bead();
			bead.setFrameIdx(10);
			bead.setBeadIdx(beadIdx++);
			bead.setBeadCode("956");
			bead.setX(0);
			bead.setY(0);
			bead.setFl1(100);
			bead.setFl2(32);
			bead.setFront(true);
			beads.add(bead) ;
			
			bead = new Bead();
			bead.setFrameIdx(10);
			bead.setBeadIdx(beadIdx++);
			bead.setBeadCode("731");
			bead.setX(0);
			bead.setY(0);
			bead.setFl1(100);
			bead.setFl2(32);
			bead.setFront(true);
			beads.add(bead) ;
		} 
		
		rawAssayModel.updateAssayWell(session, rawAssayId, 7, "upload beads", beads, EAssayWellStatus.RECOGNITION_SUCCESS, ERecognitionVersion.V6);
		rawAssayModel.updateAssayWell(session, rawAssayId, 19, "upload beads", beads, EAssayWellStatus.RECOGNITION_SUCCESS, ERecognitionVersion.V6);
	}
//	@Test //Test for submitKitAssay
	public void TC006() throws Exception {
		String rawAssayId = "0ff6f7db-5086-49be-ae38-9cd649921401";
		SQLWhere where = new SQLWhere() ;
		where.and("raw_assay_id=?", rawAssayId ) ;
		where.and("sn=?", 0 ) ;
		List<String> ids = assayDAO.findIDsByFilter(where);
		
		KitEncMappingSummary summary = assayModel.submitKitAssay(session, ids.get(0), EAnalyzerType.QUALITATIVE_KIT);
		Map<Integer, KitEncCandidate> map = summary.getCandidateMap(); 
		System.out.println("MAP : "+new Gson().toJson(map));		
	}
//	@Test //Upload well data for test timeout
	public void TC007() throws Exception {
		String rawAssayId = "32d57da7-c4e3-40d0-8cf2-2775c1793222";
		int beadIdx = 0;
		Collection<Bead> beads = new ArrayList<Bead>() ;
		// add bead four time
		for(int i=0;i<4;i++) {
			Bead bead = new Bead() ;
			bead.setFrameIdx(10);
			bead.setBeadIdx(beadIdx++);
			bead.setBeadCode("114");
			bead.setX(0);
			bead.setY(0);
			bead.setFl1(100);
			bead.setFl2(32);
			bead.setFront(true);
			beads.add(bead) ;
			
			bead = new Bead();
			bead.setFrameIdx(10);
			bead.setBeadIdx(beadIdx++);
			bead.setBeadCode("1009");
			bead.setX(0);
			bead.setY(0);
			bead.setFl1(100);
			bead.setFl2(32);
			bead.setFront(true);
			beads.add(bead) ;
			
			bead = new Bead();
			bead.setFrameIdx(10);
			bead.setBeadIdx(beadIdx++);
			bead.setBeadCode("1001");
			bead.setX(0);
			bead.setY(0);
			bead.setFl1(100);
			bead.setFl2(32);
			bead.setFront(true);
			beads.add(bead) ;
		} 

		rawAssayModel.updateAssayWell(session, rawAssayId, 0, "upload beads", beads, EAssayWellStatus.RECOGNITION_SUCCESS, ERecognitionVersion.V6);
	}
}
