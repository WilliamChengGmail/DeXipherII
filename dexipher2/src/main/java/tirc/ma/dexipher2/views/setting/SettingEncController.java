package tirc.ma.dexipher2.views.setting;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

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
import javafx.scene.control.Tab;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.stage.FileChooser;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.ServerManager;
import tirc.ma.dexipher2.components.TitleBorder;
import tirc.ma.dexipher2.tools.AssayConvUtil;
import tirc.ma.dexipher2.tools.KitEncHeaderBead;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher2.views.wm.WorkspaceController;
import tirc.ma.dexipher_model.ERecognitionVersion;
import tirc.ma.dexipher_model.KitEnc;
import tirc.tool.rdbasst.ObjectConverter;

public class SettingEncController extends WorkspaceController {
	
	private static final Logger logger = LoggerFactory.getLogger(SettingEncController.class);

	public static final String FXML_PATH = "fxml/setting/SettingENC.fxml";

	private ServerManager server = UICoordinator.getInstance().getServerManager();
	
	private ObservableList<KitEncInfo> KitEncInfoList = FXCollections.observableArrayList();

    @FXML
    private AnchorPane ahpane_root;
    
    @FXML
    private GridPane gd_root;

    @FXML
    private AnchorPane ahpane_table;

    @FXML
    private Button btn_import;

    @FXML
    private TableView<KitEncInfo> tb_history;
    
    @FXML
    private TableColumn<KitEncInfo, String> tc_importtime;
    
    @FXML
    private TableColumn<KitEncInfo, String> tc_expirationdata;

    @FXML
    private TableColumn<KitEncInfo, String> tc_kitname;
    
    @FXML
    private TableColumn<KitEncInfo, String> tc_lotno;
    
    @FXML
    private TableColumn<KitEncInfo, String> versionTableColumn;

	private Disposable prevRefresh;

	private Tab ownerTab;

	private Object workspace;

    @FXML
   	private void initialize() {
    	
    	UI_Background_init();
    	UI_Table_init();
    	UI_Button_init();
    	UI_TextLanguage_init();
    }
    
    //
    private void UI_Background_init() {

    	AnchorPane.setRightAnchor(ahpane_root, 0.0);
		AnchorPane.setLeftAnchor(ahpane_root, 0.0);
		AnchorPane.setTopAnchor(ahpane_root, 0.0);
		AnchorPane.setBottomAnchor(ahpane_root, 0.0);

    	//ahpane_root.setBackground(new Background(new BackgroundFill(Color.web("white"), CornerRadii.EMPTY, Insets.EMPTY)));
    	//ahpane_root.setStyle("-fx-border-color: grey;");
    	//ahpane_root.setStyle("-fx-border-color: lightgrey; -fx-border-width:0 1 1 1;");
    }
    
    private void UI_TextLanguage_init() {

    	// I18N Setting
    	btn_import.textProperty().bind(I18N.createStringBinding("setting.enc.import_btn"));
    	tc_importtime.textProperty().bind(I18N.createStringBinding("setting.enc.import_time_table_column"));
    	tc_expirationdata.textProperty().bind(I18N.createStringBinding("setting.enc.expiration_data_table_column"));
    	tc_kitname.textProperty().bind(I18N.createStringBinding("setting.enc.kit_name_table_column"));
    	tc_lotno.textProperty().bind(I18N.createStringBinding("setting.enc.lot_no_table_column"));
    	versionTableColumn.textProperty().bind(I18N.createStringBinding("setting.enc.version_table_column")); //#365 - support v7 kitEnc

    }
    
    private void UI_Table_init() {
    	
    	tb_history.setPlaceholder(new Label(""));
    	
    	//
    	TitleBorder history_Border = new TitleBorder();
    	history_Border.titleProperty().bind(I18N.createStringBinding("setting.enc.history_border"));
    	history_Border.setContent(ahpane_table,0);
    	gd_root.add(history_Border, 0, 0);
    	
    	AnchorPane.setRightAnchor(tb_history, 15.0);
		AnchorPane.setLeftAnchor(tb_history, 15.0);
		AnchorPane.setTopAnchor(tb_history, 10.0);
		AnchorPane.setBottomAnchor(tb_history, 10.0);
		
		tb_history.prefHeightProperty().bind(ahpane_root.heightProperty());

		//
		tb_history.setItems(KitEncInfoList);

    	//
		tc_importtime.setCellValueFactory(cellData -> cellData.getValue().ImportTimeProperty());
		tc_expirationdata.setCellValueFactory(cellData -> cellData.getValue().ExpirationDateProperty());
		tc_kitname.setCellValueFactory(cellData -> cellData.getValue().KitNameProperty());
		tc_lotno.setCellValueFactory(cellData -> cellData.getValue().LotNoProperty());
		versionTableColumn.setCellValueFactory(cellData->cellData.getValue().versionProperty()); //#365 - support v7 kitEnc
		
		//
		//tableRefresh();  //由上層呼叫
    }
    
