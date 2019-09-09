package tirc.ma.dexipher2.views.calib;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.reactivex.Observable;
import io.reactivex.disposables.Disposable;
import io.reactivex.rxjavafx.observables.JavaFxObservable;
import io.reactivex.rxjavafx.schedulers.JavaFxScheduler;
import io.reactivex.schedulers.Schedulers;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.util.Pair;
import net.lingala.zip4j.exception.ZipException;
import tirc.ma.dexipher2.DeXipherUtil;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.ServerManager;
import tirc.ma.dexipher2.tools.CalibDetail;
import tirc.ma.dexipher2.tools.CalibReportExcel;
import tirc.ma.dexipher2.tools.DialogUtil;
import tirc.ma.dexipher2.tools.JsonUtil;
import tirc.ma.dexipher_model.Calibration;
import tirc.ma.dexipher_model.CalibrationEnc;
import tirc.ma.dexipher_model.EPrivilege;
import tirc.ma.dexipher_model.ZipModel;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher2.views.UICoordinator.WorkspaceID;
import tirc.ma.dexipher2.views.analyze.AnalyzeViewData;
import tirc.ma.dexipher2.views.analyze.AnalyzeViewData.EAnalyzeViewDataType;
import tirc.ma.dexipher2.views.wm.WorkspaceController;
import tirc.ma.dexipher_config.DeXipherSettings;
import tirc.ma.modules.reader.bmb.intf.RBGetInformationDone.RBInfoGetType;
import tirc.ma.modules.reader.bmb.intf.RBGetInformationDone.ReaderModel;
import tirc.ma.reader.ReaderManager;
import tirc.tool.rdbasst.ObjectConverter;

public class CalibrationController extends WorkspaceController {

	public static String FXML_PATH = "fxml/Calibration.fxml";
	
	private static final Logger logger = LoggerFactory.getLogger(CalibrationController.class);
	
	private ServerManager server = UICoordinator.getInstance().getServerManager();
	
	// the data as an observable list of Assay Record
    private ObservableList<CalibrationHistory> HistoryRecord = FXCollections.observableArrayList();
    private ObservableList<ImportKit> KitRecord = FXCollections.observableArrayList();
	
	@FXML
	private AnchorPane ahpane_root;
	 
	@FXML
	private GridPane gd_root;
	
	@FXML
	private AnchorPane ahpane_history;

	@FXML
	private TableView<CalibrationHistory> tb_history;

	@FXML
	private TableColumn<CalibrationHistory, String> tc_calibrafactor;
	 
	@FXML
	private TableColumn<CalibrationHistory, String> tc_calibrablank;
	
	@FXML
	private TableColumn<CalibrationHistory, LocalDateTime> tc_calibratime;

	@FXML
	private TableColumn<CalibrationHistory, String> tc_calibrakitname;

	@FXML
	private TableColumn<CalibrationHistory, String> tc_calibralotnumber;
	
	//#451 - [CR20190417-1.13.4] 新增 Calibration Hisotry欄新增一個Result列欄位，位於Serial Number(SN)列欄位之後，顯示校正結果，欄位參數為Pass/ Fail
	@FXML
	private TableColumn<CalibrationHistory, String> tc_calibResult;		
	@FXML
	private TableColumn<CalibrationHistory, String> tc_wellCalibResult;
		
    @FXML
    private TableColumn<?, ?> tc_wellCalib;
    @FXML
    private TableColumn<?, ?> tc_fluorCalib;

    @FXML
    private TableColumn<CalibrationHistory, String> tc_wellCalibX;

    @FXML
    private TableColumn<CalibrationHistory, String> tc_wellCalibY;

    @FXML
    private TableColumn<CalibrationHistory, String> tc_wellCalibZ;


	//@FXML
	//private AnchorPane ahpane_kit;
	
	//@FXML
	//private GridPane gd_kit;
	 
