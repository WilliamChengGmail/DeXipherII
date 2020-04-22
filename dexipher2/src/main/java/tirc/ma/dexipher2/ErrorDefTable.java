package tirc.ma.dexipher2;

import java.awt.geom.IllegalPathStateException;
import java.text.MessageFormat;
import java.util.HashMap;

import org.springframework.dao.DuplicateKeyException;

import io.reactivex.Observable;
import tirc.ma.dexipher2.ErrorDef.ErrorType;
import tirc.ma.dexipher2.tools.ScriptCheckException;
import tirc.ma.dexipher_model.DexipherModelException;
import tirc.ma.modules.reader.bmb.intf.RBSystemException;
import tirc.ma.modules.reader.bmb.intf.RBSystemException.RBErrorType;
import tirc.ma.modules.reader.camera.intf.RCCameraException;
import tirc.ma.modules.reader.camera.intf.RCCameraException.Reason;
import tirc.ma.reader.ReaderException;
import tirc.ma.reader.ReaderException.ReasonType;

public class ErrorDefTable {

	private static String GENERAL_ERROR = "GENERAL_ERROR";		
	private static HashMap<String, ErrorDef> map = new HashMap<>();
	
	private static void add(ErrorDef error) {
		map.put(error.getName(), error);
	}
	
