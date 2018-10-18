package tirc.ma.plexbio.p1000.bmb;

import javax.annotation.Resource;

import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.MethodSorters;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import tirc.lib.comm.codec.IDispatcher;
import tirc.ma.plexbio.p1000.bmb.cmd.AutoCheckStatusRequest;
import tirc.ma.plexbio.p1000.bmb.cmd.DeviceStatusRequest;
import tirc.ma.plexbio.p1000.bmb.cmd.PositionSensorStatusRequest;
import tirc.ma.plexbio.p1000.bmb.cmd.ReadMotorA1PositionRequest;
import tirc.ma.plexbio.p1000.bmb.cmd.ReadMotorMaximumStepRequest;
import tirc.ma.plexbio.p1000.bmb.cmd.ReadMotorMovedStepRequest;
import tirc.ma.plexbio.p1000.bmb.cmd.ReadMotorStatusRequest;
import tirc.ma.plexbio.p1000.bmb.cmd.ReadSMotorLifeRequest;
import tirc.ma.plexbio.p1000.bmb.cmd.ReadServiceModeStatusRequest;
import tirc.ma.plexbio.p1000.bmb.cmd.ReadXMotorLifeRequest;
import tirc.ma.plexbio.p1000.bmb.cmd.ReadYMotorLifeRequest;
import tirc.ma.plexbio.p1000.bmb.cmd.ReadZMotorLifeRequest;
import tirc.ma.plexbio.p1000.bmb.cmd.SystemStatusRequest;
import tirc.ma.plexbio.p1000.bmb.cmd.WriteDCMotorControlRequest;
import tirc.ma.plexbio.p1000.bmb.cmd.WriteMotorHomeRequest;
import tirc.ma.plexbio.p1000.bmb.cmd.WriteMotorMaximumStepSearchRequest;
import tirc.ma.plexbio.p1000.bmb.cmd.WriteMotorMoveDirectionRequest;
import tirc.ma.plexbio.p1000.bmb.cmd.WriteMotorMoveToLocationRequest;
import tirc.ma.plexbio.p1000.bmb.cmd.WriteServiceModeEnableRequest;
import tirc.ma.plexbio.p1000.bmb.cmd.WriteSystemControlRequest;
import tirc.tool.test_tool.TestMethodCollector;
import tirc.tool.test_tool.TestReportInfo;
import tirc.tool.test_tool.TestType;

import static org.junit.Assert.*;

import static org.hamcrest.Matchers.*;

@RunWith(SpringRunner.class)
@SpringBootTest
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.plexbio.p1000.bmb.P1000Dispatcher.class, type=TestType.Integration )
public class P100DispatcherTest_TS001 extends TestMethodCollector  {

	@Resource(type=P1000Dispatcher.class)
	private IDispatcher dispatcher;
	
	@Resource
	private PlexbioP1000BmbDeviceParameter Bmb_Device;

	
//    private String pause(String msg) {
//    	System.out.println(msg);
//        Scanner scanner = new Scanner(System.in);
//        String s = scanner.nextLine();
//        return s;
//    }
//	
//	@Test 
//	public void HIDBehaviorTest() throws InterruptedException {
//		
//		int ret = dispatcher.open();
//		
//		while(true) {
//		
//			System.out.println("ret:"+ret);
//			
//			String option = pause("input number:");
//			
//			if (0==option.compareTo("close")) {
//				ret = dispatcher.close();
//			} else if (0==option.compareTo("send")) {
//				SystemStatusRequest cmd = new SystemStatusRequest() ;
//				ret = dispatcher.send(cmd) ;
//			} else if (0==option.compareTo("open")) {
//				ret = dispatcher.open();
//			} else {
//				break;
//			}
//			
//			Thread.sleep(1000);
//		}
//		
//		dispatcher.close();
//	}
	
