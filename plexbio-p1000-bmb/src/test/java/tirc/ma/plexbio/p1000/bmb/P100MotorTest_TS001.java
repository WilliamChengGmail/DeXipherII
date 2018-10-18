package tirc.ma.plexbio.p1000.bmb;

import javax.annotation.Resource;

import org.junit.After;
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
import tirc.ma.modules.reader.bmb.intf.RBMotorStepInfoResp;
import tirc.tool.test_tool.TestCaseInfo;
import tirc.tool.test_tool.TestMethodCollector;
import tirc.tool.test_tool.TestReportInfo;
import tirc.tool.test_tool.TestType;
import tirc.ma.modules.reader.bmb.intf.RBInitSystemDone;
import tirc.ma.modules.reader.bmb.intf.RBInitSystemReq;
import static org.junit.Assert.*;

@RunWith(SpringRunner.class)
@SpringBootTest
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.plexbio.p1000.bmb.P1000BmbMotorModuleEntry.class, type=TestType.Integration )
public class P100MotorTest_TS001 extends TestMethodCollector {
	private static final Logger logger = LoggerFactory.getLogger(P100MotorTest_TS001.class);
	
	@Resource  
	private P1000Dispatcher dispatcher ;
	
	@Resource
	private ReaderBMBModule bmbModule;

	
	@Before
	public void prepare() throws ModuleException, InterruptedException {
		bmbModule.init();
	
	}
	@After
	public void clear()  {
		bmbModule.destroy();
	}
	
	@Test
	@TestCaseInfo(input = "n/a", expected="no exception")
	public void TC001_Homing() throws RequestExecuteMethodNotAssigned {
		
		RBMotorHomingReq req = new RBMotorHomingReq(true);
		
		RBMotorHomingDoneResp resp = bmbModule.execute(req)
				.takeLast(1)
				.cast(RBMotorHomingDoneResp.class)
				.blockingFirst();
		
		assertTrue(resp.getMotorHomingDone());

	}
	
	@Test
	@TestCaseInfo(input = "n/a", expected="no exception")
	public void TC002_MaxStepSearch() throws RequestExecuteMethodNotAssigned {
		
		RBMotorSearchMaxStepReq req = new RBMotorSearchMaxStepReq(true);
		
		ModuleResponse resp = bmbModule.execute(req).blockingFirst();
		
		assertTrue(resp instanceof RBMotorSearchMaxStepResp);		
		
		assertTrue(((RBMotorSearchMaxStepResp)resp).getMaxStepSearchDone());

	}
	
	
	@Test
	@TestCaseInfo(input = "n/a", expected="no exception")
	public void TC003_GotoLocationformHome() throws RequestExecuteMethodNotAssigned {
		
		int Stop_Value = Integer.MAX_VALUE;
		
		// Homing Command to Initial the Location Record
		RBMotorHomingReq req = new RBMotorHomingReq(true);
		ModuleResponse resp = bmbModule.execute(req).blockingFirst();
		assertTrue(resp instanceof RBMotorHomingDoneResp);		
		
		RBMotorHomingDoneResp HomingResp = (RBMotorHomingDoneResp)resp;
		assertTrue(HomingResp.getMotorHomingDone());

		// Move to Location
		RBMotorGotoFromHomeReq req_Move = new RBMotorGotoFromHomeReq(Stop_Value,10000,5000);
		ModuleResponse resp_Move = bmbModule.execute(req_Move).blockingFirst();
		assertTrue(resp_Move instanceof RBMotorMoveDoneResp);	
		
		RBMotorMoveDoneResp MoveResp = (RBMotorMoveDoneResp)resp_Move;
		assertTrue(MoveResp.getMotorMoveDone());
		
		// read the current position
		RBMotorGetCurStepReq read_cmd = new RBMotorGetCurStepReq();
		ModuleResponse resp_3 = bmbModule.execute(read_cmd).blockingFirst();
		assertTrue(resp_3 instanceof RBMotorStepInfoResp);	

		
		// Move to Location
		RBMotorGotoFromHomeReq req_Move_2 = new RBMotorGotoFromHomeReq(20000,Stop_Value,1000);
		ModuleResponse resp_Move_2 = bmbModule.execute(req_Move_2).blockingFirst();
		assertTrue(resp_Move_2 instanceof RBMotorMoveDoneResp);	
				
		RBMotorMoveDoneResp MoveResp_2 = (RBMotorMoveDoneResp)resp_Move;
		assertTrue(MoveResp_2.getMotorMoveDone());
		
		// read the current position
		RBMotorGetCurStepReq read_cmd_2 = new RBMotorGetCurStepReq();
		ModuleResponse resp_4 = bmbModule.execute(read_cmd_2).blockingFirst();
		assertTrue(resp_4 instanceof RBMotorStepInfoResp);	

	}
	