    private void UI_Button_init() {
    	
    	double width_ratio = 0.12;
    	double height_ratio = 0.05;
    	double maxHeight = 40;
    	double maxWidth = 100;
    	
    	btn_import.prefWidthProperty().bind(ahpane_root.prefWidthProperty().multiply(width_ratio));
    	btn_import.prefHeightProperty().bind(ahpane_root.prefHeightProperty().multiply(height_ratio));
    	btn_import.setMaxHeight(maxHeight);
    	btn_import.setMaxWidth(maxWidth);
    	
    	registImportBtn();
    }
    
    //
    private void registImportBtn() {
    	JavaFxObservable.actionEventsOf(btn_import)
    	.observeOn(JavaFxScheduler.platform())
    	.map(ae->FileDirPathWindow_Open(
    			I18N.get("filedialog.title.import_enc"), //#393: 多國語言修正
    			"*.enc", 
    			"Import files (*.enc)"))
    	.filter(file->file.isPresent())
		.subscribe(file->{
			if(kitENC_DecodeFunc(file.get())) {
				tableRefresh();
			}
		});
    }
    
    //
    private Optional<File> FileDirPathWindow_Open(String Title_Name,String FileType,String FileType_Describe) {
    	    	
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

        return Optional.ofNullable(file);
    }
    
    private Boolean kitENC_DecodeFunc(File file){
    	
    	byte[] getBytes = {};
    	try {
	        getBytes = new byte[(int) file.length()];
	        InputStream is = new FileInputStream(file);
	        is.read(getBytes);
	        is.close();
	        
	        // kit name
	        int begin = 0;  
	        byte[] kitNameBytes = new byte[200];
	        for(int idx=0;idx<kitNameBytes.length-2;idx++) {
	        	int offset = (begin + idx);
	        	kitNameBytes[idx] = getBytes[offset];
	        	if((getBytes[offset]==0) && (getBytes[offset+1]==0))
	        		break;
	        }
	        String KitName = new String(kitNameBytes,"utf-16le");
	        logger.info("imported kitenc info, KitName:{}", KitName);
	        
	        // lot number
	        begin = 200;  
	        byte[] lotNumberBytes = new byte[40];
	        for(int idx=0;idx<lotNumberBytes.length-2;idx++) {
	        	int offset = (begin + idx);
	        	lotNumberBytes[idx] = getBytes[offset];
	        	if((getBytes[offset]==0) && (getBytes[offset+1]==0))
	        		break;
	        }
	        logger.info("imported kitenc info, LotNumber:{}", new String(lotNumberBytes,"utf-16le"));
	        
	        // app name
	        begin = 240;
	        byte[] appNameBytes = new byte[40];
	        for(int idx=0;idx<appNameBytes.length-2;idx++) {
	        	int offset = (begin + idx);
	        	appNameBytes[idx] = getBytes[offset];
	        	if((getBytes[offset]==0) && (getBytes[offset+1]==0)) //#378 - KRASPlus APP enc 解析 appname 缺少 _APP 字串
	        		break;
	        }
	        logger.info("imported kitenc info, AppName:{}", new String(appNameBytes,"utf-16le"));
	        
	        // major version
	        byte[] version_major1 = new byte[4];
	        for(int idx=0;idx<4;idx++)
	        	version_major1[idx] = getBytes[idx+280];
	        logger.info("imported kitenc info, Major1 version:{}", BytetoInteger32(version_major1));
	        
	        // minor version
	        byte[] version_minor = new byte[4];
	        for(int idx=0;idx<4;idx++)
	        	version_minor[idx] = getBytes[idx+284];
	        logger.info("imported kitenc info, Minor version:{}", BytetoInteger32(version_minor));
	        
	        // minor2 version
	        byte[] version_minor2 = new byte[4];
	        for(int idx=0;idx<4;idx++)
	        	version_minor2[idx] = getBytes[idx+288];
	        logger.info("imported kitenc info, Minor2 version:{}", BytetoInteger32(version_minor2));
	        
	        // branch version
	        byte[] version_branch = new byte[4];
	        for(int idx=0;idx<4;idx++)
	        	version_branch[idx] = getBytes[idx+292];
	        logger.info("imported kitenc info, Branch version:{}", BytetoInteger32(version_branch));
	        
	        // KIT
	        byte[] KitID = new byte[4];
	        for(int idx=0;idx<4;idx++)
	        	KitID[idx] = getBytes[idx+296];
	        
	        // LOT1
	        byte[] LotID1 = new byte[4];
	        for(int idx=0;idx<4;idx++)
	        	LotID1[idx] = getBytes[idx+300];

	        // LOT2
	        byte[] LotID2 = new byte[4];
	        for(int idx=0;idx<4;idx++)
	        	LotID2[idx] = getBytes[idx+304];

	        
	        //#365 - support v7 kitEnc
	        KitEncHeaderBead kitBead = new KitEncHeaderBead(BytetoInteger32(KitID));
	        logger.info("Kit Bead V7:{} Code:{}", kitBead.isV7(), kitBead.getCode());
	        
	        KitEncHeaderBead lot1Bead = new KitEncHeaderBead(BytetoInteger32(LotID1));
	        logger.info("Lot1 Bead V7:{} Code:{}", lot1Bead.isV7(), lot1Bead.getCode());
	        
	        KitEncHeaderBead lot2Bead = new KitEncHeaderBead(BytetoInteger32(LotID2));
	        logger.info("Lot2 Bead V7:{} Code:{}", lot2Bead.isV7(), lot2Bead.getCode());
	        
	        //
	        byte[] DeadLine_Year = new byte[4];
	        for(int idx=0;idx<4;idx++)
	        	DeadLine_Year[idx] = getBytes[idx+308];
	        logger.info("DeadLine Year:{}", BytetoInteger32(DeadLine_Year));
	        
	        //
	        byte[] DeadLine_Month = new byte[4];
	        for(int idx=0;idx<4;idx++)
	        	DeadLine_Month[idx] = getBytes[idx+312];
	        logger.info("DeadLine Month:{}", BytetoInteger32(DeadLine_Month));
	        
	        //
	        byte[] DeadLine_Day = new byte[4];
	        for(int idx=0;idx<4;idx++)
	        	DeadLine_Day[idx] = getBytes[idx+316];
	        logger.info("DeadLine Day:{}", BytetoInteger32(DeadLine_Day));

	        // new ENC Item
	        KitEnc ke = new KitEnc();
	        ke.setKitName(KitName);
	        ke.setLotNumber(new String(lotNumberBytes,"utf-16le"));
	        ke.setAppName(new String(appNameBytes,"utf-16le"));
	        ke.setAppMajor1(BytetoInteger32(version_major1));
	        ke.setAppMinor1(BytetoInteger32(version_minor));
	        ke.setAppMinor2(BytetoInteger32(version_minor2));
	        ke.setAppBranch(BytetoInteger32(version_branch));
	        ke.setKitId(String.valueOf(kitBead.getCode())); //#365 - support v7 kitEnc
	        ke.setLotId1(lot1Bead.getCode()); //#365 - support v7 kitEnc
	        ke.setLotId2(lot2Bead.getCode()); //#365 - support v7 kitEnc
	        ke.setCreatedTs(ObjectConverter.convert(LocalDateTime.now(), String.class));
			ke.setExpirationDate(ObjectConverter.convert(LocalDate.of(BytetoInteger32(DeadLine_Year), 
																	BytetoInteger32(DeadLine_Month), 
																	BytetoInteger32(DeadLine_Day)), 
																	String.class));
			//#365 - support v7 kitEnc
			ERecognitionVersion version = (kitBead.isV7() || lot1Bead.isV7() || lot2Bead.isV7())?ERecognitionVersion.V7:ERecognitionVersion.V6;
			ke.setVersion(version);
			
			// 
			try {
				// create KitENC
				String id = server.createKitENC(ke);
				
				// get KitENC ID
				server.uploadKitEnc(id, new FileInputStream(file));
				
				return true;
			}
			catch(Exception e) {
				logger.error("failed to decode the kitenc file", e);
				return false;
			}
		}
		catch (FileNotFoundException e) {
	        e.printStackTrace();
	        return false;
	    } catch (IOException e) {
	        e.printStackTrace();
	        return false;
	    }
    }
    
