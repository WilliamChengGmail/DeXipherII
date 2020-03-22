package tirc.ma.dexipher_adapter.assay;

import java.util.List;
import java.util.Map;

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
import tirc.ma.dexipher_model.AccountModel;
import tirc.ma.dexipher_model.AssayModel;
import tirc.ma.dexipher_model.EAnalyzerType;
import tirc.ma.dexipher_model.ELicense;
import tirc.ma.dexipher_model.KitEncAnalysis;
import tirc.ma.dexipher_model.KitEncCandidate;
import tirc.ma.dexipher_model.KitEncMappingSummary;
import tirc.tool.test_tool.TestMethodCollector;
import tirc.tool.test_tool.TestReportInfo;
import tirc.tool.test_tool.TestType;

@RunWith(SpringRunner.class)
@SpringBootTest
@EnableAspectJAutoProxy
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.dexipher_adapter.AssayAdapterModelImpl.class, type=TestType.Integration )
public class FS013_SubmitKitAssay extends TestMethodCollector {
	private static final Logger logger = LoggerFactory.getLogger(FS013_SubmitKitAssay.class);
	@Resource private AssayModel assayModel ;
	@Resource private AccountModel accountModel ;
	private Session session ;
	private Gson gson = new Gson();
	@Before
	public void init() {
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN,  ELicense.RUO, null ) ;
	}
	
	@Test
	public void TC001() throws Exception {
		encMapping("KitAssay20200213_180631TC010" );
	}
	@Test
	public void TC002() throws Exception {
		encMapping("KitAssay20200213_180631TC020" );
	}
	@Test
	public void TC003() throws Exception {
		encMapping("KitAssay20200213_180631TC030" );
	}
	@Test
	public void TC004() throws Exception {
		encMapping("KitAssay20200213_180631TC040" );
	}
	@Test
	public void TC005() throws Exception {
		encMapping("KitAssay20200213_180631TC050" );
	}
	private void encMapping(String assayId) {
		KitEncMappingSummary summary = assayModel.submitKitAssay(session, assayId ,EAnalyzerType.QUALITATIVE_KIT);
		Map<Integer, KitEncCandidate> map = summary.getCandidateMap();
		List<KitEncAnalysis> list = summary.getAnalysisList();
		
		logger.debug("candidate:{}", gson.toJson(map));
		logger.debug("analysis :{}", gson.toJson(list));
		
		logger.debug("SELECT MAPPING KIT_ENC");
		
		for(Map.Entry<Integer, KitEncCandidate> entry : map.entrySet()) {
			KitEncCandidate kc = entry.getValue();
			if(kc.getMappingKitEncId() == null)
				kc.setMappingKitEncId(kc.getKitEncList().get(0).getId());
		}
		
		list =assayModel.analyzeKitAssay(session, map, EAnalyzerType.QUALITATIVE_KIT, false);
		logger.debug("analysis :{}", gson.toJson(list));
	}
}