	static
	{
		add(new ErrorDef(GENERAL_ERROR, 99000, "error({0}), {1}", "error.general", ErrorType.Unknown));
		
		//======================================
		//
		// DeXipher-Model Error
		//
		//======================================
		add(new ErrorDef(SecurityException.class.getName(), 70001, 
				"data error({0}), access denied, {1}", "error.model.security"));
		
		add(new ErrorDef(IllegalStateException.class.getName(),70002, 
				"data error({0}), illegal state, {1}", "error.model.illegal_state"));
		
		add(new ErrorDef(IllegalArgumentException.class.getName(), 70003,
				"data error({0}), illegal argument, {1}", "error.model.illegal_argument"));

		add(new ErrorDef(IllegalPathStateException.class.getName(), 70004,
				"data error({0}), illegal path, {1}", "error.model.illegal_path"));
		
		add(new ErrorDef(UnsupportedOperationException.class.getName(), 70005,
				"data error({0}), unsupprted operation, {1}", "error.model.unsupported_operation"));

		add(new ErrorDef(NoSuchMethodException.class.getName(), 70006,
				"data error({0}), no such method, {1}", "error.model.no_such_method"));
		
		add(new ErrorDef(DuplicateKeyException.class.getName(), 70007,
				"data error({0}), duplicate data, {1}", "error.model.duplicate_data"));
				
		add(new ErrorDef(DexipherModelException.class.getName(), 
				DexipherModelException.Reason.USER_EXISTED.name(), 
				70009,
				"data error({0}), user already existed(account:{1})",
				"error.model.user_existed"));

		add(new ErrorDef(DexipherModelException.class.getName(), 
				DexipherModelException.Reason.EXCEED_ENABLE_LIMIT.name(),
				70010,
				"data error({0}), the number of enabled users exceeds the limit({1})",
				"error.model.user_num_limit"));

		add(new ErrorDef(DexipherModelException.class.getName(), 
				DexipherModelException.Reason.SELF_DELETE_ERROR.name(),
				70011,
				"data error({0}), a user cannot delete his own account({1})",
				"error.model.user_self_delete"));

		add(new ErrorDef(DexipherModelException.class.getName(), 
				DexipherModelException.Reason.PATH_NOT_FOUND.name(),
				70012,
				"data error({0}), path not found({1})",
				"error.model.path_not_found"));

		add(new ErrorDef(DexipherModelException.class.getName(), 
				DexipherModelException.Reason.IMAGE_PATH_ERROR.name(),
				70013,
				"data error({0}), image path error",
				"error.model.image_path_error"));

		add(new ErrorDef(DexipherModelException.class.getName(), 
				DexipherModelException.Reason.FILE_NOT_FOUND.name(),
				70014,
				"data error({0}), file not found({1})",
				"error.model.file_not_found"));

		add(new ErrorDef(DexipherModelException.class.getName(), 
				DexipherModelException.Reason.CREATE_ASSAY_ERROR.name(),
				70015,
				"data error({0}), failed to create an assay({1})",
				"error.model.create_assay_error"));

		add(new ErrorDef(DexipherModelException.class.getName(), 
				DexipherModelException.Reason.EXPORT_ASSAY_ERROR.name(),
				70016,
				"data error({0}), failed to export an assay({1})",
				"error.model.export_assay_error"));

		add(new ErrorDef(DexipherModelException.class.getName(), 
				DexipherModelException.Reason.SUBMIT_KIT_ERROR.name(),
				70017,
				"data error({0}), failed to submit an assay({1})",
				"error.model.submit_kit_error"));

		add(new ErrorDef(DexipherModelException.class.getName(), 
				DexipherModelException.Reason.CREATE_KIT_ERROR.name(),
				70018,
				"data error({0}), failed to create kit assays({1})",
				"error.model.create_kit_error"));

		add(new ErrorDef(DexipherModelException.class.getName(), 
				DexipherModelException.Reason.SESSION_ERROR.name(),
				70019,
				"data error({0}), invalid session({1})",
				"error.model.session_error"));

		add(new ErrorDef(DexipherModelException.class.getName(), 
				DexipherModelException.Reason.PERMISSION_ERROR.name(),
				70020,
				"data error({0}), permission error({1})",
				"error.model.permission_error"));

		add(new ErrorDef(DexipherModelException.class.getName(), 
				DexipherModelException.Reason.KITENC_NOT_FOUND.name(),
				70021,
				"data error({0}), kit enc not found({1})",
				"error.model.kitenc_not_found"));

		add(new ErrorDef(DexipherModelException.class.getName(), 
				DexipherModelException.Reason.PROTOCOL_NOT_FOUND.name(),
				70022,
				"data error({0}), protocol not found({1})",
				"error.model.protocol_not_found"));

		add(new ErrorDef(DexipherModelException.class.getName(), 
				DexipherModelException.Reason.PROTOCOL_FORMAT_ERROR.name(),
				70023,
				"data error({0}), protocol format error({1})",
				"error.model.protocol_format_error"));

		add(new ErrorDef(DexipherModelException.class.getName(), 
				DexipherModelException.Reason.PROTOCOL_APPLIED_ERROR.name(),
				70024,
				"data error({0}), failed to apply a protocol",
				"error.model.protocol_applied_error"));

		add(new ErrorDef(DexipherModelException.class.getName(), 
				DexipherModelException.Reason.PANEL_NOT_FOUND.name(),
				70025,
				"data error({0}), panel not found({1})",
				"error.model.panel_not_found"));

		add(new ErrorDef(DexipherModelException.class.getName(), 
				DexipherModelException.Reason.PANEL_FORMAT_ERROR.name(),
				70026,
				"data error({0}), panel format found({1})",
				"error.model.panel_format_error"));

		add(new ErrorDef(DexipherModelException.class.getName(), 
				DexipherModelException.Reason.PANEL_APPLIED_ERROR.name(),
				70027,
				"data error({0}), failed to apply a panel",
				"error.model.panel_applied_error"));

		add(new ErrorDef(DexipherModelException.class.getName(), 
				DexipherModelException.Reason.UPDATE_SAMPLE_ERROR.name(),
				70028,
				"data error({0}), failed to update a sample({1})",
				"error.model.update_sample_error"));

		add(new ErrorDef(DexipherModelException.class.getName(), 
				DexipherModelException.Reason.UPDATE_WELL_ERROR.name(),
				70029,
				"data error({0}), failed to update a well({1})",
				"error.model.update_well_error"));

		add(new ErrorDef(DexipherModelException.class.getName(), 
				DexipherModelException.Reason.WELL_NOT_FOUND.name(),
				70030,
				"data error({0}), well not found(raw assay id:{1}, well index:{2})",
				"error.model.well_not_found"));

		add(new ErrorDef(DexipherModelException.class.getName(), 
				DexipherModelException.Reason.DUPLICATE_ERROR.name(),
				70031,
				"data error({0}), the object already existed",
				"error.model.duplicat_object"));

		add(new ErrorDef(DexipherModelException.class.getName(), 
				DexipherModelException.Reason.DATABASE_ERROR.name(),
				70032,
				"data error({0}), database error({1}, {2})",
				"error.model.database"));

		add(new ErrorDef(DexipherModelException.class.getName(), 
				DexipherModelException.Reason.CONNECTION_ERROR.name(),
				70033,
				"data error({0}), server connection error",
				"error.model.server_connection"));

		add(new ErrorDef(DexipherModelException.class.getName(), 
				DexipherModelException.Reason.ASSAY_NOT_FOUND.name(),
				70034,
				"data error({0}), assay not found({1})",
				"error.model.assay_not_found"));

		
		add(new ErrorDef(DexipherModelException.class.getName(), 
				DexipherModelException.Reason.RAW_ASSAY_NOT_FOUND.name(),
				70035,
				"data error({0}), raw assay not found({1})",
				"error.model.raw_assay_not_found"));

		add(new ErrorDef(DexipherModelException.class.getName(), 
				DexipherModelException.Reason.SERVER_ERROR.name(),
				70036,
				"data error({0}), server error(status:{1}, error:{2}, message:{3})",
				"error.model.server_error"));
		
		add(new ErrorDef(DexipherModelException.class.getName(), 
				DexipherModelException.Reason.SPECIMEN_ID_EMPTY.name(),
				70037,
				"data error({0}), specimen id is empty",
				"error.model.specimen_id_empty"));
		
		add(new ErrorDef(DexipherModelException.class.getName(), 
				DexipherModelException.Reason.DELETE_ASSAY_ERROR.name(),
				70038,
				"data error({0}), failed to delete an assay({1})",
				"error.model.delete_assay_error"));

		//#609 - PROTOCOL文件鎖定機制，不允同時編輯同一份PROTOCOL文件
		add(new ErrorDef(DexipherModelException.class.getName(), 
				DexipherModelException.Reason.LOCK_ERROR.name(),
				70039,
				"data error({0}), the resource is locked by another user",
				"error.model.lock_error"));
		 
		//======================================
		//
		// DeXipher Error
		//
		//======================================
		add(new ErrorDef(DeXipherException.class.getName(),DeXipherException.Reason.CALIB_KIT_NOT_FOUND.name(), 50001,
				"operation error({0}), calibration kit not found(model:{1}, lot1:{2}, lot2:{3})","error.app.calib_kit_not_found"));

		add(new ErrorDef(DeXipherException.class.getName(),DeXipherException.Reason.CALIB_KIT_EXPIRED.name(), 50002,
				"operation error({0}), calibration kit is expired(kit id:{1}, lot num:{2})","error.app.calib_kit_expired"));

		add(new ErrorDef(DeXipherException.class.getName(),DeXipherException.Reason.READER_MISMATCH.name(), 50003,
				"operation error({0}), assay should not be executed on two different readers","error.app.reader_mismatch"));

		add(new ErrorDef(DeXipherException.class.getName(),DeXipherException.Reason.CALIB_PARAM_MISMATCH.name(), 50004,
				"operation error({0}), calibration parameter could be changed since the last experiment","error.app.calib_param_mismatch"));

		add(new ErrorDef(DeXipherException.class.getName(),DeXipherException.Reason.READER_HARDWARE_ERROR.name(), 50005,
				"hardware error({0}), hardware error detected({1})","error.app.hw_error_detected", ErrorType.Hardware));

		add(new ErrorDef(DeXipherException.class.getName(),DeXipherException.Reason.KITENC_NOT_FOUND.name(), 50006,
				"operation error({0}), kit enc not found(id:{1})","error.app.kitenc_not_found"));

		add(new ErrorDef(DeXipherException.class.getName(),DeXipherException.Reason.KITAPP_NOT_FOUND.name(), 50007,
				"operation error({0}), kit app not found(name:{1}, version:{2})","error.app.kitapp_not_found"));

		add(new ErrorDef(DeXipherException.class.getName(),DeXipherException.Reason.WELL_CALIB_OFFSET_OUT_OF_RANGE.name(), 50008,
				"operation error({0}), calibration offset out of range ","error.app.well_calib_offset_out_of_range"));
		
		add(new ErrorDef(DeXipherException.class.getName(), DeXipherException.Reason.CALIB_CV_INCORRECT.name(), 50009, 
				"operation error({0}), CV of all targets should be <= 5%", "error.reader.calib.cv_incorrect"));
		
		add(new ErrorDef(DeXipherException.class.getName(), DeXipherException.Reason.USER_CANCEL.name(), 50010, 
				"operation abort({0}), user cancelled the operation", "error.reader.user_cancel"));

		//#569 - 定性公式錯誤訊息加強
		add(new ErrorDef(ScriptCheckException.class.getName(), ScriptCheckException.Reason.UNKNOWN.name(), 50011, 
				"formula error({0}), error:{1}", "error.formula.unknown"));

		add(new ErrorDef(ScriptCheckException.class.getName(), ScriptCheckException.Reason.VAR_NOT_DEFINED.name(), 50012, 
				"formula error({0}), variable({1}) not defined", "error.formula.var_not_defined"));
		
		add(new ErrorDef(ScriptCheckException.class.getName(), ScriptCheckException.Reason.SYNTAX_ERROR.name(), 50013, 
				"formula error({0}), syntax error at column number {1}.{2}", "error.formula.syntax_error"));
		
		 //#597 - CR20200206 - 修改定性畫面，NC/PC必需配對
		add(new ErrorDef(DeXipherException.class.getName(), DeXipherException.Reason.PCNC_NOT_MATCH.name(), 50014, 
				"operation error({0}), PC/NC not matched", "error.app.pcnc_not_matched"));

		//#598 - CR20200206 - CreatePanel Blank數目檢查
		add(new ErrorDef(DeXipherException.class.getName(), DeXipherException.Reason.BLANK_COUNT_ERROR.name(), 50015, 
				"operation error({0}), incorrect blank count", "error.app.blank_count_error"));

		
		//======================================
		//
		// Reader Operation Error
		//
		//======================================
		add(new ErrorDef(ReaderException.class.getName(), ReaderException.ReasonType.USER_CANCEL.name(), 30001, 
				"operation abort({0}), user cancelled the operation", "error.reader.user_cancel"));

		add(new ErrorDef(ReaderException.class.getName(), ReaderException.ReasonType.CALIB_DEF_DATA_NOT_FOUND.name(), 32001, 
				"calibration error({0}), calibration definition not found", "error.reader.calib.def_data_not_found"));

		add(new ErrorDef(ReaderException.class.getName(), ReaderException.ReasonType.CALIB_DEF_DATA_NOT_ENOUGH.name(), 32002, 
				"calibration error({0}), insufficent control points definition in calibration kit", "error.reader.calib.def_data_not_enough"));

		add(new ErrorDef(ReaderException.class.getName(), ReaderException.ReasonType.CALIB_INVALID_REPEAT_NUMBER.name(), 32003, 
				"calibration error({0}), invalid repeat number(repeat between 1 to 12)", "error.reader.calib.invalid_repeat_number"));

		add(new ErrorDef(ReaderException.class.getName(), ReaderException.ReasonType.CALIB_RESULT_NUM_MISMATCHED.name(), 32004, 
				"calibration error({0}), number of calibration points mismatched", "error.reader.calib.result_num_mismatched"));

		add(new ErrorDef(ReaderException.class.getName(), ReaderException.ReasonType.CALIB_RESULT_OUT_OF_RANGE.name(), 32005, 
				"calibration error({0}), result out of range", "error.reader.calib.result_out_of_range"));

		add(new ErrorDef(ReaderException.class.getName(), ReaderException.ReasonType.CALIB_SLOPE_INCORRECT.name(), 32006, 
				"calibration error({0}), slope out of range", "error.reader.calib.slope_incorrect"));

		add(new ErrorDef(ReaderException.class.getName(), ReaderException.ReasonType.CALIB_CV_INCORRECT.name(), 320007, 
				"calibration error({0}), CV of all targets should be <= 5%", "error.reader.calib.cv_incorrect"));
		
		//======================================
		//
		// BMB Module Error
		//
		//======================================
		add(new ErrorDef(RBSystemException.class.getName(),RBSystemException.RBErrorType.UNKNOWN_ERROR.name(), 11000, 
				"system error({0}), {1}", "error.bmb.error", ErrorType.Hardware));
		
		add(new ErrorDef(RBSystemException.class.getName(),RBSystemException.RBErrorType.LID_OPENED_EXCEPTION.name(), 11001,
				"operation error({0}), lid should not be opened during the operation", "error.bmb.lid_open", ErrorType.Hardware));
		
		add(new ErrorDef(RBSystemException.class.getName(),RBSystemException.RBErrorType.DEVICE_NOT_CONNECTED.name(), 11002,
				"system error({0}), device not connected", "error.bmb.device_not_connected", ErrorType.Hardware));
		
		add(new ErrorDef(RBSystemException.class.getName(),RBSystemException.RBErrorType.EXECUTE_CMD_FAILED.name(), 11003, 
				"system error({0}), command not executed, {1}", "error.bmb.cmd_failed", ErrorType.Hardware));
		
		add(new ErrorDef(RBSystemException.class.getName(),RBSystemException.RBErrorType.EXECUTE_CMD_TIMEOUT.name(), 11004, 
				"system error({0}), command timeout, {1}", "error.bmb.cmd_timeout", ErrorType.Hardware));
		
		add(new ErrorDef(RBSystemException.class.getName(),RBSystemException.RBErrorType.INCORRECT_RESPONSE.name(), 11005,
				"system error({0), incorrect response, {1}", "error.bmd.incorrect_response", ErrorType.Hardware));
		
		//======================================
		//
		// Camera Module Error
		//
		//======================================
		add(new ErrorDef(RCCameraException.class.getName(),RCCameraException.Reason.CAMERA_ERROR.name(), 12000,
				"camera error({0}, {1})", "error.camera.error", ErrorType.Hardware));

		add(new ErrorDef(RCCameraException.class.getName(),RCCameraException.Reason.CAMERA_TIMEOUT_EXCEPTION.name(), 12001,
				"camera error({0}, {1}), camera timeout", "error.camera.timeout", ErrorType.Hardware));

		add(new ErrorDef(RCCameraException.class.getName(),RCCameraException.Reason.CAMERA_INIT_FAIL.name(), 12002,
				"camera error({0}, {1}), failed to initialize", "error.camera.init_fail", ErrorType.Hardware));

		add(new ErrorDef(RCCameraException.class.getName(),RCCameraException.Reason.CAMERA_CAPTURE_FAIL.name(), 12003,
				"camera error({0}, {1}), failed to capture", "error.camera.capture_fail", ErrorType.Hardware));

		add(new ErrorDef(RCCameraException.class.getName(),RCCameraException.Reason.CAMERA_BAD_PARAMETER.name(), 12004,
				"camera error({0}, {1}), incorrect parameters", "error.camera.bad_param", ErrorType.Hardware));

		add(new ErrorDef(RCCameraException.class.getName(),RCCameraException.Reason.CAMERA_OFF_LINE.name(), 12005,
				"camera error({0}, {1}), offline", "error.camera.offline", ErrorType.Hardware));

		add(new ErrorDef(RCCameraException.class.getName(),RCCameraException.Reason.CAMERA_COMM_INIT_FAIL.name(), 12006,
				"camera error({0}, {1}), failed to initialize the communication", "error.camera.comm_init_fail", ErrorType.Hardware));

		add(new ErrorDef(RCCameraException.class.getName(),RCCameraException.Reason.CAMERA_COMM_FAIL.name(), 12007,
				"camera error({0}, {1}), failed to communicate", "error.camera.comm_fail", ErrorType.Hardware));

		add(new ErrorDef(RCCameraException.class.getName(),RCCameraException.Reason.AUTOFOCUS_ERROR.name(), 12008,
				"camera error({0}), autofocus failed({1})", "error.camera.autofocus_fail"));

		add(new ErrorDef(RCCameraException.class.getName(),RCCameraException.Reason.BEAD_DET_RECOG_ERROR.name(), 12009,
				"camera error({0}), bead recognition({1}) failed", "error.camera.bead_recog_fail"));

		add(new ErrorDef(RCCameraException.class.getName(),RCCameraException.Reason.WELL_CENTER_DET_ERROR.name(), 12010,
				"camera error({0}), well center detection failed({1})", "error.camera.well_center_det_fail"));

	}
	
