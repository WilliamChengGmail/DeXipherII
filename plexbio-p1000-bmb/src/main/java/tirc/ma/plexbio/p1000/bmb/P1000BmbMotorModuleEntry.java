package tirc.ma.plexbio.p1000.bmb;

import java.util.ArrayList;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import io.reactivex.Observable;
import io.reactivex.exceptions.Exceptions;
import tirc.lib.comm.codec.Command;
import tirc.ma.dexipher_config.DeXipherSettings;
import tirc.ma.modules.ModuleRequest;
import tirc.ma.modules.ModuleResponse;
import tirc.ma.modules.reader.bmb.intf.RBGetInformationDone.ReaderModel;
import tirc.ma.modules.reader.bmb.intf.RBMotorGetA1HomeStepReq;
import tirc.ma.modules.reader.bmb.intf.RBMotorGetCurStepReq;
import tirc.ma.modules.reader.bmb.intf.RBMotorGetMaxStepReq;
import tirc.ma.modules.reader.bmb.intf.RBMotorGetSensorStatusReq;
import tirc.ma.modules.reader.bmb.intf.RBMotorGetUnitReq;
import tirc.ma.modules.reader.bmb.intf.RBMotorGetUnitResp;
import tirc.ma.modules.reader.bmb.intf.RBMotorGoA1HomeReq;
import tirc.ma.modules.reader.bmb.intf.RBMotorGoHomeReq;
import tirc.ma.modules.reader.bmb.intf.RBMotorGotoFromA1Req;
import tirc.ma.modules.reader.bmb.intf.RBMotorGotoUnitFromA1Req;
import tirc.ma.modules.reader.bmb.intf.RBMotorGotoFromHomeReq;
import tirc.ma.modules.reader.bmb.intf.RBMotorGotoUnitFormHomeReq;
import tirc.ma.modules.reader.bmb.intf.RBMotorHomingDoneResp;
import tirc.ma.modules.reader.bmb.intf.RBMotorHomingReq;
import tirc.ma.modules.reader.bmb.intf.RBMotorMoveDoneResp;
import tirc.ma.modules.reader.bmb.intf.RBMotorMoveStepReq;
import tirc.ma.modules.reader.bmb.intf.RBMotorMoveUnitReq;
import tirc.ma.modules.reader.bmb.intf.RBMotorSearchMaxStepReq;
import tirc.ma.modules.reader.bmb.intf.RBMotorSearchMaxStepResp;
import tirc.ma.modules.reader.bmb.intf.RBMotorSensorStatusResp;
import tirc.ma.modules.reader.bmb.intf.RBMotorSetA1HomeStepReq;
import tirc.ma.modules.reader.bmb.intf.RBMotorSetA1HomeStepResp;
import tirc.ma.modules.reader.bmb.intf.RBMotorStatusReq;
import tirc.ma.modules.reader.bmb.intf.RBMotorStatusResp;
import tirc.ma.modules.reader.bmb.intf.RBMotorStepInfoResp;
import tirc.ma.modules.reader.bmb.intf.RBSystemException;
import tirc.ma.modules.reader.bmb.intf.RBSystemException.RBErrorType;
import tirc.ma.plexbio.p1000.bmb.cmd.AutoCheckStatusRequest;
import tirc.ma.plexbio.p1000.bmb.cmd.AutoCheckStatusResponse;
import tirc.ma.plexbio.p1000.bmb.cmd.PositionSensorStatusRequest;
import tirc.ma.plexbio.p1000.bmb.cmd.PositionSensorStatusResponse;
import tirc.ma.plexbio.p1000.bmb.cmd.ReadMotorA1PositionRequest;
import tirc.ma.plexbio.p1000.bmb.cmd.ReadMotorA1PositionResponse;
import tirc.ma.plexbio.p1000.bmb.cmd.ReadMotorMaximumStepRequest;
import tirc.ma.plexbio.p1000.bmb.cmd.ReadMotorMaximumStepResponse;
import tirc.ma.plexbio.p1000.bmb.cmd.ReadMotorMovedStepRequest;
import tirc.ma.plexbio.p1000.bmb.cmd.ReadMotorMovedStepResponse;
import tirc.ma.plexbio.p1000.bmb.cmd.ReadMotorStatusRequest;
import tirc.ma.plexbio.p1000.bmb.cmd.ReadMotorStatusResponse;
import tirc.ma.plexbio.p1000.bmb.cmd.ReadServiceModeStatusRequest;
import tirc.ma.plexbio.p1000.bmb.cmd.ReadServiceModeStatusResponse;
import tirc.ma.plexbio.p1000.bmb.cmd.WriteA1PositionRequest;
import tirc.ma.plexbio.p1000.bmb.cmd.WriteA1PositionResponse;
import tirc.ma.plexbio.p1000.bmb.cmd.WriteMotorHomeRequest;
import tirc.ma.plexbio.p1000.bmb.cmd.WriteMotorHomeResponse;
import tirc.ma.plexbio.p1000.bmb.cmd.WriteMotorMaximumStepSearchRequest;
import tirc.ma.plexbio.p1000.bmb.cmd.WriteMotorMaximumStepSearchResponse;
import tirc.ma.plexbio.p1000.bmb.cmd.WriteMotorMoveDirectionRequest;
import tirc.ma.plexbio.p1000.bmb.cmd.WriteMotorMoveDirectionResponse;
import tirc.ma.plexbio.p1000.bmb.cmd.WriteMotorMoveToLocationRequest;
import tirc.ma.plexbio.p1000.bmb.cmd.WriteMotorMoveToLocationResponse;

public class P1000BmbMotorModuleEntry{

	private static final Logger logger = LoggerFactory.getLogger(P1000BmbMotorModuleEntry.class);
	
	private P1000Dispatcher dispatcher ;