	@Test
	public void TC001_SystemStatus() throws InterruptedException {
		int ret = dispatcher.open() ;
		assertThat( ret, is(0) ) ;
		SystemStatusRequest cmd = new SystemStatusRequest() ;
		dispatcher.send(cmd) ;
		dispatcher.close();
	}
	
	@Test
	public void TC002_AutoCheckStatus() throws InterruptedException {
		int ret = dispatcher.open() ;
		assertThat( ret, is(0) ) ;
		AutoCheckStatusRequest cmd = new AutoCheckStatusRequest() ;
		dispatcher.send(cmd) ;
		dispatcher.close();
	}
	
	@Test
	public void TC003_DeviceStatus() throws InterruptedException {
		int ret = dispatcher.open() ;
		assertThat( ret, is(0) ) ;
		DeviceStatusRequest cmd = new DeviceStatusRequest() ;
		dispatcher.send(cmd) ;
		dispatcher.close();
	}
	
	@Test
	public void TC004_PositionSensorStatus() throws InterruptedException {
		int ret = dispatcher.open() ;
		assertThat( ret, is(0) ) ;
		PositionSensorStatusRequest cmd = new PositionSensorStatusRequest() ;
		dispatcher.send(cmd) ;
		dispatcher.close();
	}
	
//	@Test
//	public void SerialNumberRW() throws InterruptedException {
//		int ret = dispatcher.open() ;
//		assertThat( ret, is(0) ) ;
//		
//		byte[] TestSerialNumber = new byte[24];
//		for(int i=0;i<24;i++)
//			TestSerialNumber[i] = (byte) (i + 1);
//		
//		WriteLowByteSerialNumberRequest cmd_WL = new WriteLowByteSerialNumberRequest(Bmb_Device);
//		cmd_WL.setWriteLowByteSerialNumber(TestSerialNumber);
//		dispatcher.send(cmd_WL) ;
//		
//		WriteHighByteSerialNumberRequest cmd_WH = new WriteHighByteSerialNumberRequest(Bmb_Device);
//		cmd_WH.setWriteHighByteSerialNumber(TestSerialNumber);
//		dispatcher.send(cmd_WH) ;
//		
//		ReadLowByteSerialNumberRequest cmd_L = new ReadLowByteSerialNumberRequest() ;
//		dispatcher.send(cmd_L) ;
//		
//		ReadHighByteSerialNumberRequest cmd_H = new ReadHighByteSerialNumberRequest() ;
//		dispatcher.send(cmd_H) ;
//		
//		dispatcher.close();
//	}
	
	@Test
	public void TC005_MotorMotorDistance() throws InterruptedException {
		int ret = dispatcher.open() ;
		assertThat( ret, is(0) ) ;
		
		ReadXMotorLifeRequest cmd_X = new ReadXMotorLifeRequest() ;
		dispatcher.send(cmd_X) ;
		
		ReadYMotorLifeRequest cmd_Y = new ReadYMotorLifeRequest() ;
		dispatcher.send(cmd_Y) ;
		
		Thread.sleep(100);
		
		ReadZMotorLifeRequest cmd_Z = new ReadZMotorLifeRequest() ;
		dispatcher.send(cmd_Z) ;
		
		ReadSMotorLifeRequest cmd_S = new ReadSMotorLifeRequest() ;
		dispatcher.send(cmd_S) ;
		
		dispatcher.close();
	}
	
	@Test
	public void TC006_ReadMotorStatus() throws InterruptedException {
		int ret = dispatcher.open() ;
		assertThat( ret, is(0) ) ;
		ReadMotorStatusRequest cmd = new ReadMotorStatusRequest() ;
		dispatcher.send(cmd) ;
		dispatcher.close();
	}
	