	@Test
	@TestCaseInfo(input = "n/a", expected="no exception")
	public void TC004_GotoHome() throws RequestExecuteMethodNotAssigned {
		
		// Move to Location
		RBMotorGoHomeReq req_Move = new RBMotorGoHomeReq();
		ModuleResponse resp_Move = bmbModule.execute(req_Move).blockingFirst();
		assertTrue(resp_Move instanceof RBMotorMoveDoneResp);	
		
		RBMotorMoveDoneResp MoveResp = (RBMotorMoveDoneResp)resp_Move;
		assertTrue(MoveResp.getMotorMoveDone());

	}
	
	@Test
	@TestCaseInfo(input = "n/a", expected="no exception")
	public void TC005_getA1Position() throws RequestExecuteMethodNotAssigned {
		
		RBMotorGetA1HomeStepReq req = new RBMotorGetA1HomeStepReq();
		ModuleResponse resp = bmbModule.execute(req).blockingFirst();
		assertTrue(resp instanceof RBMotorStepInfoResp);	
		
	}
	
//	@Test
//	@TestCaseInfo(input = "n/a", expected="no exception")
//	public void TC006_Motor_setA1Position() throws RequestExecuteMethodNotAssigned {
//
//		RBMotorSetA1HomeStepReq req = new RBMotorSetA1HomeStepReq(5000,5000,1000);
//		ModuleResponse resp = bmbModule.execute(req).blockingFirst();
//		assertTrue(resp instanceof RBMotorSetA1HomeStepResp);
//		
//	}
	
	@Test
	@TestCaseInfo(input = "n/a", expected="no exception")
	public void TC007_GotoA1Home() throws RequestExecuteMethodNotAssigned {		
		
		// Homing Command to Initial the Location Record
		RBMotorHomingReq req = new RBMotorHomingReq(true);
		ModuleResponse resp = bmbModule.execute(req).blockingFirst();
		assertTrue(resp instanceof RBMotorHomingDoneResp);		
				
		RBMotorHomingDoneResp HomingResp = (RBMotorHomingDoneResp)resp;
		assertTrue(HomingResp.getMotorHomingDone());

		// Move to Location
		RBMotorGoA1HomeReq req_Move = new RBMotorGoA1HomeReq();
		ModuleResponse resp_Move = bmbModule.execute(req_Move).blockingFirst();
		assertTrue(resp_Move instanceof RBMotorMoveDoneResp);	
		
		RBMotorMoveDoneResp MoveResp = (RBMotorMoveDoneResp)resp_Move;
		assertTrue(MoveResp.getMotorMoveDone());

	}
	
	@Test
	@TestCaseInfo(input = "n/a", expected="no exception")
	public void TC008_GotoLocationformA1() throws RequestExecuteMethodNotAssigned {
		
		// Homing Command to Initial the Location Record
		RBMotorHomingReq req = new RBMotorHomingReq(true);
		ModuleResponse resp = bmbModule.execute(req).blockingFirst();
		assertTrue(resp instanceof RBMotorHomingDoneResp);		
				
		RBMotorHomingDoneResp HomingResp = (RBMotorHomingDoneResp)resp;
		assertTrue(HomingResp.getMotorHomingDone());
		
		// Go to A1 Home
		RBMotorGoA1HomeReq a1home_req = new RBMotorGoA1HomeReq();
		ModuleResponse resp_a1Move = bmbModule.execute(a1home_req).blockingFirst();
		assertTrue(resp_a1Move instanceof RBMotorMoveDoneResp);	

		// Move to Location 1
		RBMotorGotoFromA1Req req_Move = new RBMotorGotoFromA1Req(201600,0,Integer.MAX_VALUE);
		ModuleResponse resp_Move = bmbModule.execute(req_Move).blockingFirst();
		assertTrue(resp_Move instanceof RBMotorMoveDoneResp);	
		
		RBMotorMoveDoneResp MoveResp = (RBMotorMoveDoneResp)resp_Move;
		assertTrue(MoveResp.getMotorMoveDone());
		
		// Move to Location 2
		RBMotorGotoFromA1Req req_Move1 = new RBMotorGotoFromA1Req(0,0,Integer.MAX_VALUE);
		ModuleResponse resp_Move1 = bmbModule.execute(req_Move1).blockingFirst();
		assertTrue(resp_Move instanceof RBMotorMoveDoneResp);	
				
		RBMotorMoveDoneResp MoveResp1 = (RBMotorMoveDoneResp)resp_Move1;
		assertTrue(MoveResp1.getMotorMoveDone());
		
		// Move to Location 2
		RBMotorGotoFromA1Req req_Move2 = new RBMotorGotoFromA1Req(201600,0,Integer.MAX_VALUE);
		ModuleResponse resp_Move2 = bmbModule.execute(req_Move2).blockingFirst();
		assertTrue(resp_Move instanceof RBMotorMoveDoneResp);	
						
		RBMotorMoveDoneResp MoveResp2 = (RBMotorMoveDoneResp)resp_Move2;
		assertTrue(MoveResp2.getMotorMoveDone());
	}
	