	//message including error code
	private static ErrorMessage getMessageWithErrorCode(String err_name, String ...params) {
		ErrorDef def = map.get(err_name);
		
		if (null==def) return null;
		
		ErrorMessage msg = new ErrorMessage(def);
		
		String[] newParams = new String[params.length+1];
		System.arraycopy(params, 0, newParams, 1, params.length);
		newParams[0] = String.valueOf(def.getCode());
		
		
		String defaultMsg = MessageFormat.format(def.getMessage(), (Object[])newParams);
		msg.setDefaultMessage(defaultMsg);
		
		try {
			msg.setLocalizedMessage( I18N.get(def.getLocalizedMessageKey(), (Object[])newParams) );
		} catch (Exception nokeyEx) {
			msg.setLocalizedMessage(defaultMsg);
		}
		return msg;
	}
	
	public static ErrorMessage getMessage(Throwable ex) {
		
		ErrorMessage msg = null;
		
		if (ex instanceof ReaderException) 	msg = getMessage((ReaderException)ex);
		else if (ex instanceof RBSystemException) 	msg = getMessage((RBSystemException)ex);
		else if (ex instanceof RCCameraException)   msg = getMessage((RCCameraException)ex);
		else if (ex instanceof DeXipherException)   msg = getMessage((DeXipherException)ex);
		else if (ex instanceof DexipherModelException) msg = getMessage((DexipherModelException)ex);
		//#569 - 定性公式錯誤訊息加強
		else if (ex instanceof ScriptCheckException) msg = getMessage((ScriptCheckException)ex); 
		else msg = getMessageWithErrorCode (ex.getClass().getName(), ex.getMessage());
		
		if (null==msg) {
			msg = getMessageWithErrorCode(GENERAL_ERROR, ex.getMessage());
		}
		
		return msg;
	}

