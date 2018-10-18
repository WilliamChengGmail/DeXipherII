package tirc.ma.dexipher_model.raw_assay;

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
import tirc.ma.dexipher_model.EFrameFormat;
import tirc.ma.dexipher_model.EFrameType;
import tirc.ma.dexipher_model.ELicense;
import tirc.ma.dexipher_model.RawAssayModel;
import tirc.ma.dexipher_model.TestConfig;
import tirc.tool.test_tool.TestCaseInfo;
import tirc.tool.test_tool.TestMethodCollector;
import tirc.tool.test_tool.TestReportInfo;
import tirc.tool.test_tool.TestType;

@RunWith(SpringRunner.class)
@SpringBootTest
@EnableAspectJAutoProxy
@ContextConfiguration(classes={DexipherModelConfig.class, TestConfig.class})
@TestPropertySource("classpath:test.properties")
@Transactional
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.dexipher_model.RawAssayModelImpl.class, type=TestType.Integration )
public class FS005_SetFrame extends TestMethodCollector {
	@Resource private RawAssayModel rawAssayModel ;
	@Resource private AccountModel accountModel ;
	private Session session ;

	@Before
	public void init() {
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN,  ELicense.RUO, null ) ;
	}

	@Test
	@TestCaseInfo(input = "a file inputStream", expected="adds the file to FrameLocation")
	public void TC001() throws Exception {
		EFrameFormat format = EFrameFormat.JPEG_80 ;
		String rawAssayID = "assay_A1" ;
		int wellIdx = 5 ;
		int frameIdx = 78 ;
		EFrameType type = EFrameType.F1 ;

	    URL url = Thread.currentThread().getContextClassLoader().getResource("test_upload_image.jpg");
	    File file = new File(url.getPath());

	    InputStream stream = new FileInputStream(file);
		rawAssayModel.setFrame(session, rawAssayID, format, wellIdx, frameIdx, type, stream);

		stream = rawAssayModel.getFrame(session, rawAssayID, format, wellIdx, frameIdx, type);
		assertThat( stream, is(notNullValue())) ;
	}
}