	@Test
	public void TC007_ReadServiceModeStatus() throws InterruptedException {
		int ret = dispatcher.open() ;
		assertThat( ret, is(0) ) ;
		
		WriteServiceModeEnableRequest cmd_w = new WriteServiceModeEnableRequest(Bmb_Device);
		dispatcher.send(cmd_w) ;
		
		ReadServiceModeStatusRequest cmd_r = new ReadServiceModeStatusRequest() ;
		dispatcher.send(cmd_r) ;
		
		dispatcher.close();
	}
	
	@Test
	public void TC008_ReadMotorMovedStep() throws InterruptedException {
		int ret = dispatcher.open() ;
		assertThat( ret, is(0) ) ;
		ReadMotorMovedStepRequest cmd = new ReadMotorMovedStepRequest() ;
		dispatcher.send(cmd) ;
		dispatcher.close();
	}
	
	@Test
	public void TC009_ReadMotorMaximumStep() throws InterruptedException {
		int ret = dispatcher.open() ;
		assertThat( ret, is(0) ) ;
		ReadMotorMaximumStepRequest cmd = new ReadMotorMaximumStepRequest() ;
		dispatcher.send(cmd) ;
		dispatcher.close();
	}
	
	@Test
	public void TC010_ReadMotorA1Position() throws InterruptedException {
		int ret = dispatcher.open() ;
		assertThat( ret, is(0) ) ;
		ReadMotorA1PositionRequest cmd = new ReadMotorA1PositionRequest() ;
		dispatcher.send(cmd) ;
		dispatcher.close();
	}
	
	@Test
	public void TC011_WriteMotorMoveToLocation() throws InterruptedException {
		int ret = dispatcher.open() ;
		assertThat( ret, is(0) ) ;
		
		WriteMotorMoveDirectionRequest cmd_1 = new WriteMotorMoveDirectionRequest(Bmb_Device) ;
		cmd_1.setMotorMoveDirectionX(0);
		cmd_1.setMotorMoveDirectionY(1);
		cmd_1.setMotorMoveDirectionZ(1);
		cmd_1.setMotorMoveDirectionDC(0);
		dispatcher.send(cmd_1) ;
		
		WriteMotorMoveToLocationRequest cmd_2 = new WriteMotorMoveToLocationRequest() ;
		cmd_2.setMotorMoveLocationX(80000);
		cmd_2.setMotorMoveLocationY(0);
		cmd_2.setMotorMoveLocationZ(0);
		dispatcher.send(cmd_2) ;
		
		//Thread.sleep(10000);
		
		ReadMotorMovedStepRequest cmd = new ReadMotorMovedStepRequest() ;
		dispatcher.send(cmd) ;
		
		ReadXMotorLifeRequest cmd_x = new ReadXMotorLifeRequest();
		dispatcher.send(cmd_x) ;
		ReadYMotorLifeRequest cmd_y = new ReadYMotorLifeRequest();
		dispatcher.send(cmd_y) ;
		ReadZMotorLifeRequest cmd_z = new ReadZMotorLifeRequest();
		dispatcher.send(cmd_z) ;
		
		Thread.sleep(1000);
		
		dispatcher.close();
	}

	@Test
	public void TC012_WriteSystemControl() throws InterruptedException {
		int ret = dispatcher.open() ;
		assertThat( ret, is(0) ) ;
		WriteSystemControlRequest cmd = new WriteSystemControlRequest(Bmb_Device) ;
		cmd.setFlashLEDStatus(true);
		cmd.setCameraPowerStatus(true);
		//cmd.setMasterSystemStatus(true);
		//cmd.setFluorescenceBrightness(99);
		dispatcher.send(cmd) ;
		
		Thread.sleep(3000);
		
		ReadServiceModeStatusRequest cmd_2 = new ReadServiceModeStatusRequest() ;
		dispatcher.send(cmd_2) ;
		
		//cmd.setFlashLEDStatus(false);
		//cmd.setCameraPowerStatus(true);
		//dispatcher.send(cmd) ;
		
		dispatcher.close();
	}