	private static ErrorMessage getMessage(DexipherModelException ex) {
		String err_name = ErrorDef.combineName( ex.getClass().getName(), ex.getReason().name());
		return getMessageWithErrorCode(err_name, ex.getParams());
	}

	private static ErrorMessage getMessage(DeXipherException ex) {
		String err_name = ErrorDef.combineName( ex.getClass().getName(), ex.getReason().name());
		return getMessageWithErrorCode(err_name, ex.getParams());
	}
	
	private static ErrorMessage getMessage(RCCameraException ex) {
		String err_name = ErrorDef.combineName( ex.getClass().getName(), ex.getReason().name());
		return getMessageWithErrorCode(err_name, String.valueOf(ex.getCode()));
	}
	
	private static ErrorMessage getMessage(RBSystemException ex) {
		String err_name = ErrorDef.combineName( ex.getClass().getName(), ex.getType().name());
		return getMessageWithErrorCode(err_name, ex.getMessage());		
	}
	//#569 - 定性公式錯誤訊息加強
	private static ErrorMessage getMessage(ScriptCheckException ex) {
		String err_name = ErrorDef.combineName( ex.getClass().getName(), ex.getReason().name());
		switch(ex.getReason()) {
		case SYNTAX_ERROR:
			return getMessageWithErrorCode(err_name, String.valueOf(ex.getCol()), ex.getMessage());
		case VAR_NOT_DEFINED:
			return getMessageWithErrorCode(err_name, ex.getVarName());
		case UNKNOWN:
			return getMessageWithErrorCode(err_name, ex.getMessage());
		}
		return null;
	}
	
