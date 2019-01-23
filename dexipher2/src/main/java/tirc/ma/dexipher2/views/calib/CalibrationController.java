package tirc.ma.dexipher2.views.calib;

import java.io.File;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.reactivex.Observable;
import io.reactivex.rxjavafx.observables.JavaFxObservable;
import io.reactivex.rxjavafx.schedulers.JavaFxScheduler;
import io.reactivex.schedulers.Schedulers;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.ServerManager;
import tirc.ma.dexipher2.components.TitleBorder;
import tirc.ma.dexipher_model.CalibrationEnc;
import tirc.ma.dexipher_model.EPrivilege;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher2.views.UICoordinator.WorkspaceID;
import tirc.ma.dexipher2.views.analyze.AnalyzeViewData;
import tirc.ma.dexipher2.views.analyze.AnalyzeViewData.EAnalyzeViewDataType;
import tirc.ma.dexipher2.views.wm.WorkspaceController;
import tirc.ma.modules.reader.bmb.intf.RBGetInformationDone.RBInfoGetType;
import tirc.ma.modules.reader.bmb.intf.RBGetInformationDone.ReaderModel;
import tirc.ma.reader.ReaderManager;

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
	private TableColumn<CalibrationHistory, Number> tc_calibrafactor;
	 
	@FXML
	private TableColumn<CalibrationHistory, Number> tc_calibrablank;
	
	@FXML
	private TableColumn<CalibrationHistory, String> tc_calibratime;

	@FXML
	private TableColumn<CalibrationHistory, String> tc_calibrakitname;

	@FXML
	private TableColumn<CalibrationHistory, String> tc_calibralotnumber;

	@FXML
	private AnchorPane ahpane_kit;
	
	@FXML
	private GridPane gd_kit;
	 
	@FXML
	private TableView<ImportKit> tb_kit;

	@FXML
	private TableColumn<ImportKit, String> tc_kitexpirationdata;
	 
	@FXML
	private TableColumn<ImportKit, String> tc_kitimporttime;
	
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
	 
	@FXML
	private void initialize() {
		logger.debug("CalibrationController initialize");
			
		UI_BackgroundSetting();
		UI_TitleBorder_init();	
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
    }
	
	private void UI_BackgroundSetting() {
		//ahpane_root.setBackground(new Background(new BackgroundFill(Color.web("white"), CornerRadii.EMPTY, Insets.EMPTY)));
    	
    	AnchorPane.setRightAnchor(ahpane_root, 0.0);
		AnchorPane.setLeftAnchor(ahpane_root, 0.0);
		AnchorPane.setBottomAnchor(ahpane_root, 0.0);
		AnchorPane.setTopAnchor(ahpane_root, 0.0);
    	
		//ahpane_root.setStyle("-fx-border-color: lightgray;");
    }
	
	private void UI_TitleBorder_init() {
		TitleBorder history_border = new TitleBorder();
		history_border.setContent(ahpane_history, 0);
		history_border.titleProperty().bind(I18N.createStringBinding("calibration.calibration_history_border"));
		
		TitleBorder importkit_border = new TitleBorder();
		importkit_border.setContent(ahpane_kit, 0);
		importkit_border.titleProperty().bind(I18N.createStringBinding("calibration.imported_kits_border"));
		
		gd_root.add(history_border, 1, 0);
		gd_root.add(importkit_border, 1, 1);
	}
	
	private void UI_Button_init() {
		//double width_ratio = 0.1;
		//double height_ratio = 0.08;
		
		//btn_import.prefWidthProperty().bind(ahpane_root.prefWidthProperty().multiply(width_ratio));
		//btn_import.prefHeightProperty().bind(ahpane_root.heightProperty().multiply(height_ratio));
		//btn_calibration.prefWidthProperty().bind(ahpane_root.prefWidthProperty().multiply(width_ratio));
		//btn_calibration.prefHeightProperty().bind(ahpane_root.heightProperty().multiply(height_ratio));
		
		registImportBtn();
		registCalibrateBtn();
	}
	

	private void UI_HistoryTable_init() {
		
		//
		tb_history.setItems(HistoryRecord);
    	
    	//
		tc_calibrafactor.setCellValueFactory(cellData -> cellData.getValue().FactorProperty());
		tc_calibrablank.setCellValueFactory(cellData -> cellData.getValue().BlankProperty());
		tc_calibrakitname.setCellValueFactory(cellData -> cellData.getValue().KitNameProperty());
		tc_calibralotnumber.setCellValueFactory(cellData -> cellData.getValue().LotNumberProperty());
		tc_calibratime.setCellValueFactory(cellData -> cellData.getValue().TimeProperty());
		
	}
	
	private void UI_ImportKitTable_init() {
		
		//
		tb_kit.setItems(KitRecord);
    	
    	//
		tc_kitexpirationdata.setCellValueFactory(cellData -> cellData.getValue().ExpirationDateProperty());
		tc_kitimporttime.setCellValueFactory(cellData -> cellData.getValue().ImportTimeProperty());
		tc_kitcalibrakitname.setCellValueFactory(cellData -> cellData.getValue().KitNameProperty());
		tc_kitlotnumber.setCellValueFactory(cellData -> cellData.getValue().LotNumberProperty());
	}
	
	//
	private void registImportBtn() {
    	JavaFxObservable.actionEventsOf(btn_import)
    	.observeOn(JavaFxScheduler.platform())
    	.flatMap((ae)->{
    		File file = FileDirPathWindow_Open(
    				I18N.get("filedialog.title.import_calib_enc"),  //#393: 多國語言修正
    				"*.enc", "Import files (*.enc)");
    		if(file!=null) {
	    		CalibrationEncDecode decode_obj = new CalibrationEncDecode();
	    		
	    		CalibrationEnc ENC_File = decode_obj.getCalibrationENC(file.getPath());
	    		
	    		return server.rxcreateEncCalibration(ENC_File).subscribeOn(Schedulers.io());
    		}
    		else {
    			return Observable.empty();
    		}
		})
		.subscribe(flag->{
			if(flag) {
				if(!KitRecord.isEmpty())
					KitRecord.clear();
				refreshImportKitTable();
			}
		});
    }

    private boolean showScanningWarning() {
		return UICoordinator.getInstance().showScanningWarning();
    }
    
    private void setCalibUI() {
		//RunController runController = (RunController)UICoordinator.getInstance().getWorkspaceController(WorkspaceID.RUN);
		//runController.setupCalibData();
    	
    	AnalyzeViewData analyzeData = new AnalyzeViewData(EAnalyzeViewDataType.PREPARE_CALIB);
    	UICoordinator.getInstance().switchWorkspace(WorkspaceID.RUN, analyzeData);
    	
    }
    
	private void registCalibrateBtn() {
		
    	JavaFxObservable.actionEventsOf(btn_calibration)
       	.filter(ae->!showScanningWarning())
    	.doOnNext(ae->setCalibUI())
    	.subscribe();
    }
	
	//
	private void add_HistoryTable(String calibraTime, String Kit_Name, String LotNo, float CalibraFactor, int CalibraBlank) {
		CalibrationHistory history = new CalibrationHistory(calibraTime,Kit_Name,LotNo,CalibraFactor,CalibraBlank);
		HistoryRecord.add(history);
	}
	
	private void add_ImportTable(CalibrationEnc ENC_File) {
		if(ENC_File!=null) {
			ImportKit kit = new ImportKit();
			kit.setID(ENC_File.getId());
			kit.setImportTime(ENC_File.getCreatedTs());
			//#383: [CR20190104-7#5] Calibration Workspace 介面欄位調整
			kit.setExpirationDate(ENC_File.getExpirationDate().substring(0, ENC_File.getExpirationDate().indexOf(" ")));
			kit.setKitName(ENC_File.getKitId());
			kit.setLotNumber(ENC_File.getLotNumber());
			KitRecord.add(kit);	
		}
	}
	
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
        	/*
            if (!file.getPath().endsWith(FileType)) {
                file = new File(file.getPath() + FileType);
            }
            */
            System.out.println("Open File Name : " + file.getName());

            return file;
        }
        else
        	return null;
    }

	private void refreshImportKitTable() {
		KitRecord.clear();
		btn_calibration.setDisable(true); 

		Observable.just(1)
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
		HistoryRecord.clear();
		
		ReaderManager reader = UICoordinator.getInstance().getReaderManager();
		
		if (null == reader.informationProperty().get()) return;
			
		Observable.just(reader.informationProperty().get())
		.observeOn(Schedulers.io())
		.flatMap(info->{			
				String name = "";			
				String sn  = "";		
				ReaderModel model = info.getInfo(RBInfoGetType.READER_MODEL);
				if (ReaderModel.VER_1_0 == model) { //TODO: how to handle ver_1???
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
			add_HistoryTable(item.getCreatedTS(), item.getKitId(), item.getLotId(), item.getCalibrationFactor(), item.getCalibrationBlank());			
		});		
	}
	

	@Override
	public void onSelected() {
		super.onSelected();
		refreshImportKitTable();
		refreshHistoryTable();
	}

}
