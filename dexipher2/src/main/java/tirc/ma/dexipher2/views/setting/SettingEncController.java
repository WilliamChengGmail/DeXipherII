package tirc.ma.dexipher2.views.setting;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.reactivex.Observable;
import io.reactivex.disposables.Disposable;
import io.reactivex.rxjavafx.observables.JavaFxObservable;
import io.reactivex.rxjavafx.schedulers.JavaFxScheduler;
import io.reactivex.schedulers.Schedulers;
import javafx.beans.binding.StringBinding;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.stage.FileChooser;
import tirc.ma.dexipher2.DeXipherUtil;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.ServerManager;
import tirc.ma.dexipher2.components.TitleBorder;
import tirc.ma.dexipher2.tools.AssayConvUtil;
import tirc.ma.dexipher2.tools.DialogUtil;
import tirc.ma.dexipher2.tools.KitEncDecoder;
import tirc.ma.dexipher2.tools.KitEncHeaderBead;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher2.views.panel.PanelRecord;
import tirc.ma.dexipher2.views.wm.ChildWindow;
import tirc.ma.dexipher2.views.wm.WorkspaceController;
import tirc.ma.dexipher_config.DeXipherSettings;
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
    private TableColumn<KitEncInfo, LocalDateTime> tc_importtime;
    
    @FXML
    private TableColumn<KitEncInfo, LocalDate> tc_expirationdata;

    @FXML
    private TableColumn<KitEncInfo, String> tc_kitname;
    
    @FXML
    private TableColumn<KitEncInfo, String> tc_lotno;
    
    @FXML
    private TableColumn<KitEncInfo, String> versionTableColumn;
    
    @FXML
    private Button qrcodeBtn;

	private Disposable prevRefresh;



    @FXML
   	private void initialize() {
    	
    	UI_Background_init();
    	UI_Table_init();
    	UI_Button_init();
    	UI_TextLanguage_init();
    	
    	registerAction_qrcodeBtn();
    }
    
	//
    private void UI_Background_init() {

    }
    
    private void UI_TextLanguage_init() {

    	// I18N Setting
    	btn_import.textProperty().bind(I18N.createStringBinding("setting.enc.import_btn"));
    	tc_importtime.textProperty().bind(I18N.createStringBinding("setting.enc.import_time_table_column"));
    	tc_expirationdata.textProperty().bind(I18N.createStringBinding("setting.enc.expiration_data_table_column"));
    	tc_kitname.textProperty().bind(I18N.createStringBinding("setting.enc.kit_name_table_column"));
    	tc_lotno.textProperty().bind(I18N.createStringBinding("setting.enc.lot_no_table_column"));
    	versionTableColumn.textProperty().bind(I18N.createStringBinding("setting.enc.version_table_column")); //#365 - support v7 kitEnc

    	this.qrcodeBtn.textProperty().bind(I18N.createStringBinding("kitenc.qrcode.import.btn"));
    }
    
    private void UI_Table_init() {
    	
    	tb_history.setPlaceholder(new Label(""));

		//
		tb_history.setItems(KitEncInfoList);

    	//
		tc_importtime.setCellValueFactory(cellData -> cellData.getValue().importedTimeProperty());
		//#551 - 所有時區統一美式顯示:”月/日/年,時間
		tc_importtime.setCellFactory(tc-> new TableCell<KitEncInfo, LocalDateTime>(){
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
		tc_expirationdata.setCellValueFactory(cellData -> cellData.getValue().expirationDateProperty());
		//#551 - 所有時區統一美式顯示:”月/日/年,時間
		tc_expirationdata.setCellFactory(tc-> new TableCell<KitEncInfo, LocalDate>(){
    		@Override
			protected void updateItem(LocalDate dateTime, boolean empty) {
				super.updateItem(dateTime, empty);
				if (dateTime == null || empty) {
					setText(null);
					setGraphic(null);
				} else {
					//#551 - 所有時區統一美式顯示:”月/日/年,時間
					DateTimeFormatter formatter = DeXipherSettings.getInstance().getDateFormatter();
					setText(dateTime.format(formatter));
				}
			}  	
    	});		
		tc_kitname.setCellValueFactory(cellData -> cellData.getValue().KitNameProperty());
		tc_lotno.setCellValueFactory(cellData -> cellData.getValue().LotNoProperty());
		versionTableColumn.setCellValueFactory(cellData->cellData.getValue().versionProperty()); //#365 - support v7 kitEnc
		
		//
		//tableRefresh();  //由上層呼叫
    }
    
    private void UI_Button_init() {
    	
    	registImportBtn();
    }
    
    //
    private void registImportBtn() {
    	JavaFxObservable.actionEventsOf(btn_import)
    	.observeOn(JavaFxScheduler.platform())
    	.map(ae->DialogUtil.openFileChooser(
    			I18N.get("filedialog.title.import_enc"), //#393: 多國語言修正
    			"*.enc", 
    			"Import files (*.enc)"))
    	.filter(optional->optional.isPresent())
    	.map(optional->optional.get())
    	.flatMap(this::uploadKitEncAndRefreshTableRx)
    	.retry()
    	.subscribe();
    }
    
    private void registerAction_qrcodeBtn() {
    	JavaFxObservable.actionEventsOf(qrcodeBtn)
    	.doOnNext(ae->showQRCodeImportWindow())
    	.subscribe();
	}

    private void showQRCodeImportWindow() {
    	StringBinding sb = I18N.createStringBinding("kitenc.qrcode.import.title");
    	WorkspaceController wsController = getParentController();
    	
    	QRCodeImportController content = UICoordinator.createFXController(QRCodeImportController.FXML_PATH);
    	ChildWindow childwindow = wsController.showChildWindowEx(sb, content, 700, 350);
    	childwindow.setEventListener((evt, data)->{
    		uploadKitEncAndRefreshTableRx((byte[])data).subscribe();
    	});
    }

    
    private Observable<?> uploadKitEncAndRefreshTableRx(File file) throws IOException  {
    	byte[] data = Files.readAllBytes(file.toPath());
    	return uploadKitEncAndRefreshTableRx(data);
    }
    
    private Observable<?> uploadKitEncAndRefreshTableRx(byte[] kitencData)  {
    	return Observable.just(1)
    	.observeOn(Schedulers.io())
    	.doOnNext(n->{
			KitEnc item = KitEncDecoder.decode(kitencData);
			String id = server.createKitENC(item);
			InputStream is = new ByteArrayInputStream(kitencData);
			server.uploadKitEnc(id, is);
			is.close();
    	})
    	.observeOn(JavaFxScheduler.platform())
    	.doOnError(ex->DeXipherUtil.logAndShowErrorDialog(logger, "failed to import kit enc file", ex))
		.doOnNext(n->tableRefresh());
    }
    
    
    
    private void addItem(KitEnc enc) {
    	KitEncInfo item = new KitEncInfo();
    	
    	item.setImportedTime(ObjectConverter.convert(enc.getCreatedTs(), LocalDateTime.class));
    	item.setExpirationDate(ObjectConverter.convert(enc.getExpirationDate().substring(0, enc.getExpirationDate().indexOf(" ")), LocalDate.class));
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
