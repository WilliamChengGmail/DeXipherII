package tirc.lib;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.util.Arrays;

import org.junit.Before;
import org.junit.Test;

import tirc.lib.json.Config;
import tirc.lib.json.ConfigManager;

public class TestConfig {

	@Before
	public void before() {
		ConfigManager.init(
				"DefaultConfig", 
				System.getProperty("user.home") + File.separator + "Documents", 
				"config.json");
	}
	
	//@Test
	public void saveNewFile(){
		
		// 儲存
		Config config = ConfigManager.getConfig("DefaultConfig");
		config.set("myData", 87);
		config.set("myData2", 88);
		config.set("myData3", "abd");
		config.set("floatArr", new float[]{0, 0});
		config.set("intArr", new int[]{1,2});
		ConfigManager.save("DefaultConfig");
		
		File f = new File(ConfigManager.getInfo("DefaultConfig").getFile_name_with_path());
		assertTrue(f.exists());
	}
	
	@Test
	public void testLoad() {
		Config config = ConfigManager.getConfig("DefaultConfig");
		int myData = config.get("myData", int.class);
		int myData2 = config.get("myData2", int.class);
		String myData3 = config.get("myData3", String.class);
		float[] floatArr = config.get("floatArr", float[].class);
		int[] intArr = config.get("intArr", int[].class);
		System.out.println(myData);
		System.out.println(myData2);
		System.out.println(myData3);
		System.out.println(Arrays.toString(floatArr));
		System.out.println(Arrays.toString(intArr));
		
		assertEquals(87, myData);
		assertEquals(88, myData2);
		assertEquals("abd", myData3);
		assertTrue(Arrays.equals(new float[] {0, 0}, floatArr));
	}
}
