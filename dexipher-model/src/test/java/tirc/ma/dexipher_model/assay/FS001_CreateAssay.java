package tirc.ma.dexipher_model.assay;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.beans.HasPropertyWithValue.hasProperty;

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

import com.google.gson.Gson;

import tirc.authority.Session;
import tirc.ma.dexipher_model.AccountModel;
import tirc.ma.dexipher_model.Assay;
import tirc.ma.dexipher_model.AssayModel;
import tirc.ma.dexipher_model.AssaySample;
import tirc.ma.dexipher_model.AssayWell;
import tirc.ma.dexipher_model.DexipherModelConfig;
import tirc.ma.dexipher_model.EAnalyzerType;
import tirc.ma.dexipher_model.EAssayWellType;
import tirc.ma.dexipher_model.ELicense;
import tirc.ma.dexipher_model.RawAssay;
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
@TestFeatureInfo(id="FS001", desc = "createAssay method")
@Transactional
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.dexipher_model.AssayModelImpl.class, type=TestType.Integration )
public class FS001_CreateAssay extends TestMethodCollector {
	@Resource private AssayModel assayModel ;
	@Resource private AccountModel accountModel ;
	private Session session ;

	@Before
	public void init() {
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN,  ELicense.RUO , null) ;
	}

	@Test
	@TestCaseInfo(input = "rawAssay object", expected="adds new rawAssay")
	public void TC001() throws Exception {
		String id = UUID.randomUUID().toString();
		RawAssay rawAssay = new RawAssay() ;
		rawAssay.setAssayName( "befoo's test assay" );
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
		assaySample.setWellType(EAssayWellType.SAMPLE);
		assaySample.setWellSN(1);
		assaySample.setSampleDesc("12");
		assaySample.addAssayWells(1,2);
		assaySamples.add(assaySample) ;

		assaySample = new AssaySample() ;
		assaySample.setWellType(EAssayWellType.SAMPLE);
		assaySample.setWellSN(2);
		assaySample.setSampleDesc("34");
		assaySample.addAssayWells(3,4);
		assaySamples.add(assaySample) ;

		Assay assay = new Assay() ;
		assay.setAssaySamples(assaySamples);
		assay.setId( id );
		assay.setRawAssay(rawAssay);
		assay.setAnalyzerType( EAnalyzerType.RAW_ASSAY );
		assayModel.createAssay(session, assay);

		Assay newAssay = assayModel.findAssayByID(session, id ) ;
		assertThat( newAssay, is(notNullValue()) ) ;
		assertThat( newAssay.getRawAssay().getAssayName(), is(rawAssay.getAssayName() )) ;
		assertThat( newAssay.getRawAssay().getCategory(), is(rawAssay.getCategory()) ) ;
		assertThat( newAssay.getRawAssay().getPlateID(), is(rawAssay.getPlateID()) ) ;
		assertThat( newAssay.getRawAssay().getCalibrationFactor(), is(rawAssay.getCalibrationFactor()) ) ;
		assertThat( newAssay.getRawAssay().getCalibrationBlank(), is(rawAssay.getCalibrationBlank()) ) ;
		assertThat( newAssay.getRawAssay().getCalibrationTS(), is(rawAssay.getCalibrationTS()) ) ;
		assertThat( newAssay.getRawAssay().getInstrumentSN(), is(rawAssay.getInstrumentSN()) ) ;
		assertThat( newAssay.getRawAssay().getSoftwareVersion(), is(rawAssay.getSoftwareVersion()) ) ;
		assertThat( newAssay.getRawAssay().getImageLibVersion(), is(rawAssay.getImageLibVersion()) ) ;
		assertThat( newAssay.getRawAssay().getFirmwareVersion(), is(rawAssay.getFirmwareVersion()) ) ;

		assertThat( newAssay.getAnalyzerType(), is(assay.getAnalyzerType()) );
		assertThat( newAssay.getAssaySamples().size(), is(assay.getAssaySamples().size()) );

		for( AssaySample assaySample2 : newAssay.getAssaySamples() ) {
			for( AssayWell assayWell : assaySample2.getAssayWells() ) {
				System.out.println( assaySample2.getSampleDesc() + " " + assayWell ) ;
			}
			if ( assaySample2.getSampleDesc().equals("12")) {
				assertThat( assaySample2.getWellSN(), is(1) ) ;
				assertThat( assaySample2.getWellType(), is(EAssayWellType.SAMPLE) ) ;
				assertThat( assaySample2.getAssayWells().size(), is(2) ) ;
				assertThat( assaySample2.getAssayWells(), hasItems( hasProperty("wellIdx", is(1)), hasProperty("wellIdx", is(2) ) ) ) ;
			} else {
				assertThat( assaySample2.getWellSN(), is(2) ) ;
				assertThat( assaySample2.getWellType(), is(EAssayWellType.SAMPLE) ) ;
				assertThat( assaySample2.getAssayWells().size(), is(2) ) ;
				assertThat( assaySample2.getAssayWells(), hasItems( hasProperty("wellIdx", is(3)), hasProperty("wellIdx", is(4) ) ) ) ;
			}
		}

	}

	@Test
	@TestCaseInfo(input = "a QUANTITATIVE object", expected="adds new rawAssay")
	public void TC002() throws Exception {
		String id = UUID.randomUUID().toString();
		RawAssay rawAssay = new RawAssay() ;
		rawAssay.setAssayName( "befoo's test assay" );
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
		assay.setId( id );
		assay.setRawAssay(rawAssay);
		assay.setAssaySamples(assaySamples);
		assay.setAnalyzerType( EAnalyzerType.QUANTITATIVE_PROTOCOL );
		assay.setAnalyzerID("protocol_A1");
		assayModel.createAssay(session, assay );

		Assay newAssay = assayModel.findAssayByID(session, assay.getId() ) ;
		assertThat( newAssay, is(notNullValue()) ) ;
		assertThat( newAssay.getRawAssay().getId(), is(rawAssay.getId()) ) ;
		assertThat( newAssay.getRawAssay().getAssayName(), is(rawAssay.getAssayName() )) ;
		assertThat( newAssay.getRawAssay().getCategory(), is(rawAssay.getCategory()) ) ;
		assertThat( newAssay.getRawAssay().getPlateID(), is(rawAssay.getPlateID()) ) ;
		assertThat( newAssay.getRawAssay().getCalibrationFactor(), is(rawAssay.getCalibrationFactor()) ) ;
		assertThat( newAssay.getRawAssay().getCalibrationBlank(), is(rawAssay.getCalibrationBlank()) ) ;
		assertThat( newAssay.getRawAssay().getCalibrationTS(), is(rawAssay.getCalibrationTS()) ) ;
		assertThat( newAssay.getRawAssay().getInstrumentSN(), is(rawAssay.getInstrumentSN()) ) ;
		assertThat( newAssay.getRawAssay().getSoftwareVersion(), is(rawAssay.getSoftwareVersion()) ) ;
		assertThat( newAssay.getRawAssay().getImageLibVersion(), is(rawAssay.getImageLibVersion()) ) ;
		assertThat( newAssay.getRawAssay().getFirmwareVersion(), is(rawAssay.getFirmwareVersion()) ) ;

		assertThat( newAssay.getAnalyzerType(), is(assay.getAnalyzerType()) );
		assertThat( newAssay.getAssaySamples().size(), is(assay.getAssaySamples().size()) );

		for( AssaySample assaySample2 : newAssay.getAssaySamples() ) {
			if ( assaySample2.getSampleDesc().equals("12")) {
				assertThat( assaySample2.getWellSN(), is(1) ) ;
				assertThat( assaySample2.getWellType(), is(EAssayWellType.STANDARD) ) ;
				assertThat( assaySample2.getAssayWells().size(), is(2) ) ;
				assertThat( assaySample2.getAssayWells(), hasItems( hasProperty("wellIdx", is(1)), hasProperty("wellIdx", is(2) ) ) ) ;
			} else {
				assertThat( assaySample2.getWellSN(), is(2) ) ;
				assertThat( assaySample2.getWellType(), is(EAssayWellType.CONTROL) ) ;
				assertThat( assaySample2.getAssayWells().size(), is(2) ) ;
				assertThat( assaySample2.getAssayWells(), hasItems( hasProperty("wellIdx", is(3)), hasProperty("wellIdx", is(4) ) ) ) ;
			}
		}
		String rawAssayId = newAssay.getRawAssayId();
		Assay foundAssay = assayModel.findAssayResult(session, id, -1, 4) ;
		System.out.println("Asssay:"+new Gson().toJson(foundAssay));
		
		assayModel.deleteTempAssay(session, rawAssayId);
		
		foundAssay = assayModel.findAssayResult(session, id, -1, 4 ) ;
		System.out.println("Asssay:"+new Gson().toJson(foundAssay));
		
	}
}
