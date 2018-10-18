package tirc.ma.dexipher_model.assay;

import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertThat;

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
@TestFeatureInfo(id="FS012", desc = "updateAssaySampleData method")
@Transactional
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.dexipher_model.AssayModelImpl.class, type=TestType.Integration )
public class FS012_UpdateAssaySample extends TestMethodCollector {
	@Resource private AssayModel assayModel ;
	@Resource private AccountModel accountModel ;
	private Session session ;

	@Before
	public void init() {
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN,  ELicense.RUO, null ) ;
	}

	@Test
	@TestCaseInfo(input = "sampleId and sampleData", expected="updateAssaySampleData ")
	public void TC001() throws Exception {
		String assayId = "assay_A22";
		String updateSampleDesc = "123789";
		Assay assay = assayModel.findAssayByID(session, assayId);
		AssaySample assaySample = assay.getAssaySamples().get(0);
		assaySample.setSampleDesc(updateSampleDesc);
		
		assayModel.updateAssaySample(session,assayId,assaySample);
		
		assay = assayModel.findAssayByID(session, assayId);
		assaySample = assay.getAssaySamples().get(0);
		assertThat(assaySample.getSampleDesc(),is(updateSampleDesc));
	}
}
