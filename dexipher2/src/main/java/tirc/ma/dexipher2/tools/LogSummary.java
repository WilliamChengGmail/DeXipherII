package tirc.ma.dexipher2.tools;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import io.reactivex.Observable;
import io.reactivex.disposables.Disposable;
import io.reactivex.rxjavafx.observables.JavaFxObservable;
import io.reactivex.schedulers.Schedulers;
import tirc.ma.dexipher2.ServerManager;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher2.views.report.AssayHistoryRecord;
import tirc.ma.dexipher_config.DeXipherSettings;
import tirc.ma.dexipher_model.Assay;
import tirc.ma.dexipher_model.Calibration;
import tirc.ma.dexipher_model.CalibrationEnc;
import tirc.ma.dexipher_model.EAction;
import tirc.ma.dexipher_model.ELogType;
import tirc.ma.dexipher_model.ESourceType;
import tirc.ma.dexipher_model.Log;
import tirc.ma.dexipher_model.User;
import tirc.ma.modules.reader.bmb.intf.RBGetInformationDone.RBInfoGetType;
import tirc.ma.reader.ReaderManager;
import tirc.ma.service.model.PreLicense;

public class LogSummary {
	
	private ServerManager server = UICoordinator.getInstance().getServerManager();
	private ReaderManager reader = UICoordinator.getInstance().getReaderManager();
	
	private String dexipherSN = "";
	private String readerSN = "";
	private DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
	
	public LogSummary() {
		
		//
		dexipherSN = DeXipherSettings.getInstance().getDexipher_client_sn();
		System.out.println("Software SN : " + dexipherSN);
		
		//
		JavaFxObservable.valuesOf(reader.informationProperty())
		.filter(info->(null!=info))
		.observeOn(Schedulers.io())
		.subscribe(info->{				
			String sn  = "";	
			sn = info.getInfo(RBInfoGetType.SERIAL_NUMBER);
			readerSN = sn.trim();
			System.out.println("Reader SN : " + readerSN);
		});
	}
	
	//
	private void createLog(ELogType logtype, String pkgName, String clsName, EAction logaction, String sourceId, String detial) {
		Observable.just(1)
		.subscribeOn(Schedulers.io()) 
		.doOnNext(n->{
			Log log = new Log();
			log.setId(UUID.randomUUID().toString());
			log.setDexipherSn(dexipherSN);
			log.setInstrumentSn(readerSN);
			log.setAccount((server.getLoginUser()!=null)?server.getLoginUser().getAccount():null);
			log.setLogType(logtype);
			log.setPackageName(pkgName);
			log.setSourceType(clsName);
			log.setAction(logaction);
			log.setSourceId(sourceId);
			log.setDetail(detial);
			log.setCreatedTs(LocalDateTime.now().format(dtf));
			server.createLog(log);
		})
		.subscribe();
	}
	
	public void importPreLicense(User loginuser, PreLicense prelic) {
		createLog(ELogType.OPERATION, 
				User.class.getPackage().getName(),
				"@@auditlog.src."+User.class.getSimpleName(),  //#602 - 視窗多國語系修改
				EAction.IMPORT, 
				loginuser.getID(),
				//#606 - Log訊息及Report支援多國語系
				String.format("@@auditlog.import_prelicense,%s,%s,%s,%s", 
						loginuser.getAccount(), 
						prelic.getCreator(),
						prelic.getCompany(),
						prelic.getUuid()));
	}
	
	// Login Page
	public void loginSuccess(User loginuser) {
		createLog(ELogType.OPERATION, 
				User.class.getPackage().getName(),
				"@@auditlog.src."+User.class.getSimpleName(),  //#602 - 視窗多國語系修改
				EAction.LOGIN, 
				loginuser.getID(),
				//#606 - Log訊息及Report支援多國語系
				String.format("@@auditlog.login,%s", loginuser.getAccount()));
	}
	
	public void loginFail(String name) {
		createLog(ELogType.OPERATION, 
				User.class.getPackage().getName(),
				"@@auditlog.src."+User.class.getSimpleName(),  //#602 - 視窗多國語系修改
				EAction.LOGIN, 
				"", 
				//#606 - Log訊息及Report支援多國語系
				String.format("@@auditlog.login_error,%s", name));
	}
	
	// Assays
	public void assayExportExcelLog(Assay assay) {
		User user = server.getLoginUser();
		createLog(ELogType.OPERATION, 
				Assay.class.getPackage().getName(),
				"@@auditlog.src."+Assay.class.getSimpleName(),  //#602 - 視窗多國語系修改
				EAction.EXPORT_EXCEL, 
				assay.getId(), 
				//#606 - Log訊息及Report支援多國語系
				String.format("@@auditlog.export_assay,%s,%s", user.getAccount(), assay.getRawAssay().getAssayName())); 
	}
	