	private static ErrorMessage getMessage(ReaderException ex) {	
		String err_name = ErrorDef.combineName( ex.getClass().getName(), ex.getReason().name());
		return getMessageWithErrorCode(err_name);
	}
	
	public static HashMap<String, ErrorDef> getErrorTable() {
		return map;
	}


	public static void main(String[] argc) {
		Exception secExcep = new SecurityException("SecurityException");
		ErrorMessage msg = ErrorDefTable.getMessage(secExcep);
		System.out.println(msg.getDefaultMessage());
		System.out.println(msg.getLocalizedMessage());
		System.out.println(msg.getDef().getCode());
		
		
		ReaderException readerExcep = new ReaderException(ReasonType.USER_CANCEL);
		msg = ErrorDefTable.getMessage(readerExcep);
		System.out.println(msg.getDefaultMessage());;
		
		RCCameraException cameraExcep = new RCCameraException("camera error");
		cameraExcep.setReason(Reason.CAMERA_COMM_INIT_FAIL);
		cameraExcep.setCode(9999);
		msg = ErrorDefTable.getMessage(cameraExcep);
		System.out.println(msg.getDefaultMessage());;
		

		RBSystemException systemExcep = new RBSystemException("bmb error");
		systemExcep.setType(RBErrorType.LID_OPENED_EXCEPTION);
		msg = ErrorDefTable.getMessage(systemExcep);
		System.out.println(msg.getDefaultMessage());

		systemExcep = new RBSystemException("bmb error");
		systemExcep.setType(RBErrorType.EXECUTE_CMD_FAILED);
		msg = ErrorDefTable.getMessage(systemExcep);
		System.out.println(msg.getDefaultMessage());

		DeXipherException dexipherExcep = new DeXipherException(DeXipherException.Reason.CALIB_KIT_NOT_FOUND,"22","223","5555");
		msg = ErrorDefTable.getMessage(dexipherExcep);
		System.out.println(msg.getDefaultMessage());
		
		dexipherExcep = new DeXipherException(DeXipherException.Reason.CALIB_KIT_EXPIRED,"v1.5","9001200");
		msg = ErrorDefTable.getMessage(dexipherExcep);
		System.out.println(msg.getDefaultMessage());
		
		IllegalStateException excep1 = new IllegalStateException("testte");
		msg = ErrorDefTable.getMessage(excep1);
		System.out.println(msg.getDefaultMessage());
		
		
		Observable.just(1)
		/*
		.doOnNext(n->{
			throw new Exception("WOW");	
		})
		*/
		.flatMap(n->Observable.just(1)
				.doOnNext(n1->{
					throw new Exception("inner wow");
				})
				.doOnError(e->System.out.println("catch error0000:"+e.getMessage()))
				.onErrorResumeNext(Observable.empty())
				)
				
		
		.doOnError(e->System.out.println("catch error1111:"+e.getMessage()))
		.doOnError(e->System.out.println("catch error2222:"+e.getMessage()))
		.subscribe();
	}

	

	

}
