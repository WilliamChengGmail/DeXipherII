package tirc.ma.dexipher2.tools;

import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;

public class ScriptChecker {
	private ScriptEngine jsEngine;

	public ScriptChecker() {
		ScriptEngineManager mgr = new ScriptEngineManager();
		jsEngine = mgr.getEngineByName("nashorn");
	}

	public void setVariable(String key, Object value) {
		jsEngine.put(key, value);
	}

	public boolean check(String script) throws Exception {
		return (Boolean) jsEngine.eval(script);
	}

	public static void main(String[] p) {
		ScriptChecker sc = new ScriptChecker() ;

		//只檢查格式；可以將所有合法的mask_id設進來，值隨便，執行後沒錯就是格式正常
		//判斷符合條件，可以將目前well的所有MFI設進來，依執行結果來得知True, False
		sc.setVariable("A", 1);
		sc.setVariable("C", 1);
		try {
		System.out.println( sc.check("(A+3)>C") ) ;
		} catch( Exception ex) {
		System.out.println("error");
		}

		sc.setVariable("C", 10);
		try {
		System.out.println( sc.check("(A+3)>C") ) ;
		} catch( Exception ex) {
		System.out.println("error");
		}
	}

}