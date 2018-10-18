package tirc.ma.dexipher_model.kit_enc;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertThat;

import java.time.LocalDate;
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
import tirc.ma.dexipher_model.CalibrationEnc;
import tirc.ma.dexipher_model.CalibrationModel;
import tirc.ma.dexipher_model.DexipherModelConfig;
import tirc.ma.dexipher_model.ELicense;
import tirc.ma.dexipher_model.KitEnc;
import tirc.ma.dexipher_model.KitEncModel;
import tirc.ma.dexipher_model.TestConfig;
import tirc.tool.rdbasst.ObjectConverter;
import tirc.tool.test_tool.CaseResultCollector;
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
@TestFeatureInfo(id="FS001", desc = "create method")
@Transactional
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.dexipher_model.KitEncModelImpl.class, type=TestType.Integration )
public class FS001_Create extends TestMethodCollector {
	@Resource private AccountModel accountModel ;
	@Resource private KitEncModel kitEncModel;
	private Session session ;

	@Before
	public void init() {
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN,  ELicense.RUO, null ) ;
	}

	@Test
	public void TC001() throws Exception {
		KitEnc kitEnc = new KitEnc();

		String id = UUID.randomUUID().toString();
		kitEnc.setId(id);
		kitEnc.setKitId("114");
		kitEnc.setLotNumber("11325");
		kitEnc.setKitName("Kit D");
		kitEnc.setAppName("App D");
		kitEnc.setAppMajor1(1);
		kitEnc.setAppMinor1(3);
		kitEnc.setAppMinor2(4);
		kitEnc.setAppBranch(7);
		kitEnc.setLotId1(209);
		kitEnc.setLotId2(713);
		kitEnc.setLotIdV2("1");
		kitEnc.setExpirationDate(ObjectConverter.convert(LocalDate.now(), String.class));
		kitEncModel.create(session, kitEnc);
			
		KitEnc foundKitEnc = kitEncModel.findByID(session, id);
		assertThat(foundKitEnc,is(notNullValue()));
	}
}
