package tirc.ma.dexipher_model.test_data;

import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertThat;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Resource;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.transaction.annotation.Transactional;

import com.google.gson.Gson;

import tirc.authority.DataObject;
import tirc.authority.Session;
import tirc.ma.dexipher_model.AccountModel;
import tirc.ma.dexipher_model.AssayAbstract;
import tirc.ma.dexipher_model.AssayModel;
import tirc.ma.dexipher_model.DexipherModelConfig;
import tirc.ma.dexipher_model.ELicense;
import tirc.ma.dexipher_model.EObjectRight;
import tirc.ma.dexipher_model.TestConfig;

@RunWith(SpringRunner.class)
@SpringBootTest()
@EnableAspectJAutoProxy
@ContextConfiguration(classes={DexipherModelConfig.class, TestConfig.class})
@TestPropertySource("classpath:test.properties")
@Transactional
public class Case2Creator{
	@Resource private AccountModel accountModel ;
	@Autowired private TestDataCreator rawAssayC ;
	@Autowired private TestDataCreator userA ;
	@Autowired private TestDataCreator userB ;
	@Autowired private TestDataCreator adminB ;
	@Autowired private JdbcTemplate jdbcTemplate ;
	@Autowired private AssayModel assayModel ;
	private Session rootSession ;
	private static final Logger logger = LoggerFactory.getLogger(Case2Creator.class) ;
	
	@Before
	public void init() {
		jdbcTemplate.update("DELETE FROM assay WHERE 1=1") ;
		jdbcTemplate.update("DELETE FROM assay_sample WHERE 1=1") ;
		jdbcTemplate.update("DELETE FROM assay_well WHERE 1=1") ;
		jdbcTemplate.update("DELETE FROM bead WHERE 1=1") ;
		jdbcTemplate.update("DELETE FROM calibration WHERE 1=1") ;
		jdbcTemplate.update("DELETE FROM calibration_enc WHERE 1=1") ;
		jdbcTemplate.update("DELETE FROM data_object WHERE 1=1") ;
		jdbcTemplate.update("DELETE FROM installed_app WHERE 1=1") ;
		jdbcTemplate.update("DELETE FROM kit_enc WHERE 1=1") ;
//		jdbcTemplate.update("DELETE FROM linker_link WHERE 1=1") ;
//		jdbcTemplate.update("DELETE FROM linker_node WHERE 1=1") ;
		jdbcTemplate.update("DELETE FROM logger WHERE 1=1") ;
		jdbcTemplate.update("DELETE FROM nickname WHERE 1=1") ;
		jdbcTemplate.update("DELETE FROM panel WHERE 1=1") ;
		jdbcTemplate.update("DELETE FROM panel_bead WHERE 1=1") ;
//		jdbcTemplate.update("DELETE FROM pi_mask WHERE 1=1") ;
		jdbcTemplate.update("DELETE FROM protocol WHERE 1=1") ;
		jdbcTemplate.update("DELETE FROM protocol_bead_def WHERE 1=1") ;
		jdbcTemplate.update("DELETE FROM raw_assay WHERE 1=1") ;
		jdbcTemplate.update("DELETE FROM raw_assay_well WHERE 1=1") ;
	}

	@Test
	public void TC001() throws Exception {
		//create session
		rootSession = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN, ELicense.RUO, null ) ;
		
		//create user
		//owner group A
		userA.create(rootSession, "au1" );
		//group member group A
		userA.create(rootSession, "au2" );
		//other group B
		userB.create(rootSession, "bu1" );
		//ALLDATA user group B
		adminB.create(rootSession, "admin");
		
		Map<String,String> userMap = new HashMap<String,String>();
		userMap.put("OWNER", "au1");
		userMap.put("GROUP", "au2");
		userMap.put("OTHER", "bu1");
		userMap.put("ADMIN", "admin");
		
		//create test assay
		Session session = accountModel.createSession( "au1", "au1", ELicense.RUO, null ) ;
		rawAssayC.create(session, "assay_A1" );
		
		//find assay permission
		String assayId = "assay_A11";
		DataObject dataObject = accountModel.findDataObjectByID(rootSession, "assay_A11");
		
		for(int i=0;i<2;i++) {
			dataObject.setUserPermission( EObjectRight.READ.ordinal(),i==0?false:true );
			for(int j=0;j<2;j++) {				
				dataObject.setGroupPermission( EObjectRight.READ.ordinal(), j==0?false:true );
				for(int k=0;k<2;k++) {				
					dataObject.setOtherPermission( EObjectRight.READ.ordinal(), k==0?false:true );
					for(int m=0;m<2;m++) {				
						dataObject.setUserPermission( EObjectRight.WRITE.ordinal(), m==0?false:true );
						for(int n=0;n<2;n++) {				
							dataObject.setGroupPermission( EObjectRight.WRITE.ordinal(), n==0?false:true );
							for(int p=0;p<2;p++) {				
								dataObject.setOtherPermission( EObjectRight.WRITE.ordinal(), p==0?false:true );
								//update assay permission
								accountModel.updateDataObject(rootSession, dataObject);
								DataObject foundDataObject = accountModel.findDataObjectByID(rootSession, assayId);
								for(String userType : userMap.keySet()) {
									
									boolean actualReadable = false;
									boolean actualWritable = false;
									boolean expectReadable = false;
									boolean expectWritable = false;
									
									String account = userMap.get(userType);
									if(userType.equals("OWNER")) {
										if(foundDataObject.isU_0() || foundDataObject.isG_0())
											expectReadable = true;
										else
											expectReadable = false;
										
										if(foundDataObject.isU_1() || foundDataObject.isG_1())
											expectWritable = true;
										else
											expectWritable = false;
									}else if(userType.equals("GROUP")) {
										expectReadable = foundDataObject.isG_0();
										expectWritable = foundDataObject.isG_1();
									}else if(userType.equals("OTHER")) {
										expectReadable = foundDataObject.isO_0();
										expectWritable = foundDataObject.isO_1();
									}else if(userType.equals("ADMIN")) {
										expectReadable = true;
										expectWritable = true;
									}

									//create session for user
									session = accountModel.createSession( account, account,  ELicense.RUO, null ) ;
									List<AssayAbstract> abstractList = assayModel.findAssayAbstract(session, null, null, null, null, null, null, null, null);
									
									if(abstractList.size() > 0 ) {
										actualReadable = true;
										logger.info("AssayAbstract : {}",new Gson().toJson(abstractList));
									}
									
									actualWritable = accountModel.hasWritePermission(session, assayId);
									
									logger.info("user:{} , permission:{}{}{} {}{}{}, ER:{} AR:{}, EW:{} AW:{}" ,
											account,
											foundDataObject.isU_0()?"R":"-",
											foundDataObject.isG_0()?"R":"-",
											foundDataObject.isO_0()?"R":"-",
											foundDataObject.isU_1()?"W":"-",
											foundDataObject.isG_1()?"W":"-",
											foundDataObject.isO_1()?"W":"-",
											expectReadable,
											actualReadable,
											expectWritable,
											actualWritable)	;
									assertThat( actualReadable, is(expectReadable) );
									assertThat( actualWritable, is(expectWritable) );
								}
							}
						}
					}
				}
			}
		}
	}


}