	private PlexbioP1000BmbDeviceParameter Bmb_Device;
	
	private P1000BmbModuleEntry bmbModule;

	public P1000BmbMotorModuleEntry() {

		RBMotorHomingReq.executeMethod				= this::Motor_Homing;
		RBMotorSearchMaxStepReq.executeMethod		= this::Motor_MaxStepSearch;
		RBMotorGoHomeReq.executeMethod				= this::Motor_setMoveHome;
		RBMotorGoA1HomeReq.executeMethod			= this::Motor_setMoveA1Home;
		RBMotorMoveStepReq.executeMethod			= this::Motor_setMoveStepFromCurPosition;
		RBMotorMoveUnitReq.executeMethod			= this::Motor_setMoveUnitFromCurPosition;
		RBMotorGotoFromHomeReq.executeMethod		= this::Motor_setMoveLocationFromHome;
		RBMotorGotoUnitFormHomeReq.executeMethod 	= this::Motor_setMoveUnitLocationFromHome;
		RBMotorGotoFromA1Req.executeMethod			= this::Motor_setMoveLocationFromA1Home;
		RBMotorGotoUnitFromA1Req.executeMethod		= this::Motor_setMoveUnitLocationFromA1Home;
		RBMotorGetA1HomeStepReq.executeMethod		= this::Motor_getA1HomePosition;
		RBMotorSetA1HomeStepReq.executeMethod		= this::Motor_setA1HomePosition;
		RBMotorGetCurStepReq.executeMethod			= this::Motor_getCurPosition;
		RBMotorStatusReq.executeMethod				= this::Motor_getStatus;
		RBMotorGetSensorStatusReq.executeMethod 	= this::Motor_getSensorStatus;
		RBMotorGetMaxStepReq.executeMethod			= this::Motor_getMaxStep;
		RBMotorGetUnitReq.executeMethod             = this::Motor_getUnit;
	}
	
	public void setDependencies(P1000Dispatcher dispatcher, PlexbioP1000BmbDeviceParameter Bmb_Device, P1000BmbModuleEntry bmbModule) {
		
		this.dispatcher = dispatcher;
		this.Bmb_Device = Bmb_Device;
		this.bmbModule = bmbModule;
	
	}
	
	public Observable<Boolean> motor_init() {
		
		logger.debug("motor_init");
		
		ArrayList<Observable<ModuleResponse>> observables = new ArrayList<Observable<ModuleResponse>>();
		observables.add(Motor_getMaxStep(null));
		observables.add(Motor_getA1HomePosition(null));
		
		return Observable.concat(observables)
				.toList()
				.toObservable()
				.map(m->Boolean.TRUE);
	}
	
	//
	public Observable<ModuleResponse> Motor_getA1HomePosition(ModuleRequest request) {
		return Observable.defer(()->{
			// load a1 form setting
			if (ReaderModel.VER_1_0==bmbModule.getModel()) {
				return Observable.fromCallable(()->{				
					System.out.println("load a1 from setting");
					RBMotorStepInfoResp resp = new RBMotorStepInfoResp();								
					resp.putValue(RBMotorStepInfoResp.Type.A1Home_X, DeXipherSettings.getInstance().getReader_a1_pos_x());
					resp.putValue(RBMotorStepInfoResp.Type.A1Home_Y, DeXipherSettings.getInstance().getReader_a1_pos_y());
					resp.putValue(RBMotorStepInfoResp.Type.A1Home_Z, DeXipherSettings.getInstance().getReader_a1_pos_z());	
					//System.out.println(SystemSettings.getInstance().getA1_pos_x());
					//System.out.println(SystemSettings.getInstance().getA1_pos_y());
					//System.out.println(SystemSettings.getInstance().getA1_pos_z());	
					
					//keep a1 position manually
					Bmb_Device.setA1Position( 
							DeXipherSettings.getInstance().getReader_a1_pos_x(), 
							DeXipherSettings.getInstance().getReader_a1_pos_y(), 
							DeXipherSettings.getInstance().getReader_a1_pos_z());
					
					return resp;
				});
			}
			
			// load a1 form flash
			return dispatcher.rxSend(new ReadMotorA1PositionRequest())
				.map(cmd -> {					
					System.out.println("load a1 from flash");					
					if (cmd instanceof ReadMotorA1PositionResponse) {
						RBMotorStepInfoResp resp = new RBMotorStepInfoResp();
						ReadMotorA1PositionResponse posresp = (ReadMotorA1PositionResponse)cmd;						
						resp.putValue(RBMotorStepInfoResp.Type.A1Home_X, posresp.getMotorA1PositionX());
						resp.putValue(RBMotorStepInfoResp.Type.A1Home_Y, posresp.getMotorA1PositionY());
						resp.putValue(RBMotorStepInfoResp.Type.A1Home_Z, posresp.getMotorA1PositionZ());						
						return resp;
					} else {
						throw new RBSystemException("unknown response("+cmd.toString()+")");
					}
			});
		});
	} 
	
