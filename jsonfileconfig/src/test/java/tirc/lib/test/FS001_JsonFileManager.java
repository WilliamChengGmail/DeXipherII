package tirc.lib.test;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import tirc.lib.err.BaseErr;
import tirc.lib.err.ret.Result;
import tirc.lib.json.JsonFileManager;
import tirc.tool.test_tool.TestMethodCollector;
import tirc.tool.test_tool.TestReportInfo;
import tirc.tool.test_tool.TestType;

@TestReportInfo( target=tirc.lib.json.JsonFileManager.class, type=TestType.Unit )
public class FS001_JsonFileManager extends TestMethodCollector{
	
	private static class MyObject {
		int data = 2;

		public int getData() {
			return data;
		}

		public void setData(int data) {
			this.data = data;
		}
	}
	
	@Test
	public void TC001(){
		TestJsonConfig config = new TestJsonConfig();
		config.setVer(2);
		JsonFileManager.save("TestConfig.json", config);
		Result<TestJsonConfig> ret = JsonFileManager.read("TestConfig.json", TestJsonConfig.class);
		TestJsonConfig config2 = ret.getData();
		assertEquals(config.getVer(), config2.getVer());
	}
	
	@Test
	public void TC002(){
		TestJsonConfig config = new TestJsonConfig();
		config.setName("xyz");
		JsonFileManager.save("TestConfig.json", config);
		Result<TestJsonConfig> ret = JsonFileManager.read("TestConfig.json", TestJsonConfig.class);
		TestJsonConfig config2 = ret.getData();
		assertEquals(config.getName(), config2.getName());
	}
	
	@Test
	public void TC003(){
		// test cipher
		String cipherKey = "MyKeyAESLALALALA";
		
		MyObject mo = new MyObject();
		MyObject mo2 = new MyObject();
		mo.setData(886);
		BaseErr err = JsonFileManager.saveWithCipherKey("testCipher.txt", cipherKey, mo);
		if(err != null)
			System.out.println(err);
		
		Result<MyObject> ret = JsonFileManager.readWithCipherKey("testCipher.txt", cipherKey, MyObject.class);
		if(ret.isSuccess()) {
			mo2 = ret.getData();
		}else {
			System.out.println(ret.getErrToString());
		}
		
		assertEquals(mo.getData(), mo2.getData());
	}
}
