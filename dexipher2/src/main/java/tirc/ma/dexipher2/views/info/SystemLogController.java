package tirc.ma.dexipher2.views.info;

import tirc.ma.dexipher2.DeXipherUtil;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.ServerManager;
import tirc.ma.dexipher2.components.table.TableUtils;
import tirc.ma.dexipher2.tools.Advapi32Date;
import tirc.ma.dexipher2.tools.CpuID;
import tirc.ma.dexipher2.tools.DialogUtil;
import tirc.ma.dexipher2.tools.LocalLicense;
import tirc.ma.dexipher2.tools.LocalLicenseCheck;
import tirc.ma.dexipher2.tools.LogSummary;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher2.views.wm.WorkspaceController;
import tirc.ma.dexipher_config.DeXipherSettings;
import tirc.ma.dexipher_config.VersionInfo;
import tirc.ma.dexipher_config.VersionInfo.Item;
import tirc.ma.dexipher_crypto.CryptoUtil;
import tirc.ma.dexipher_model.EAction;
import tirc.ma.dexipher_model.ELicense;
import tirc.ma.dexipher_model.ELogType;
import tirc.ma.dexipher_model.Log;
import tirc.ma.dexipher_model.ZipModel;
import tirc.ma.modules.reader.bmb.intf.RBGetInformationDone;
import tirc.ma.modules.reader.bmb.intf.RBGetInformationDone.RBInfoGetType;
import tirc.ma.modules.reader.bmb.intf.RBGetInformationDone.ReaderModel;
import tirc.ma.reader.ReaderManager;
import tirc.ma.service.model.PreLicense;
import tirc.tool.rdbasst.ObjectConverter;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.Gson;

import io.reactivex.Observable;
import io.reactivex.rxjavafx.observables.JavaFxObservable;
import io.reactivex.rxjavafx.schedulers.JavaFxScheduler;
import io.reactivex.schedulers.Schedulers;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.css.PseudoClass;
import javafx.fxml.FXML;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.Tab;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.util.StringConverter;

public class SystemLogController extends WorkspaceController {
	
	public static String FXML_PATH = "fxml/info/SystemLog.fxml";
	
	private static final Logger logger = LoggerFactory.getLogger(SystemLogController.class);
	
	private ServerManager server = UICoordinator.getInstance().getServerManager();
	private ReaderManager reader = UICoordinator.getInstance().getReaderManager();
	
	PseudoClass errorCss = PseudoClass.getPseudoClass("invalid-value"); 
	
	//private Workspace workspace;
	
	// the data as an observable list of Assay Record
    private ObservableList<LogInfo> LogInfoRecord = FXCollections.observableArrayList();
    private ObservableList<ErrorInfo> ErrorInfoRecord = FXCollections.observableArrayList();
    private ObservableList<PreLicense> LicenseInfoRecord = FXCollections.observableArrayList(); //#363 - new pre-license flow 
    //#602 - 視窗多國語系修改
	private ObservableList<StringProperty> Type_list = FXCollections.observableArrayList(e -> new  javafx.beans.Observable[] {e});
    private ObservableList<StringProperty> Action_list = FXCollections.observableArrayList(e -> new  javafx.beans.Observable[] {e});
    private ObservableList<String> DexipherSN_list = FXCollections.observableArrayList();
    private ObservableList<String> InstrumentSN_list = FXCollections.observableArrayList();
    private ObservableList<String> UserName_list = FXCollections.observableArrayList();
    
    //#602 - 視窗多國語系修改
    private ObservableList<StringProperty> source_list = FXCollections.observableArrayList(e -> new  javafx.beans.Observable[] {e});

    
    private String LocalLicensePath = DeXipherSettings.HOME_PATH + File.separator + "license" + File.separator + "dexipher2.lic";
    private String LicenseFolderPath = DeXipherSettings.HOME_PATH + File.separator + "license";
	
	@FXML
    private AnchorPane ahpane_root;

	@FXML
    private Tab tab_about;
	
	@FXML
	private AnchorPane ahpane_about;
	
	
	@FXML
    private Label lb_dexipherSN;

	@FXML
    private Label lb_dexipherSNsol;

	@FXML
    private Label lb_lictype;
	
	@FXML
    private Label lb_lictypesol;
	
	@FXML
    private Label lb_readSN;
    
    @FXML
    private Label lb_readSNsol;
    
    @FXML
    private Label lb_swname;
    
    @FXML
    private Label lb_swnamesol;

    @FXML
    private Label lb_swversion;

    @FXML
    private Label lb_swversionsol;
	
    @FXML
    private Label lb_dexiphername;

    @FXML
    private Label lb_dexiphernamesol;
    
    @FXML
    private Label lb_readerversion;

    @FXML
    private Label lb_readerversionsol;

    @FXML
    private Label lb_serverAddrTitle;

    @FXML
    private Label lb_serverAddr;

    @FXML
    private Label lb_serverVerTitle;

    @FXML
    private Label lb_serverVer;

    @FXML
    private Label lb_serverFreeSpaceTitle;

    @FXML
    private Label lb_serverFreeSpace;

	@FXML
    private Tab tab_log;
	
	@FXML
    private AnchorPane ahpane_log;
		
	@FXML
	private TitledPane logFilterPane;
	
	//@FXML
    //private GridPane gd_logroot;
	
	@FXML
	private AnchorPane ahpane_bar;

    @FXML
    private GridPane gd_bar;
    
    @FXML
    private HBox hb_barup;
	
    @FXML
    private HBox hb_bardate;
	
    @FXML
    private DatePicker dp_datefrom;
	
	@FXML
    private Label lb_to;

    @FXML
    private DatePicker dp_dateto;

    @FXML
    private HBox hb_sn;

    @FXML
    private ComboBox<String> cb_dexiphersn;

    @FXML
    private ComboBox<String> cb_instrumentsn;

    @FXML
    private TextField tf_id;
    
    @FXML
    private HBox hb_btn;
    
    @FXML
    private Button btn_search;

    @FXML
    private Button btn_reset;

    @FXML
    private HBox hb_bardown;

    @FXML
    private ComboBox<StringProperty> cb_type; //#602 - 視窗多國語系修改

    @FXML
    private ComboBox<String> cb_username;

    //@FXML
    //private TextField tf_source; //private ComboBox<String> cb_source;

    @FXML
    private TextField tf_sourceid;

    @FXML
    private ComboBox<StringProperty> cb_action; //#602 - 視窗多國語系修改