	public Observable<ModuleResponse> Motor_setA1HomePosition(ModuleRequest request) {
		
		int A1Position_X = ((RBMotorSetA1HomeStepReq)request).getA1PositionX();
		int A1Position_Y = ((RBMotorSetA1HomeStepReq)request).getA1PositionY();
		int A1Position_Z = ((RBMotorSetA1HomeStepReq)request).getA1PositionZ();
		
		System.out.println("save a1 to setting");
		
		DeXipherSettings.getInstance().setReader_a1_pos_x(A1Position_X);
		DeXipherSettings.getInstance().setReader_a1_pos_y(A1Position_Y);
		DeXipherSettings.getInstance().setReader_a1_pos_z(A1Position_Z);
		DeXipherSettings.getInstance().save();

		if (ReaderModel.VER_1_0 == bmbModule.getModel()) {
			//keep a1 position manually
			Bmb_Device.setA1Position(A1Position_X, A1Position_Y, A1Position_Z); //fix #526 - write incorrect A1_Home_Z, cause fluor calib failed.  
			return Observable.just(new RBMotorSetA1HomeStepResp()); 
		}
		
		System.out.println("save a1 to flash");
		WriteA1PositionRequest cmd_a1 = new WriteA1PositionRequest(Bmb_Device);
		cmd_a1.setA1PositionX(A1Position_X);
		cmd_a1.setA1PositionY(A1Position_Y);
		cmd_a1.setA1PositionZ(A1Position_Z);
		
		return dispatcher.rxSend(cmd_a1)
				.flatMap(cmd -> {
					if(cmd instanceof WriteA1PositionResponse)
						return Observable.just(new RBMotorSetA1HomeStepResp());
					else
						throw new RBSystemException("unknown response("+cmd.toString()+")");
				}); 
	}
	
	public Observable<ModuleResponse> Motor_Homing(ModuleRequest request) {
		logger.debug("Motor_Homing");
		
		boolean bStart = ((RBMotorHomingReq)request).isStartHoming();
		
		WriteMotorHomeRequest cmd = new WriteMotorHomeRequest(Bmb_Device);
		cmd.setMotorHome(bStart);

		Observable<ModuleResponse> obMotorStatusCheck = Motor_StatusCheck(null);
		
		Observable<ModuleResponse> obHomingStatusCheck =
				Observable.interval(1, TimeUnit.SECONDS)
				.flatMap(ti -> Motor_CheckHomeActionComplete(null))
				.filter(resp -> (((RBMotorHomingDoneResp)resp).getMotorHomingDone()==true))
				.take(1)
				.timeout(300, TimeUnit.SECONDS);
		
		
		Observable<ModuleResponse> obHomingProcess =
				dispatcher.rxSend(cmd)
				.flatMap(ret -> {
					if (ret instanceof WriteMotorHomeResponse ) {
						return obHomingStatusCheck;
					} else {
						throw new RBSystemException("unknown response");
					}
				});

		return Observable.concat(obMotorStatusCheck, obHomingProcess).cast(ModuleResponse.class);
	}
	
	public Observable<ModuleResponse> Motor_CheckHomeActionComplete(ModuleRequest request) {
		
		Observable<ModuleResponse> obQuery =
				Motor_getStatus(null).flatMap(resp -> {
					if(((RBMotorStatusResp)resp).getMotorStatusX()==true)
						return Observable.just(new RBMotorHomingDoneResp(false));
					else if(((RBMotorStatusResp)resp).getMotorStatusY()==true)
						return Observable.just(new RBMotorHomingDoneResp(false));
					else if(((RBMotorStatusResp)resp).getMotorStatusZ()==true)
						return Observable.just(new RBMotorHomingDoneResp(false));
					else
						return Observable.just(new RBMotorHomingDoneResp(true));
				});
		  
		Observable<ModuleResponse> obMotorErrorCheck = System_getErrStatus(null).flatMap(resp -> {
					if(((RBStatusCheckResp)resp).getXaxiError()==true)
						throw new RBSystemException("X-axi Motor Status Error");
					else if(((RBStatusCheckResp)resp).getYaxiError()==true)
						throw new RBSystemException("Y-axi Motor Status Error");
					else if(((RBStatusCheckResp)resp).getZaxiError()==true)
						throw new RBSystemException("Z-axi Motor Status Error");
					else
						return Observable.empty();
				});
		
		Observable<ModuleResponse> obExecutionCondCheck = checkExecutionCondition(); 

		return Observable.concat(obExecutionCondCheck, obMotorErrorCheck, obQuery);
		
	}
	
	public Observable<ModuleResponse> Motor_MaxStepSearch(ModuleRequest request) {
		logger.debug("Motor_MaxStepSearch");
		
		boolean bStart = ((RBMotorSearchMaxStepReq)request).getMaxStepSearch();
		
		WriteMotorMaximumStepSearchRequest cmd = new WriteMotorMaximumStepSearchRequest();
		cmd.setMotorMaximumStepSearch(bStart);

		Observable<ModuleResponse> obMotorStatusCheck = Motor_StatusCheck(null);
		
		Observable<ModuleResponse> obSearchCompleteCheck =
				Observable.interval(1,TimeUnit.SECONDS)
				.flatMap(ti -> Motor_CheckSearchActionComplete(null))
				.filter(resp -> (((RBMotorSearchMaxStepResp)resp).getMaxStepSearchDone()==true))
				.take(1)
				.timeout(300, TimeUnit.SECONDS);

		Observable<ModuleResponse> obProcess =
				dispatcher.rxSend(cmd)
				.flatMap(ret -> {
					if (ret instanceof WriteMotorMaximumStepSearchResponse ) {
						return obSearchCompleteCheck;
					} else {
						throw new RBSystemException("unknown response");
					}
				});

		return Observable.concat(obMotorStatusCheck, obProcess).cast(ModuleResponse.class);
	}
	
