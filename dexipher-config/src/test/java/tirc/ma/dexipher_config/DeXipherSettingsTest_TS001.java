package tirc.ma.dexipher_config;

import java.io.File;
import java.io.IOException;

import org.junit.AfterClass;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.MethodSorters;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import tirc.lib.err.ret.Result;
import tirc.tool.test_tool.TestMethodCollector;
import tirc.tool.test_tool.TestReportInfo;
import tirc.tool.test_tool.TestType;

@RunWith(SpringRunner.class)
@SpringBootTest
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.dexipher_config.DeXipherSettings.class, type=TestType.Integration )
public class DeXipherSettingsTest_TS001 extends TestMethodCollector {

	private static final Logger logger = LoggerFactory.getLogger(DeXipherSettingsTest_TS001.class);

	@BeforeClass
	public static void beforeClass() {
		File f = new File(DeXipherSettings.FILE_NAME_WITH_PATH);
		File fbak = new File(DeXipherSettings.FILE_NAME_WITH_PATH+".restore");
		if (fbak.exists()) fbak.delete();
		if (f.exists()) {
			f.renameTo(fbak);
		}
	}
	
	@AfterClass
	public static void afterClass() {
		
		TestMethodCollector.afterClass();
		
		File f = new File(DeXipherSettings.FILE_NAME_WITH_PATH);
		File fbak = new File(DeXipherSettings.FILE_NAME_WITH_PATH+".restore");
		if (f.exists()) f.delete();
		if (fbak.exists()) {
			fbak.renameTo(f);
		}
		
	}
	
	
    @Test
    public void TC001_Create() throws IOException {
    	
    	File f = new File(DeXipherSettings.FILE_NAME_WITH_PATH);
    	Assert.assertFalse(f.exists());
    	
    	DeXipherSettings inst = DeXipherSettings.getInstance();
    	
    	Assert.assertTrue(f.exists());
    	
    }
    

    @Test
    public void TC002_Update() throws IOException {
    	
    	DeXipherSettings inst = DeXipherSettings.getInstance();
    	
    	inst.setDexipher_client_name("test_client");
    	String value = inst.getDexipher_client_name();
    	
    	Assert.assertEquals("test_client", value);
	 
    }
    
    @Test
    public void TC003_Reload() throws IOException {
    	
    	DeXipherSettings inst = DeXipherSettings.getInstance();
    	
    	inst.setDexipher_client_name("test_client");
    	
    	String value = inst.getDexipher_client_name();   	
    	Assert.assertEquals("test_client", value);
    	
    	inst.save();
    	
     	inst.setDexipher_client_name("error_value"); //write a wrong data
    	value = inst.getDexipher_client_name();   	
    	Assert.assertEquals("error_value", value);
    	
    	Result ret = inst.reload(DeXipherSettings.FILE_NAME_WITH_PATH);
    	
    	logger.debug("data:{}", ret.getData());
    	
    	value = inst.getDexipher_client_name();   	
    	Assert.assertEquals("test_client", value);
    	
	 
    }

}