    @FXML
    private TextField tf_detail;

    @FXML
    private TableView<LogInfo> tb_table;

    @FXML
    private TableColumn<LogInfo, String> tc_id;
    
    @FXML
    private TableColumn<LogInfo, String> tc_detail;
    
    @FXML
    private TableColumn<LogInfo, String> tc_source;
    
    @FXML
    private TableColumn<LogInfo, String> tc_sourceid;
    
    @FXML
    private TableColumn<LogInfo, String> tc_swsn;
    
    @FXML
    private TableColumn<LogInfo, String> tc_type;
    
    @FXML
    private TableColumn<LogInfo, String> tc_username;

    @FXML
    private TableColumn<LogInfo, String> tc_action;
    
    @FXML
    private TableColumn<LogInfo, LocalDateTime> tc_time;
    
    @FXML
    private TableColumn<LogInfo, String> tc_readsn;
    
    @FXML
    private  Button btnExportLog; //#386: [CR20190104-8#2] System Info Workspace 中的 Log分頁，新增匯出Log 按鍵
    
    @FXML
    private Tab tab_error;
    
    @FXML
    private AnchorPane ahpane_errorcode;
    
    @FXML
    private TableView<ErrorInfo> tb_errortable;

    @FXML
    private TableColumn<ErrorInfo, String> tc_errorcode;
    
    @FXML
    private TableColumn<ErrorInfo, String> tc_errorname;
    
    @FXML
    private TableColumn<ErrorInfo, String> tc_errorresolution;
   
	@FXML
    private Tab tab_monitor;
	
    @FXML
    private AnchorPane monitorPane;
    
    @FXML
    private Tab tab_license;
	
    @FXML
    private AnchorPane ahpane_license;
    
    @FXML
    private GridPane gd_license;
    
    @FXML
    private VBox vb_license;
    
    @FXML
    private TableView<PreLicense> tb_license;   //#363 - new pre-license flow 

    @FXML
    private TableColumn<PreLicense, String> tc_licenseCreator; //#363 - new pre-license flow
    
    @FXML
    private TableColumn<PreLicense, String> tc_licenseCompany; //#363 - new pre-license flow 
    
    @FXML
    private TableColumn<PreLicense, String> tc_licenseswname; //#363 - new pre-license flow 
    
    @FXML
    private TableColumn<PreLicense, String> tc_licenseversion; //#363 - new pre-license flow 
    
    @FXML
    private TableColumn<PreLicense, String> tc_licensetype; //#363 - new pre-license flow 
    
    @FXML
    private TableColumn<PreLicense, LocalDateTime> tc_licensedate; //#363 - new pre-license flow 
    
    @FXML
    private Button btn_load;

    @FXML
    private Button btn_generate;
    
    //#606 - Log訊息及Report支援多國語系
    @FXML
    private ComboBox<StringProperty> cb_source; //#602 - 視窗多國語系修改

    
    private ClientMonitorController clientMonitorController;
    
    //#602 - 視窗多國語系修改
    private List<ELogType> logTypeCbItemIdxList = new ArrayList<>();
    private Map<ELogType, StringProperty> logTypeStringPropertyMap = new HashMap<>();
    private List<EAction> actionCbItemIdxList = new ArrayList<>();
    private Map<EAction, StringProperty> actionStringPropertyMap = new HashMap<>();
    //#606 - Log訊息及Report支援多國語系
    private String[] sourceCbItemIdxList = {
    		"Assay",
    		"KitEnc",
    		"Panel",
    		"PiMask",
    		"Protocol",
    		"Calibration",
    		"CalibrationEnc",
    		"User",
    		"ServerSettings",
    		"DataObject",
    		"RawAssay",
    		"Exception"
    		//"Others"
    };
    
    
    @FXML
    private void initialize() {

    	logger.debug("System Log controller initialize");

    	UI_TextLanguage_init();
    	UI_TabAboutSetting_init();
    	UI_LogSetting_init();
    	UI_ErrorInfoSetting_init();
    	UI_LicenseInfoSetting_init();
    	
    	loadMonitorPage();
    	
    	// limit length for text field
    	UICoordinator.getInstance().registTextFeildWordLimit(tf_id, UICoordinator.getInstance().normalTextFeildWordLimitSize);
    	UICoordinator.getInstance().registTextFeildWordLimit(tf_detail, UICoordinator.getInstance().normalTextFeildWordLimitSize);
    	UICoordinator.getInstance().registTextFeildWordLimit(tf_sourceid, UICoordinator.getInstance().normalTextFeildWordLimitSize);
    }
    
    private void loadMonitorPage() {  
    	    	
    	JavaFxObservable.valuesOf(tab_monitor.selectedProperty())
    	.subscribe(selected->{
    		if (selected) {
    			if (null!=clientMonitorController) {
    				clientMonitorController.startUpdateTimer();
    			}
    		} else {
    			if (null!=clientMonitorController) {
    				clientMonitorController.stopUpdateTimer();
    			}    			
    		}
    	});
    	
    	clientMonitorController = ClientMonitorController.create();
    	Pane pane = clientMonitorController.getRootPane();
		AnchorPane.setTopAnchor(pane, 0.0);
		AnchorPane.setBottomAnchor(pane, 0.0);
		AnchorPane.setRightAnchor(pane, 0.0);
		AnchorPane.setLeftAnchor(pane, 0.0);
		monitorPane.getChildren().add(pane);			
	}