	@Test
	public void TC013_WriteMotorMaximumStepSearch() throws InterruptedException {
		int ret = dispatcher.open() ;
		assertThat( ret, is(0) ) ;
		WriteMotorMaximumStepSearchRequest cmd = new WriteMotorMaximumStepSearchRequest() ;
		dispatcher.send(cmd) ;
		
		Thread.sleep(1000);
		dispatcher.close();
	}
	
	@Test
	public void TC014_WriteMotorHome() throws InterruptedException {
		int ret = dispatcher.open() ;
		assertThat( ret, is(0) ) ;
		WriteMotorHomeRequest cmd = new WriteMotorHomeRequest(Bmb_Device) ;
		dispatcher.send(cmd) ;
		
		Thread.sleep(1000);
		dispatcher.close();
	}
	
	@Test
	public void TC015_WriteDCMotorControl() throws InterruptedException {
		int ret = dispatcher.open() ;
		assertThat( ret, is(0) ) ;
		
		WriteMotorMoveDirectionRequest cmd_1 = new WriteMotorMoveDirectionRequest(Bmb_Device) ;
		cmd_1.setMotorMoveDirectionDC(0);
		dispatcher.send(cmd_1) ;
		
		WriteDCMotorControlRequest cmd = new WriteDCMotorControlRequest(Bmb_Device) ;
		cmd.setDCMotorPWM(50);
		dispatcher.send(cmd) ;
		
		Thread.sleep(1000);
		dispatcher.close();
	}
	
	@Test
	public void TC016_DeviceStatusResetCheck() throws InterruptedException {
		int ret = dispatcher.open() ;
		assertThat( ret, is(0) ) ;
		
		DeviceStatusRequest cmd = new DeviceStatusRequest() ;
		dispatcher.send(cmd) ;
		
		WriteSystemControlRequest cmd_test = new WriteSystemControlRequest(Bmb_Device);
		cmd_test.setFlashLEDStatus(false);
		dispatcher.send(cmd_test) ;
		
		// read
		dispatcher.send(cmd) ;
		
		WriteSystemControlRequest cmd_test_2 = new WriteSystemControlRequest(Bmb_Device);
		dispatcher.send(cmd_test_2) ;
		
		// read
		dispatcher.send(cmd) ;
		
		dispatcher.close();
	}
	
//	@Test
//	public void CalibrationDataRW() throws InterruptedException {
//		int ret = dispatcher.open() ;
//		assertThat( ret, is(0));
//		
//		byte[] TestCalibrationData = new byte[36];
//		for(int i=0;i<36;i++)
//			TestCalibrationData[i] = (byte) (i + 1);
//		
//		WriteLowByteCalibrationDataRequest cmd_WL = new WriteLowByteCalibrationDataRequest(Bmb_Device);
//		cmd_WL.setCalibrationData(TestCalibrationData);
//		dispatcher.send(cmd_WL);
//		
//		WriteMedByteCalibrationDataRequest cmd_WM = new WriteMedByteCalibrationDataRequest(Bmb_Device);
//		cmd_WM.setCalibrationData(TestCalibrationData);
//		dispatcher.send(cmd_WM);
//		
//		WriteHighByteCalibrationDataRequest cmd_WH = new WriteHighByteCalibrationDataRequest(Bmb_Device);
//		cmd_WH.setCalibrationData(TestCalibrationData);
//		dispatcher.send(cmd_WH);
//		
//		ReadLowByteCalibrationDataRequest cmd_L = new ReadLowByteCalibrationDataRequest() ;
//		dispatcher.send(cmd_L) ;
//		
//		ReadMedByteCalibrationDataRequest cmd_M = new ReadMedByteCalibrationDataRequest() ;
//		dispatcher.send(cmd_M) ;
//		
//		ReadHighByteCalibrationDataRequest cmd_H = new ReadHighByteCalibrationDataRequest() ;
//		dispatcher.send(cmd_H) ;
//		
//		dispatcher.close();
//	}
}
