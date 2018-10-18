package tirc.ma.dexipher_model.test_data;

import javax.annotation.Resource;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.transaction.annotation.Transactional;

import tirc.authority.Session;
import tirc.ma.dexipher_model.AccountModel;
import tirc.ma.dexipher_model.AccountModelImpl;
import tirc.ma.dexipher_model.DexipherModelConfig;
import tirc.ma.dexipher_model.ELicense;
import tirc.ma.dexipher_model.KitEncModel;
import tirc.ma.dexipher_model.TestConfig;

@RunWith(SpringRunner.class)
@SpringBootTest()
@EnableAspectJAutoProxy
@ContextConfiguration(classes={DexipherModelConfig.class, TestConfig.class})
@TestPropertySource("classpath:test.properties")
//@Transactional
public class Case1Creator  {
	@Resource private AccountModel accountModel ;
	@Autowired private TestDataCreator rawAssayA ;
	@Autowired private TestDataCreator rawAssayB ;
	@Autowired private TestDataCreator rawAssayC ;
	@Autowired private TestDataCreator panelA ;
	@Autowired private TestDataCreator panelB ;
	@Autowired private TestDataCreator protocolA ;
	@Autowired private TestDataCreator protocolB ;

	@Autowired private UserA userA ;
	@Autowired private UserB userB ;
	@Autowired private ManagerA managerA ;
	@Autowired private ManagerB managerB ;
	@Autowired private KitEncA kitEncA ;
	@Autowired private JdbcTemplate jdbcTemplate ;
	@Autowired private PiMaskImport piMaskImport ;
	private Session session ;

	@Before
	public void init() {
		jdbcTemplate.update("DELETE FROM assay WHERE 1=1") ;
		jdbcTemplate.update("DELETE FROM assay_sample WHERE 1=1") ;
		jdbcTemplate.update("DELETE FROM assay_well WHERE 1=1") ;
		jdbcTemplate.update("DELETE FROM bead WHERE 1=1") ;
		jdbcTemplate.update("DELETE FROM calibration WHERE 1=1") ;
		jdbcTemplate.update("DELETE FROM calibration_enc WHERE 1=1") ;
		jdbcTemplate.update("DELETE FROM data_object WHERE 1=1") ;
		jdbcTemplate.update("DELETE FROM kit_enc WHERE 1=1") ;
//		jdbcTemplate.update("DELETE FROM linker_link WHERE 1=1") ;
//		jdbcTemplate.update("DELETE FROM linker_node WHERE 1=1") ;
		jdbcTemplate.update("DELETE FROM logger WHERE 1=1") ;
		jdbcTemplate.update("DELETE FROM nickname WHERE 1=1") ;
		jdbcTemplate.update("DELETE FROM panel WHERE 1=1") ;
		jdbcTemplate.update("DELETE FROM panel_bead WHERE 1=1") ;
		jdbcTemplate.update("DELETE FROM pi_mask WHERE 1=1") ;
		jdbcTemplate.update("DELETE FROM protocol WHERE 1=1") ;
		jdbcTemplate.update("DELETE FROM protocol_bead_def WHERE 1=1") ;
		jdbcTemplate.update("DELETE FROM raw_assay WHERE 1=1") ;
		jdbcTemplate.update("DELETE FROM raw_assay_well WHERE 1=1") ;
	}

	@Test
	public void TC001() throws Exception {
		//create session
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN, ELicense.RUO, null ) ;
		//create user
		userA.create(session, "au1" );
		userA.create(session, "au2" );
		userB.create(session, "bu1" );
		userB.create(session, "bu2" );
		managerA.create( session, "am1" );
		managerB.create( session, "bm1" );
		
		session = accountModel.createSession( "au1", "au1",  ELicense.RUO, null ) ;
		piMaskImport.create(session,"PICodeDB_20160201.csv");
		kitEncA.create(session, "kitEncA1" );
		panelA.create(session, "panelA1" );
		panelA.create(session, "panelA2" );
		panelA.create(session, "panelA3" );
		panelB.create(session, "panelB1" );
		panelB.create(session, "panelB2" );
		panelB.create(session, "panelB3" );
		protocolA.create(session, "protocol_A1" );
		protocolA.create(session, "protocol_A2" );
		protocolA.create(session, "protocol_A3" );
		protocolB.create(session, "protocol_B1" );
		protocolB.create(session, "protocol_B2" );
		protocolB.create(session, "protocol_B3" );
		
		rawAssayA.create(session, "assay_A1" );
		rawAssayB.create(session, "assay_B1" );
		rawAssayA.create(session, "assay_A2" );
		rawAssayB.create(session, "assay_B2" );
		rawAssayA.create(session, "assay_A3" );
		rawAssayB.create(session, "assay_B3" );
		rawAssayC.create(session, "assay_C1" );
	}
//	@Test
	public void TC002() throws Exception {
		//create session
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN, ELicense.RUO, null ) ;
		//import piMask
		piMaskImport.create(session,"PICodeDB_20160201.csv");
	}

}