	@FXML
	private TableView<ImportKit> tb_kit;

	@FXML
	private TableColumn<ImportKit, LocalDate> tc_kitexpirationdata;
	 
	@FXML
	private TableColumn<ImportKit, LocalDateTime> tc_kitimporttime;
	
	@FXML
	private TableColumn<ImportKit, String> tc_kitcalibrakitname;
	 
	@FXML
	private TableColumn<ImportKit, String> tc_kitlotnumber;

	@FXML
	private HBox buttonPane;
	 
	@FXML
	private Button btn_import;
	 
	@FXML
	private Button btn_calibration;
	
	//#506 - [CR20190417-1.13.6] 新增 Export Calibration Report按鈕
	@FXML
	private Button btn_exportReport;
	
	@FXML
	private Label importedCalibKitLabel;
	
	@FXML
	private Label calibHistoryLabel;
	
	//#452 - [CR20190417-1.13.5] 修改 Imported Kits欄中Serial Number(SN)欄位，不顯示前五碼資訊、若後五碼資訊相同只秀一筆資訊
	private HashSet<String> calibEncNameSet = new HashSet<>();	

	//#512 - [CR20190417-3.2.1] 新增 Export Calibration Report
	private List<Calibration> calibRecordList = new ArrayList<>();
    private Pair<LocalDate, LocalDate> exportPeriod;
    private String exportFilePath;	
	
    private Disposable refreshCalibEncTableDisp = null;
    private Disposable refreshCalibHistoryTableDisp = null;
    
	@FXML
	private void initialize() {
		logger.debug("CalibrationController initialize");
			
		UI_BackgroundSetting();
		//UI_TitleBorder_init();	
		UI_Button_init();
		UI_HistoryTable_init();
		UI_ImportKitTable_init();
				
		UI_TextLanguage_init();
		
		setup_ui_privilege();
		
	}
	
	private void setup_ui_privilege() {
		if(!server.isLoginUserPrivilegeEnabled(EPrivilege.F_Calibration_Calibrate)) {
    		buttonPane.getChildren().remove(this.btn_calibration);    	
    	}	
		if(!server.isLoginUserPrivilegeEnabled(EPrivilege.F_Calibration_Import)) {
    		buttonPane.getChildren().remove(this.btn_import);    	
    	}	
	}

	//
	private void UI_TextLanguage_init() {
    	
		// I18N Setting
    	tc_calibrafactor.textProperty().bind(I18N.createStringBinding("calibration.history_calibration_factor"));
    	tc_calibrablank.textProperty().bind(I18N.createStringBinding("calibration.history_calibration_blank"));
    	tc_calibratime.textProperty().bind(I18N.createStringBinding("calibration.history_calibration_time"));
    	tc_calibrakitname.textProperty().bind(I18N.createStringBinding("calibration.history_calibration_kit_name"));
    	tc_calibralotnumber.textProperty().bind(I18N.createStringBinding("calibration.history_lot_no"));
    	
    	tc_kitexpirationdata.textProperty().bind(I18N.createStringBinding("calibration.importkit_expiration_data"));
    	tc_kitimporttime.textProperty().bind(I18N.createStringBinding("calibration.importkit_imported_time"));
    	tc_kitcalibrakitname.textProperty().bind(I18N.createStringBinding("calibration.importkit_calibration_kit_name"));
    	tc_kitlotnumber.textProperty().bind(I18N.createStringBinding("calibration.importkit_lot_no"));
    	
    	btn_import.textProperty().bind(I18N.createStringBinding("calibration.import_button"));
    	btn_calibration.textProperty().bind(I18N.createStringBinding("calibration.calibrate_button"));
    	
    	tb_history.setPlaceholder(new Label(""));
    	tb_kit.setPlaceholder(new Label(""));
    	
    	//#451 - [CR20190417-1.13.4] 新增 Calibration Hisotry欄新增一個Result列欄位，位於Serial Number(SN)列欄位之後，顯示校正結果，欄位參數為Pass/ Fail
    	tc_calibResult.textProperty().bind(I18N.createStringBinding("calibration.history_calibration_result"));
    	tc_wellCalibResult.textProperty().bind(I18N.createStringBinding("calibration.history_calibration_result"));
    	
    	tc_fluorCalib.textProperty().bind(I18N.createStringBinding("calibration.history.fluor_calib"));
    	tc_wellCalib.textProperty().bind(I18N.createStringBinding("calibration.history.well_calib"));
    	
    	tc_wellCalibX.textProperty().bind(I18N.createStringBinding("calibration.history.well_calib_x"));
    	tc_wellCalibY.textProperty().bind(I18N.createStringBinding("calibration.history.well_calib_y"));
    	tc_wellCalibZ.textProperty().bind(I18N.createStringBinding("calibration.history.well_calib_z"));
    	
    	importedCalibKitLabel.textProperty().bind(I18N.createStringBinding("calibration.imported_kits_border"));
    	calibHistoryLabel.textProperty().bind(I18N.createStringBinding("calibration.calibration_history_border"));
    	
    	//#506 - [CR20190417-1.13.6] 新增 Export Calibration Report 按鈕
    	btn_exportReport.textProperty().bind(I18N.createStringBinding("calibration.export_report_button"));
    }
	
