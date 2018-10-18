package tirc.ma.reader;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.opencv.core.Core;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import tirc.ma.modules.ModuleException;
import tirc.ma.modules.ModuleManager;
import tirc.ma.modules.reader.bmb.intf.RBInitSystemReq;
import tirc.ma.modules.reader.bmb.intf.RBMotorHomingReq;

@RunWith(SpringRunner.class)
@SpringBootTest
public class CalibrationOperationTest {
	private static final Logger logger = LoggerFactory.getLogger(CalibrationOperationTest.class);
	
	@Autowired 
	private ModuleManager mm;
	@Autowired 
	private CalibrationOperator caliOp;
	
	@Before
	public void prepare() throws ModuleException {
		System.out.printf("java.library.path: %s%n", System.getProperty("java.library.path"));
		System.loadLibrary(Core.NATIVE_LIBRARY_NAME);
		
		mm.init();
		
		try {
			Thread.sleep(5000);
		} catch (InterruptedException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	
	}
	
	@After
	public void clear() throws ModuleException {
		mm.deinit();
	}
	
	@Test
    public void calibrateTest() throws ModuleException {
		mm.execute(new RBInitSystemReq()).blockingSubscribe();
		caliOp.setExpTime(50000);
		caliOp.setImagePath("d:\\CaliImage");
		caliOp.execute().blockingSubscribe(progress->{
			logger.debug("progress type: {}", progress.getType().name());
			switch (progress.getType()) {
			case ControlWell:
			case LotWell:
				logger.debug("well:{}, raw:{} value:{}", progress.getWellIdx(), progress.getRawValue(), progress.getValue());
				logger.debug("image:{}", progress.getImgPath());
				break;
			case ControlWell_Done:
				caliOp.getResult().forEach((key,value)->{
					logger.debug("control well:{} result:{}", key, value);
				});
				double[] standards = {512,1600,5400,10500,23400,48500,76000,130000};
				double[] uppers =  {200000,200000,200000,200000,200000,200000,200000,200000};
				double[] lowers =  {0,0,0,0,0,0,0,0};
				caliOp.setCalibrationData(standards, uppers, lowers);
				break;
			case LotWell_Done:
				logger.debug("lot Id:{}", caliOp.getLotNo());
				break;
			default:
				break;
			
			}
		}
		,e->{e.printStackTrace();});	
		
		mm.execute(new RBMotorHomingReq(true)).blockingSubscribe();
	}
	
}