    //
    private void UI_TextLanguage_init() {
    	
    	// I18N Setting
    	tab_about.textProperty().bind(I18N.createStringBinding("systemlog.about_tab"));
    	lb_readSN.textProperty().bind(I18N.createStringBinding("systemlog.read_sn_label"));
    	lb_dexipherSN.textProperty().bind(I18N.createStringBinding("systemlog.dexipher_sn_label"));
    	lb_swname.textProperty().bind(I18N.createStringBinding("systemlog.software_name_label"));
    	lb_swversion.textProperty().bind(I18N.createStringBinding("systemlog.software_version_label"));
    	lb_lictype.textProperty().bind(I18N.createStringBinding("systemlog.license_type_label"));
    	lb_dexiphername.textProperty().bind(I18N.createStringBinding("systemlog.dexipher_name_label"));
    	lb_readerversion.textProperty().bind(I18N.createStringBinding("systemlog.reader_version_label")); 
    	
    	tab_log.textProperty().bind(I18N.createStringBinding("systemlog.log_tab"));
    	dp_datefrom.promptTextProperty().bind(I18N.createStringBinding("systemlog.datefrom_textfeild"));
    	dp_dateto.promptTextProperty().bind(I18N.createStringBinding("systemlog.dateend_textfeild"));
    	tf_id.promptTextProperty().bind(I18N.createStringBinding("systemlog.id_textfeild"));
    	cb_instrumentsn.promptTextProperty().bind(I18N.createStringBinding("systemlog.instrument_sn_combobox"));
    	cb_dexiphersn.promptTextProperty().bind(I18N.createStringBinding("systemlog.dexipher_sn_combobox"));
    	cb_type.promptTextProperty().bind(I18N.createStringBinding("systemlog.type_combobox"));
    	cb_username.promptTextProperty().bind(I18N.createStringBinding("systemlog.user_name_combobox"));

    	//#602 - 視窗多國語系修改
    	//tf_source.promptTextProperty().bind(I18N.createStringBinding("systemlog.source_combobox")); //#393: 多國語言修正
    	this.cb_source.promptTextProperty().bind(I18N.createStringBinding("systemlog.source_combobox")); //#393: 多國語言修正
    	
    	tf_sourceid.promptTextProperty().bind(I18N.createStringBinding("systemlog.source_id_textfeild"));
    	tf_detail.promptTextProperty().bind(I18N.createStringBinding("systemlog.detail_textfeild"));
    	this.cb_action.promptTextProperty().bind(I18N.createStringBinding("systemlog.action_tablecolumn")); //#393: 多國語言修正
    	btn_search.textProperty().bind(I18N.createStringBinding("systemlog.search_btn"));
    	btn_reset.textProperty().bind(I18N.createStringBinding("systemlog.reset_btn"));
    	
    	tc_time.textProperty().bind(I18N.createStringBinding("systemlog.time_tablecolumn"));
    	tc_id.textProperty().bind(I18N.createStringBinding("systemlog.id_tablecolumn"));
    	tc_readsn.textProperty().bind(I18N.createStringBinding("systemlog.read_sn_tablecolumn"));
    	tc_swsn.textProperty().bind(I18N.createStringBinding("systemlog.dexipher_sw_sn_tablecolumn"));
    	tc_type.textProperty().bind(I18N.createStringBinding("systemlog.type_tablecolumn"));
    	tc_username.textProperty().bind(I18N.createStringBinding("systemlog.user_name_tablecolumn"));
    	tc_source.textProperty().bind(I18N.createStringBinding("systemlog.source_tablecolumn"));
    	tc_sourceid.textProperty().bind(I18N.createStringBinding("systemlog.source_id_tablecolumn"));
    	tc_action.textProperty().bind(I18N.createStringBinding("systemlog.action_tablecolumn"));
    	tc_detail.textProperty().bind(I18N.createStringBinding("systemlog.detail_tablecolumn"));
    	
    	tab_error.textProperty().bind(I18N.createStringBinding("systemlog.error_code_tab"));
    	tc_errorcode.textProperty().bind(I18N.createStringBinding("systemlog.error_code_tablecolumn"));
    	tc_errorname.textProperty().bind(I18N.createStringBinding("systemlog.error_name_tablecolumn"));
    	tc_errorresolution.textProperty().bind(I18N.createStringBinding("systemlog.resolution_tablecolumn"));
    	
    	tab_license.textProperty().bind(I18N.createStringBinding("systemlog.license_generator_tab"));
    	tc_licenseCreator.textProperty().bind(I18N.createStringBinding("systemlog.license_creator_tablecolumn"));  //#363 - new pre-license flow 
    	tc_licenseCompany.textProperty().bind(I18N.createStringBinding("systemlog.license_company_tablecolumn"));  //#363 - new pre-license flow 
    	tc_licenseswname.textProperty().bind(I18N.createStringBinding("systemlog.lic_software_name_tablecolumn"));
    	tc_licenseversion.textProperty().bind(I18N.createStringBinding("systemlog.lic_version_tablecolumn"));
    	tc_licensetype.textProperty().bind(I18N.createStringBinding("systemlog.lic_type_tablecolumn"));
    	tc_licensedate.textProperty().bind(I18N.createStringBinding("systemlog.lic_date_tablecolumn"));
    	btn_load.textProperty().bind(I18N.createStringBinding("systemlog.load_btn"));
    	btn_generate.textProperty().bind(I18N.createStringBinding("systemlog.generate_btn"));
    	
    	tab_monitor.textProperty().bind(I18N.createStringBinding("systemlog.monitor_tab"));
    	
    	//#386: [CR20190104-8#2] System Info Workspace 中的 Log分頁，新增匯出Log 按鍵
    	btnExportLog.textProperty().bind(I18N.createStringBinding("systemlog.export_btn"));
    	
    	//#393: 多國語言修正
    	lb_serverAddrTitle.textProperty().bind(I18N.createStringBinding("server_address"));
    	lb_serverVerTitle.textProperty().bind(I18N.createStringBinding("server_version"));
    	lb_serverFreeSpaceTitle.textProperty().bind(I18N.createStringBinding("server_freespace"));
    	
    }
    
    private void UI_TabAboutSetting_init() {
    	
    }
    
    public void updateSystemInfo() {
		// Client ID
		String clientId = DeXipherSettings.getInstance().getDexipher_client_sn();
		if(clientId!=null) {
			lb_dexipherSNsol.setText(clientId);
		}
		// Client Name
		String clientName = DeXipherSettings.getInstance().getDexipher_client_name();
		this.lb_dexiphernamesol.setText(clientName);
		
		//
		String appName = I18N.get("application.title");
		lb_swnamesol.setText(appName);
		
		//
		VersionInfo ver = VersionInfo.getInstance();
		//#570 - 移除軟體build版號，避免誤解
        //String swVer = String.format("%s (build:%s)", ver.getItem(Item.VERSION), ver.getItem(Item.REVISION));
        String swVer = String.format("%s", ver.getItem(Item.VERSION));
		lb_swversionsol.setText(swVer);
		
		//
		ELicense license = server.getLicenseType();
		switch(license) {
		case RUO:
			lb_lictypesol.setText("RUO");
			break;
		case MD:
			lb_lictypesol.setText("MD");
			break;
		default:
			//fix #342: license type is empty when license type is BASE
			lb_lictypesol.setText("BASE");
			break;		
		}
    	
		RBGetInformationDone readerInfo = reader.informationProperty().get();
		if (null != readerInfo) {
			String sn  = "";	
			
			sn = readerInfo.getInfo(RBInfoGetType.SERIAL_NUMBER);
			lb_readSNsol.setText(sn.trim());
			
			ReaderModel model = readerInfo.getInfo(RBInfoGetType.READER_MODEL);
			lb_readerversionsol.setText(model.getDesc());
		}
		
		this.lb_serverAddr.setText(server.getServerAddress());
		
		Observable.just(1)
		.observeOn(Schedulers.io())
		.map(n->server.getServerInfo())
		.observeOn(JavaFxScheduler.platform())
		.doOnError(ex->{
			this.lb_serverVer.setText("");
			this.lb_serverFreeSpace.setText("");
		})
		.subscribe(serverInfo->{
			this.lb_serverVer.setText(serverInfo.getVersionInfo());
			lb_serverFreeSpace.setText(String.format("%d G", serverInfo.getFreeSpace()));
		});
		    	
    }
    