	private void UI_BackgroundSetting() {
    	
    	AnchorPane.setRightAnchor(ahpane_root, 0.0);
		AnchorPane.setLeftAnchor(ahpane_root, 0.0);
		AnchorPane.setBottomAnchor(ahpane_root, 0.0);
		AnchorPane.setTopAnchor(ahpane_root, 0.0);
    	
    }
	
	/*
	private void UI_TitleBorder_init() {
		TitleBorder history_border = new TitleBorder();
		history_border.setContent(ahpane_history, 0);
		history_border.titleProperty().bind(I18N.createStringBinding("calibration.calibration_history_border"));
		
		TitleBorder importkit_border = new TitleBorder();
		importkit_border.setContent(ahpane_kit, 0);
		importkit_border.titleProperty().bind(I18N.createStringBinding("calibration.imported_kits_border"));
		
		gd_root.add(history_border, 1, 1);
		gd_root.add(importkit_border, 1, 0);
	}
	*/
	
	private void UI_Button_init() {
		registImportBtn();
		registCalibrateBtn();
		registerExportBtn();
	}
	

	private void UI_HistoryTable_init() {
		
		//
		tb_history.setItems(HistoryRecord);
    	
    	//
		tc_calibrafactor.setCellValueFactory(cellData -> cellData.getValue().FactorProperty());
		tc_calibrablank.setCellValueFactory(cellData -> cellData.getValue().BlankProperty());
		tc_calibrakitname.setCellValueFactory(cellData -> cellData.getValue().KitNameProperty());
		tc_calibralotnumber.setCellValueFactory(cellData -> cellData.getValue().LotNumberProperty());
		tc_calibratime.setCellValueFactory(cellData -> cellData.getValue().timeProperty());		
		//#551 - 所有時區統一美式顯示:”月/日/年,時間
		tc_calibratime.setCellFactory(tc-> new TableCell<CalibrationHistory, LocalDateTime>(){
    		@Override
			protected void updateItem(LocalDateTime dateTime, boolean empty) {
				super.updateItem(dateTime, empty);
				if (dateTime == null || empty) {
					setText(null);
					setGraphic(null);
				} else {
					//#551 - 所有時區統一美式顯示:”月/日/年,時間
					DateTimeFormatter formatter = DeXipherSettings.getInstance().getDateTimeFormatter();
					setText(dateTime.format(formatter));
				}
			}  	
    	});		
		tc_calibResult.setCellValueFactory(cellData -> cellData.getValue().fluorCalibResultProperty());		
		tc_wellCalibResult.setCellValueFactory(cellData -> cellData.getValue().wellCalibResultProperty());
		tc_wellCalibX.setCellValueFactory(cellData -> cellData.getValue().wellCalibXProperty());
		tc_wellCalibY.setCellValueFactory(cellData -> cellData.getValue().wellCalibYProperty());
		tc_wellCalibZ.setCellValueFactory(cellData -> cellData.getValue().wellCalibZProperty());
		
	}
	