	@Test
	@TestCaseInfo(input = "n/a", expected="no exception")
	public void TC009_GotoLocationformA1Unit() throws RequestExecuteMethodNotAssigned {
		
		// Homing Command to Initial the Location Record
		RBMotorHomingReq req = new RBMotorHomingReq(true);
		ModuleResponse resp = bmbModule.execute(req).blockingFirst();
		assertTrue(resp instanceof RBMotorHomingDoneResp);		
				
		RBMotorHomingDoneResp HomingResp = (RBMotorHomingDoneResp)resp;
		assertTrue(HomingResp.getMotorHomingDone());
		
		// Go to A1 Home
		RBMotorGoA1HomeReq a1home_req = new RBMotorGoA1HomeReq();
		ModuleResponse resp_a1Move = bmbModule.execute(a1home_req).blockingFirst();
		assertTrue(resp_a1Move instanceof RBMotorMoveDoneResp);	

		// Move to Location 1
		RBMotorGotoUnitFromA1Req req_Move = new RBMotorGotoUnitFromA1Req(63000,0,Integer.MAX_VALUE);
		ModuleResponse resp_Move = bmbModule.execute(req_Move).blockingFirst();
		assertTrue(resp_Move instanceof RBMotorMoveDoneResp);	
		
		RBMotorMoveDoneResp MoveResp = (RBMotorMoveDoneResp)resp_Move;
		assertTrue(MoveResp.getMotorMoveDone());
		
		// Move to Location 2
		RBMotorGotoUnitFromA1Req req_Move1 = new RBMotorGotoUnitFromA1Req(0,0,Integer.MAX_VALUE);
		ModuleResponse resp_Move1 = bmbModule.execute(req_Move1).blockingFirst();
		assertTrue(resp_Move instanceof RBMotorMoveDoneResp);	
				
		RBMotorMoveDoneResp MoveResp1 = (RBMotorMoveDoneResp)resp_Move1;
		assertTrue(MoveResp1.getMotorMoveDone());
		
		// Move to Location 2
		RBMotorGotoUnitFromA1Req req_Move2 = new RBMotorGotoUnitFromA1Req(63000,0,Integer.MAX_VALUE);
		ModuleResponse resp_Move2 = bmbModule.execute(req_Move2).blockingFirst();
		assertTrue(resp_Move instanceof RBMotorMoveDoneResp);	
						
		RBMotorMoveDoneResp MoveResp2 = (RBMotorMoveDoneResp)resp_Move2;
		assertTrue(MoveResp2.getMotorMoveDone());
	}
	