    private int BytetoInteger32(byte[] in_byte) {
		int result = 0;
		
		for(int i=3;i>=0;i--) {
			result <<= 8;
			result |= (int) in_byte[i] & 0xFF;
		}
		
		return result;
	}
    
    private void addItem(KitEnc enc) {
    	KitEncInfo item = new KitEncInfo();
    	
    	item.setImportTime(enc.getCreatedTs());
    	item.setExpirationDate(enc.getExpirationDate().substring(0, enc.getExpirationDate().indexOf(" ")));
    	item.setKitName(enc.getKitName());
    	item.setLotNo(enc.getLotNumber());
    	
    	//#365 - support v7 kitEnc
    	if (null==enc.getVersion() ||  ERecognitionVersion.V7 != enc.getVersion()) {
    		item.versionProperty().set(AssayConvUtil.getMicroDiscVersion(ERecognitionVersion.V6)); //#380: [CR20190104-7#2] DexipherII 程式出現V7字樣改為V8，V6字樣改為V5
    	} else {
       		item.versionProperty().set(AssayConvUtil.getMicroDiscVersion(ERecognitionVersion.V7)); //#380: [CR20190104-7#2] DexipherII 程式出現V7字樣改為V8，V6字樣改為V5 		
    	}
    	
    	KitEncInfoList.add(item);
    }
    
    public void tableRefresh() {
    	
    	if (null!=prevRefresh && !prevRefresh.isDisposed()) {
    		prevRefresh.dispose();
    	}
    	
    	KitEncInfoList.clear();
    	
    	prevRefresh = Observable.just(1)
    	.observeOn(Schedulers.io())
    	.flatMap(n->Observable.fromIterable(server.findKitEncIdList()))
    	.map(id->server.findKitEnc(id))
    	.doOnError(ex->logger.error("failed to refresh kit enc table", ex))
    	.observeOn(JavaFxScheduler.platform())
    	.subscribe(this::addItem);
    }

	@Override
	public void onSelected() {
		super.onSelected();
		tableRefresh();
	}

}