    private void UI_LogSetting_init() {

    	logFilterPane.textProperty().bind(I18N.createStringBinding("systemlog.filter_border"));
    	
    	//
    	UI_BarDown_init();
    	
    	// #386: [CR20190104-8#2] System Info Workspace 中的 Log分頁，新增匯出Log 按鍵
    	registerAction_btnExportLog();
    }
    
    // #386: [CR20190104-8#2] System Info Workspace 中的 Log分頁，新增匯出Log 按鍵
    private void registerAction_btnExportLog() {
    	
    	btnExportLog.setDisable(true);
    	
    	JavaFxObservable.actionEventsOf(btnExportLog)
    	.map(ae->{
    		String defaultName = getExportLogFileName("zip");
    		return DialogUtil.showSaveFileDialog("Export Log", defaultName, "*.zip", "Compressed Log File(*.zip)");
    	})
    	.filter(optional->optional.isPresent())
    	.map(optional->optional.get())
    	.observeOn(JavaFxScheduler.platform())
    	.doOnNext(file->UICoordinator.getInstance().showWaitingMasker(null, -1))
    	.observeOn(Schedulers.io())
    	.doOnNext(this::exportLog)
    	.observeOn(JavaFxScheduler.platform())
    	.doOnNext(file->UICoordinator.getInstance().hideWaitingMasker())
    	.doOnError(ex->{
    		UICoordinator.getInstance().hideWaitingMasker();
    		DeXipherUtil.logAndShowErrorDialog(logger, "failed to export log", ex);
    	})
    	.retry()
 		.subscribe();
    }
    // #386: [CR20190104-8#2] System Info Workspace 中的 Log分頁，新增匯出Log 按鍵
    private String getExportLogFileName(String extName) {
		DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
		LocalDateTime now = LocalDateTime.now();
		String filename = "dexipher2_log_"+ dtf.format(now);
		if (null != extName) filename += ("."+extName);
		return  filename;   	
    }
    // #386: [CR20190104-8#2] System Info Workspace 中的 Log分頁，新增匯出Log 按鍵
    private void exportLog(File zipFile) throws Exception{
    	
    	String csvFileName = getExportLogFileName("csv");
    	Path csvFilePath = Paths.get(zipFile.getParent(), csvFileName);
    	
    	BufferedWriter writer = Files.newBufferedWriter(csvFilePath);

    	//#602 - 視窗多國語系修改
    	CSVPrinter csvPrinter = new CSVPrinter(writer, CSVFormat.DEFAULT
            .withHeader(
            		I18N.get("systemlog.time_tablecolumn"), // "Time", 
            		I18N.get("systemlog.id_tablecolumn"), //"DeXipher Name",
            		I18N.get("systemlog.dexipher_sw_sn_tablecolumn"), //"DeXipher SN", 
            		I18N.get("systemlog.read_sn_tablecolumn"), //"Instrument SN", 
            		I18N.get("systemlog.type_tablecolumn"), //"Type", 
            		I18N.get("systemlog.user_name_tablecolumn"), //"User Name", 
            		I18N.get("systemlog.source_tablecolumn"), //"Source", 
            		I18N.get("systemlog.source_id_tablecolumn"), //"Source ID", 
            		I18N.get("systemlog.action_tablecolumn"), //"Action", 
            		I18N.get("systemlog.detail_tablecolumn"))
            ); //"Detail"
    	
    	for (int i=0; i<this.LogInfoRecord.size(); i++) {
    		LogInfo log = LogInfoRecord.get(i);
    		csvPrinter.printRecord(
    				//#551 - 所有時區統一美式顯示:”月/日/年,時間
    				log.timeProperty().get().format(DeXipherSettings.getInstance().getDateTimeFormatter()),
    				log.getID(),
		    		log.getSoftwareSN(),
		    		log.getReaderSN(),
		    		log.getType(),
		    		log.getUserName(),
		    		log.getSource(),
		    		log.getSourceID(),
		    		log.getAction(),
		    		log.getDetail());
    	}
    	csvPrinter.flush();
    	csvPrinter.close();
    	
    	File srcFile = csvFilePath.toFile();
    	File destFile = zipFile;
    	ZipModel.zip(srcFile.getCanonicalPath(), destFile.getCanonicalPath(), null);
    	
    	srcFile.delete();
    }
    
