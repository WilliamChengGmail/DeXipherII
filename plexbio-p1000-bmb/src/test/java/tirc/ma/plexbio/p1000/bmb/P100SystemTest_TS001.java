package tirc.ma.plexbio.p1000.bmb;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;

import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.MethodSorters;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import tirc.ma.modules.ModuleException;
import tirc.ma.modules.ModuleResponse;
import tirc.ma.modules.RequestExecuteMethodNotAssigned;
import tirc.ma.modules.reader.bmb.ReaderBMBModule;
import tirc.ma.modules.reader.bmb.intf.RBSetBrightLedDone;
import tirc.ma.modules.reader.bmb.intf.RBSetBrightLedReq;
import tirc.ma.modules.reader.bmb.intf.RBSetFluorLedDone;
import tirc.ma.modules.reader.bmb.intf.RBSetFluorLedReq;
import tirc.ma.modules.reader.bmb.intf.RBSetLidDone;
import tirc.ma.modules.reader.bmb.intf.RBSetLidReq;
import tirc.ma.modules.reader.bmb.intf.RBMotorGetA1HomeStepReq;
import tirc.ma.modules.reader.bmb.intf.RBMotorGetCurStepReq;
import tirc.ma.modules.reader.bmb.intf.RBMotorGetMaxStepReq;
import tirc.ma.modules.reader.bmb.intf.RBMotorGoA1HomeReq;
import tirc.ma.modules.reader.bmb.intf.RBMotorGoHomeReq;
import tirc.ma.modules.reader.bmb.intf.RBMotorGotoFromA1Req;
import tirc.ma.modules.reader.bmb.intf.RBMotorGotoFromHomeReq;
import tirc.ma.modules.reader.bmb.intf.RBMotorGotoUnitFormHomeReq;
import tirc.ma.modules.reader.bmb.intf.RBMotorGotoUnitFromA1Req;
import tirc.ma.modules.reader.bmb.intf.RBMotorHomingDoneResp;
import tirc.ma.modules.reader.bmb.intf.RBMotorHomingReq;
import tirc.ma.modules.reader.bmb.intf.RBMotorMoveDoneResp;
import tirc.ma.modules.reader.bmb.intf.RBMotorMoveStepReq;
import tirc.ma.modules.reader.bmb.intf.RBMotorMoveUnitReq;
import tirc.ma.modules.reader.bmb.intf.RBMotorSearchMaxStepReq;
import tirc.ma.modules.reader.bmb.intf.RBMotorSearchMaxStepResp;
import tirc.ma.modules.reader.bmb.intf.RBMotorSetA1HomeStepReq;
import tirc.ma.modules.reader.bmb.intf.RBMotorSetA1HomeStepResp;
import tirc.ma.modules.reader.bmb.intf.RBMotorStepInfoResp;
import tirc.ma.modules.reader.bmb.intf.RBSetCameraDone;
import tirc.ma.modules.reader.bmb.intf.RBSetCameraReq;
import tirc.ma.modules.reader.bmb.intf.RBSetFlourShutterDone;
import tirc.ma.modules.reader.bmb.intf.RBSetFluorShutterReq;
import tirc.ma.modules.reader.bmb.intf.RBGetHealthDone;
import tirc.ma.modules.reader.bmb.intf.RBGetHealthReq;
import tirc.ma.modules.reader.bmb.intf.RBGetInformationDone;
import tirc.ma.modules.reader.bmb.intf.RBGetInformationReq;
import tirc.ma.modules.reader.bmb.intf.RBGetOperatingLifeDone;
import tirc.ma.modules.reader.bmb.intf.RBGetOperatingLifeReq;
import tirc.ma.modules.reader.bmb.intf.RBGetStatusDone;
import tirc.ma.modules.reader.bmb.intf.RBGetStatusDone.RBStatusType;
import tirc.tool.test_tool.TestCaseInfo;
import tirc.tool.test_tool.TestMethodCollector;
import tirc.tool.test_tool.TestReportInfo;
import tirc.tool.test_tool.TestType;
import tirc.ma.modules.reader.bmb.intf.RBGetStatusReq;
import tirc.ma.modules.reader.bmb.intf.RBInitSystemDone;
import tirc.ma.modules.reader.bmb.intf.RBInitSystemReq;
import tirc.ma.modules.reader.bmb.intf.RBSetServiceDone;
import tirc.ma.modules.reader.bmb.intf.RBSetServiceReq;
import tirc.ma.modules.reader.bmb.intf.RBSetSystemLedDone;
import tirc.ma.modules.reader.bmb.intf.RBSetSystemLedReq;

import static org.junit.Assert.*;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.concurrent.TimeUnit;