	private void UI_ImportKitTable_init() {
		
		//
		tb_kit.setItems(KitRecord);
    	
    	//
		tc_kitexpirationdata.setCellValueFactory(cellData -> cellData.getValue().expirationDateProperty());	
		//#551 - 所有時區統一美式顯示:”月/日/年,時間
		tc_kitexpirationdata.setCellFactory(tc-> new TableCell<ImportKit, LocalDate>(){
    		@Override
			protected void updateItem(LocalDate date, boolean empty) {
				super.updateItem(date, empty);
				if (date == null || empty) {
					setText(null);
					setGraphic(null);
				} else {
					//#551 - 所有時區統一美式顯示:”月/日/年,時間
					DateTimeFormatter formatter = DeXipherSettings.getInstance().getDateFormatter();
					setText(date.format(formatter));
				}
			}  	
    	});
		tc_kitimporttime.setCellValueFactory(cellData -> cellData.getValue().importedTimeProperty());
		//#551 - 所有時區統一美式顯示:”月/日/年,時間
		tc_kitimporttime.setCellFactory(tc-> new TableCell<ImportKit, LocalDateTime>(){
    		@Override
			protected void updateItem(LocalDateTime dateTime, boolean empty) {
				super.updateItem(dateTime, empty);
				if (dateTime == null || empty) {
					setText(null);
					setGraphic(null);
				} else {
					//#551 - 所有時區統一美式顯示:”月/日/年,時間
					DateTimeFormatter formatter = DeXipherSettings.getInstance().getDateTimeFormatter();
					setText(dateTime.format(formatter));
				}
			}  	
    	});
		tc_kitcalibrakitname.setCellValueFactory(cellData -> cellData.getValue().KitNameProperty());
		tc_kitlotnumber.setCellValueFactory(cellData -> cellData.getValue().LotNumberProperty());
	}
	
	// #527 - cal enc上傳支援zip格式
	private void decodeAndUploadCalibEnc(File encFile) {
		logger.debug("decode calib enc file:{}", encFile);		
		
		CalibrationEncDecode decode_obj = new CalibrationEncDecode();
		CalibrationEnc calibEnc = decode_obj.getCalibrationENC(encFile.getPath());
		
		if (null!=calibEnc) {
			server.createCalibrationEnc(calibEnc);
		}
				
	}
	// #527 - cal enc上傳支援zip格式
	private void listEncFiles(File folder, List<File> encFiles) {
		for (final File f: folder.listFiles()) {
			if (f.isDirectory()) {
				listEncFiles(f, encFiles);
			} else {				
	    		String encExt = FilenameUtils.getExtension(f.getPath());	
	    		if (encExt.equalsIgnoreCase("enc")) {
	    			logger.debug("found calib enc file:{}", f.getPath());	    			
	    			encFiles.add(f);
	    		}
			}
		}
	}	
	// #527 - cal enc上傳支援zip格式
	private void extractCalibZip(File zipFile) throws IOException, ZipException {
		Path tempDirWithPrefix = Files.createTempDirectory(null);
		File destFolder = tempDirWithPrefix.toFile();		
		FileUtils.deleteDirectory(destFolder);
		List<File> encFiles = new ArrayList<>();
		ZipModel.unZip(zipFile.getPath(), destFolder.getPath(), "");
		listEncFiles(destFolder, encFiles);
		for (File encFile: encFiles) {
			try {
				File encFolder = new File(destFolder, "enc");
				FileUtils.moveToDirectory(encFile, encFolder, true);  //file path could contain characters that calib_decoder_dll did not accept. 			
				File f = new File(encFolder, FilenameUtils.getName(encFile.getPath()));
				decodeAndUploadCalibEnc(f);
			} catch (Exception ex) {
				logger.error("failed to decode calib enc", ex);
			}
		}		
	}
	
