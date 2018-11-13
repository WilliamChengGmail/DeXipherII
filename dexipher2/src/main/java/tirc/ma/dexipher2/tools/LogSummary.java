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
				User.class.getSimpleName(),
				EAction.IMPORT, 
				loginuser.getID(),
				String.format("%s imported a pre-license(%s, %s, %s)", 
						loginuser.getAccount(), 
						prelic.getCreator(),
						prelic.getCompany(),
						prelic.getUuid()));
	}
	
	// Login Page
	public void loginSuccess(User loginuser) {
		createLog(ELogType.OPERATION, 
				User.class.getPackage().getName(),
				User.class.getSimpleName(),
				EAction.LOGIN, 
				loginuser.getID(),
				String.format("%s login", loginuser.getAccount()));
	}
	
	public void loginFail(String name) {
		createLog(ELogType.OPERATION, 
				User.class.getPackage().getName(),
				User.class.getSimpleName(),
				EAction.LOGIN, 
				"", 
				String.format("%s failed to login", name));
	}
	
	// Assays
	public void assayExportExcelLog(Assay assay) {
		User user = server.getLoginUser();
		createLog(ELogType.OPERATION, 
				Assay.class.getPackage().getName(),
				Assay.class.getSimpleName(),
				EAction.EXPORT_EXCEL, 
				assay.getId(), 
				String.format("%s export assay(name:%s)", user.getAccount(), assay.getRawAssay().getAssayName())); 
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
				Assay.class.getSimpleName(),
				EAction.RUN, 
				assay.getId(), 
				String.format("%s run assay(name:%s)", user.getAccount(), assay.getRawAssay().getAssayName()));
	}
	
	public void runPauseLog(Assay assay) {
		User user = server.getLoginUser();
		createLog(ELogType.OPERATION, 
				Assay.class.getPackage().getName(),
				Assay.class.getSimpleName(),
				EAction.PAUSE, 
				assay.getId(), 
				String.format("%s pause assay(name:%s)", user.getAccount(), assay.getRawAssay().getAssayName()));
	}
	
	public void runResumeLog(Assay assay) {
		User user = server.getLoginUser();
		createLog(ELogType.OPERATION, 
				Assay.class.getPackage().getName(),
				Assay.class.getSimpleName(), 
				EAction.RESUME, 
				assay.getId(), 
				String.format("%s resume assay(name:%s)", user.getAccount(), assay.getRawAssay().getAssayName()));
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
				Assay.class.getSimpleName(), 
				EAction.RUN, 
				assay.getId(),
				String.format("%s failed to run assay(name:%s, error:%s)", user.getAccount(), assay.getRawAssay().getAssayName(), errmsg));
	}
	
	public void runCompleteLog(Assay assay) {
		User user = server.getLoginUser();
		createLog(ELogType.OPERATION, 
				Assay.class.getPackage().getName(),
				Assay.class.getSimpleName(), 
				EAction.RUN, 
				assay.getId(), 
				String.format("%s finished to run assay(name:%s)", user.getAccount(), assay.getRawAssay().getAssayName()));
	}
		
	// Calibrate
	
	public void calibrationStartLog() {
		User user = server.getLoginUser();
		createLog(ELogType.OPERATION, 
				Calibration.class.getPackage().getName(),
				Calibration.class.getSimpleName(),
				EAction.CALIBRATE, 
				readerSN, 
				String.format("%s run calibration", user.getAccount()));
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
				Calibration.class.getSimpleName(),
				EAction.CALIBRATE, 
				readerSN, 
				String.format("%s failed to run calibration", user.getAccount()));
	}
	
	public void calibrationCompleteLog() {
		User user = server.getLoginUser();
		createLog(ELogType.OPERATION, 
				Calibration.class.getPackage().getName(),
				Calibration.class.getSimpleName(),
				EAction.CALIBRATE, 
				readerSN, 
				String.format("%s finished to run calibration", user.getAccount()));
	}
}
