package tirc.lib.test;

import static org.junit.Assert.assertEquals;

import org.junit.Before;
import org.junit.Test;

import tirc.lib.err.BaseErr;
import tirc.lib.err.BaseErrInterpreter;
import tirc.lib.err.ui.FloatOutOfRangeError;
import tirc.lib.err.ui.IntOutOfRangeError;
import tirc.tool.test_tool.TestMethodCollector;
import tirc.tool.test_tool.TestReportInfo;
import tirc.tool.test_tool.TestType;

@TestReportInfo( target=tirc.lib.err.BaseErrInterpreter.class, type=TestType.Unit )
public class FS001_BaseErrInterpreter extends TestMethodCollector {
	
	@Before
	public void before(){
		BaseErrInterpreter.addErrcode(IntOutOfRangeError.class, 10001);
		BaseErrInterpreter.addErrcode(FloatOutOfRangeError.class, 10002);
	}
	
	@Test
	public void TC001() {
		BaseErr err = new IntOutOfRangeError(5, 10, 20);
		int errCode = BaseErrInterpreter.getErrCode(err);
		assertEquals(errCode, 10001);
	}
	
	@Test
	public void TC002() {
		BaseErr err = new IntOutOfRangeError(5, 10, 20);
		String errMsg = BaseErrInterpreter.getErrMsg(err);
		assertEquals(errMsg, "Input number 5 is out of range [10, 20]");
	}
	
	@Test
	public void TC003() {
		BaseErr err = new FloatOutOfRangeError(5, 10, 20);
		int errCode = BaseErrInterpreter.getErrCode(err);
		assertEquals(errCode, 10002);
	}
	
	@Test
	public void TC004() {
		BaseErr err = new FloatOutOfRangeError(5, 10, 20);
		String errMsg = BaseErrInterpreter.getErrMsg(err);
		assertEquals(errMsg, "Input number 5.000000 is out of range [10.000000, 20.000000]");
	}
}