	public Observable<ModuleResponse> Motor_CheckSearchActionComplete(ModuleRequest request) {

		Observable<ModuleResponse> obGetMaxStep =
				dispatcher.rxSend(new ReadMotorMaximumStepRequest())
				.flatMap(ret -> {
					if (ret instanceof ReadMotorMaximumStepResponse ) {
						ReadMotorMaximumStepResponse posresp = (ReadMotorMaximumStepResponse)ret;
						
						Bmb_Device.setMotorLocation_fromHome(posresp.getMotorMaximumStepX(),
								posresp.getMotorMaximumStepY(),posresp.getMotorMaximumStepZ());
						
						return Observable.empty();
					} 					
					else {
						throw new RBSystemException("unknown response("+ret.toString()+")");
					}
				});
		
		Observable<ModuleResponse> obQuery =
				Motor_getStatus(null).flatMap(resp -> {
					if(((RBMotorStatusResp)resp).getMotorStatusX()==true)
						return Observable.just(new RBMotorSearchMaxStepResp(false));
					else if(((RBMotorStatusResp)resp).getMotorStatusY()==true)
						return Observable.just(new RBMotorSearchMaxStepResp(false));
					else if(((RBMotorStatusResp)resp).getMotorStatusZ()==true)
						return Observable.just(new RBMotorSearchMaxStepResp(false));
					else
						return Observable.concat(obGetMaxStep, Observable.just(new RBMotorSearchMaxStepResp(true)));
				});
		
		Observable<ModuleResponse> obMotorErrorCheck = System_getErrStatus(null).flatMap(resp -> {
					if(((RBStatusCheckResp)resp).getXaxiError()==true)
						throw new RBSystemException("X-axi Motor Status Error");
					else if(((RBStatusCheckResp)resp).getYaxiError()==true)
						throw new RBSystemException("Y-axi Motor Status Error");
					else if(((RBStatusCheckResp)resp).getZaxiError()==true)
						throw new RBSystemException("Z-axi Motor Status Error");
					else
						return Observable.empty();
				});
		
		Observable<ModuleResponse> obExecutionCondCheck = checkExecutionCondition();
		
		return Observable.concat(obExecutionCondCheck, obMotorErrorCheck, obQuery);
		
	}
	
	public Observable<ModuleResponse> Motor_setMoveLocationFromHome(ModuleRequest request) {
		return Observable.defer(() -> {
			int MoveLocation_X 	= ((RBMotorGotoFromHomeReq)request).getMoveLocationX();
			int MoveLocation_Y 	= ((RBMotorGotoFromHomeReq)request).getMoveLocationY();
			int MoveLocation_Z 	= ((RBMotorGotoFromHomeReq)request).getMoveLocationZ();
			int[] MoveStep 	   	= new int[3];
			int[] MoveStepSend	= new int[3];
			boolean[] MoveDir	= new boolean[3];
			
			logger.debug("Motor_setMoveLocationFromHome({},{},{})", MoveLocation_X, MoveLocation_Y, MoveLocation_Z);
	
			// calculate the move step for each axi
			MoveStep = Bmb_Device.calculateMoveStep_fromHome(MoveLocation_X, MoveLocation_Y, MoveLocation_Z);
			
			// Set the motor Direction Command
			for(int i=0;i<3;i++) {
				if(MoveStep[i]>=0){
					MoveDir[i] = true;
					MoveStepSend[i] = MoveStep[i];
				}
				else{
					MoveDir[i] = false;
					MoveStepSend[i] = (-1)*MoveStep[i];
				}
			}
			return Motor_setMotorMoveProcess(MoveStepSend, MoveDir);
		});
	}
	
	public Observable<ModuleResponse> Motor_setMoveUnitLocationFromHome(ModuleRequest request) {
		return Observable.defer(() -> {
			float MoveLocation_X 	= ((RBMotorGotoUnitFormHomeReq)request).getMoveLocationX();
			float MoveLocation_Y 	= ((RBMotorGotoUnitFormHomeReq)request).getMoveLocationY();
			float MoveLocation_Z 	= ((RBMotorGotoUnitFormHomeReq)request).getMoveLocationZ();
			int X_temp, Y_temp, Z_temp;
			int[] MoveStep 	   	= new int[3];
			int[] MoveStepSend	= new int[3];
			boolean[] MoveDir	= new boolean[3];
			
			logger.debug("Motor_setMoveLocationFromHome({},{},{})", MoveLocation_X, MoveLocation_Y, MoveLocation_Z);
		
			// calculate the move step for each axi
			if(MoveLocation_X!=Integer.MAX_VALUE)
				X_temp = (int) Math.round(MoveLocation_X/Bmb_Device.Unit2StepPara);
			else
				X_temp = Integer.MAX_VALUE;
			if(MoveLocation_Y!=Integer.MAX_VALUE)
				Y_temp = (int) Math.round(MoveLocation_Y/Bmb_Device.Unit2StepPara);
			else
				Y_temp = Integer.MAX_VALUE;
			if(MoveLocation_Z!=Integer.MAX_VALUE)
				Z_temp = (int) Math.round(MoveLocation_Z/Bmb_Device.Unit2StepPara);
			else
				Z_temp = Integer.MAX_VALUE;
			
			MoveStep = Bmb_Device.calculateMoveStep_fromHome(X_temp, Y_temp, Z_temp);
			
			// Set the motor Direction Command
			for(int i=0;i<3;i++) {
				if(MoveStep[i]>=0){
					MoveDir[i] = true;
					MoveStepSend[i] = MoveStep[i];
				}
				else{
					MoveDir[i] = false;
					MoveStepSend[i] = (-1)*MoveStep[i];
				}
			}
			
			return Motor_setMotorMoveProcess(MoveStepSend, MoveDir);
		});
	}
	
	public Observable<ModuleResponse> Motor_setMoveHome(ModuleRequest request) {
		return Observable.defer(() -> {	
			logger.debug("Motor_setMoveHome");
		
			int[] MoveStep 	   	= new int[3];
			int[] MoveStepSend	= new int[3];
			boolean[] MoveDir	= new boolean[3];
			
			// calculate the move step for each axi
			MoveStep = Bmb_Device.calculateMoveStep_fromHome(0, 0, 0);
			
			// Set the motor Direction Command
			for(int i=0;i<3;i++) {
				if(MoveStep[i]>=0){
					MoveDir[i] = true;
					MoveStepSend[i] = MoveStep[i];
				}
				else{
					MoveDir[i] = false;
					MoveStepSend[i] = (-1)*MoveStep[i];
				}
			}
			
			return Motor_setMotorMoveProcess(MoveStepSend, MoveDir);
		});
	}