	@Test
	@TestCaseInfo(input = "n/a", expected="no exception")
	public void TC010_Motor_MoveStepfromCurPosition() throws RequestExecuteMethodNotAssigned {
		
		// Homing Command to Initial the Location Record
		RBMotorHomingReq req = new RBMotorHomingReq(true);
		ModuleResponse resp = bmbModule.execute(req).blockingFirst();
		assertTrue(resp instanceof RBMotorHomingDoneResp);		
				
		RBMotorHomingDoneResp HomingResp = (RBMotorHomingDoneResp)resp;
		assertTrue(HomingResp.getMotorHomingDone());
		
		// Move to Location
		RBMotorGotoFromHomeReq req_Move = new RBMotorGotoFromHomeReq(10000,10000,5000);
		ModuleResponse resp_Move = bmbModule.execute(req_Move).blockingFirst();
		assertTrue(resp_Move instanceof RBMotorMoveDoneResp);	
				
		RBMotorMoveDoneResp MoveResp = (RBMotorMoveDoneResp)resp_Move;
		assertTrue(MoveResp.getMotorMoveDone());
		
		RBMotorMoveStepReq req_Move2 = new RBMotorMoveStepReq(-5000,5000,-2000);
		ModuleResponse resp_Move2 = bmbModule.execute(req_Move2).blockingFirst();
		assertTrue(resp_Move2 instanceof RBMotorMoveDoneResp);	
		
		RBMotorMoveDoneResp MoveResp2 = (RBMotorMoveDoneResp)resp_Move;
		assertTrue(MoveResp2.getMotorMoveDone());

		// read the current position
		RBMotorGetCurStepReq read_cmd = new RBMotorGetCurStepReq();
		ModuleResponse resp_3 = bmbModule.execute(read_cmd).blockingFirst();
		assertTrue(resp_3 instanceof RBMotorStepInfoResp);	

	}
	
	@Test
	@TestCaseInfo(input = "n/a", expected="no exception")
	public void TC011_MoveStepfromCurPosition_Unit() throws RequestExecuteMethodNotAssigned {

		// Homing Command to Initial the Location Record
		RBMotorHomingReq req = new RBMotorHomingReq(true);
		ModuleResponse resp = bmbModule.execute(req).blockingFirst();
		assertTrue(resp instanceof RBMotorHomingDoneResp);		
				
		RBMotorHomingDoneResp HomingResp = (RBMotorHomingDoneResp)resp;
		assertTrue(HomingResp.getMotorHomingDone());
		
		// Move to Location
		RBMotorGotoUnitFormHomeReq req_Move = new RBMotorGotoUnitFormHomeReq((float)34547.7,(float)7435.0,(float)Integer.MAX_VALUE);
		ModuleResponse resp_Move = bmbModule.execute(req_Move).blockingFirst();
		assertTrue(resp_Move instanceof RBMotorMoveDoneResp);	
				
		RBMotorMoveDoneResp MoveResp = (RBMotorMoveDoneResp)resp_Move;
		assertTrue(MoveResp.getMotorMoveDone());
		
		RBMotorMoveUnitReq req_Move2 = new RBMotorMoveUnitReq((float)Integer.MAX_VALUE,(float)Integer.MAX_VALUE,(float)4502.7);
		ModuleResponse resp_Move2 = bmbModule.execute(req_Move2).blockingFirst();
		assertTrue(resp_Move2 instanceof RBMotorMoveDoneResp);	
		
		RBMotorMoveDoneResp MoveResp2 = (RBMotorMoveDoneResp)resp_Move;
		assertTrue(MoveResp2.getMotorMoveDone());

		// read the current position
		RBMotorGetCurStepReq read_cmd = new RBMotorGetCurStepReq();
		ModuleResponse resp_3 = bmbModule.execute(read_cmd).blockingFirst();
		assertTrue(resp_3 instanceof RBMotorStepInfoResp);	

	}
	
