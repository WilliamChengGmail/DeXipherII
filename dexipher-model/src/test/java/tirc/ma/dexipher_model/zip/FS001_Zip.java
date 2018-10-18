package tirc.ma.dexipher_model.zip;

import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertThat;

import java.io.File;
import java.net.URL;

import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.MethodSorters;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.transaction.annotation.Transactional;

import tirc.ma.dexipher_model.ZipModel;
import tirc.tool.test_tool.TestCaseInfo;
import tirc.tool.test_tool.TestMethodCollector;
import tirc.tool.test_tool.TestReportInfo;
import tirc.tool.test_tool.TestType;

@RunWith(SpringRunner.class)
@SpringBootTest
@TestPropertySource("classpath:test.properties")
@EnableAspectJAutoProxy
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.dexipher_model.ZipModel.class, type=TestType.Unit )
public class FS001_Zip extends TestMethodCollector {

	@Test
	@TestCaseInfo(input = "existing file", expected="zip file successfully")
	public void TC001() throws Exception {
	    URL url = Thread.currentThread().getContextClassLoader().getResource("test_upload_image.jpg");
	    File srcfile = new File(url.getPath());
	    String destPath = srcfile.getParent()+File.separator+"dest_file.zip";
	    File destFile = new File(destPath);
	    
	    assertThat(destFile.exists(),is(false));
		ZipModel.zip(srcfile.toString(), destPath, ZipModel.PASSWORD);
		assertThat(destFile.exists(),is(true));
		
		//rollback
		destFile.delete();
	}
	@Test
	@TestCaseInfo(input = "existing folder", expected="zip folder successfully")
	public void TC002() throws Exception {
	    URL url = Thread.currentThread().getContextClassLoader().getResource("test_zip_folder");
	    File srcfile = new File(url.getPath());
	    String destPath = srcfile.getParent()+File.separator+"dest_file.zip";
	    File destFile = new File(destPath);
	    
	    assertThat(destFile.exists(),is(false));
		ZipModel.zip(srcfile.toString(), destPath, ZipModel.PASSWORD);
		assertThat(destFile.exists(),is(true));
		
		//rollback
		destFile.delete();
	}
}
