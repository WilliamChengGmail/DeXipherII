package tirc.ma.reader;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import tirc.ma.modules.ModuleManager;
import tirc.ma.modules.reader.bmb.intf.RBGetCalibrationDataDone;
import tirc.ma.modules.reader.bmb.intf.RBGetCalibrationDataReq;

public class DemoTest {
	@Autowired 
	private ModuleManager mm;

	@Before
	public void prepare() {
		mm.init();
	}
	@After
	public void clear() {
		mm.deinit();
	}
	@Test
	public void execute() {
		RBGetCalibrationDataDone resp = mm.execute(new RBGetCalibrationDataReq())
		.cast(RBGetCalibrationDataDone.class)
		.blockingSingle();
	}
}
