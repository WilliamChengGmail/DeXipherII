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
import org.springframework.beans.factory.annotation.Autowired;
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
import tirc.ma.dexipher_model.Assay;
import tirc.ma.dexipher_model.AssayModel;
import tirc.ma.dexipher_model.DexipherModelConfig;
import tirc.ma.dexipher_model.EAnalyzerType;
import tirc.ma.dexipher_model.ELicense;
import tirc.ma.dexipher_model.KitEnc;
import tirc.ma.dexipher_model.KitEncAnalysis;
import tirc.ma.dexipher_model.KitEncCandidate;
import tirc.ma.dexipher_model.KitEncMappingSummary;
import tirc.ma.dexipher_model.TestConfig;
import tirc.tool.rdbasst.GenericsDAO;
import tirc.tool.rdbasst.SQLWhere;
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
	@Resource private GenericsDAO assayDAO;
	private Session session ;
//	private Gson gson = new GsonBuilder().setPrettyPrinting().create();
	private Gson gson = new Gson();
	@Before
	public void init() {
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN,  ELicense.RUO, null ) ;
	}

	@Test
	@TestCaseInfo(input = "submitKitAssay")
	public void TC000() throws Exception {
		String assayId = "assay_D10";
		KitEncMappingSummary summary = assayModel.submitKitAssay(session, assayId ,EAnalyzerType.QUALITATIVE_KIT);
		Map<Integer, KitEncCandidate> map = summary.getCandidateMap();
		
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
	
	@Test
	public void TC001() throws Exception {
		encMapping("KitAssay20200218_174643TC010", EAnalyzerType.QUALITATIVE_KIT);
	}
	@Test
	public void TC002() throws Exception {
		encMapping("KitAssay20200218_174643TC020",EAnalyzerType.QUALITATIVE_KIT );
	}
	@Test
	public void TC003() throws Exception {
		encMapping("KitAssay20200218_174643TC030",EAnalyzerType.QUALITATIVE_KIT );
	}
	@Test
	public void TC004() throws Exception {
		encMapping("KitAssay20200218_174643TC040",EAnalyzerType.QUALITATIVE_KIT );
	}
	@Test
	public void TC005() throws Exception {
		encMapping("KitAssay20200218_174643TC050",EAnalyzerType.QUALITATIVE_KIT );
	}
	
	//定量TC01
	@Test
	public void TC006() throws Exception {
		encMapping("KitAssay20200217_111807TC010",EAnalyzerType.QUANTITATIVE_KIT );
	}
	//定量TC02
	@Test
	public void TC007() throws Exception {
		encMapping("KitAssay20200217_111807TC020",EAnalyzerType.QUANTITATIVE_KIT );
	}
	//定量TC03
	@Test
	public void TC008() throws Exception {
		encMapping("KitAssay20200217_111807TC030",EAnalyzerType.QUANTITATIVE_KIT );
	}
	private void encMapping(String assayId, EAnalyzerType type) {
		KitEncMappingSummary summary = assayModel.submitKitAssay(session, assayId, type);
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
		
		list =assayModel.analyzeKitAssay(session, map, type, false);
		logger.debug("analysis :{}", gson.toJson(list));
		
		assayModel.createKitAssay(session, assayId, type, map);
		
		Assay a = assayDAO.findByPK(Assay.class, assayId);
		SQLWhere where = new SQLWhere();
		where.and("raw_assay_id = ?", a.getRawAssayId());
		int count = 1;
		logger.debug("ids:{}", gson.toJson(assayDAO.findIDsByFilter(where)));
		for(String id :assayDAO.findIDsByFilter(where)) {
			logger.debug("assay"+ count++ + ":" + gson.toJson(assayModel.findAssayByID(session, id)));
		}
	}
}
