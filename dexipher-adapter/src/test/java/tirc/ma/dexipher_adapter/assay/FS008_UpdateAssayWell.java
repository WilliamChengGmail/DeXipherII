package tirc.ma.dexipher_adapter.assay;

import java.util.ArrayList;
import java.util.Collection;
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
import org.springframework.test.context.junit4.SpringRunner;

import tirc.authority.Session;
import tirc.ma.dexipher_model.AccountModel;
import tirc.ma.dexipher_model.Assay;
import tirc.ma.dexipher_model.AssayModel;
import tirc.ma.dexipher_model.AssaySample;
import tirc.ma.dexipher_model.Bead;
import tirc.ma.dexipher_model.EAnalyzerType;
import tirc.ma.dexipher_model.EAssayWellStatus;
import tirc.ma.dexipher_model.EAssayWellType;
import tirc.ma.dexipher_model.ELicense;
import tirc.ma.dexipher_model.ERecognitionVersion;
import tirc.ma.dexipher_model.RawAssay;
import tirc.tool.test_tool.TestCaseInfo;
import tirc.tool.test_tool.TestMethodCollector;
import tirc.tool.test_tool.TestReportInfo;
import tirc.tool.test_tool.TestType;

@RunWith(SpringRunner.class)
@SpringBootTest
@EnableAspectJAutoProxy
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.dexipher_adapter.AssayAdapterModelImpl.class, type=TestType.Integration )
public class FS008_UpdateAssayWell extends TestMethodCollector{
	@Resource private AssayModel assayModel ;
	@Resource private AccountModel accountModel ;
	private Session session ;
	private String assayId = UUID.randomUUID().toString();
	@Before
	public void init() {
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN,  ELicense.RUO, null ) ;
		
		//create assay
		RawAssay rawAssay = new RawAssay() ;
		rawAssay.setAssayName( assayId + " name" );
		rawAssay.setCategory("test");
		rawAssay.setPlateID("PLATE_ID_003");
		rawAssay.setCalibrationFactor( 1 );
		rawAssay.setCalibrationBlank( 3 );
		rawAssay.setCalibrationTS( "2017-11-01 12:01:01" );
		rawAssay.setInstrumentSN("Plex100_103");
		rawAssay.setSoftwareVersion("1.0");
		rawAssay.setImageLibVersion("1.3");
		rawAssay.setFirmwareVersion("1.2");
		
		List<AssaySample> assaySamples = new ArrayList<AssaySample>()  ;
		AssaySample assaySample = new AssaySample() ;
		assaySample.setWellType(EAssayWellType.STANDARD);
		assaySample.setWellSN(1);
		assaySample.setSampleDesc("12");
		assaySample.addAssayWells(1,2);
		assaySamples.add(assaySample) ;

		assaySample = new AssaySample() ;
		assaySample.setWellType(EAssayWellType.CONTROL);
		assaySample.setWellSN(2);
		assaySample.setSampleDesc("34");
		assaySample.addAssayWells(3,4);
		assaySamples.add(assaySample) ;

		Assay assay = new Assay() ;
		assay.setId( assayId );
		assay.setRawAssay(rawAssay);
		assay.setAssaySamples(assaySamples);
		assay.setAnalyzerType( EAnalyzerType.QUANTITATIVE_PROTOCOL );
		assay.setAnalyzerID("protocol_A1");
		assayModel.createAssay(session, assay );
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

		Assay assay = assayModel.findAssayByID(session, assayId);
		assayModel.updateAssayWell(session, assayId, 1, "", beads, EAssayWellStatus.RECOGNITION_SUCCESS, ERecognitionVersion.V6);
		
		//rollback
		assayModel.deleteAssayByRawAssayId(session, assay.getRawAssayId());
	}
}
