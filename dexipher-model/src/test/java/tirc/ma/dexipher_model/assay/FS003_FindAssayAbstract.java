package tirc.ma.dexipher_model.assay;

import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertThat;

import java.time.LocalDate;
import java.util.List;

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
import tirc.ma.dexipher_model.AssayAbstract;
import tirc.ma.dexipher_model.AssayModel;
import tirc.ma.dexipher_model.DexipherModelConfig;
import tirc.ma.dexipher_model.EAnalyzerType;
import tirc.ma.dexipher_model.ELicense;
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
@TestFeatureInfo(id="FS003", desc = "findAssayAbstract method")
@Transactional
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.dexipher_model.AssayModelImpl.class, type=TestType.Integration )
public class FS003_FindAssayAbstract extends TestMethodCollector {
	@Resource private AssayModel assayModel ;
	@Resource private AccountModel accountModel ;
	private Session session ;

	@Before
	public void init() {
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN,  ELicense.RUO, null ) ;
	}

	@Test
	@TestCaseInfo(input = "nothing", expected="list of AssayAbstract")
	public void TC001() throws Exception {
		String assayName = null;
		LocalDate begin = null;
		LocalDate end = null;
		EAnalyzerType type = null;
		String owner = null;
		String dataGroup = null;
		String sampleDesc = null;
		String assayId = "assay_A13";
		session = accountModel.createSession( "au1", "au1",  ELicense.RUO, null ) ;
		List<AssayAbstract> list = assayModel.findAssayAbstract(session, assayName, begin, end, type, owner, dataGroup, sampleDesc,assayId) ;
		for( AssayAbstract aa : list ) {
			System.out.println( aa.toString() ) ;
		}
		assertThat( list, is(notNullValue()) ) ;
		assertThat( list.size() , greaterThan(0));
	}

	@Test
	@TestCaseInfo(input = "assayName condition", expected="list of the assay")
	public void TC002() throws Exception {
		String assayName = "1";
		LocalDate begin = null;
		LocalDate end = null;
		EAnalyzerType type = null;
		String owner = null;
		String dataGroup = null;
		String sampleDesc = null;
		String assayId = null;
		List<AssayAbstract> list = assayModel.findAssayAbstract(session, assayName, begin, end, type, owner, dataGroup, sampleDesc,assayId) ;
		for( AssayAbstract aa : list ) {
			System.out.println( aa.toString() ) ;
		}
		assertThat( list, is(notNullValue()) ) ;
		assertThat( list.size() , greaterThan(0));
	}

	@Test
	@TestCaseInfo(input = "QUANTITATIVE condition", expected="list of QUANTITATIVE assay")
	public void TC003() throws Exception {
		String assayName = null;
		LocalDate begin = null;
		LocalDate end = null;
		EAnalyzerType type = EAnalyzerType.QUANTITATIVE_PROTOCOL ;
		String owner = null;
		String dataGroup = null;
		String sampleDesc = null;
		String assayId = null;
		List<AssayAbstract> list = assayModel.findAssayAbstract(session, assayName, begin, end, type, owner, dataGroup, sampleDesc, assayId) ;
		for( AssayAbstract aa : list ) {
			System.out.println( aa.toString() ) ;
		}
		assertThat( list, is(notNullValue()) ) ;
		assertThat( list.size() , greaterThan(0));
	}

	@Test
	@TestCaseInfo(input = "QUANTITATIVE condition", expected="list of QUANTITATIVE assay")
	public void TC004() throws Exception {
		String assayName = null;
		LocalDate begin = null;
		LocalDate end = null;
		EAnalyzerType type = null ;
		String owner = null;
		String dataGroup = null;
		String sampleDesc = "befoo";
		String assayId = null;
		List<AssayAbstract> list = assayModel.findAssayAbstract(session, assayName, begin, end, type, owner, dataGroup, sampleDesc, assayId) ;
		for( AssayAbstract aa : list ) {
			System.out.println( aa.toString() ) ;
		}
		assertThat( list, is(notNullValue()) ) ;
		assertThat( list.size() ,is(0));
	}
}