	@Test
	@TestCaseInfo(input = "n/a", expected="no exception")
	public void TC012_MaxRangeDetect_FromHome() throws RequestExecuteMethodNotAssigned {
		
		// Homing Command to Initial the Location Record
		RBMotorHomingReq req = new RBMotorHomingReq(true);
		ModuleResponse resp = bmbModule.execute(req).blockingFirst();
		assertTrue(resp instanceof RBMotorHomingDoneResp);		
				
		RBMotorHomingDoneResp HomingResp = (RBMotorHomingDoneResp)resp;
		assertTrue(HomingResp.getMotorHomingDone());
		
		// Get the Max Range
		RBMotorGetMaxStepReq req_MaxStep = new RBMotorGetMaxStepReq();
		ModuleResponse resp_MaxStep = bmbModule.execute(req_MaxStep).blockingFirst();
		assertTrue(resp_MaxStep instanceof RBMotorStepInfoResp);
		
		RBMotorStepInfoResp MaxStepResp = (RBMotorStepInfoResp)resp_MaxStep;
		int X_MaxStep = MaxStepResp.getValue(RBMotorStepInfoResp.Type.MotorMaxStep_X);
		int Y_MaxStep = MaxStepResp.getValue(RBMotorStepInfoResp.Type.MotorMaxStep_Y);
		int Z_MaxStep = MaxStepResp.getValue(RBMotorStepInfoResp.Type.MotorMaxStep_Z);
		
		// Move to Location
		RBMotorGotoFromHomeReq req_Move = new RBMotorGotoFromHomeReq(X_MaxStep+1,Y_MaxStep+1,Z_MaxStep+1);
		ModuleResponse resp_Move = bmbModule.execute(req_Move).blockingFirst();
		assertTrue(resp_Move instanceof RBMotorMoveDoneResp);	
				
		RBMotorMoveDoneResp MoveResp = (RBMotorMoveDoneResp)resp_Move;
		assertTrue(MoveResp.getMotorMoveDone());
		
		// Move to Location 2
		RBMotorMoveStepReq req_Move2 = new RBMotorMoveStepReq(-(X_MaxStep+1),-(Y_MaxStep+1),-(Z_MaxStep+1));
		ModuleResponse resp_Move2 = bmbModule.execute(req_Move2).blockingFirst();
		assertTrue(resp_Move2 instanceof RBMotorMoveDoneResp);	
		
		RBMotorMoveDoneResp MoveResp2 = (RBMotorMoveDoneResp)resp_Move;
		assertTrue(MoveResp2.getMotorMoveDone());

		// read the current position
		RBMotorGetCurStepReq read_cmd = new RBMotorGetCurStepReq();
		ModuleResponse resp_3 = bmbModule.execute(read_cmd).blockingFirst();
		assertTrue(resp_3 instanceof RBMotorStepInfoResp);	

	}
	
	@Test
	@TestCaseInfo(input = "n/a", expected="no exception")
	public void TC013_MaxRangeDetect_FromA1Home() throws RequestExecuteMethodNotAssigned {	
		
		// Homing Command to Initial the Location Record
		RBMotorHomingReq req = new RBMotorHomingReq(true);
		ModuleResponse resp = bmbModule.execute(req).blockingFirst();
		assertTrue(resp instanceof RBMotorHomingDoneResp);		
				
		RBMotorHomingDoneResp HomingResp = (RBMotorHomingDoneResp)resp;
		assertTrue(HomingResp.getMotorHomingDone());
		
		// Go to A1 Home
		RBMotorGoA1HomeReq req_GoA1Home = new RBMotorGoA1HomeReq();
		ModuleResponse resp_GoA1Home = bmbModule.execute(req_GoA1Home).blockingFirst();
		assertTrue(resp_GoA1Home instanceof RBMotorMoveDoneResp);	
		
		RBMotorMoveDoneResp GoA1HomeResp = (RBMotorMoveDoneResp)resp_GoA1Home;
		assertTrue(GoA1HomeResp.getMotorMoveDone());
		
		// Get the Max Range
		RBMotorGetMaxStepReq req_MaxStep = new RBMotorGetMaxStepReq();
		ModuleResponse resp_MaxStep = bmbModule.execute(req_MaxStep).blockingFirst();
		assertTrue(resp_MaxStep instanceof RBMotorStepInfoResp);
		
		RBMotorStepInfoResp MaxStepResp = (RBMotorStepInfoResp)resp_MaxStep;
		int X_MaxStep = MaxStepResp.getValue(RBMotorStepInfoResp.Type.MotorMaxStep_X);
		int Y_MaxStep = MaxStepResp.getValue(RBMotorStepInfoResp.Type.MotorMaxStep_Y);
		int Z_MaxStep = MaxStepResp.getValue(RBMotorStepInfoResp.Type.MotorMaxStep_Z);
		
		// Move to Location
		RBMotorGotoFromA1Req req_Move = new RBMotorGotoFromA1Req(X_MaxStep+1,Y_MaxStep+1,Z_MaxStep+1);
		ModuleResponse resp_Move = bmbModule.execute(req_Move).blockingFirst();
		assertTrue(resp_Move instanceof RBMotorMoveDoneResp);	
				
		RBMotorMoveDoneResp MoveResp = (RBMotorMoveDoneResp)resp_Move;
		assertTrue(MoveResp.getMotorMoveDone());
		
		// Move to Location 2
		RBMotorGotoFromA1Req req_Move2 = new RBMotorGotoFromA1Req(-(X_MaxStep+1),-(Y_MaxStep+1),-(Z_MaxStep+1));
		ModuleResponse resp_Move2 = bmbModule.execute(req_Move2).blockingFirst();
		assertTrue(resp_Move2 instanceof RBMotorMoveDoneResp);	
		
		RBMotorMoveDoneResp MoveResp2 = (RBMotorMoveDoneResp)resp_Move;
		assertTrue(MoveResp2.getMotorMoveDone());

		// read the current position
		RBMotorGetCurStepReq read_cmd = new RBMotorGetCurStepReq();
		ModuleResponse resp_3 = bmbModule.execute(read_cmd).blockingFirst();
		assertTrue(resp_3 instanceof RBMotorStepInfoResp);	

	}
	
