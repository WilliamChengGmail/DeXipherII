package tirc.ma.dexipher_model.assay;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.junit.Assert.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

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
import tirc.ma.dexipher_model.AssayModel;
import tirc.ma.dexipher_model.DexipherModelConfig;
import tirc.ma.dexipher_model.EAnalyzerType;
import tirc.ma.dexipher_model.ELicense;
import tirc.ma.dexipher_model.KitEnc;
import tirc.ma.dexipher_model.KitEncCandidate;
import tirc.ma.dexipher_model.KitEncMappingSummary;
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
@TestFeatureInfo(id="FS013", desc = "createKitAssay method")
@Transactional
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.dexipher_model.AssayModelImpl.class, type=TestType.Integration )
public class FS007_CreateKitAssay extends TestMethodCollector {
	@Resource private AssayModel assayModel ;
	@Resource private AccountModel accountModel ;
	private Session session ;

	@Before
	public void init() {
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN,  ELicense.RUO, null ) ;
	}

	@Test
	@TestCaseInfo(input = "KitEncCandidate object", expected="create kit assay ")
	public void TC001() throws Exception {
		String assayId = "190b7cf8-18c7-42ff-ae15-a3180511feda";
		KitEncMappingSummary summary = assayModel.submitKitAssay(session,assayId, EAnalyzerType.QUALITATIVE_KIT);
		 Map<Integer, KitEncCandidate> map = summary.getCandidateMap();
		  
		assertThat(map,is(notNullValue()));
		
		//將每一組KitEncCandidate其kitEnc設為一組
		for(Integer sampleIdx : map.keySet()) {
			KitEncCandidate candidate = map.get(sampleIdx);
			if(candidate.getId().equals("UNKNOWN"))
				continue;
			
			if(candidate.getKitEncList().size() != 1){
				List<KitEnc> list = new ArrayList<KitEnc>();
				list.add(candidate.getKitEncList().get(0));
				candidate.setKitEncList(list);
			}
		}
		assayModel.createKitAssay(session, assayId, EAnalyzerType.QUALITATIVE_KIT, map);
	}
}