    private void UI_BarDown_init() {
    	
    	//
    	tf_sourceid.getStyleClass().add("input-check");
    	tf_sourceid.pseudoClassStateChanged(errorCss, false);
    	tf_detail.getStyleClass().add("input-check");
    	tf_detail.pseudoClassStateChanged(errorCss, false);
    	tf_id.getStyleClass().add("input-check");
    	tf_id.pseudoClassStateChanged(errorCss, false);
    	
    	//#602 - 視窗多國語系修改
    	cb_type.setCellFactory(lv -> new StringPropertyCell());
    	cb_type.setButtonCell(new StringPropertyCell());
    	cb_type.setItems(Type_list); 
    	
    	ELogType[] logTypes = ELogType.values();
    	for (int i=0; i<logTypes.length; i++) {
    		ELogType type = logTypes[i];
    		
    		StringProperty sp = new SimpleStringProperty("");
    		Type_list.add(sp);

    		// build cache info
    		logTypeCbItemIdxList.add(type);        		
    		logTypeStringPropertyMap.put(type, sp);
    		
    		switch(type) {
			case HARDWARE_ERR:
				sp.bind(I18N.createStringBinding("log.type.hw_err"));				
				break;
			case OPERATION:
				sp.bind(I18N.createStringBinding("log.type.oper"));
				break;
			case SOFTWARE_ERR:
				sp.bind(I18N.createStringBinding("log.type.sw_err"));
				break;
			default:
				break;    			
    		}    	
    	}
       	
    	//#602 - 視窗多國語系修改
    	cb_action.setCellFactory(lv -> new StringPropertyCell());
    	cb_action.setButtonCell(new StringPropertyCell());
    	cb_action.setItems(Action_list); 
    	

    	EAction[] actions = EAction.values();
    	for (int i=0; i<actions.length; i++) {
    		EAction action = actions[i];
    		
    		StringProperty sp = new SimpleStringProperty("");
    		Action_list.add(sp);

    		// build cache info
    		actionCbItemIdxList.add(action);        		
    		actionStringPropertyMap.put(action, sp);
    		
    		switch(action) {
			case APPLY_PROTOCOL:
				sp.bind(I18N.createStringBinding("log.action.apply_protocol"));
				break;
			case BACKUP:
				sp.bind(I18N.createStringBinding("log.action.backup"));
				break;
			case CALIBRATE:
				sp.bind(I18N.createStringBinding("log.action.calibrate"));
				break;
			case CANCEL:
				sp.bind(I18N.createStringBinding("log.action.cancel"));
				break;
			case CHANGE:
				sp.bind(I18N.createStringBinding("log.action.change"));
				break;
			case CLONE:
				sp.bind(I18N.createStringBinding("log.action.clone"));
				break;
			case CREATE:
				sp.bind(I18N.createStringBinding("log.action.create"));
				break;
			case DELETE:
				sp.bind(I18N.createStringBinding("log.action.delete"));
				break;
			case ERROR:
				sp.bind(I18N.createStringBinding("log.action.error"));
				break;
			case EXPORT:
				sp.bind(I18N.createStringBinding("log.action.export"));
				break;
			case EXPORT_EXCEL:
				sp.bind(I18N.createStringBinding("log.action.export_excel"));
				break;
			case IMPORT:
				sp.bind(I18N.createStringBinding("log.action.import"));
				break;
			case INSERT:
				sp.bind(I18N.createStringBinding("log.action.insert"));
				break;
			case LOGIN:
				sp.bind(I18N.createStringBinding("log.action.login"));
				break;
			case LOGOUT:
				sp.bind(I18N.createStringBinding("log.action.logout"));
				break;
			case MODIFY:
				sp.bind(I18N.createStringBinding("log.action.modify"));
				break;
			case PAUSE:
				sp.bind(I18N.createStringBinding("log.action.pause"));
				break;
			case PERMISSION:
				sp.bind(I18N.createStringBinding("log.action.permission"));
				break;
			case REPORT:
				sp.bind(I18N.createStringBinding("log.action.report"));
				break;
			case RESUME:
				sp.bind(I18N.createStringBinding("log.action.resume"));
				break;
			case RUN:
				sp.bind(I18N.createStringBinding("log.action.run"));
				break;
			case SAVE:
				sp.bind(I18N.createStringBinding("log.action.save"));
				break;
			case STOP:
				sp.bind(I18N.createStringBinding("log.action.stop"));
				break;
			case UPDATE:
				sp.bind(I18N.createStringBinding("log.action.update"));
				break;
			default:
				break;
    			
    		}    	
    	}
    	    	    	
    	//#602 - 視窗多國語系修改
    	cb_source.setCellFactory(lv -> new StringPropertyCell());
    	cb_source.setButtonCell(new StringPropertyCell());
    	cb_source.setItems(source_list);
    	
    	for (int i=0; i<sourceCbItemIdxList.length; i++) {
    		StringProperty sp = new SimpleStringProperty("");
    		source_list.add(sp);
    		sp.bind(I18N.createStringBinding("auditlog.src."+sourceCbItemIdxList[i]));
    	}
    	
    	
    	
    	cb_username.setItems(UserName_list);
    	//initUserList();
    	
    	cb_dexiphersn.setItems(DexipherSN_list);
    	//initDexipherSNList();
    	
    	cb_instrumentsn.setItems(InstrumentSN_list);
    	//initInstrumentSNList();
    	
    	//
    	dp_datefrom.setConverter(new StringConverter<LocalDate>() {
        	//#551 - 所有時區統一美式顯示:”月/日/年,時間
        	DateTimeFormatter formatter = DeXipherSettings.getInstance().getDateFormatter();
    		
    		@Override 
    	     public String toString(LocalDate date) {
    	         if (date != null) {
    	             return formatter.format(date);
    	         } else {
    	             return "";
    	         }
    	     }

    	     @Override 
    	     public LocalDate fromString(String string) {
    	         if (string != null && !string.isEmpty()) {
    	             return LocalDate.parse(string, formatter);
    	         } else {
    	             return null;
    	         }
    	     }
    	});
    	
    	dp_dateto.setConverter(new StringConverter<LocalDate>() {
        	//#551 - 所有時區統一美式顯示:”月/日/年,時間
        	DateTimeFormatter formatter = DeXipherSettings.getInstance().getDateFormatter();
    		
    		@Override 
    	     public String toString(LocalDate date) {
    	         if (date != null) {
    	             return formatter.format(date);
    	         } else {
    	             return "";
    	         }
    	     }

    	     @Override 
    	     public LocalDate fromString(String string) {
    	         if (string != null && !string.isEmpty()) {
    	             return LocalDate.parse(string, formatter);
    	         } else {
    	             return null;
    	         }
    	     }
    	});
    	
    	// 
    	UI_TableSetting();
    	
    	//
    	registSearchBtn();
    	registResetBtn();
    }

