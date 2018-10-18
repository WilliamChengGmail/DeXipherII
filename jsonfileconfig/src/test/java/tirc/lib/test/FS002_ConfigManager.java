package tirc.lib.test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.util.Arrays;

import org.junit.Before;
import org.junit.Test;

import tirc.lib.json.Config;
import tirc.lib.json.ConfigManager;
import tirc.tool.test_tool.TestMethodCollector;
import tirc.tool.test_tool.TestReportInfo;
import tirc.tool.test_tool.TestType;

@TestReportInfo( target=tirc.lib.json.ConfigManager.class, type=TestType.Unit )
public class FS002_ConfigManager extends TestMethodCollector {
	@Before
	public void before() {
		ConfigManager.init(
				"DefaultConfig", 
				System.getProperty("user.home") + File.separator + "Documents", 
				"config.json");
	}
	
	@Test
	public void TC001(){
		// test save
		Config config = ConfigManager.getConfig("DefaultConfig");
		if(config == null){
			System.out.println("No config! create new config file!");
			config.set("myData", 87);
			config.set("myData2", 88);
			config.set("myData3", "abd");
			config.set("floatArr", new float[]{0, 0});
			ConfigManager.save("DefaultConfig");
		}
		File f = new File(ConfigManager.getInfo("DefaultConfig").getFile_name_with_path());
		assertTrue(f.exists());
	}
	
	@Test
	public void TC002() {
		// test load
		Config config = ConfigManager.getConfig("DefaultConfig");
		int myData = config.get("myData", int.class);
		int myData2 = config.get("myData2", int.class);
		String myData3 = config.get("myData3", String.class);
		float[] floatArr = config.get("floatArr", float[].class);
		System.out.println(myData);
		System.out.println(myData2);
		System.out.println(myData3);
		System.out.println(Arrays.toString(floatArr));
		
		assertEquals(87, myData);
		assertEquals(88, myData2);
		assertEquals("abd", myData3);
		assertTrue(Arrays.equals(new float[] {0, 0}, floatArr));
	}
}