	public Observable<ModuleResponse> Motor_setMoveA1Home(ModuleRequest request) {
		return Observable.defer(() -> {
			logger.debug("Motor_setMoveA1Home");
			
			int[] MoveStep 	   	= new int[3];
			int[] MoveStepSend	= new int[3];
			boolean[] MoveDir	= new boolean[3];
			
			// calculate the move step for each axi
			MoveStep = Bmb_Device.calculateMoveStep_fromA1Home(0, 0, 0);
			
			// Set the motor Direction Command
			for(int i=0;i<3;i++) {
				if(MoveStep[i]>=0){
					MoveDir[i] = true;
					MoveStepSend[i] = MoveStep[i];
				}
				else{
					MoveDir[i] = false;
					MoveStepSend[i] = (-1)*MoveStep[i];
				}
			}
	
			return Motor_setMotorMoveProcess(MoveStepSend, MoveDir);
		});
	}
	
	public Observable<ModuleResponse> Motor_setMoveLocationFromA1Home(ModuleRequest request) {
		return Observable.defer(() -> {
			int MoveLocation_X 	= ((RBMotorGotoFromA1Req)request).getMoveLocationX();
			int MoveLocation_Y 	= ((RBMotorGotoFromA1Req)request).getMoveLocationY();
			int MoveLocation_Z 	= ((RBMotorGotoFromA1Req)request).getMoveLocationZ();
			int[] MoveStep 	   	= new int[3];
			int[] MoveStepSend	= new int[3];
			boolean[] MoveDir	= new boolean[3];
			
			logger.debug("Motor_setMoveLocationFromA1Home({},{},{})", MoveLocation_X, MoveLocation_Y, MoveLocation_Z);
			
			// calculate the move step for each axi
			MoveStep = Bmb_Device.calculateMoveStep_fromA1Home(MoveLocation_X, MoveLocation_Y, MoveLocation_Z);
			
			// Set the motor Direction Command
			for(int i=0;i<3;i++) {
				if(MoveStep[i]>=0){
					MoveDir[i] = true;
					MoveStepSend[i] = MoveStep[i];
				}
				else{
					MoveDir[i] = false;
					MoveStepSend[i] = (-1)*MoveStep[i];
				}
			}
			
			return Motor_setMotorMoveProcess(MoveStepSend, MoveDir);
		});
	}
	
	public Observable<ModuleResponse> Motor_setMoveUnitLocationFromA1Home(ModuleRequest request) {
		return Observable.defer(() -> {		
			float MoveLocation_X 	= ((RBMotorGotoUnitFromA1Req)request).getMoveLocationX();
			float MoveLocation_Y 	= ((RBMotorGotoUnitFromA1Req)request).getMoveLocationY();
			float MoveLocation_Z 	= ((RBMotorGotoUnitFromA1Req)request).getMoveLocationZ();
			int X_temp, Y_temp, Z_temp;
			int[] MoveStep 	   	= new int[3];
			int[] MoveStepSend	= new int[3];
			boolean[] MoveDir	= new boolean[3];
			
			logger.debug("Motor_setMoveLocationFromA1Home({},{},{})", MoveLocation_X, MoveLocation_Y, MoveLocation_Z);
			
			// calculate the move step for each axi
			if(MoveLocation_X!=Integer.MAX_VALUE)
				X_temp = (int) Math.round(MoveLocation_X/Bmb_Device.Unit2StepPara);
			else
				X_temp = Integer.MAX_VALUE;
			if(MoveLocation_Y!=Integer.MAX_VALUE)
				Y_temp = (int) Math.round(MoveLocation_Y/Bmb_Device.Unit2StepPara);
			else
				Y_temp = Integer.MAX_VALUE;
			if(MoveLocation_Z!=Integer.MAX_VALUE)
				Z_temp = (int) Math.round(MoveLocation_Z/Bmb_Device.Unit2StepPara);
			else
				Z_temp = Integer.MAX_VALUE;
			
			MoveStep = Bmb_Device.calculateMoveStep_fromA1Home(X_temp, Y_temp, Z_temp);
			
			// Set the motor Direction Command
			for(int i=0;i<3;i++) {
				if(MoveStep[i]>=0){
					MoveDir[i] = true;
					MoveStepSend[i] = MoveStep[i];
				}
				else{
					MoveDir[i] = false;
					MoveStepSend[i] = (-1)*MoveStep[i];
				}
			}
			
			return Motor_setMotorMoveProcess(MoveStepSend, MoveDir);
		});
	}
	
	public Observable<ModuleResponse> Motor_setMoveStepFromCurPosition(ModuleRequest request) {
		return Observable.defer(() -> {	
			int MoveLocation_X 	= ((RBMotorMoveStepReq)request).getMoveLocationX();
			int MoveLocation_Y 	= ((RBMotorMoveStepReq)request).getMoveLocationY();
			int MoveLocation_Z 	= ((RBMotorMoveStepReq)request).getMoveLocationZ();
			int[] CheckMoveStep	= new int[3];
			int[] MoveStep 	   	= new int[3];
			boolean[] MoveDir	= new boolean[3];
			
			logger.debug("Motor_setMoveStepFromCurPosition({},{},{})", MoveLocation_X, MoveLocation_Y, MoveLocation_Z);
			
			CheckMoveStep = Bmb_Device.checkMoveStepOverRange(MoveLocation_X, MoveLocation_Y, MoveLocation_Z);
			
			if(CheckMoveStep[0]>=0) {
				MoveDir[0] 	= true;
				MoveStep[0] = CheckMoveStep[0];
			}
			else {
				MoveDir[0] 	= false;
				MoveStep[0] = (-1)*CheckMoveStep[0];
			}
			
			if(CheckMoveStep[1]>=0) {
				MoveDir[1] 	= true;
				MoveStep[1] = CheckMoveStep[1];
			}
			else {
				MoveDir[1] 	= false;
				MoveStep[1] = (-1)*CheckMoveStep[1];
			}
			
			if(CheckMoveStep[2]>=0) {
				MoveDir[2] 	= false;
				MoveStep[2] = CheckMoveStep[2];
			}
			else {
				MoveDir[2] 	= true;
				MoveStep[2] = (-1)*CheckMoveStep[2];
			}
			
			return Motor_setMotorMoveProcess(MoveStep, MoveDir);
		});
	}
	
