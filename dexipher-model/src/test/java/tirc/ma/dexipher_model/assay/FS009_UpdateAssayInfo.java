package tirc.ma.dexipher_model.assay;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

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
import tirc.ma.dexipher_model.Assay;
import tirc.ma.dexipher_model.AssayModel;
import tirc.ma.dexipher_model.AssaySample;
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
@TestFeatureInfo(id="FS009", desc = "updateAssayInfo method")
@Transactional
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.dexipher_model.AssayModelImpl.class, type=TestType.Integration )
public class FS009_UpdateAssayInfo extends TestMethodCollector {
	@Resource private AssayModel assayModel ;
	@Resource private AccountModel accountModel ;
	private Session session ;
	
	@Before
	public void init() {
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN,  ELicense.RUO, null ) ;
	}

	@TestCaseInfo(input = "rawAssay object", expected="update assay info")
	@Test
	public void TC001()  {
		String id = UUID.randomUUID().toString();
		RawAssay rawAssay = new RawAssay() ;
		rawAssay.setAssayName( "test name 1" );
		rawAssay.setCategory("test category 1");

		List<AssaySample> assaySamples = new ArrayList<AssaySample>()  ;
		AssaySample assaySample = new AssaySample() ;
		assaySample.setWellType(EAssayWellType.SAMPLE);
		assaySample.setWellSN(1);
		assaySample.setSampleDesc("12");
		assaySample.addAssayWells(1,2);
		assaySamples.add(assaySample) ;
		
		Assay assay = new Assay() ;
		assay.setId( id );
		assay.setRawAssay(rawAssay);
		assay.setAnalyzerType( EAnalyzerType.RAW_ASSAY );
		assay.setAssaySamples(assaySamples);
		assayModel.createAssay(session, assay);
		assay = assayModel.findAssayByID(session, id);
		assertThat( assay, is(notNullValue()) ) ;
		assertThat( assay.getRawAssay().getAssayName(), is("test name 1" )) ;
		assertThat( assay.getRawAssay().getCategory(), is("test category 1" )) ;
		
		rawAssay.setAssayName( "test name 2" );
		rawAssay.setCategory("test category 2");		
		assayModel.updateAssayInfo(session, rawAssay);
		assay = assayModel.findAssayByID(session, id);
		assertThat( assay, is(notNullValue()) ) ;
		assertThat( assay.getRawAssay().getAssayName(), is("test name 2" )) ;
		assertThat( assay.getRawAssay().getCategory(), is("test category 2" )) ;
	}
}