@RunWith(SpringRunner.class)
@SpringBootTest
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.plexbio.p1000.bmb.P1000BmbModuleEntry.class, type=TestType.Integration )
public class P100SystemTest_TS001 extends TestMethodCollector {
	private static final Logger logger = LoggerFactory.getLogger(P100SystemTest_TS001.class);
	
	private static int fl_brightness = 39;
	
	//private static ReaderBMBModule g_bmbModule = null;
	
	@Resource  
	private P1000Dispatcher dispatcher ;
	
	@Resource
	private ReaderBMBModule bmbModule;

	
	@Before
	public void prepare() throws ModuleException, InterruptedException {
		logger.info("prepare");
		
		bmbModule.init();
		//g_bmbModule = bmbModule;
	
	}
	@After
	public void clear()  {
		logger.info("clear");
		
		bmbModule.destroy();
	}
	
	@Test
	@TestCaseInfo(input = "n/a", expected="no exception")
	public void TC001_InitSystem() throws RequestExecuteMethodNotAssigned, InterruptedException {
			
		// wait system to ready
		bmbModule.execute(new RBInitSystemReq() )
			.timeout(5, TimeUnit.SECONDS)	
			.blockingLast();
		
		RBGetStatusDone resp =  bmbModule.execute(new RBGetStatusReq() )
				.cast(RBGetStatusDone.class)
				.blockingLast();
		
		int result = (Integer)resp.getStatus(RBStatusType.SYSTEM_INITIALIZED);
		assertTrue(1==result);	
	}
	
	@Test
	@TestCaseInfo(input = "n/a", expected="no exception")
	public void TC002_FluorShutter_OPEN () throws ModuleException, InterruptedException {	
		
		RBSetFluorShutterReq req = new RBSetFluorShutterReq(1);
		ModuleResponse resp = bmbModule.execute(req).blockingLast();
		assertTrue(resp instanceof RBSetFlourShutterDone);		

		RBGetStatusReq statusReq = new RBGetStatusReq();
		resp = bmbModule.execute(statusReq).blockingLast();
		
		int result = ((RBGetStatusDone)resp).getStatus(RBGetStatusDone.RBStatusType.FLUOR_SHUTTER_STATE);
		assertTrue(1==result);	
		
		TimeUnit.SECONDS.sleep(2);
	}
	
	@Test
	@TestCaseInfo(input = "n/a", expected="no exception")
	public void TC003_FluorShutter_CLOSE () throws ModuleException {	
		RBSetFluorShutterReq req = new RBSetFluorShutterReq(0);
		ModuleResponse resp = bmbModule.execute(req).blockingLast();
		assertTrue(resp instanceof RBSetFlourShutterDone);		

		RBGetStatusReq statusReq = new RBGetStatusReq();
		resp = bmbModule.execute(statusReq).blockingLast();
		
		int result = ((RBGetStatusDone)resp).getStatus(RBGetStatusDone.RBStatusType.FLUOR_SHUTTER_STATE);
		assertTrue(0==result);		
	}
	
	@Test 
	@TestCaseInfo(input = "n/a", expected="no exception")
	public void TC004_BrightLED_ON() throws RequestExecuteMethodNotAssigned {
		
		RBSetBrightLedReq req = new RBSetBrightLedReq(1);
		ModuleResponse resp = bmbModule.execute(req).blockingLast();
		assertTrue(resp instanceof RBSetBrightLedDone);	
		
		RBGetStatusReq statusReq = new RBGetStatusReq();
		resp = bmbModule.execute(statusReq).blockingLast();
		
		int status = ((RBGetStatusDone)resp).getStatus(RBGetStatusDone.RBStatusType.BRIGHT_LED_STATE);
		assertTrue(1==status);		

	}
	
	@Test
	@TestCaseInfo(input = "n/a", expected="no exception")
	public void TC005_BrightLED_OFF() throws RequestExecuteMethodNotAssigned {
		
		RBSetBrightLedReq req = new RBSetBrightLedReq(0);
		ModuleResponse resp = bmbModule.execute(req).blockingLast();
		assertTrue(resp instanceof RBSetBrightLedDone);	

		RBGetStatusReq statusReq = new RBGetStatusReq();
		resp = bmbModule.execute(statusReq).blockingLast();
		int status = ((RBGetStatusDone)resp).getStatus(RBGetStatusDone.RBStatusType.BRIGHT_LED_STATE);
		assertTrue(0==status);		

	}