	public Observable<ModuleResponse> Motor_setMoveUnitFromCurPosition(ModuleRequest request) {
		return Observable.defer(() -> {		
			float temp_X = ((RBMotorMoveUnitReq)request).getMoveLocationX();
			float temp_Y = ((RBMotorMoveUnitReq)request).getMoveLocationY();
			float temp_Z = ((RBMotorMoveUnitReq)request).getMoveLocationZ();
			int MoveLocation_X, MoveLocation_Y, MoveLocation_Z;
			int[] CheckMoveStep	= new int[3];
			int[] MoveStep 	   	= new int[3];
			boolean[] MoveDir	= new boolean[3];
			
			logger.debug("Motor_setMoveStepFromCurPosition({},{},{})", temp_X, temp_Y, temp_Z);
			
			if(temp_X!=Integer.MAX_VALUE)
				MoveLocation_X = (int) Math.round(temp_X/Bmb_Device.Unit2StepPara);
			else
				MoveLocation_X = Integer.MAX_VALUE;
			if(temp_Y!=Integer.MAX_VALUE)
				MoveLocation_Y = (int) Math.round(temp_Y/Bmb_Device.Unit2StepPara);
			else
				MoveLocation_Y = Integer.MAX_VALUE;
			if(temp_Z!=Integer.MAX_VALUE)
				MoveLocation_Z = (int) Math.round(temp_Z/Bmb_Device.Unit2StepPara);
			else
				MoveLocation_Z = Integer.MAX_VALUE;
			
			CheckMoveStep = Bmb_Device.checkMoveStepOverRange(MoveLocation_X, MoveLocation_Y, MoveLocation_Z);
			
			if(CheckMoveStep[0]>=0) {
				MoveDir[0] 	= true;
				MoveStep[0] = CheckMoveStep[0];
			}
			else {
				MoveDir[0] 	= false;
				MoveStep[0] = (-1)*CheckMoveStep[0];
			}
			
			if(CheckMoveStep[1]>=0) {
				MoveDir[1] 	= true;
				MoveStep[1] = CheckMoveStep[1];
			}
			else {
				MoveDir[1] 	= false;
				MoveStep[1] = (-1)*CheckMoveStep[1];
			}
			
			if(CheckMoveStep[2]>=0) {
				MoveDir[2] 	= false;
				MoveStep[2] = CheckMoveStep[2];
			}
			else {
				MoveDir[2] 	= true;
				MoveStep[2] = (-1)*CheckMoveStep[2];
			}
			
			return Motor_setMotorMoveProcess(MoveStep, MoveDir);
		});
	}
	
	public Observable<ModuleResponse> Motor_getMaxStep(ModuleRequest request) {
		
		logger.debug("Motor_getMaxStep");
		
		ReadMotorMaximumStepRequest cmd_maxstepread = new ReadMotorMaximumStepRequest();
		
		return dispatcher.rxSend(cmd_maxstepread)
				.map(ret -> {
					if (ret instanceof ReadMotorMaximumStepResponse ) {
						RBMotorStepInfoResp resp = new RBMotorStepInfoResp();
						ReadMotorMaximumStepResponse posresp = (ReadMotorMaximumStepResponse)ret;
						
						resp.putValue(RBMotorStepInfoResp.Type.MotorMaxStep_X, posresp.getMotorMaximumStepX());
						resp.putValue(RBMotorStepInfoResp.Type.MotorMaxStep_Y, posresp.getMotorMaximumStepY());
						resp.putValue(RBMotorStepInfoResp.Type.MotorMaxStep_Z, posresp.getMotorMaximumStepZ());
						
						return resp;
					} else {
						throw Exceptions.propagate(new RBSystemException("unknown response("+ret.toString()+")"));
					}
				});
	}
	
	public Observable<ModuleResponse> Motor_getCurPosition(ModuleRequest request) {

		RBMotorStepInfoResp resp = new RBMotorStepInfoResp();
		int[] location_array = new int[3];
		
		location_array = Bmb_Device.getMotorLocation_fromHome();
		
		logger.debug("Motor_getCurPosition({},{},{})",location_array[0],location_array[1],location_array[2]);
		
		resp.putValue(RBMotorStepInfoResp.Type.CurPos_X_fromHome, location_array[0]);
		resp.putValue(RBMotorStepInfoResp.Type.CurPos_Y_fromHome, location_array[1]);
		resp.putValue(RBMotorStepInfoResp.Type.CurPos_Z_fromHome, location_array[2]);
		
		return Observable.just(resp);
	}
	