	@Test
	@TestCaseInfo(input = "n/a", expected="no exception")
	public void TC014_MaxRangeDetect_FromCurPos() throws RequestExecuteMethodNotAssigned {

		RBInitSystemReq req_1 = new RBInitSystemReq();		
		ModuleResponse resp_1 = bmbModule.execute(req_1).blockingFirst();
		assertTrue(resp_1 instanceof RBInitSystemDone);		
		
		// Homing Command to Initial the Location Record
		RBMotorHomingReq req = new RBMotorHomingReq(true);
		ModuleResponse resp = bmbModule.execute(req).blockingFirst();
		assertTrue(resp instanceof RBMotorHomingDoneResp);		
				
		RBMotorHomingDoneResp HomingResp = (RBMotorHomingDoneResp)resp;
		assertTrue(HomingResp.getMotorHomingDone());
		
		// Go to Random Point
		RBMotorMoveStepReq req_GoA1Home = new RBMotorMoveStepReq(30000,30000,5000);
		ModuleResponse resp_GoA1Home = bmbModule.execute(req_GoA1Home).blockingFirst();
		assertTrue(resp_GoA1Home instanceof RBMotorMoveDoneResp);	
		
		RBMotorMoveDoneResp GoA1HomeResp = (RBMotorMoveDoneResp)resp_GoA1Home;
		assertTrue(GoA1HomeResp.getMotorMoveDone());
		
		// Get the Max Range
		RBMotorGetMaxStepReq req_MaxStep = new RBMotorGetMaxStepReq();
		ModuleResponse resp_MaxStep = bmbModule.execute(req_MaxStep).blockingFirst();
		assertTrue(resp_MaxStep instanceof RBMotorStepInfoResp);
		
		RBMotorStepInfoResp MaxStepResp = (RBMotorStepInfoResp)resp_MaxStep;
		int X_MaxStep = MaxStepResp.getValue(RBMotorStepInfoResp.Type.MotorMaxStep_X);
		int Y_MaxStep = MaxStepResp.getValue(RBMotorStepInfoResp.Type.MotorMaxStep_Y);
		int Z_MaxStep = MaxStepResp.getValue(RBMotorStepInfoResp.Type.MotorMaxStep_Z);
		
		// Move to Location
		RBMotorMoveStepReq req_Move = new RBMotorMoveStepReq(X_MaxStep+1,Y_MaxStep+1,Z_MaxStep+1);
		ModuleResponse resp_Move = bmbModule.execute(req_Move).blockingFirst();
		assertTrue(resp_Move instanceof RBMotorMoveDoneResp);	
				
		RBMotorMoveDoneResp MoveResp = (RBMotorMoveDoneResp)resp_Move;
		assertTrue(MoveResp.getMotorMoveDone());
		
		// Move to Location 2
		RBMotorMoveStepReq req_Move2 = new RBMotorMoveStepReq(-(X_MaxStep+1),-(Y_MaxStep+1),-(Z_MaxStep+1));
		ModuleResponse resp_Move2 = bmbModule.execute(req_Move2).blockingFirst();
		assertTrue(resp_Move2 instanceof RBMotorMoveDoneResp);	
		
		RBMotorMoveDoneResp MoveResp2 = (RBMotorMoveDoneResp)resp_Move;
		assertTrue(MoveResp2.getMotorMoveDone());

		// read the current position
		RBMotorGetCurStepReq read_cmd = new RBMotorGetCurStepReq();
		ModuleResponse resp_3 = bmbModule.execute(read_cmd).blockingFirst();
		assertTrue(resp_3 instanceof RBMotorStepInfoResp);	

	}
}