	private void registImportBtn() {
    	JavaFxObservable.actionEventsOf(btn_import)    	
    	// #527 - cal enc上傳支援zip格式
    	.map(ae->DialogUtil.openFileChooser(I18N.get("filedialog.title.import_calib_enc"), "*.enc;*.zip", "Import files (*.enc;*.zip)"))
    	.filter(opt->opt.isPresent())
    	.map(opt->opt.get())
    	.doOnNext(n->UICoordinator.getInstance().showWaitingMasker(null, -1))
    	.observeOn(Schedulers.io())
    	.doOnNext(file->{
    		String extension = FilenameUtils.getExtension(file.getAbsolutePath());
    		
    		if ("zip".equalsIgnoreCase(extension)) {
    			logger.debug("extract calib zip file:{}", file.getAbsoluteFile());
    			extractCalibZip(file);
    		} else {
    			logger.debug("select calib enc file:{}", file.getAbsoluteFile());
    			decodeAndUploadCalibEnc(file);
    		}
    	})
    	.observeOn(JavaFxScheduler.platform())
    	.doOnNext(n->{
    		UICoordinator.getInstance().hideWaitingMasker();
    		refreshImportKitTable();
    	}) 
    	.doOnError(ex->{
    		UICoordinator.getInstance().hideWaitingMasker();
    		DeXipherUtil.logAndShowErrorDialog(logger, "failed to import calibenc files", ex);    		
    	})
    	.retry()
		.subscribe();
    }

    private boolean showScanningWarning() {
		return UICoordinator.getInstance().showScanningWarning();
    }
    
    private void setCalibUI() {
    	
    	AnalyzeViewData analyzeData = new AnalyzeViewData(EAnalyzeViewDataType.PREPARE_CALIB);
    	UICoordinator.getInstance().switchWorkspace(WorkspaceID.RUN, analyzeData);
    	
    }
            
    private boolean showExportDialog() {
    	
    	ExportDialog exportDlg = new ExportDialog(DeXipherSettings.getInstance().getDateFormatter()); 
		exportDlg.init();    	
    	Optional<Pair<LocalDate, LocalDate>> opt = exportDlg.show();    	
    	
    	if (!opt.isPresent()) return false; 	
    	
    	exportPeriod = opt.get();
    	
    	LocalDate from = exportPeriod.getKey();
    	LocalDate to = exportPeriod.getValue();
    	
    	DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
    	
    	String defaultName = String.format("CalibrationReport%s_%s.xlsx", from.format(formatter), to.format(formatter));
    	    	
    	Optional<File> fileOpt = DialogUtil.showSaveFileDialog(I18N.get("calibration.export_history"), defaultName, "*.xlsx", "Excel files (*.xlsx)");
    	
    	if (!fileOpt.isPresent()) return false;
    	
    	try {
			this.exportFilePath = fileOpt.get().getCanonicalPath();
		} catch (IOException ex) {
			logger.error("get file path error", ex);
			return false;
		}
    	
    	return true;    	
    }
    
