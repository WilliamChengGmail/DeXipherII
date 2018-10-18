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
import tirc.ma.dexipher_model.Calibration;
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
@TestFeatureInfo(id="FS001", desc = "findEnc method")
@Transactional
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.dexipher_model.CalibrationModelImpl.class, type=TestType.Integration )
public class FS005_FindCalibrations extends TestMethodCollector {
	@Resource private AccountModel accountModel ;
	@Resource private CalibrationModel calibrationModel ;
	private Session session ;

	@Before
	public void init() {
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN,  ELicense.RUO, null ) ;
		
		String id = "def";
		String kitId = "kit_id";
		String model = "Plex100";
		Calibration calibration = new Calibration() ;
		calibration.setId(id);
		calibration.setKitId(kitId);
		calibration.setInstrumentModel(model);
		calibration.setInstrumentSN("12354") ;
		calibration.setCalibrationFactor( 0.5f ) ;
		calibration.setCalibrationBlank(123);
		calibration.setCreatorId("123");
		calibration.setCreatorName("befoo");
		calibration.setLotId("lot_id_12356");
		calibrationModel.createCalibration(session, calibration );	}

	@Test
	@TestCaseInfo(input = "existing calibrationEnc object", expected="the calibrationEnc object")
	public void TC001() throws Exception {
		List<Calibration> calibrations = calibrationModel.findCalibrations(session, "Plex100", "12354") ;
		assertThat( calibrations, is(notNullValue()) );
		assertThat( calibrations.size(), is(1) );
		for( Calibration c : calibrations ) {
			System.out.println(c) ;
		}
	}

}
