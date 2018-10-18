package tirc.ma.dexipher_model.calibration;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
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
import tirc.ma.dexipher_model.CalibrationEnc;
import tirc.ma.dexipher_model.CalibrationModel;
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
@TestFeatureInfo(id="FS001", desc = "createAllEncIds method")
@Transactional
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.dexipher_model.CalibrationModelImpl.class, type=TestType.Integration )
public class FS003_FindAllEncIds extends TestMethodCollector {
	@Resource private AccountModel accountModel ;
	@Resource private CalibrationModel calibrationModel ;
	private Session session ;

	@Before
	public void init() {
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN,  ELicense.RUO, null ) ;
	}

	@Test
	@TestCaseInfo(input = "nothing", expected="all calibrationEnc objects")
	public void TC003() throws Exception {
		CalibrationEnc ce = new CalibrationEnc() ;
		ce.setId("abc");
		ce.setKitId("kit_id");
		ce.setLotNumber("lotNumber");
		ce.setInstrumentModel("Plex100") ;
		ce.setLotId1(3);
		ce.setLotId2(5);
		ce.setSignalValue(new double[]{12,12,51,65,84,32} );
		ce.setUpperLimit(new double[]{12,12,51,65,84,32} );
		ce.setLowerLimit(new double[]{12,12,51,65,84,32} );
		ce.setExpirationDate("2017-12-30 12:45:00.000");
		calibrationModel.createEnc(session, ce );
		List<String> list = calibrationModel.findAllEncIds(session);
		assertThat( list, is(notNullValue()) );
		assertThat( list.size(), is(1) );
	}
}
