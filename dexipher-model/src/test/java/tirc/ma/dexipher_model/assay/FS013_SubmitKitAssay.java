package tirc.ma.dexipher_model.assay;

import java.util.ArrayList;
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
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.transaction.annotation.Transactional;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import tirc.authority.Session;
import tirc.ma.dexipher_model.AccountModel;
import tirc.ma.dexipher_model.AssayModel;
import tirc.ma.dexipher_model.DexipherModelConfig;
import tirc.ma.dexipher_model.EAnalyzerType;
import tirc.ma.dexipher_model.ELicense;
import tirc.ma.dexipher_model.KitEnc;
import tirc.ma.dexipher_model.KitEncCandidate;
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
public class FS013_SubmitKitAssay extends TestMethodCollector {
	private static final Logger logger = LoggerFactory.getLogger(FS013_SubmitKitAssay.class);
	@Resource private AssayModel assayModel ;
	@Resource private AccountModel accountModel ;
	private Session session ;
	private Gson gson = new GsonBuilder().setPrettyPrinting().create();
	@Before
	public void init() {
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN,  ELicense.RUO, null ) ;
	}

	@Test
	@TestCaseInfo(input = "submitKitAssay")
	public void TC001() throws Exception {
		String assayId = "assay_D10";
		Map<Integer, KitEncCandidate> map = assayModel.submitKitAssay(session, assayId);
		logger.info("{}", new Gson().toJson(map));
		
		for(Integer i : map.keySet()) {
			KitEncCandidate candidate = map.get(i);
			if(candidate.getKitEncList().size() > 1) {
				List<KitEnc> encs = new ArrayList<KitEnc>();
				encs.add(candidate.getKitEncList().get(0));
				candidate.setKitEncList(encs);
			}
		}
		assayModel.createKitAssay(session, assayId, EAnalyzerType.QUANTITATIVE_KIT, map);
	}
}
