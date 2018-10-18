package tirc.lib;

import tirc.lib.err.BaseErr;
import tirc.lib.err.ret.Result;
import tirc.lib.json.JsonFileManager;

public class CipherTest {

	private static class MyObject {
		int data = 2;

		public int getData() {
			return data;
		}

		public void setData(int data) {
			this.data = data;
		}
	}
	
	public static void main(String[] args) {
		
		String cipherKey = "MyKeyAESLALALALA";
		
		MyObject mo = new MyObject();
		mo.setData(886);
		BaseErr err = JsonFileManager.saveWithCipherKey("testCipher.txt", cipherKey, mo);
		if(err != null)
			System.out.println(err);
		
		Result<MyObject> ret = JsonFileManager.readWithCipherKey("testCipher.txt", cipherKey, MyObject.class);
		if(ret.isSuccess()) {
			MyObject readMO = ret.getData();
			System.out.println("readMo: " + readMO.getData());
		}else {
			System.out.println(ret.getErrToString());
		}
	}
}
