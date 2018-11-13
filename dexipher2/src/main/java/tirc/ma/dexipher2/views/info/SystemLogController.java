package tirc.ma.dexipher2.views.info;

import tirc.ma.dexipher2.DeXipherUtil;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.ServerManager;
import tirc.ma.dexipher2.tools.Advapi32Date;
import tirc.ma.dexipher2.tools.CpuID;
import tirc.ma.dexipher2.tools.DialogUtil;
import tirc.ma.dexipher2.tools.LicenseInfo;
import tirc.ma.dexipher2.tools.LicenseListWrapper;
import tirc.ma.dexipher2.tools.LocalLicense;
import tirc.ma.dexipher2.tools.LocalLicenseWrapper;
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
import tirc.ma.modules.reader.bmb.intf.RBGetInformationDone;
import tirc.ma.modules.reader.bmb.intf.RBGetInformationDone.RBInfoGetType;
import tirc.ma.modules.reader.bmb.intf.RBGetInformationDone.ReaderModel;
import tirc.ma.reader.ReaderManager;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.prefs.Preferences;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.Marshaller;
import javax.xml.bind.Unmarshaller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.reactivex.Observable;
import io.reactivex.rxjavafx.observables.JavaFxObservable;
import io.reactivex.rxjavafx.schedulers.JavaFxScheduler;
import io.reactivex.schedulers.Schedulers;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.css.PseudoClass;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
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
    private ObservableList<LicenseInfo> LicenseInfoRecord = FXCollections.observableArrayList();
	
	private ObservableList<String> Type_list = FXCollections.observableArrayList();
    //private ObservableList<String> Source_list = FXCollections.observableArrayList();
    private ObservableList<String> Action_list = FXCollections.observableArrayList();
    private ObservableList<String> DexipherSN_list = FXCollections.observableArrayList();
    private ObservableList<String> InstrumentSN_list = FXCollections.observableArrayList();
    private ObservableList<String> UserName_list = FXCollections.observableArrayList();
    
    private String[] Type_Items = new String[] {"Operation", "Hardware Error", "Software Error"};
    /*
    private String[] Source_Items = new String[] {"Protocol", "Panel", "Assay", "Calibration", "Account", "Setting"};
    private String[] Action_Items = new String[] {"Insert", "Update", "Delete", "Import", "Export", "Run", "Calibrate",
			"Login", "Logout", "Apply_Protocol", "Permission", "Report", "Export Excel",
			"Save", "Create", "Cancel", "Clone", "Modify", "Change", "Stop", "Resume", "Pause"};
    */
    //private String LoadLicenseFileKey = "PMS1_Test_Key";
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
    private ComboBox<String> cb_type;

    @FXML
    private ComboBox<String> cb_username;

    @FXML
    private TextField tf_source; //private ComboBox<String> cb_source;

    @FXML
    private TextField tf_sourceid;

    @FXML
    private ComboBox<String> cb_action;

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
    private TableColumn<LogInfo, String> tc_time;
    
    @FXML
    private TableColumn<LogInfo, String> tc_readsn;
    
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
    private TableView<LicenseInfo> tb_license;

    @FXML
    private TableColumn<LicenseInfo, String> tc_licensename;
    
    @FXML
    private TableColumn<LicenseInfo, String> tc_licenseswname;
    
    @FXML
    private TableColumn<LicenseInfo, String> tc_licenseversion;
    
    @FXML
    private TableColumn<LicenseInfo, String> tc_licensetype;
    
    @FXML
    private TableColumn<LicenseInfo, Number> tc_licensenumber;
    
    @FXML
    private TableColumn<LicenseInfo, LocalDateTime> tc_licensedate;
    
    @FXML
    private Button btn_load;

    @FXML
    private Button btn_generate;
    
    private ClientMonitorController clientMonitorController;
    
    private String preLicenseFilePath = "";
    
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
    	//UICoordinator.getInstance().registTextFeildWordLimit(tf_datefrom, UICoordinator.getInstance().DateTextFeildWordLimitSize);
    	//UICoordinator.getInstance().registTextFeildWordLimit(tf_dateend, UICoordinator.getInstance().DateTextFeildWordLimitSize);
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
    	lb_readerversion.textProperty().bind(I18N.createStringBinding("systemlog.reader_version_label")); //TODO
    	
    	tab_log.textProperty().bind(I18N.createStringBinding("systemlog.log_tab"));
    	dp_datefrom.promptTextProperty().bind(I18N.createStringBinding("systemlog.datefrom_textfeild"));
    	dp_dateto.promptTextProperty().bind(I18N.createStringBinding("systemlog.dateend_textfeild"));
    	tf_id.promptTextProperty().bind(I18N.createStringBinding("systemlog.id_textfeild"));
    	cb_instrumentsn.promptTextProperty().bind(I18N.createStringBinding("systemlog.instrument_sn_combobox"));
    	cb_dexiphersn.promptTextProperty().bind(I18N.createStringBinding("systemlog.dexipher_sn_combobox"));
    	cb_type.promptTextProperty().bind(I18N.createStringBinding("systemlog.type_combobox"));
    	cb_username.promptTextProperty().bind(I18N.createStringBinding("systemlog.user_name_combobox"));
    	//cb_source.promptTextProperty().bind(I18N.createStringBinding("systemlog.source_combobox"));
    	tf_sourceid.promptTextProperty().bind(I18N.createStringBinding("systemlog.source_id_textfeild"));
    	tf_detail.promptTextProperty().bind(I18N.createStringBinding("systemlog.detail_textfeild"));
    	//lb_to.textProperty().bind(I18N.createStringBinding("systemlog.to_label"));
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
    	tc_licensename.textProperty().bind(I18N.createStringBinding("systemlog.license_name_tablecolumn"));
    	tc_licenseswname.textProperty().bind(I18N.createStringBinding("systemlog.lic_software_name_tablecolumn"));
    	tc_licenseversion.textProperty().bind(I18N.createStringBinding("systemlog.lic_version_tablecolumn"));
    	tc_licensetype.textProperty().bind(I18N.createStringBinding("systemlog.lic_type_tablecolumn"));
    	tc_licensenumber.textProperty().bind(I18N.createStringBinding("systemlog.lic_number_tablecolumn"));
    	tc_licensedate.textProperty().bind(I18N.createStringBinding("systemlog.lic_date_tablecolumn"));
    	btn_load.textProperty().bind(I18N.createStringBinding("systemlog.load_btn"));
    	btn_generate.textProperty().bind(I18N.createStringBinding("systemlog.generate_btn"));
    	
    	tab_monitor.textProperty().bind(I18N.createStringBinding("systemlog.monitor_tab"));
    	
    }
    
    private void UI_TabAboutSetting_init() {
    	
    	//
    	//ahpane_about.setBackground(new Background(new BackgroundFill(Color.web("white"), CornerRadii.EMPTY, Insets.EMPTY)));
    	//ahpane_about.setStyle("-fx-border-color: grey;");
    	//ahpane_about.setStyle("-fx-border-color: lightgrey; -fx-border-width:0 1 1 1;");
    	
    	//
    	//TitleBorder info_Border = new TitleBorder();
    	//info_Border.titleProperty().bind(I18N.createStringBinding("systemlog.information_border"));
    	//info_Border.setContent(infoPane,0);
    	//infoRootPane.getChildren().add(info_Border);
    	
    	//tp_systemInfo.textProperty().bind(I18N.createStringBinding("systemlog.information_border"));
    	
    	//
		//AnchorPane.setLeftAnchor(info_Border, 30.0);
		//AnchorPane.setTopAnchor(info_Border, 15.0);
		
		//
		//AnchorPane.setRightAnchor(gd_table, 0.0);
		//AnchorPane.setLeftAnchor(gd_table, 20.0);
		//AnchorPane.setBottomAnchor(gd_table, 10.0);
		//AnchorPane.setTopAnchor(gd_table, 10.0);
		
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
        String swVer = String.format("%s (build:%s)", ver.getItem(Item.VERSION), ver.getItem(Item.REVISION));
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
    	
    	//
    	//ahpane_log.setBackground(new Background(new BackgroundFill(Color.web("white"), CornerRadii.EMPTY, Insets.EMPTY)));
    	//ahpane_log.setStyle("-fx-border-color: grey;");
    	//ahpane_log.setStyle("-fx-border-color: lightgrey; -fx-border-width:0 1 1 1;");
    	
    	//
    	//TitleBorder logbar_Border = new TitleBorder();
    	//logbar_Border.titleProperty().bind(I18N.createStringBinding("systemlog.filter_border"));
    	//logbar_Border.setContent(ahpane_bar,0);
    	//gd_logroot.add(logbar_Border,0,0);
    	
    	//
    	//AnchorPane.setRightAnchor(gd_bar, 10.0);
		//AnchorPane.setLeftAnchor(gd_bar, 10.0);
    	
    	logFilterPane.textProperty().bind(I18N.createStringBinding("systemlog.filter_border"));
    	
    	//
    	UI_BarDown_init();
    }
    
    private void UI_BarDown_init() {
    	
    	//
    	tf_sourceid.getStyleClass().add("input-check");
    	tf_sourceid.pseudoClassStateChanged(errorCss, false);
    	tf_detail.getStyleClass().add("input-check");
    	tf_detail.pseudoClassStateChanged(errorCss, false);
    	tf_id.getStyleClass().add("input-check");
    	tf_id.pseudoClassStateChanged(errorCss, false);
    	
    	//
    	//cb_type.prefWidthProperty().bind(ahpane_log.widthProperty().divide(6));
    	//cb_source.prefWidthProperty().bind(ahpane_log.widthProperty().divide(6));
    	//cb_action.prefWidthProperty().bind(ahpane_log.widthProperty().divide(6));
    	//cb_username.prefWidthProperty().bind(ahpane_log.widthProperty().divide(6));
    	//tf_sourceid.prefWidthProperty().bind(ahpane_log.widthProperty().divide(6));
    	//tf_detail.prefWidthProperty().bind(ahpane_log.widthProperty().divide(6));
    	
    	//
    	//dp_datefrom.prefWidthProperty().bind(ahpane_log.widthProperty().divide(8));
    	//dp_dateto.prefWidthProperty().bind(ahpane_log.widthProperty().divide(8));
    	//tf_id.prefWidthProperty().bind(ahpane_log.widthProperty().divide(5));
    	//cb_instrumentsn.prefWidthProperty().bind(ahpane_log.widthProperty().divide(5));
    	//cb_dexiphersn.prefWidthProperty().bind(ahpane_log.widthProperty().divide(5));
    	//btn_search.prefWidthProperty().bind(ahpane_log.widthProperty().divide(8));
    	//btn_reset.prefWidthProperty().bind(ahpane_log.widthProperty().divide(8));
    	
    	//
    	cb_type.setItems(Type_list);
    	Type_list.addAll(Type_Items);
    	
    	//cb_source.setItems(Source_list);
    	//Source_list.addAll(Source_Items);
    	
    	cb_action.setItems(Action_list);
    	
    	EAction[] actions = EAction.values();
    	for (int i=0; i<actions.length; i++) {
    		Action_list.addAll(actions[i].name());
    	}
    	
    	
    	cb_username.setItems(UserName_list);
    	initUserList();
    	
    	cb_dexiphersn.setItems(DexipherSN_list);
    	initDexipherSNList();
    	
    	cb_instrumentsn.setItems(InstrumentSN_list);
    	initInstrumentSNList();
    	
    	//
    	dp_datefrom.setConverter(new StringConverter<LocalDate>() {
    		DateTimeFormatter formatter = UICoordinator.getInstance().getGeneralDateTimeFormat();
    		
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
    		DateTimeFormatter formatter = UICoordinator.getInstance().getGeneralDateTimeFormat();
    		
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
    	tc_time.setCellValueFactory(cellData -> cellData.getValue().TimeProperty());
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
    	//ahpane_errorcode.setBackground(new Background(new BackgroundFill(Color.web("white"), CornerRadii.EMPTY, Insets.EMPTY)));
    	//ahpane_errorcode.setStyle("-fx-border-color: grey;");
    	//ahpane_errorcode.setStyle("-fx-border-color: lightgrey; -fx-border-width:0 1 1 1;");
    	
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
    	//ahpane_license.setStyle("-fx-border-color: lightgrey; -fx-border-width:0 1 1 1;");
    	
    	//
    	tb_license.setPlaceholder(new Label(""));
    	tb_license.setItems(LicenseInfoRecord);

    	//
    	tc_licensename.setCellValueFactory(cellData -> cellData.getValue().LicenseNameProperty());
    	tc_licenseswname.setCellValueFactory(cellData -> cellData.getValue().SwNameProperty());
    	tc_licenseversion.setCellValueFactory(cellData -> cellData.getValue().SwVersionProperty());
    	tc_licensetype.setCellValueFactory(cellData -> cellData.getValue().TypeProperty());
    	tc_licensedate.setCellValueFactory(cellData -> cellData.getValue().DateProperty());
    	tc_licensenumber.setCellValueFactory(cellData -> cellData.getValue().NumberProperty());
    	
    	tc_licensenumber.setVisible(false);
    	
    	//
    	registLoadBtn();
    	registGenerateBtn();
    }
    
    //
    private void registSearchBtn() {
    	JavaFxObservable.actionEventsOf(btn_search)
    	.observeOn(JavaFxScheduler.platform())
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
    		tf_source.setText(""); 
    		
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
		.subscribe();
    }
    
    private void registGenerateBtn() {
    	JavaFxObservable.actionEventsOf(btn_generate)
    	.observeOn(JavaFxScheduler.platform())
    	.doOnNext((ae)->{
    		generateLocalLicense();
		})
		.subscribe();
    }
    
    //
    private void logInfoRecord_Add(Log log) {
    	LogInfo data = new LogInfo();
    	data.setAction(transfromEAction(log.getAction()));
    	data.setDetail(log.getDetail());
    	data.setID(log.getNickname());
    	data.setReaderSN(log.getInstrumentSn());
    	data.setSoftwareSN(log.getDexipherSn());
    	data.setSource(log.getSourceType());
    	data.setSourceID(log.getSourceId());
    	data.setTime(log.getCreatedTs());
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

    private Boolean DateFormatCheck(String Str_date) {
    	if(Str_date.length()==0) {
    		return true;
    	}
    	else if(Str_date.length()!=8) {
    		return false;
    	}
    	else {
    		try {
    			StrtoLocalDate(Str_date);
    			return true;
    		}
    		catch (DateTimeException e) {
    			return false;
    		}
    	}
    }
    
    private void logInfo_Search() {
    	
    	/*
    	if(!DateFormatCheck(tf_datefrom.getText())) {
			tf_datefrom.setStyle("-fx-control-inner-background: lightcoral;");
			if(!DateFormatCheck(tf_dateend.getText()))
				tf_dateend.setStyle("-fx-control-inner-background: lightcoral;");
		}
		else if(!DateFormatCheck(tf_dateend.getText())) {
			tf_dateend.setStyle("-fx-control-inner-background: lightcoral;");
		}
		else {
			// clear
			tf_datefrom.setStyle("-fx-control-inner-background: white;");
			tf_dateend.setStyle("-fx-control-inner-background: white;");

			
		}
    	*/
    	
    	//
		String nickname = tf_id.getText().isEmpty()?null:tf_id.getText();
		String readerSN = cb_instrumentsn.getValue();
		String dexipherSN = cb_dexiphersn.getValue();
		String userName = cb_username.getValue();
		String sourceID = tf_sourceid.getText().isEmpty()?null:tf_sourceid.getText();
		String detail = tf_detail.getText().isEmpty()?null:tf_detail.getText();
		String type = cb_type.getValue();
		String source = tf_source.getText(); //cb_source.getValue();
		String action = cb_action.getValue();

		// Assign to Search
    	System.out.println("TimeFrom : " + dp_datefrom.getValue());
    	System.out.println("TimeTo : " + dp_dateto.getValue());
    	System.out.println("NickName : " + nickname);
    	System.out.println("Reader SN : " + readerSN);
    	System.out.println("Dexipher SE SN : " + dexipherSN);
    	System.out.println("User Name : " + userName);
    	System.out.println("Source ID : " + sourceID);
    	System.out.println("Detail : " + detail);
    	System.out.println("Type : " + type);
    	System.out.println("Owner : " + source);
    	System.out.println("Group : " + action);
    	
    	//
    	LogInfoRecord.clear();

    	//
    	Observable.fromIterable(server.findByFilterLog(readerSN, dexipherSN, transtoELogType(type), 
    			  "", source,
    			  transtoEAction(action), detail, userName, 
    			  dp_datefrom.getValue(), dp_dateto.getValue(), nickname, sourceID))  
    	.subscribeOn(Schedulers.io())
		.observeOn(JavaFxScheduler.platform())
    	.subscribe(resp->{
    		logInfoRecord_Add(resp);
    	});
    }
    
    private void initUserList() {
    	Observable.fromIterable(server.findAllUsers())
		.subscribeOn(Schedulers.io())
		.observeOn(JavaFxScheduler.platform())
		.subscribe(user->{
			UserName_list.add(user.getAccount());
		});
    }
    
    private void initInstrumentSNList() {
    	Observable.fromIterable(server.getInstrumentSNList())
		.subscribeOn(Schedulers.io())
		.observeOn(JavaFxScheduler.platform())
		.subscribe(sn->{
			InstrumentSN_list.add(sn);
		});
    }
    
    private void initDexipherSNList() {
    	Observable.fromIterable(server.getDexipherSNList())
		.subscribeOn(Schedulers.io())
		.observeOn(JavaFxScheduler.platform())
		.subscribe(sn->{
			DexipherSN_list.add(sn);
		});
    }
    
    private void loadPreLicenseInfo() {
    	
    	FileChooser fileChooser = new FileChooser();

        // Set extension filter
        FileChooser.ExtensionFilter extFilter = new FileChooser.ExtensionFilter("License files (*.lic)", "*.lic");      
        fileChooser.getExtensionFilters().add(extFilter);
        
        // Set initial Directory Path
        File defaultDirectory = new File("c:/");
        fileChooser.setInitialDirectory(defaultDirectory);
        
        // Set Title
        fileChooser.setTitle("Select File Path");

        // Show save file dialog
        File file = fileChooser.showOpenDialog(UICoordinator.getInstance().getMainStage());
        
        if (file != null) {
            // Make sure it has the correct extension
            if (!file.getPath().endsWith(".lic")) {
                file = new File(file.getPath() + ".lic");
            }
            loadLicenseDataformFile(file);
        }
    }
    
	private void loadLicenseDataformFile(File file) {
		try {
			// File read
			BufferedReader buf_read = new BufferedReader(new FileReader(file.getPath()));
			String str_tmp = buf_read.readLine();
			buf_read.close();

			// Decrypt
			String text_file = CryptoUtil.decrypt(str_tmp);
			logger.debug("pre license: {}", text_file);

			// Save the load path
			setLicenseFilePath(file);

			//
			JAXBContext context = JAXBContext.newInstance(LicenseListWrapper.class);
			Unmarshaller um = context.createUnmarshaller();

			InputStream stream = new ByteArrayInputStream(text_file.getBytes(StandardCharsets.UTF_8.name()));
			LicenseListWrapper wrapper = (LicenseListWrapper) um.unmarshal(stream);

			LicenseInfoRecord.clear();
			if (null==wrapper.getLicenses() || wrapper.getLicenses().isEmpty()) {
				DialogUtil.showGenericDialog(AlertType.INFORMATION, "Information", null, "there is no license in the pre-license file");
			} else {
				LicenseInfoRecord.addAll(wrapper.getLicenses());
			}

		} catch (Exception e) {
			DeXipherUtil.logAndShowErrorDialog(logger, "failed to load license file", e);
		}
	}
	
	
    private void setLicenseFilePath(File file) {
    	preLicenseFilePath = file.getPath();
    }
    
    
    private File getLicenseFilePath() {
    	return new File(preLicenseFilePath);
    }
    
	
    private void generateLocalLicense() {
    	
    	LicenseInfo selectedLicense = tb_license.getSelectionModel().getSelectedItem();
    	
    	if(selectedLicense!=null) {
    		if(checkValidDateforLicense(selectedLicense.getDate(), 7)) {
    		
    			/*
    			FileChooser fileChooser = new FileChooser();

    			// Set extension filter
    			FileChooser.ExtensionFilter extFilter = new FileChooser.ExtensionFilter("License files (*.lic)", "*.lic");      
    			fileChooser.getExtensionFilters().add(extFilter);
        
    			// Set initial Directory Path
    			File defaultDirectory = new File("c:/");
    			fileChooser.setInitialDirectory(defaultDirectory);
        
    			// Set Title
    			fileChooser.setTitle("Select File Path");

    			// Show save file dialog
    			File file = fileChooser.showSaveDialog(UICoordinator.getInstance().getMainStage());
        		*/
    			
    			File file = new File(LocalLicensePath);
    			
    			if (file != null) {
    				
    				// Make sure it has the correct extension
    				if (!file.getPath().endsWith(".lic")) {
    					file = new File(file.getPath() + ".lic");
    				}
    				
    				// Check the License Folder exist
    				File LicenseFolder = new File(LicenseFolderPath);
    				if(!LicenseFolder.exists()) {
    					LicenseFolder.mkdir();
    				}
    				
    				//
    				saveLocallicensefile(selectedLicense,file);
    			}
    			
    			// Delete Item or change the information
    			tb_license.getItems().remove(tb_license.getSelectionModel().getSelectedIndex());
    			resaveLicensesFile();
    		}
    		else {
    			Alert alert = new Alert(AlertType.INFORMATION);
    			alert.setTitle("Invalid License");
    			alert.setHeaderText(null);
    			alert.setContentText("The License you selected is out of date!!");

    			alert.showAndWait();
    		}
    	} else {
    	
    		
    	}
    }
    
    private boolean checkValidDateforLicense(LocalDateTime Origin_Date, int valid_day) {
    	Advapi32Date obj_advapi = new Advapi32Date(Origin_Date, valid_day);
    	return obj_advapi.vaildDetectCheck();
    }
    
    private void saveLocallicensefile(LicenseInfo lic_data, File file) {
    	try {
    		
    		// Fill the Local License information
    		LocalLicense Data = LocalLicenseSet(lic_data);
    		
    		// XML
    		JAXBContext context = JAXBContext.newInstance(LocalLicenseWrapper.class);
            Marshaller m = context.createMarshaller();
            m.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);

            // Wrapping license data.
            LocalLicenseWrapper wrapper = new LocalLicenseWrapper();
            wrapper.setLicense(Data);
            
            StringWriter out = new StringWriter();
            m.marshal(wrapper, out);
            String OutputText = out.toString();
            
            System.out.println(OutputText);
            
            // writer key setting
            //String LocalLicense_Key = Data.getSwName() + Data.getVersion();
            
            WriteLicenseFile(file,OutputText);
            
    	} catch(Exception e) {
    		
    	}
    }
    
    private LocalLicense LocalLicenseSet(LicenseInfo Data) {
    	LocalLicense Data_new = new LocalLicense();
    	
    	Data_new.setSwName(Data.getSWName());
    	Data_new.setVersion(Data.getSwVersion());
    	Data_new.setType(Data.getType());
    	Data_new.setNumber(Data.getNumber());
    	
    	Data_new.setMACaddress(CpuID.getCPU());
    	
    	return Data_new;
    }
    
    private void resaveLicensesFile() {
    	try {
            JAXBContext context = JAXBContext.newInstance(LicenseListWrapper.class);
            Marshaller m = context.createMarshaller();
            m.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);

            // Wrapping our person data.
            LicenseListWrapper wrapper = new LicenseListWrapper();
            wrapper.setLicenses(LicenseInfoRecord);

            StringWriter out = new StringWriter();
            m.marshal(wrapper, out);
            String OutputText = out.toString();
            
            File file = getLicenseFilePath();
            
            WriteLicenseFile(file,OutputText);

        } catch (Exception e) { // catches ANY exception
            logger.error("failed to save license file", e);
        }
    }

    
    private void WriteLicenseFile(File file, String out_text) {
    	try{            
            CryptoUtil.encrypt(out_text, file.getCanonicalPath());
        }catch(IOException e){
        	logger.error("failed to write license file", e);
        }
    }
    
    //
    private ELogType transtoELogType(String type) {
    	if(type!=null) {
	    	if(type.equals(Type_Items[0])) {
	    		return ELogType.OPERATION;
	    	}
	    	else if(type.equals(Type_Items[1])) {
	    		return ELogType.HARDWARE_ERR;
	    	}
	    	else if (type.equals(Type_Items[2])) {
	    		return ELogType.SOFTWARE_ERR;
	    	}
	    	else {
	    		return null;
	    	}
    	}
    	else
    		return null;
    }
    
    private String transfromELogType(ELogType logtype) {
    	if(logtype==ELogType.OPERATION) {
    		return Type_Items[0];
    	}
    	else if(logtype==ELogType.HARDWARE_ERR) {
    		return Type_Items[1];
    	}
    	else if(logtype==ELogType.SOFTWARE_ERR) {
    		return Type_Items[2];
    	} else {
    		return new String("");
    	}
    }
    /*********************************************************
    private ESourceType transtoESourceType(String source) {
    	if(source!=null) {
	    	if(source.equals(Source_Items[0])) {
	    		return ESourceType.PROTOCOL;
	    	}
	    	else if(source.equals(Source_Items[1])) {
	    		return ESourceType.PANEL;
	    	}
	    	else if(source.equals(Source_Items[2])) {
	    		return ESourceType.ASSAY;
	    	}
	    	else if(source.equals(Source_Items[3])) {
	    		return ESourceType.CALIBRATION;
	    	}
	    	else if(source.equals(Source_Items[4])) {
	    		return ESourceType.ACCOUNT;
	    	}
	    	else if(source.equals(Source_Items[5])) {
	    		return ESourceType.SETTING;
	    	}
	    	else
	    		return null;
    	}
    	else
    		return null;
    }
    
    private String transfromESourceType(ESourceType sourcetype) {
    	if(sourcetype==ESourceType.PROTOCOL) {
    		return Source_Items[0];
    	}
    	if(sourcetype==ESourceType.PANEL) {
    		return Source_Items[1];
    	}
    	if(sourcetype==ESourceType.ASSAY) {
    		return Source_Items[2];
    	}
    	if(sourcetype==ESourceType.CALIBRATION) {
    		return Source_Items[3];
    	}
    	if(sourcetype==ESourceType.ACCOUNT) {
    		return Source_Items[4];
    	}
    	if(sourcetype==ESourceType.SETTING) {
    		return Source_Items[5];
    	}
    	else
    		return new String("");
    }
    ****************************************************************/
    
    private EAction transtoEAction(String action) {
    	if (null==action || action.isEmpty()) return null;
    	try {
    		EAction eAction = EAction.valueOf(action);
    		return eAction;
    	} catch (Exception e) {
    		return null;
    	}
    	
    	/*
    	if(action!=null) {
	    	if(action.equals(Action_Items[0])) {
	    		return EAction.INSERT;
	    	}
	    	else if(action.equals(Action_Items[1])) {
	    		return EAction.UPDATE;
	    	}
	    	else if(action.equals(Action_Items[2])) {
	    		return EAction.DELETE;
	    	}
	    	else if(action.equals(Action_Items[3])) {
	    		return EAction.IMPORT;
	    	}
	    	else if(action.equals(Action_Items[4])) {
	    		return EAction.EXPORT;
	    	}
	    	else if(action.equals(Action_Items[5])) {
	    		return EAction.RUN;
	    	}
	    	else if(action.equals(Action_Items[6])) {
	    		return EAction.CALIBRATE;
	    	}
	    	else if(action.equals(Action_Items[7])) {
	    		return EAction.LOGIN;
	    	}
	    	else if(action.equals(Action_Items[8])) {
	    		return EAction.LOGOUT;
	    	}
	    	else if(action.equals(Action_Items[9])) {
	    		return EAction.APPLY_PROTOCOL;
	    	}
	    	else if(action.equals(Action_Items[10])) {
	    		return EAction.PERMISSION;
	    	}
	    	else if(action.equals(Action_Items[11])) {
	    		return EAction.REPORT;
	    	}
	    	else if(action.equals(Action_Items[12])) {
	    		return EAction.EXPORT_EXCEL;
	    	}
	    	else if(action.equals(Action_Items[13])) {
	    		return EAction.SAVE;
	    	}
	    	else if(action.equals(Action_Items[14])) {
	    		return EAction.CREATE;
	    	}
	    	else if(action.equals(Action_Items[15])) {
	    		return EAction.CANCEL;
	    	}
	    	else if(action.equals(Action_Items[16])) {
	    		return EAction.CLONE;
	    	}
	    	else if(action.equals(Action_Items[17])) {
	    		return EAction.MODIFY;
	    	}
	    	else if(action.equals(Action_Items[18])) {
	    		return EAction.CHANGE;
	    	}
	    	else if(action.equals(Action_Items[19])) {
	    		return EAction.STOP;
	    	}
	    	else if(action.equals(Action_Items[20])) {
	    		return EAction.RESUME;
	    	}
	    	else if(action.equals(Action_Items[21])) {
	    		return EAction.PAUSE;
	    	}
	    	else
	    		return null;
    	}
    	else
    		return null;
    	*/
    }
    
    private String transfromEAction(EAction actiontype) {
    	String result = "";
    	
    	if (null!=actiontype) {
    		result = actiontype.name();
    	}
    	
    	return result;
    	
    	/*
    	if(actiontype==EAction.INSERT) {
    		return Action_Items[0];
    	}
    	else if(actiontype==EAction.UPDATE) {
    		return Action_Items[1];
    	}
    	else if(actiontype==EAction.DELETE) {
    		return Action_Items[2];
    	}
    	else if(actiontype==EAction.IMPORT) {
    		return Action_Items[3];
    	}
    	else if(actiontype==EAction.EXPORT) {
    		return Action_Items[4];
    	}
    	else if(actiontype==EAction.RUN) {
    		return Action_Items[5];
    	}
    	else if(actiontype==EAction.CALIBRATE) {
    		return Action_Items[6];
    	}
    	else if(actiontype==EAction.LOGIN) {
    		return Action_Items[7];
    	}
    	else if(actiontype==EAction.LOGOUT) {
    		return Action_Items[8];
    	}
    	else if(actiontype==EAction.APPLY_PROTOCOL) {
    		return Action_Items[9];
    	}
    	else if(actiontype==EAction.PERMISSION) {
    		return Action_Items[10];
    	}
    	else if(actiontype==EAction.REPORT) {
    		return Action_Items[11];
    	}
    	else if(actiontype==EAction.EXPORT_EXCEL) {
    		return Action_Items[12];
    	}
    	else if(actiontype==EAction.SAVE) {
    		return Action_Items[13];
    	}
    	else if(actiontype==EAction.CREATE) {
    		return Action_Items[14];
    	}
    	else if(actiontype==EAction.CANCEL) {
    		return Action_Items[15];
    	}
    	else if(actiontype==EAction.CLONE) {
    		return Action_Items[16];
    	}
    	else if(actiontype==EAction.MODIFY) {
    		return Action_Items[17];
    	}
    	else if(actiontype==EAction.CHANGE) {
    		return Action_Items[18];
    	}
    	else if(actiontype==EAction.STOP) {
    		return Action_Items[19];
    	}
    	else if(actiontype==EAction.RESUME) {
    		return Action_Items[20];
    	}
    	else if(actiontype==EAction.PAUSE) {
    		return Action_Items[21];
    	}
    	else
    		return new String("");
    	*/
    }

	@Override
	public void onSelected() {
		super.onSelected();
		if (this.tab_monitor.isSelected()) {
			clientMonitorController.startUpdateTimer();
		}
		
		updateSystemInfo();
		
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
    
   
}
