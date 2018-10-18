package tirc.ma.dexipher_model.kit_enc;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertThat;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.net.URL;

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
import tirc.ma.dexipher_model.KitEncModel;
import tirc.ma.dexipher_model.TestConfig;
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
public class FS004_UploadKitEnc extends TestMethodCollector {
	@Resource private AccountModel accountModel ;
	@Resource private KitEncModel kitEncModel;
	private Session session ;

	@Before
	public void init() {
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN,  ELicense.RUO, null ) ;
	}

	@Test
	public void TC001() throws Exception {
	    URL url = Thread.currentThread().getContextClassLoader().getResource("test_kitEnc_file.enc");
	    File file = new File(url.getPath());
	    InputStream inputStream = new FileInputStream(file);
	    //upload
	    kitEncModel.uploadKitEnc(session, "kitEncA1", inputStream);
	    //download
		inputStream = kitEncModel.downloadKitEnc(session, "kitEncA1");
		assertThat(inputStream,is(notNullValue()));
	}
}
