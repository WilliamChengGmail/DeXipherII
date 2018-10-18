package tirc.ma.dexipher_model.assay;

import java.util.ArrayList;
import java.util.Collection;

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

import tirc.authority.Session;
import tirc.ma.dexipher_model.AccountModel;
import tirc.ma.dexipher_model.AssayModel;
import tirc.ma.dexipher_model.Bead;
import tirc.ma.dexipher_model.DexipherModelConfig;
import tirc.ma.dexipher_model.DexipherModelException;
import tirc.ma.dexipher_model.EAssayWellStatus;
import tirc.ma.dexipher_model.ELicense;
import tirc.ma.dexipher_model.ERecognitionVersion;
import tirc.ma.dexipher_model.TestConfig;
import tirc.ma.dexipher_model.test_data.TestDataCreator;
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
@TestFeatureInfo(id="FS014", desc = "updateAssayWell method")
@Transactional
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.dexipher_model.AssayModelImpl.class, type=TestType.Integration )
public class FS008_UpdateAssayWell extends TestMethodCollector{
	@Resource private AssayModel assayModel ;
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

		assayModel.updateAssayWell(session, rawAssayId+"1", 1, "", beads, EAssayWellStatus.RECOGNITION_SUCCESS, ERecognitionVersion.V6);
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

		assayModel.updateAssayWell(session, rawAssayId+"1", 11, "", beads, EAssayWellStatus.RECOGNITION_SUCCESS, ERecognitionVersion.V6);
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

		assayModel.updateAssayWell(session, "assay_id_23", 11, "", beads, EAssayWellStatus.RECOGNITION_SUCCESS, ERecognitionVersion.V6);
	}
	@TestCaseInfo(input = "well failure", expected="set failure to well")
	@Test
	public void TC004()  {
		assayModel.updateAssayWell(session, rawAssayId+"1", 1, "scan fail", new ArrayList<Bead>() , EAssayWellStatus.FOCUS_ERROR, ERecognitionVersion.V6);
	}
}