	/*
	public void assayReportLog(AssayHistoryRecord assayrecord) {
		createLog(ELogType.OPERATION, 
				ESourceType.ASSAY, 
				EAction.REPORT, 
				assayrecord.getAssayID(), 
				new String("Assay Name : " + assayrecord.getAssayName() + " - Assay Report Produce"));
	}
	*/
	// Run
	public void runStartLog(Assay assay) {
		User user = server.getLoginUser();
		createLog(ELogType.OPERATION, 
				Assay.class.getPackage().getName(),
				"@@auditlog.src."+Assay.class.getSimpleName(),  //#602 - 視窗多國語系修改
				EAction.RUN, 
				assay.getId(), 
				//#606 - Log訊息及Report支援多國語系
				String.format("@@auditlog.run_assay,%s,%s", user.getAccount(), assay.getRawAssay().getAssayName()));
	}
	
	public void runPauseLog(Assay assay) {
		User user = server.getLoginUser();
		createLog(ELogType.OPERATION, 
				Assay.class.getPackage().getName(),
				"@@auditlog.src."+Assay.class.getSimpleName(),  //#602 - 視窗多國語系修改
				EAction.PAUSE, 
				assay.getId(), 
				//#606 - Log訊息及Report支援多國語系
				String.format("@@auditlog.pause_assay,%s,%s", user.getAccount(), assay.getRawAssay().getAssayName()));
	}
	
	public void runResumeLog(Assay assay) {
		User user = server.getLoginUser();
		createLog(ELogType.OPERATION, 
				Assay.class.getPackage().getName(),
				"@@auditlog.src."+Assay.class.getSimpleName(),   //#602 - 視窗多國語系修改
				EAction.RESUME, 
				assay.getId(), 
				//#606 - Log訊息及Report支援多國語系
				String.format("@@auditlog.resume_assay,%s,%s", user.getAccount(), assay.getRawAssay().getAssayName()));
	}
	/*
	public void runErrorLog(Assay assay, String Err) {
		runErrorLog(assay, Err,ELogType.OPERATION);
	}
	*/
	public void runErrorLog(Assay assay, String errmsg, ELogType type) {
		User user = server.getLoginUser();
		createLog(type, 
				Assay.class.getPackage().getName(),
				"@@auditlog.src."+Assay.class.getSimpleName(),  //#602 - 視窗多國語系修改
				EAction.RUN, 
				assay.getId(),
				//#606 - Log訊息及Report支援多國語系
				String.format("@@auditlog.run_assay_error,%s,%s,%s", user.getAccount(), assay.getRawAssay().getAssayName(), errmsg));
	}
	
	public void runCompleteLog(Assay assay) {
		User user = server.getLoginUser();
		createLog(ELogType.OPERATION, 
				Assay.class.getPackage().getName(),
				"@@auditlog.src."+Assay.class.getSimpleName(),   //#602 - 視窗多國語系修改
				EAction.RUN, 
				assay.getId(), 
				//#606 - Log訊息及Report支援多國語系
				String.format("@@auditlog.run_assay_finish,%s,%s", user.getAccount(), assay.getRawAssay().getAssayName()));
	}
		
	// Calibrate
	
	public void calibrationStartLog() {
		User user = server.getLoginUser();
		createLog(ELogType.OPERATION, 
				Calibration.class.getPackage().getName(),
				"@@auditlog.src."+Calibration.class.getSimpleName(),  //#602 - 視窗多國語系修改
				EAction.CALIBRATE, 
				readerSN,
				//#606 - Log訊息及Report支援多國語系
				String.format("@@auditlog.run_calib,%s", user.getAccount()));
	}
	
	/*
	public void calibrationErrorLog(String Err) {
		calibrationErrorLog(Err, ELogType.OPERATION);
	}
	*/
	
	public void calibrationErrorLog(String Err, ELogType type) {
		User user = server.getLoginUser();
		createLog(type, 
				Calibration.class.getPackage().getName(),
				"@@auditlog.src."+Calibration.class.getSimpleName(), //#602 - 視窗多國語系修改
				EAction.CALIBRATE, 
				readerSN, 
				//#606 - Log訊息及Report支援多國語系
				String.format("@@auditlog.run_calib_error,%s", user.getAccount()));
	}
	
	public void calibrationCompleteLog() {
		User user = server.getLoginUser();
		createLog(ELogType.OPERATION, 
				Calibration.class.getPackage().getName(),
				"@@auditlog.src."+Calibration.class.getSimpleName(),  //#602 - 視窗多國語系修改
				EAction.CALIBRATE, 
				readerSN, 
				//#606 - Log訊息及Report支援多國語系
				String.format("@@auditlog.run_calib_finish,%s", user.getAccount()));
	}
}
