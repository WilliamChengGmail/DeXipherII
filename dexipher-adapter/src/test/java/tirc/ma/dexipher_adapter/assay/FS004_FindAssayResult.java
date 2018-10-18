package tirc.ma.dexipher_adapter.assay;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertThat;

import java.time.LocalDateTime;

import javax.annotation.Resource;

import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.MethodSorters;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.test.context.junit4.SpringRunner;

import com.google.gson.Gson;

import tirc.authority.Session;
import tirc.ma.dexipher_adapter.Util;
import tirc.ma.dexipher_model.AccountModel;
import tirc.ma.dexipher_model.Assay;
import tirc.ma.dexipher_model.AssayModel;
import tirc.ma.dexipher_model.ELicense;
import tirc.tool.test_tool.TestCaseInfo;
import tirc.tool.test_tool.TestMethodCollector;
import tirc.tool.test_tool.TestReportInfo;
import tirc.tool.test_tool.TestType;

@RunWith(SpringRunner.class)
@SpringBootTest
@EnableAspectJAutoProxy
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.dexipher_adapter.AssayAdapterModelImpl.class, type=TestType.Integration )
public class FS004_FindAssayResult extends TestMethodCollector {
	@Resource private AssayModel assayModel ;
	@Resource private AccountModel accountModel ;
	private Session session ;
	private static final Logger logger = LoggerFactory.getLogger( FS004_FindAssayResult.class ) ;

	@Before
	public void init() {
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN,  ELicense.RUO, null ) ;
	}
	@Test
	@TestCaseInfo(input = "a assay id", expected="the assay")
	public void TC001() throws Exception {
		Assay assay = assayModel.findAssayResult(session, "assay_A11", -1, 4 ) ;
		Gson gson = new Gson() ;
		System.out.println( gson.toJson(assay) );
		assertThat( assay, is(notNullValue()) ) ;
	}
//	@Test
	@TestCaseInfo(input = "a assay id", expected="the assay")
	public void TC002() throws Exception {
		
		long beginTime = System.currentTimeMillis();
		Assay assay = assayModel.findAssayResult(session, "6b86e8a9-4fd3-4e45-b208-7b95aee0f252", -1, 1 ) ;
		logger.debug("Get Assay(100 beads/well ) spend time : "+ (System.currentTimeMillis()-beginTime));
		
		beginTime = System.currentTimeMillis();
		assay = assayModel.findAssayResult(session, "04a133a6-a4f1-45b7-a762-5010d6b735df", -1, 1 ) ;
		logger.debug("Get Assay(500 beads/well) spend time : "+ (System.currentTimeMillis()-beginTime));
		
		beginTime = System.currentTimeMillis();
		assay = assayModel.findAssayResult(session, "3d71a16e-a172-405e-8756-619a235c53fa", -1, 1 ) ;
		logger.debug("Get Assay(1000 beads/well) spend time : "+ (System.currentTimeMillis()-beginTime));
		
//		assertThat( assay, is(notNullValue()) ) ;
	}
}
