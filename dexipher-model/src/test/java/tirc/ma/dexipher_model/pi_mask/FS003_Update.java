package tirc.ma.dexipher_model.pi_mask;

import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertThat;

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
import tirc.ma.dexipher_model.DexipherModelConfig;
import tirc.ma.dexipher_model.ELicense;
import tirc.ma.dexipher_model.PiMask;
import tirc.ma.dexipher_model.PiMaskModel;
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
@TestFeatureInfo(id="FS003", desc = "update method")
@Transactional
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.dexipher_model.PiMaskModelImpl.class, type=TestType.Integration )
public class FS003_Update extends TestMethodCollector {
	@Resource private PiMaskModel piMaskModel;
	@Resource private AccountModel accountModel;

	private Session session ;

	@Before
	public void init() {
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN,  ELicense.RUO, null ) ;
	}

	@Test
	@TestCaseInfo(input = "", expected="update specific piMask")
	public void TC001() throws Exception {
		List<PiMask> piMasks = piMaskModel.findAll(session);
		PiMask piMask = piMasks.get(0);
		piMask.setMaskGroup("MG");
		piMask.setBeadCode("789");
		
		piMaskModel.update(session, piMask);
		
		piMask = piMaskModel.findAll(session).get(0);
		assertThat( piMask.getMaskGroup(), is("MG") ) ;
		assertThat( piMask.getBeadCode(), is("789") ) ;
	}

}