    //#506 - [CR20190417-1.13.6] 新增 Export Calibration Report 按鈕，觸發後會跳出Export Calibration Report 畫面
	private void registerExportBtn() {		
		JavaFxObservable.actionEventsOf(this.btn_exportReport)
		.filter(e->showExportDialog())
		.doOnNext(e->UICoordinator.getInstance().showWaitingMasker(null, -1))
		.observeOn(Schedulers.io())
		.doOnNext(e->{
			LocalDate from = exportPeriod.getKey();
			LocalDate to = exportPeriod.getValue();
			List<Calibration> records = CalibReportExcel.filterRecords(calibRecordList, from, to);
			
			CalibReportExcel report = new CalibReportExcel();
			report.setDateTimeFormatter(DeXipherSettings.getInstance().getDateTimeFormatter(), DeXipherSettings.getInstance().getDateFormatter());			
			report.init();
			records.forEach(report::addCalibRecord);
			report.save2File(exportFilePath);			
		})
		.observeOn(JavaFxScheduler.platform())
		.doOnNext(e->UICoordinator.getInstance().hideWaitingMasker())
		.doOnError(ex->{
			logger.error("failed to generate calib report", ex);
			UICoordinator.getInstance().hideWaitingMasker();
		})
		.retry()
		.subscribe();
		
	}
    
	private void registCalibrateBtn() {
		
    	JavaFxObservable.actionEventsOf(btn_calibration)
       	.filter(ae->!showScanningWarning())
    	.doOnNext(ae->setCalibUI())
    	.subscribe();
    }
	
	//
	private void add_HistoryTable(LocalDateTime calibraTime, String Kit_Name, String lotNo, float CalibraFactor, int CalibraBlank, String detail) {

		CalibDetail calibDetail = null;
		try {
			calibDetail = JsonUtil.fromJsonString(detail, CalibDetail.class);
		} catch (Exception ex) {
			logger.error("cannot load calib detail", ex);			
		}
		if (null != lotNo && !lotNo.isEmpty()) {
			//#528 - Go to Calibrate頁面左邊資訊欄，"Kit Name"項目去掉，"Lot ID"項目改為"SN","CAL-00172”, 顯示"00172"
			lotNo = DeXipherUtil.getCalibEncSn(lotNo);
		}
		
		CalibrationHistory history = new CalibrationHistory(calibraTime,Kit_Name,lotNo,CalibraFactor,CalibraBlank, calibDetail);
		HistoryRecord.add(history);
	}
		
	private void add_ImportTable(CalibrationEnc ENC_File) {
		if(ENC_File!=null) {
			
			//#452 - [CR20190417-1.13.5] 修改 Imported Kits欄中Serial Number(SN)欄位，不顯示前五碼資訊、若後五碼資訊相同只秀一筆資訊
			String lotNumber = ENC_File.getLotNumber(); 
			//#528 - Go to Calibrate頁面左邊資訊欄，"Kit Name"項目去掉，"Lot ID"項目改為"SN","CAL-00172”, 顯示"00172"
			lotNumber = DeXipherUtil.getCalibEncSn(lotNumber);
			if (calibEncNameSet.contains(lotNumber)) return;
			calibEncNameSet.add(lotNumber);
			
			ImportKit kit = new ImportKit();
			kit.setID(ENC_File.getId());
			//#551 - 所有時區統一美式顯示:”月/日/年,時間
			kit.setImportedTime(ObjectConverter.convert(ENC_File.getCreatedTs(),LocalDateTime.class));
			//#383: [CR20190104-7#5] Calibration Workspace 介面欄位調整			
			//#551 - 所有時區統一美式顯示:”月/日/年,時間
			LocalDate date = ObjectConverter.convert(ENC_File.getExpirationDate().substring(0, ENC_File.getExpirationDate().indexOf(" ")), LocalDate.class);
			kit.setExpirationDate(date);
			kit.setKitName(ENC_File.getKitId());
			kit.setLotNumber(lotNumber);
								
			KitRecord.add(kit);	
		}
	}
	
