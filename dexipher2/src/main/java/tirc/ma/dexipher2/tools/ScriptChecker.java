package tirc.ma.dexipher2.tools;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import javax.script.ScriptException;

import tirc.ma.dexipher2.tools.ScriptCheckException.Reason;

public class ScriptChecker {
	private ScriptEngine jsEngine;

	public ScriptChecker() {
		ScriptEngineManager mgr = new ScriptEngineManager();
		jsEngine = mgr.getEngineByName("nashorn");
	}

	public void setVariable(String key, Object value) {
		jsEngine.put(key, value);
	}

	public boolean check(String script) throws ScriptCheckException {
		boolean result = false;
		try {
			result = (boolean) jsEngine.eval(script);
		} catch (ScriptException se) {
			//#569 - 定性公式錯誤訊息加強
			// variable not defined
			String pattern = "ReferenceError: \"(.*)\" is not defined";
		    Pattern r = Pattern.compile(pattern);
		    Matcher m = r.matcher(se.getMessage());		      
		    if (m.find()) {
		    	ScriptCheckException scriptException = new ScriptCheckException("");
		    	scriptException.setReason(Reason.VAR_NOT_DEFINED);
		    	scriptException.setVarName(m.group(1));
		    	throw scriptException;
		    }		    
		    // syntax error
		    if (se.getColumnNumber()>=0) {
		    	int cols = se.getColumnNumber();
		    	String message = "";
		    	pattern = "<eval>:\\d:\\d\\s(.*)";
		    	r = Pattern.compile(pattern);
		    	m = r.matcher(se.getMessage());
		    	if (m.find()) {
		    		//message = String.format("\n%s\n%"+(cols+1)+"s %s", script, "^", m.group(1));
		    		int endIdx = (cols+1 > script.length())? script.length():cols+1; 
		    		message = String.format("\n%s\n%s <-- %s", script, script.substring(0, endIdx), m.group(1));
		    	} else {
		    		//message = String.format("\n%s\n%"+(cols+1)+"s %s", script, "^", "Error");
		    		int endIdx = (cols+1 > script.length())? script.length():cols+1; 
		    		message = String.format("\n%s\n%s <-- %s", script, script.substring(0, endIdx), "Error");
		    	}
		    	ScriptCheckException scriptException = new ScriptCheckException(message);
		    	scriptException.setReason(Reason.SYNTAX_ERROR);
		    	scriptException.setCol(cols);
		    	throw scriptException;
		    }
		    // other error    
		    ScriptCheckException scriptException = new ScriptCheckException(se.getMessage());
		    scriptException.setReason(Reason.UNKNOWN);
		    throw scriptException;
		    
		} catch (Exception ex) { //unknown error
		    ScriptCheckException scriptException = new ScriptCheckException(ex.getMessage());
		    scriptException.setReason(Reason.UNKNOWN);
		    throw scriptException;			
		}
		
		return result;
	}

	public static void main(String[] p) {
		ScriptChecker sc = new ScriptChecker() ;

		//只檢查格式；可以將所有合法的mask_id設進來，值隨便，執行後沒錯就是格式正常
		//判斷符合條件，可以將目前well的所有MFI設進來，依執行結果來得知True, False
		sc.setVariable("A", 1);
		sc.setVariable("C", 1);
		
		String express = "1;A+2>**D";
		try {
			
			System.out.println( sc.check(express) ) ;
		} catch( ScriptCheckException  ex) {
			System.out.println(ex.getMessage());
			System.out.println("column:"+ex.getCol());
			System.out.println("var:"+ex.getVarName());
			System.out.println("reason:"+ex.getReason());
		}

		sc.setVariable("C", 10);
		try {
		System.out.println( sc.check("(A+3)>C") ) ;
		} catch( Exception ex) {
		System.out.println("error");
		}
	}

}