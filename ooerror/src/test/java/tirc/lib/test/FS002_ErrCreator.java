package tirc.lib.test;

import static org.junit.Assert.assertEquals;

import org.junit.Before;
import org.junit.Test;

import tirc.lib.err.BaseErr;
import tirc.lib.err.CommonError;
import tirc.lib.err.ErrCreator;
import tirc.lib.err.ui.ParseFailedError;
import tirc.tool.test_tool.TestMethodCollector;
import tirc.tool.test_tool.TestReportInfo;
import tirc.tool.test_tool.TestType;

@TestReportInfo( target=tirc.lib.err.ErrCreator.class, type=TestType.Unit )
public class FS002_ErrCreator extends TestMethodCollector {
	
	ErrCreator errCreator = new ErrCreator();
	
	@Before
	public void before(){
		errCreator.addErrType(10009, ParseFailedError.class);
	}
	
	@Test
	public void TC001(){
		BaseErr err = errCreator.getErr(10008, "10008 err msg");
		assertEquals(err.getClass(), CommonError.class);
	}
	
	@Test
	public void TC002(){
		BaseErr err = errCreator.getErr(10009, "10009 err msg");
		assertEquals(err.getClass(), ParseFailedError.class);
	}
	
	@Test
	public void TC003(){
		BaseErr err = errCreator.getErr(10009, "10009 err msg");
		assertEquals(err.getErrmsg(), "10009 err msg");
	}
}