	/*
	private File FileDirPathWindow_Open(String Title_Name,String FileType,String FileType_Describe) {
    	
    	FileChooser fileChooser = new FileChooser();

        // Set extension filter
        FileChooser.ExtensionFilter extFilter = new FileChooser.ExtensionFilter(FileType_Describe, FileType);      
        fileChooser.getExtensionFilters().add(extFilter);
        
        // Set initial Directory Path
        File defaultDirectory = new File("c:/");
        fileChooser.setInitialDirectory(defaultDirectory);
        
        // Set Title
        fileChooser.setTitle(Title_Name);

        // Show save file dialog
        File file = fileChooser.showOpenDialog(UICoordinator.getInstance().getMainStage());

        if (file != null) {
            // Make sure it has the correct extension

            System.out.println("Open File Name : " + file.getName());

            return file;
        }
        else
        	return null;
    }
*/
	private void refreshImportKitTable() {
		if (null != refreshCalibEncTableDisp && !refreshCalibEncTableDisp.isDisposed()) {
			refreshCalibEncTableDisp.dispose();
		}
		
		refreshCalibEncTableDisp = Observable.just(1)
		.observeOn(JavaFxScheduler.platform()) 
		.doOnNext(n->{
			KitRecord.clear();
			btn_calibration.setDisable(true);
			//#452 - [CR20190417-1.13.5] 修改 Imported Kits欄中Serial Number(SN)欄位，不顯示前五碼資訊、若後五碼資訊相同只秀一筆資訊
			this.calibEncNameSet.clear();			
		})
		.observeOn(Schedulers.io())
		.flatMap(n->Observable.fromIterable(server.getCalibrationEncIDList()))
		.map(server::getCalibrationEnc)
		.observeOn(JavaFxScheduler.platform())
		.subscribe(resp->{
			add_ImportTable(resp);
			btn_calibration.setDisable(false); 
		});
	}
	
	private void refreshHistoryTable() {
						
		if (null != refreshCalibHistoryTableDisp && !refreshCalibHistoryTableDisp.isDisposed()) {
			refreshCalibHistoryTableDisp.dispose();
		}
		
		refreshCalibHistoryTableDisp = Observable.just(1)
		.observeOn(JavaFxScheduler.platform()) 
		.map(n->{
			HistoryRecord.clear();
			calibRecordList.clear(); //#512 - [CR20190417-3.2.1] 新增 Export Calibration Report
			btn_exportReport.setDisable(true); //#512 - [CR20190417-3.2.1] 新增 Export Calibration Report
			ReaderManager reader = UICoordinator.getInstance().getReaderManager();
			return Optional.ofNullable(reader.informationProperty().get());
		})
		.filter(opt->opt.isPresent())
		.map(opt->opt.get())
		.observeOn(Schedulers.io())		
		.flatMap(info->{			
				String name = "";			
				String sn  = "";		
				ReaderModel model = info.getInfo(RBInfoGetType.READER_MODEL);
				if (ReaderModel.VER_1_0 == model) { 
					name = CalibrationEncDecode.Plex100_v1;
				} else {
					name = CalibrationEncDecode.Plex100_v1_5;
					sn = info.getInfo(RBInfoGetType.SERIAL_NUMBER);
				}
				sn = sn.trim();
				logger.debug("model name:{} sn:{}", name, sn);
				
				return Observable.fromIterable(server.findCalibrationHistory(name, sn));
		})
		.observeOn(JavaFxScheduler.platform())
		.subscribe(item->{
			calibRecordList.add(item); //#512 - [CR20190417-3.2.1] 新增 Export Calibration Report
			btn_exportReport.setDisable(false); //#512 - [CR20190417-3.2.1] 新增 Export Calibration Report
			//#551 - 所有時區統一美式顯示:”月/日/年,時間
			LocalDateTime createdTime = ObjectConverter.convert(item.getCreatedTS(), LocalDateTime.class);			
			add_HistoryTable(createdTime, item.getKitId(), item.getLotId(), item.getCalibrationFactor(), item.getCalibrationBlank(), item.getDetail());			
		});		
	}
	

	@Override
	public void onSelected() {
		super.onSelected();
		refreshImportKitTable();
		refreshHistoryTable();
	}

}