	@Test 
	@TestCaseInfo(input = "n/a", expected="no exception")
	public void TC006_FluorLED_OFF() throws RequestExecuteMethodNotAssigned {
		
		bmbModule.execute(new RBSetFluorLedReq(0, fl_brightness))
				.takeLast(1)
				.cast(RBSetFluorLedDone.class)
				.blockingLast();
		
		int status = bmbModule.execute(new RBGetStatusReq())
				.takeLast(1)
				.cast(RBGetStatusDone.class)
				.map(resp->(int)resp.getStatus(RBStatusType.FLUOR_LED_STATE))
				.blockingSingle();
		
		assertTrue(0==status);
	}
	
	@Test 
	@TestCaseInfo(input = "n/a", expected="no exception")
	public void TC007_FluorLED_ON() throws RequestExecuteMethodNotAssigned {
				
		bmbModule.execute(new RBSetFluorLedReq(1, fl_brightness))
			.takeLast(1)
			.cast(RBSetFluorLedDone.class)
			.blockingLast();
		
		int status = bmbModule.execute(new RBGetStatusReq())
				.takeLast(1)
				.cast(RBGetStatusDone.class)
				.map(resp->(int)resp.getStatus(RBStatusType.FLUOR_LED_STATE))
				.blockingSingle();
		
		int brightness = bmbModule.execute(new RBGetStatusReq())
				.takeLast(1)
				.cast(RBGetStatusDone.class)
				.map(resp->(int)resp.getStatus(RBStatusType.FLUOR_LED_BRIGHTNESS))
				.blockingSingle();
		
		assertTrue(1==status);
		assertTrue(brightness==fl_brightness);
		
	}
	

	@Test 
	@TestCaseInfo(input = "n/a", expected="no exception")
	public void TC008_Camera_OFF() throws RequestExecuteMethodNotAssigned {

		bmbModule.execute(new RBSetCameraReq(0))
				.takeLast(1)
				.cast(RBSetCameraDone.class)
				.blockingLast();
		
		int status = bmbModule.execute(new RBGetStatusReq())
				.takeLast(1)
				.cast(RBGetStatusDone.class)
				.map(resp->(int)resp.getStatus(RBStatusType.CAMERA_STATE))
				.blockingSingle();
		
		assertTrue(0==status);			

	}
	
	@Test 
	@TestCaseInfo(input = "n/a", expected="no exception")
	public void TC009_Camera_ON() throws RequestExecuteMethodNotAssigned {

		bmbModule.execute(new RBSetCameraReq(1))
		.takeLast(1)
		.cast(RBSetCameraDone.class)
		.blockingLast();

		int status = bmbModule.execute(new RBGetStatusReq())
		.takeLast(1)
		.cast(RBGetStatusDone.class)
		.map(resp->(int)resp.getStatus(RBStatusType.CAMERA_STATE))
		.blockingSingle();

		assertTrue(1==status);			

	}


	@Test 
	@TestCaseInfo(input = "n/a", expected="no exception")
	public void TC010_GetOperLife() throws RequestExecuteMethodNotAssigned {

		RBGetOperatingLifeDone operLife = bmbModule.execute(new RBGetOperatingLifeReq())
				.takeLast(1)
				.cast(RBGetOperatingLifeDone.class)
				.blockingLast();
		
		logger.debug("oper life:{}", operLife.getAllLifeInfo());
		
		assertTrue(operLife.getAllLifeInfo().size()>0);

	}
	
	@Test 
	@TestCaseInfo(input = "n/a", expected="no exception")
	public void TC011_GetStatus() throws RequestExecuteMethodNotAssigned {
		
		RBGetStatusDone status = bmbModule.execute(new RBGetStatusReq())
				.takeLast(1)
				.cast(RBGetStatusDone.class)
				.blockingLast();
		
		logger.debug("status:{}", status.getAllStatus());
		
		assertTrue(status.getAllStatus().size()>0);
	}

	@Test 
	@TestCaseInfo(input = "n/a", expected="no exception")
	public void TC012_GetInfo() throws RequestExecuteMethodNotAssigned {

		RBGetInformationDone info = bmbModule.execute(new RBGetInformationReq())
				.takeLast(1)
				.cast(RBGetInformationDone.class)
				.blockingLast();
		
		logger.debug("info:{}", info.getAllInfo());
		
		assertTrue(info.getAllInfo().size()>0);
		
	}
	
//	@Test 
//	public void TC013_SetInfo() throws RequestExecuteMethodNotAssigned {
//
//		String uuid = UUID.randomUUID().toString();
//		logger.debug("gen sn:" + uuid);
//		
//		RBSetInformationReq req = new RBSetInformationReq();
//		req.setInfo(RBSetInformationReq.RBInfoSetType.SERIAL_NUMBER, uuid);
//		
//		ModuleResponse resp = bmbModule.execute(req).blockingLast();
//		assertTrue(resp instanceof RBSetInformationDone);	
//	}
	
	
	@Test 
	@TestCaseInfo(input = "n/a", expected="no exception")
	public void TC014_GetHealth() throws RequestExecuteMethodNotAssigned {
		
		RBGetHealthDone health = bmbModule.execute(new RBGetHealthReq())
				.takeLast(1)
				.cast(RBGetHealthDone.class)
				.blockingLast();
		
		logger.debug("health:{}", health.getAllStatus());
		
		assertTrue(health.getAllStatus().size()>0);
	}
	