	public Observable<ModuleResponse> Motor_getSensorStatus(ModuleRequest request) {

		logger.trace("Motor_getSensorStatus");
		
		return dispatcher.rxSend(new PositionSensorStatusRequest())
			.map(cmd -> {
				if (cmd instanceof PositionSensorStatusResponse) {
					RBMotorSensorStatusResp resp = new RBMotorSensorStatusResp();
					PositionSensorStatusResponse posresp = (PositionSensorStatusResponse)cmd;
					
					resp.putValue(RBMotorSensorStatusResp.Type.HomeSensor_X, posresp.getxPosHomeSensor());
					resp.putValue(RBMotorSensorStatusResp.Type.HomeSensor_Y, posresp.getyPosHomeSensor());
					resp.putValue(RBMotorSensorStatusResp.Type.HomeSensor_Z, posresp.getzPosHomeSensor());
					resp.putValue(RBMotorSensorStatusResp.Type.HomeSensor_S, posresp.getsPosHomeSensor());
					resp.putValue(RBMotorSensorStatusResp.Type.HomeSensor_DC, posresp.getDCMotorHomeSensor());
					
					resp.putValue(RBMotorSensorStatusResp.Type.EndSensor_X, posresp.getxPosEndSensor());
					resp.putValue(RBMotorSensorStatusResp.Type.EndSensor_Y, posresp.getyPosEndSensor());
					resp.putValue(RBMotorSensorStatusResp.Type.EndSensor_Z, posresp.getzPosEndSensor());
					resp.putValue(RBMotorSensorStatusResp.Type.EndSensor_S, posresp.getsPosEndSensor());
					resp.putValue(RBMotorSensorStatusResp.Type.EndSensor_DC, posresp.getDCMotorEndSensor());
					
					return resp;
				} else {
					throw new RBSystemException("unknown response("+cmd.toString()+")");
				}
			});
	}
	
	//
 	public Observable<ModuleResponse> Motor_getStatus(ModuleRequest request) {
		logger.trace("Motor_getSataus");
		
		ReadMotorStatusRequest cmd = new ReadMotorStatusRequest();
		
		return dispatcher.rxSend(cmd)
			.cast(ReadMotorStatusResponse.class)
			.map(resp->new RBMotorStatusResp(resp.getMotorStatusX(),
					resp.getMotorStatusY(),
					resp.getMotorStatusZ(),
					resp.getMotorStatusS(),
					resp.getMotorStatusDC()));
	}
	
	public Observable<ModuleResponse> System_getErrStatus(ModuleRequest request) {
		logger.trace("System_getErrStataus");
		
		AutoCheckStatusRequest cmd = new AutoCheckStatusRequest();
		
		return dispatcher.rxSend(cmd)
				.cast(AutoCheckStatusResponse.class)
				.map(resp->new RBStatusCheckResp(resp.getFanCheckError(),
						resp.getShuttleError(),
						resp.getXaxiError(),
						resp.getYaxiError(),
						resp.getZaxiError(),
						resp.getFlashLedError(),
						resp.getFluorescenceLedError(),
						resp.getEepromError(),
						resp.getHeatSinkIsolationError(),
						resp.getFluorescenceLedIsolationError(),
						resp.getFluorescenceLedTemperatureError(),
						resp.getLightGuideError(),
						resp.getDCMotorError()));
	} 
	
	public Observable<ModuleResponse> Motor_StatusCheck(ModuleRequest request) {
		
		Observable<ModuleResponse> obMotorErrorCheck = 
				System_getErrStatus(null).flatMap(resp -> {
					if(((RBStatusCheckResp)resp).getXaxiError()==true)
						throw new RBSystemException("X-axi Motor Status Error");
					else if(((RBStatusCheckResp)resp).getYaxiError()==true)
						throw new RBSystemException("Y-axi Motor Status Error");
					else if(((RBStatusCheckResp)resp).getZaxiError()==true)
						throw new RBSystemException("Z-axi Motor Status Error");
					else
						return Observable.empty();
				});
		
		Observable<ModuleResponse> obMotorStatusCheck = 
				Motor_getStatus(null).flatMap(resp -> {
					if(((RBMotorStatusResp)resp).getMotorStatusX()==true)
						throw new RBSystemException("X-axi Motor is busy");
					else if(((RBMotorStatusResp)resp).getMotorStatusY()==true)
						throw new RBSystemException("Y-axi Motor is busy");
					else if(((RBMotorStatusResp)resp).getMotorStatusZ()==true)
						throw new RBSystemException("Z-axi Motor is busy");
					else
						return Observable.empty();
				});
		
		Observable<ModuleResponse> obExecutionCondCheck = checkExecutionCondition(); 

		return Observable.concat(obExecutionCondCheck, obMotorErrorCheck,obMotorStatusCheck).cast(ModuleResponse.class);
	}
	
	private Observable<ModuleResponse> Motor_ActionComplete(int[] moveStep) {
		
		// check motor moving to the target position
		Observable<Boolean> obChkMotorMoveDone = dispatcher.rxSend(new ReadMotorMovedStepRequest())
				.cast(ReadMotorMovedStepResponse.class)
				.map(resp -> {
					//System.out.println("### X"+resp.getMotorMovedStepX());
					//System.out.println("### Y"+resp.getMotorMovedStepY());
					//System.out.println("### Z"+resp.getMotorMovedStepZ());

					if (resp.getMotorMovedStepX()==moveStep[0] &&
						resp.getMotorMovedStepY()==moveStep[1] &&
						resp.getMotorMovedStepZ()==moveStep[2]) {
						
						return true;
					} else {
						return false;
					}
				});
		// check motor status is idle
		Observable<Boolean> obChkMotorIdle = Motor_getStatus(null)
				.cast(RBMotorStatusResp.class)
				.map(ret->{
					if (ret.getMotorStatusX()) return false;
					if (ret.getMotorStatusY()) return false;
					if (ret.getMotorStatusZ()) return false;
					//System.out.println("### motor idle");
					return true;
				});
		
		// combin the query conditons
		Observable<ModuleResponse> obQuery = obChkMotorMoveDone
				.flatMap(moveDone->{
					if (false == moveDone) {
						return Observable.just(new RBMotorMoveDoneResp(false));
					} else {
						return obChkMotorIdle.map(idleStatus->new RBMotorMoveDoneResp(idleStatus));
					}
				});
				
		Observable<ModuleResponse> obMotorErrorCheck = System_getErrStatus(null).flatMap(resp -> {
					if(((RBStatusCheckResp)resp).getXaxiError()==true)
						throw new RBSystemException("X-axi Motor Status Error");
					else if(((RBStatusCheckResp)resp).getYaxiError()==true)
						throw new RBSystemException("Y-axi Motor Status Error");
					else if(((RBStatusCheckResp)resp).getZaxiError()==true)
						throw new RBSystemException("Z-axi Motor Status Error");
					else
						return Observable.empty();
				});

		Observable<ModuleResponse> obExecutionCondCheck = checkExecutionCondition(); 

		return Observable.concat(obExecutionCondCheck, obMotorErrorCheck, obQuery);
	}
	
