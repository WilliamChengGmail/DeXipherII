package tirc.ma.dexipher_adapter;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThat;

import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Stream;

import javax.annotation.Resource;

import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.MethodSorters;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.transaction.annotation.Transactional;

import tirc.authority.Session;
import tirc.ma.dexipher_model.AccountModel;
import tirc.ma.dexipher_model.AccountModelImpl;
import tirc.ma.dexipher_model.ELicense;
import tirc.ma.dexipher_model.PiMask;
import tirc.ma.dexipher_model.PiMaskModel;
import tirc.tool.test_tool.CaseResultCollector;

@RunWith(SpringRunner.class)
@SpringBootTest
@Transactional
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@ContextConfiguration(classes={TestConfig.class})
public class PiMaskModelTest extends CaseResultCollector{
	private static final Logger logger = LoggerFactory.getLogger( PiMaskModelTest.class ) ;
	@Resource private AccountModel accountModel ;
	@Resource private PiMaskModel piMaskModel ;
	
	private Session session ;

	@Before
	public void init() {
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN, ELicense.valueOf("RUO"), null ) ;
	}
	
	@Test
	public void TC001() throws Exception{
		//*** create ***
//		PiMask p = new PiMask();
//		p.setID("test_id");
//		p.setMaskGroup("test_masK_group");
//		p.setMaskID("test_mask_id");
//		piMaskModel.create(session, p);
		
		//*** findAll ***
		List<PiMask> list = piMaskModel.findAll(session);
		assertNotNull(list);
		
	}
}