	@Test 
	@TestCaseInfo(input = "n/a", expected="no exception")
	public void TC015_ServiceMode_ON() throws RequestExecuteMethodNotAssigned {
	
		RBSetServiceReq req = new RBSetServiceReq(1);
		ModuleResponse resp = bmbModule.execute(req).blockingLast();
		assertTrue(resp instanceof RBSetServiceDone);		
		// check service status
		RBGetStatusReq statusReq = new RBGetStatusReq();
		resp = bmbModule.execute(statusReq).blockingLast();
		int status = ((RBGetStatusDone)resp).getStatus(RBGetStatusDone.RBStatusType.SERVICE_MODE);
		assertTrue(1==status);				
	}
	
	@Test 
	@TestCaseInfo(input = "n/a", expected="no exception")
	public void TC016_ServiceMode_OFF() throws RequestExecuteMethodNotAssigned {

		RBSetServiceReq req = new RBSetServiceReq(0);
		ModuleResponse resp = bmbModule.execute(req).blockingLast();
		assertTrue(resp instanceof RBSetServiceDone);		
		// check service status
		RBGetStatusReq statusReq = new RBGetStatusReq();
		resp = bmbModule.execute(statusReq).blockingLast();
		int status = ((RBGetStatusDone)resp).getStatus(RBGetStatusDone.RBStatusType.SERVICE_MODE);
		assertTrue(0==status);
	}	
	
	
	@Test 
	@TestCaseInfo(input = "n/a", expected="no exception")
	public void TC017_Lid_Open() throws RequestExecuteMethodNotAssigned, InterruptedException {	
		int power = 50;
		RBSetLidReq req = new RBSetLidReq(1, power);
		ModuleResponse resp = bmbModule.execute(req).blockingLast();
		assertTrue(resp instanceof RBSetLidDone);		
		
		RBGetStatusReq statusReq = new RBGetStatusReq();
		resp = bmbModule.execute(statusReq).blockingLast();
		int isOpen = ((RBGetStatusDone)resp).getStatus(RBGetStatusDone.RBStatusType.LID_STATE);
		assertTrue(1==isOpen);
		
		TimeUnit.SECONDS.sleep(10);

	}
	
	@Test 
	@TestCaseInfo(input = "n/a", expected="no exception")
	public void TC018_Lid_Close() throws RequestExecuteMethodNotAssigned {
		
		//service on
		bmbModule.execute(new RBSetServiceReq(1)).blockingLast();
		
		int power = 50;	
		RBSetLidReq req = new RBSetLidReq(0, power);
		ModuleResponse resp = bmbModule.execute(req).blockingLast();
		assertTrue(resp instanceof RBSetLidDone);		
		
		RBGetStatusReq statusReq = new RBGetStatusReq();
		resp = bmbModule.execute(statusReq).blockingLast();
		int isOpen = ((RBGetStatusDone)resp).getStatus(RBGetStatusDone.RBStatusType.LID_STATE);
		assertTrue(0==isOpen);

		//service off
		bmbModule.execute(new RBSetServiceReq(0)).blockingLast();

	}

	@Test 
	@TestCaseInfo(input = "n/a", expected="no exception")
	public void TC020_SystemLED_ON() throws Exception {		
		BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
		while (true) {
			System.out.print("Please input system led status(0/1, 9:exit):");
			try{
				int i = Integer.parseInt(br.readLine());
				
				if (i==0||i==1) {
					RBSetSystemLedReq req = new RBSetSystemLedReq(i);
					ModuleResponse resp = bmbModule.execute(req).blockingLast();
					assertTrue(resp instanceof RBSetSystemLedDone);	

					RBGetStatusReq statusReq = new RBGetStatusReq();
					resp = bmbModule.execute(statusReq).blockingLast();
					
					int status = ((RBGetStatusDone)resp).getStatus(RBGetStatusDone.RBStatusType.MASTER_SYSTEM);
					assertTrue(i==status);		
				} 
				if (i==9) break;
			}catch(Exception nfe){
				System.err.println("Invalid Format!");
			}
		}
		br.close();	
	}
		
}