	public Observable<ModuleResponse> Motor_setMotorDir (boolean[] MotorDir,int[] MoveStep) {
		
		logger.debug("Motor_setMotorDir({},{},{})", MotorDir[0], MotorDir[1], MotorDir[2]);
		
		// Set the motor Direction Command
		WriteMotorMoveDirectionRequest cmd_MoveDir = new WriteMotorMoveDirectionRequest(Bmb_Device);
		if(MoveStep[0]!=0)
			cmd_MoveDir.setMotorMoveDirectionX(MotorDir[0]?1:0);
		else
			cmd_MoveDir.setMotorMoveDirectionX(-1);
		if(MoveStep[1]!=0)
			cmd_MoveDir.setMotorMoveDirectionY(MotorDir[1]?1:0);
		else
			cmd_MoveDir.setMotorMoveDirectionY(-1);
		if(MoveStep[2]!=0)
			cmd_MoveDir.setMotorMoveDirectionZ(MotorDir[2]?1:0);
		else
			cmd_MoveDir.setMotorMoveDirectionZ(-1);
		
		return dispatcher.rxSend(cmd_MoveDir)
				.flatMap(ret -> {
					if (ret instanceof WriteMotorMoveDirectionResponse ) {
						return Observable.empty();
					} else {
						throw new RBSystemException("unknown response");
					}
				});
	}

	private Observable<ModuleResponse> Motor_setMotorMoveStep (int[] MoveStep) { 
		
		logger.debug("Motor_setMotorMoveStep({},{},{})", MoveStep[0], MoveStep[1], MoveStep[2]);
		
		//System.out.println(MoveStep[0]+","+MoveStep[1]+","+MoveStep[2]);
		
		WriteMotorMoveToLocationRequest cmd_MoveStep = new WriteMotorMoveToLocationRequest();
		cmd_MoveStep.setMotorMoveLocationX(MoveStep[0]);
		cmd_MoveStep.setMotorMoveLocationY(MoveStep[1]);
		cmd_MoveStep.setMotorMoveLocationZ(MoveStep[2]);

		int interval = 10;
		
		if (MoveStep[0]>10000 ||  MoveStep[1]>10000 ||  MoveStep[2]>10000) {
			interval = 100;
		}
		
		Observable<ModuleResponse> obQuery = 
				Observable.interval(interval, TimeUnit.MILLISECONDS)
					.flatMap(ti -> Motor_ActionComplete(MoveStep),1)
					.filter(resp -> (((RBMotorMoveDoneResp)resp).getMotorMoveDone()==true))
					.take(1)
					.doOnNext((i)-> {						
						logger.debug("Motor_setMotorMoveStep done");
						// update motor location
						Bmb_Device.setMotorMovedStep(MoveStep[0],MoveStep[1],MoveStep[2]);
					})
					.timeout(60, TimeUnit.SECONDS);

		return dispatcher.rxSend(cmd_MoveStep)
			.flatMap(cmd -> {
				if (cmd instanceof WriteMotorMoveToLocationResponse) {
					return obQuery;
				} else 
					throw new RBSystemException("unknown response("+cmd.toString()+")");
				}
			);
	}
	
	public Observable<ModuleResponse> Motor_setMotorMoveProcess (int[] MoveStep, boolean[] MoveDir) { 
		
		logger.debug("Motor_setMotorMoveProcess({},{})", MoveStep, MoveDir);
	
		// Design the Observable				
		Observable<ModuleResponse> obMotorStatusCheck = Motor_StatusCheck(null);
				
		Observable<ModuleResponse> obMotorDirSet = Motor_setMotorDir(MoveDir,MoveStep);
				
		Observable<ModuleResponse> obMotorMoveStep = Motor_setMotorMoveStep(MoveStep);

		return Observable.concat(obMotorStatusCheck, obMotorDirSet, obMotorMoveStep).cast(ModuleResponse.class);
	}
	
	/**
	 * Check the execution condition
	 *  
	 * @return Observable.empty to normal; Observable.error to abnormal
	 */
	public Observable<ModuleResponse> checkExecutionCondition() {
		Observable<Command> obChkService = dispatcher.rxSend(new ReadServiceModeStatusRequest());
		Observable<Command> obChkLidState = dispatcher.rxSend(new PositionSensorStatusRequest());
				
		return obChkService  
			.flatMap(resp->{  //check service_mode     
				boolean serviceMode = ((ReadServiceModeStatusResponse)resp).getServiceModeEnableFlag();
				if (serviceMode) return Observable.empty(); //if service_mode is true, ignore the following check
				else return obChkLidState; 
			})
			.flatMap(resp->{ // service_mode is false, check lid status
				boolean lidState = ((PositionSensorStatusResponse)resp).getLidStatus();
				if (lidState) throw new RBSystemException(RBErrorType.LID_OPENED_EXCEPTION,"Lid is opened illegally");
				else return Observable.empty();
			});	
		
	}
	
	public Observable<ModuleResponse> Motor_getUnit(ModuleRequest request) {
		RBMotorGetUnitResp resp = new RBMotorGetUnitResp();
		resp.setUm_per_step((float)PlexbioP1000BmbDeviceParameter.Unit2StepPara);
		return Observable.just(resp);		
	}
	
}