    private void UI_TableSetting() {
    	
    	tb_table.setPlaceholder(new Label(""));
    	
    	//
    	tb_table.setItems(LogInfoRecord);

    	//
    	tc_time.setCellValueFactory(cellData -> cellData.getValue().timeProperty());
		//#551 - 所有時區統一美式顯示:”月/日/年,時間
    	tc_time.setCellFactory(tc-> new TableCell<LogInfo, LocalDateTime>(){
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
    	tc_id.setCellValueFactory(cellData -> cellData.getValue().IDProperty());
    	tc_readsn.setCellValueFactory(cellData -> cellData.getValue().ReaderSNProperty());
    	tc_swsn.setCellValueFactory(cellData -> cellData.getValue().SoftwareSNProperty());
    	tc_type.setCellValueFactory(cellData -> cellData.getValue().TypeProperty());
    	tc_username.setCellValueFactory(cellData -> cellData.getValue().UserNameProperty());
    	tc_source.setCellValueFactory(cellData -> cellData.getValue().SourceProperty());
    	tc_sourceid.setCellValueFactory(cellData -> cellData.getValue().SourceIDProperty());
    	tc_action.setCellValueFactory(cellData -> cellData.getValue().ActionProperty());
    	tc_detail.setCellValueFactory(cellData -> cellData.getValue().DetailProperty());
    }
    
    private void UI_ErrorInfoSetting_init() {

    	//
    	tb_errortable.setPlaceholder(new Label(""));
    	tb_errortable.setItems(ErrorInfoRecord);

    	//
    	tc_errorcode.setCellValueFactory(cellData -> cellData.getValue().ErrorCodeProperty());
    	tc_errorname.setCellValueFactory(cellData -> cellData.getValue().ErrorNameProperty());
    	tc_errorresolution.setCellValueFactory(cellData -> cellData.getValue().ResolutionProperty());
    }
    
    private void UI_LicenseInfoSetting_init() {
    	//
    	tb_license.setPlaceholder(new Label(""));
    	tb_license.setItems(LicenseInfoRecord);

    	//#363 - new pre-license flow 
    	tc_licenseCreator.setCellValueFactory(new PropertyValueFactory("creator"));
    	tc_licenseCompany.setCellValueFactory(new PropertyValueFactory("company"));
    	tc_licenseswname.setCellValueFactory(new PropertyValueFactory("swName"));
    	tc_licenseversion.setCellValueFactory(new PropertyValueFactory("swVersion"));
    	tc_licensetype.setCellValueFactory(new PropertyValueFactory("type"));
    	tc_licensedate.setCellValueFactory(new PropertyValueFactory("date"));
		//#551 - 所有時區統一美式顯示:”月/日/年,時間
    	tc_licensedate.setCellFactory(tc-> new TableCell<PreLicense, LocalDateTime>(){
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
    	
    	//
    	registLoadBtn();
    	registGenerateBtn();
    	
    	btn_generate.setDisable(true);
    	JavaFxObservable.valuesOf(tb_license.getSelectionModel().selectedItemProperty())
    	.doOnNext(item->{
    		btn_generate.setDisable(false);
    	})
    	.subscribe();
    	
    	JavaFxObservable.emitOnChanged(this.LicenseInfoRecord)
    	.doOnNext(list->{
    		if (list.isEmpty()) {
    			btn_generate.setDisable(true);
    		}
    	})
    	.subscribe();
    	
    }
    
    //
    private void registSearchBtn() {
    	JavaFxObservable.actionEventsOf(btn_search)
    	.doOnNext((ae)->{
    		logInfo_Search();
		})
		.subscribe();
    }
    
    private void registResetBtn() {
    	JavaFxObservable.actionEventsOf(btn_reset)
    	.observeOn(JavaFxScheduler.platform())
    	.doOnNext((ae)->{
    		tf_id.setText("");
    		tf_sourceid.setText("");
    		tf_detail.setText("");
    		
    		//#602 - 視窗多國語系修改
    		//tf_source.setText("");
    		this.cb_source.getSelectionModel().clearSelection();
    		
    		dp_datefrom.setValue(null);
    		dp_dateto.setValue(null);
    		
    		cb_username.getSelectionModel().clearSelection();
    		cb_type.getSelectionModel().clearSelection();
    		//cb_source.getSelectionModel().clearSelection();
    		cb_action.getSelectionModel().clearSelection();
    		cb_dexiphersn.getSelectionModel().clearSelection();
    		cb_instrumentsn.getSelectionModel().clearSelection();
    		
    	})
		.subscribe();
    }
    
    private void registLoadBtn() {
    	JavaFxObservable.actionEventsOf(btn_load)
    	.observeOn(JavaFxScheduler.platform())
    	.doOnNext((ae)->{
    		loadPreLicenseInfo();
		})
    	.doOnError(ex->{
    		DeXipherUtil.logAndShowErrorDialog(logger, "failed to load the pre-license", ex);
    	})
    	.retry()    	
		.subscribe();
    }
    
    private void registGenerateBtn() {
    	JavaFxObservable.actionEventsOf(btn_generate)
    	.observeOn(JavaFxScheduler.platform())
    	.doOnNext((ae)->{
    		generateLocalLicense();
		})
    	.doOnError(ex->{
    		DeXipherUtil.logAndShowErrorDialog(logger, "failed to generate the local license", ex);
    	})
    	.retry()
		.subscribe();
    }
    
    //#606 - Log訊息及Report支援多國語系
    private StringProperty getI18NLogMsg(String detail) {    	
    	if (null==detail) {
    		detail = "";
    	}    	
    	final String mark = "@@"; 
    	StringProperty detailSp = new SimpleStringProperty(detail);
    	
    	if (detail.startsWith(mark)) {
    		detail = detail.substring(mark.length());
    		String[] values = detail.split(",");
 
    		if (values.length>0) {
    			String msgKey = values[0].trim();
    			Object[] args = new String[values.length-1];    			
    			for (int i=0; i<args.length; i++) { args[i] = values[i+1].trim(); }
    			detailSp.bind(I18N.createStringBinding(msgKey, args));
    		}	
    	} 
    	return detailSp;
    }


    
    //
    private void logInfoRecord_Add(Log log) {
    	LogInfo data = new LogInfo();
    	data.setAction(transfromEAction(log.getAction()));
    	//#606 - Log訊息及Report支援多國語系
    	data.setDetail(getI18NLogMsg(log.getDetail()));
    	data.setID(log.getNickname());
    	data.setReaderSN(log.getInstrumentSn());
    	data.setSoftwareSN(log.getDexipherSn());
    	//#606 - Log訊息及Report支援多國語系
    	data.setSource(getI18NLogMsg(log.getSourceType()));
    	data.setSourceID(log.getSourceId());
    	//#551 - 所有時區統一美式顯示:”月/日/年,時間
    	data.timeProperty().set(ObjectConverter.convert(log.getCreatedTs(),LocalDateTime.class));
    	data.setType(transfromELogType(log.getLogType()));
    	data.setUserName(log.getAccount());
    	LogInfoRecord.add(data);
    }
    
    private LocalDate StrtoLocalDate(String Str_date) {
    	if(!Str_date.isEmpty()) {
    		return LocalDate.of(Integer.parseInt(Str_date.substring(0, 4)),
        			Integer.parseInt(Str_date.substring(4, 6)),
        			Integer.parseInt(Str_date.substring(6, 8)));
    	}
    	else
    		return null;
    }

    private void logInfo_Search() {
    	
    	//
		String nickname = tf_id.getText().isEmpty()?null:tf_id.getText();
		String readerSN = cb_instrumentsn.getValue();
		String dexipherSN = cb_dexiphersn.getValue();
		String userName = cb_username.getValue();
		String sourceID = tf_sourceid.getText().isEmpty()?null:tf_sourceid.getText();
		String detail = tf_detail.getText().isEmpty()?null:tf_detail.getText();
		ELogType type =  transtoELogType(cb_type.getSelectionModel().getSelectedIndex()); //#602 - 視窗多國語系修改
		//#606 - Log訊息及Report支援多國語系
		String source = (cb_source.getSelectionModel().getSelectedIndex()<0)?null:sourceCbItemIdxList[cb_source.getSelectionModel().getSelectedIndex()]; //#602 - 視窗多國語系修改
		EAction action = transtoEAction(cb_action.getSelectionModel().getSelectedIndex()); //#602 - 視窗多國語系修改

		// Assign to Search
		logger.info("=== log search conditions ===");
    	logger.info("TimeFrom : " + dp_datefrom.getValue());
    	logger.info("TimeTo : " + dp_dateto.getValue());
    	logger.info("NickName : " + nickname);
    	logger.info("Reader SN : " + readerSN);
    	logger.info("DexipherSN : " + dexipherSN);
    	logger.info("UserName : " + userName);
    	logger.info("SourceID : " + sourceID);
    	logger.info("Detail : " + detail);
    	logger.info("Type : " + type);
    	logger.info("Source : " + source);
    	logger.info("Action : " + action);
    	
    	//
    	LogInfoRecord.clear();
    	//#386: [CR20190104-8#2] System Info Workspace 中的 Log分頁，新增匯出Log 按鍵
    	btnExportLog.setDisable(true);
    	
    	//
    	Observable.just(1)
    	.doOnNext(n->UICoordinator.getInstance().showWaitingMasker(null, -1))
    	.observeOn(Schedulers.io())
    	//#602 - 視窗多國語系修改
    	.map(n->server.findByFilterLog(readerSN, dexipherSN, type, 
    			  "", source,
    			  action, detail, userName, 
    			  dp_datefrom.getValue(), dp_dateto.getValue(), nickname, sourceID))
    	.flatMap(Observable::fromIterable)
		.observeOn(JavaFxScheduler.platform())
		.doOnNext(this::logInfoRecord_Add)
		.doOnComplete(()->{
			UICoordinator.getInstance().hideWaitingMasker();
		})
		.doFinally(()->{
			//#368 - 在表格中，有時表頭與內容沒有對齊的現象
			TableUtils.refreshTable(this.tb_table,50);
			//#386: [CR20190104-8#2] System Info Workspace 中的 Log分頁，新增匯出Log 按鍵
			if (LogInfoRecord.size()>0)  btnExportLog.setDisable(false);
		})
		.doOnError(ex->{    
			UICoordinator.getInstance().hideWaitingMasker();
        	DeXipherUtil.logAndShowErrorDialog(logger,null,ex);
		})
    	.subscribe();

    }
    
    private void initUserList() {
    	UserName_list.clear();
    	Observable.just(1)
    	.observeOn(Schedulers.io())
    	.flatMap(e->Observable.fromIterable(server.findAllUsers()))
		.observeOn(JavaFxScheduler.platform())
		.subscribe(user->{
			UserName_list.add(user.getAccount());
		});
    }
    
    private void initInstrumentSNList() {
    	InstrumentSN_list.clear();
    	Observable.just(1)
    	.observeOn(Schedulers.io())
    	.flatMap(e->Observable.fromIterable(server.getInstrumentSNList()))
		.observeOn(JavaFxScheduler.platform())
		.subscribe(sn->{
			InstrumentSN_list.add(sn);
		});
    }
    
    private void initDexipherSNList() {
    	DexipherSN_list.clear();
    	Observable.just(1)
    	.observeOn(Schedulers.io())
    	.flatMap(e->Observable.fromIterable(server.getDexipherSNList()))
		.observeOn(JavaFxScheduler.platform())
		.subscribe(sn->{
			DexipherSN_list.add(sn);
		});
    }
    
    private void loadPreLicenseInfo() throws IOException {
    	
    	FileChooser fileChooser = new FileChooser();

        // Set extension filter
        FileChooser.ExtensionFilter extFilter = new FileChooser.ExtensionFilter("Pre-License Files (*.plic)", "*.plic");      
        fileChooser.getExtensionFilters().add(extFilter);
        
        // Set initial Directory Path
        File defaultDirectory = new File("c:/");
        fileChooser.setInitialDirectory(defaultDirectory);
        
        // Set Title
        fileChooser.setTitle("Select a pre-license File");

        // Show save file dialog
        File file = fileChooser.showOpenDialog(UICoordinator.getInstance().getMainStage());
        
        if (file != null) {
            // Make sure it has the correct extension
            if (!file.getPath().endsWith(".plic")) {
                file = new File(file.getPath() + ".plic");
            }
            loadLicenseDataformFile(file);
        }
    }
    
    private HashMap<PreLicense, String> preLicenseFileMap = new HashMap<>();
    
    private PreLicense findExistedPreLicense(String path) {
    	Set<PreLicense> preLicenses = preLicenseFileMap.keySet();
    	
    	for (PreLicense prelic: preLicenses) {
    		String prelicPath = preLicenseFileMap.get(prelic);
    		if (path.equals(prelicPath)) return prelic;
    	}
    	
    	return null;
    }
    
	private void loadLicenseDataformFile(File file) throws IOException {

		String path = file.getPath();
		PreLicense prelic = findExistedPreLicense(path);
		
		if (null==prelic) {
			String msg = CryptoUtil.decryptFile(path);
			logger.debug("pre license: {}", msg);
			Gson gson = new Gson();
			prelic = gson.fromJson(msg, PreLicense.class);
			LicenseInfoRecord.add(prelic);
			// keep pre-license & file path relation
			preLicenseFileMap.put(prelic, path);
		} else {
			DialogUtil.showGenericDialog(AlertType.WARNING, I18N.get("dialog.title.warn"), null, I18N.get("dialog.content.prelicense_existed"));
			this.tb_license.getSelectionModel().select(prelic);
		}
	}

    
    //#363 - new pre-license flow
	private void generateLocalLicense() throws IOException {

		PreLicense prelic = tb_license.getSelectionModel().getSelectedItem();

		if (prelic != null) {
			if (!checkValidDateforLicense(prelic.getDate(), 7)) {
				DialogUtil.showGenericDialog(AlertType.WARNING, I18N.get("dialog.title.warn"), null, I18N.get("dialog.content.prelicense_expired"));
				return;
			}

			if (!checkPreLicenseInfo(prelic)) {
				DialogUtil.showGenericDialog(AlertType.WARNING, I18N.get("dialog.title.warn"), null, I18N.get("dialog.content.prelicense_mismatch"));
				return;
			}
			
			saveLocallicensefile(prelic);
			deletePreLicenseFile(prelic);
			tb_license.getItems().remove(prelic);

			// log to server
			LogSummary serverLogger = UICoordinator.getInstance().getLogSummary();
			serverLogger.importPreLicense(server.getLoginUser(), prelic);

			DialogUtil.showGenericDialog(AlertType.INFORMATION, I18N.get("dialog.title.info"), null, I18N.get("dialog.content.prelicense_import_done"));
			
		}
	}
    
    private void deletePreLicenseFile(PreLicense prelic) {
		String path = preLicenseFileMap.get(prelic);
		File file = new File(path);
		file.delete();
	}

	private boolean checkValidDateforLicense(LocalDateTime Origin_Date, int valid_day) {
    	Advapi32Date obj_advapi = new Advapi32Date(Origin_Date, valid_day);
    	return obj_advapi.vaildDetectCheck();
    }
    
    private boolean checkPreLicenseInfo(PreLicense prelic) {
    	return LocalLicenseCheck.validateSoftwareInfo(prelic, 
    			"DeXipherII", 
    			VersionInfo.getInstance().getItem(Item.VERSION));    	
    }
    
    //#363 - new pre-license flow
    private void saveLocallicensefile(PreLicense prelic) throws IOException {

		// Check the License Folder exist
		File folder = new File(LicenseFolderPath);
		if(!folder.exists()) {
			folder.mkdirs();
		}
		
    	LocalLicense locallic = new LocalLicense();
    	locallic.setPreLicense(prelic);
    	locallic.setBindingInfo(CpuID.getCPU());
    	locallic.setDate(LocalDateTime.now());
    	
    	Gson gson = new Gson();
    	String msg = gson.toJson(locallic);
    	CryptoUtil.encrypt(msg, this.LocalLicensePath);
    }

    //#602 - 視窗多國語系修改
    private ELogType transtoELogType(int idx) {
    	
    	if (idx<0) return null;    	
    	return logTypeCbItemIdxList.get(idx);
    	
    }
    //#602 - 視窗多國語系修改
    private StringProperty transfromELogType(ELogType logtype) {    	
    	return this.logTypeStringPropertyMap.get(logtype);
    }
    //#602 - 視窗多國語系修改
    private EAction transtoEAction(int idx) {
    	
    	if (idx<0) return null;
    	return this.actionCbItemIdxList.get(idx);
    	
    }
    //#602 - 視窗多國語系修改
    private StringProperty transfromEAction(EAction actiontype) {
    	return this.actionStringPropertyMap.get(actiontype);
    }

    private void prepareErrorTable() {
    	ErrorInfo errInfo = null;
    	// data error
    	errInfo = new ErrorInfo();    	
		errInfo.setErrorCode("70000 - 70999");
		errInfo.ErrorNameProperty().bind(I18N.createStringBinding("errortable.data_error"));		
		errInfo.ResolutionProperty().bind(I18N.createStringBinding("errortable.data_error_desc"));				
		ErrorInfoRecord.add(errInfo);

    	// application error
    	errInfo = new ErrorInfo();    	
		errInfo.setErrorCode("50000 - 50999");
		errInfo.ErrorNameProperty().bind(I18N.createStringBinding("errortable.app_error"));			
		errInfo.ResolutionProperty().bind(I18N.createStringBinding("errortable.app_error_desc"));				
		ErrorInfoRecord.add(errInfo);

    	// reader error
    	errInfo = new ErrorInfo();    	
		errInfo.setErrorCode("30000 - 30999");
		errInfo.ErrorNameProperty().bind(I18N.createStringBinding("errortable.reader_error"));			
		errInfo.ResolutionProperty().bind(I18N.createStringBinding("errortable.reader_error_desc"));				
		ErrorInfoRecord.add(errInfo);
		
    	// system error
    	errInfo = new ErrorInfo();    	
		errInfo.setErrorCode("11000 - 11999");
		errInfo.ErrorNameProperty().bind(I18N.createStringBinding("errortable.system_error"));			
		errInfo.ResolutionProperty().bind(I18N.createStringBinding("errortable.system_error_desc"));				
		ErrorInfoRecord.add(errInfo);

    	// camera error
    	errInfo = new ErrorInfo();    	
		errInfo.setErrorCode("12000 - 12999");
		errInfo.ErrorNameProperty().bind(I18N.createStringBinding("errortable.camera_error"));			
		errInfo.ResolutionProperty().bind(I18N.createStringBinding("errortable.camera_error_desc"));				
		ErrorInfoRecord.add(errInfo);
    }
    
	@Override
	public void onFirstSelected() {
		super.onFirstSelected();
		prepareErrorTable();		
	}

	@Override
	public void onSelected() {
		super.onSelected();
		if (this.tab_monitor.isSelected()) {
			clientMonitorController.startUpdateTimer();
		}
		
		updateSystemInfo();
		
    	initUserList();
    	
    	initDexipherSNList();
    	
    	initInstrumentSNList();
		
	}

	@Override
	public void onDeselected() {
		super.onDeselected();
		clientMonitorController.stopUpdateTimer();	
	}
	@Override
	public void onClosed() {
		super.onClosed();
		clientMonitorController.stopUpdateTimer();			
	}
	//#602 - 視窗多國語系修改
	public static class StringPropertyCell extends ListCell<StringProperty> {

	    @Override
	    protected void updateItem(StringProperty item, boolean empty) {
	        super.updateItem(item, empty);
	        textProperty().unbind();
	        if (item != null && ! empty) {
	            textProperty().bind(item);
	        }
	    }

	}
}
