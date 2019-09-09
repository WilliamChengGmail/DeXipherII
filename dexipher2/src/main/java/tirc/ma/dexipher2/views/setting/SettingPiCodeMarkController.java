package tirc.ma.dexipher2.views.setting;

import java.io.File;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.jfoenix.controls.JFXButton;

import io.reactivex.Observable;
import io.reactivex.rxjavafx.observables.JavaFxObservable;
import io.reactivex.rxjavafx.schedulers.JavaFxScheduler;
import io.reactivex.schedulers.Schedulers;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import tirc.ma.dexipher2.DeXipherUtil;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.ServerManager;
import tirc.ma.dexipher2.tools.DialogUtil;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher2.views.wm.WorkspaceController;
import tirc.ma.dexipher_crypto.CryptoUtil;
import tirc.ma.dexipher_model.PiMask;

public class SettingPiCodeMarkController  extends WorkspaceController{

	public static final String FXML_PATH = "fxml/setting/SettingPiCodeMark.fxml";

	private static final Logger logger = LoggerFactory.getLogger(SettingPiCodeMarkController.class);

	private ServerManager server = UICoordinator.getInstance().getServerManager();
	
	private ObservableList<PiCodeInfo> PiCodeInfoList = FXCollections.observableArrayList();
	
	@FXML
    private AnchorPane ahpane_root;

    @FXML
    private GridPane gd_root;

    @FXML
    private JFXButton btn_import;

    @FXML
    private TableView<PiCodeInfo> tb_table;

    @FXML
    private TableColumn<PiCodeInfo, String> tc_id;

    @FXML
    private TableColumn<PiCodeInfo, String> tc_maskid;

    @FXML
    private TableColumn<PiCodeInfo, String> tc_maskgroup;
    
    @FXML
   	private void initialize() {
    	
    	UI_Table_init();
    	UI_Button_init();
    	UI_TextLanguage_init();
    }
    
    private void UI_TextLanguage_init() {

    	// I18N Setting
    	btn_import.textProperty().bind(I18N.createStringBinding("setting.picodemark.import_btn"));
    	tc_id.textProperty().bind(I18N.createStringBinding("setting.picodemark.id_table_column"));
    	tc_maskid.textProperty().bind(I18N.createStringBinding("setting.picodemark.mask_id_table_column"));
    	tc_maskgroup.textProperty().bind(I18N.createStringBinding("setting.picodemark.mask_group_table_column"));

    }
    
    private void UI_Table_init() {
    	
		//
		tb_table.setItems(PiCodeInfoList);

    	//
		tc_id.setCellValueFactory(cellData -> cellData.getValue().IDProperty());
		tc_maskid.setCellValueFactory(cellData -> cellData.getValue().MaskIdProperty());
		tc_maskgroup.setCellValueFactory(cellData -> cellData.getValue().MaskGroupProperty());
		
		//
		refreshTable();
    }

    private void UI_Button_init() {
    	
    	registImportBtn();
    }
    
    //
    private void registImportBtn() {
    	JavaFxObservable.actionEventsOf(btn_import)
		.subscribe(ae->{	
			Optional<File> opt = DialogUtil.openFileChooser(I18N.get("filedialog.title.import_picode"), "*.d2x", "Import files (*.d2x)"); //#393: 多國語言修正			
			if(opt.isPresent()) {
				piCodeMarkUpdate(opt.get());
			}
		});
    }
    
    
    private void piCodeMarkUpdate(File importFile) {
    	
    	AtomicInteger count = new AtomicInteger(0);
    	AtomicInteger total = new AtomicInteger(0);
    	
    	Observable.just(1)
    		.observeOn(JavaFxScheduler.platform())
    		.doOnNext(n->UICoordinator.getInstance().showWaitingMasker(null, -1))
    		.observeOn(Schedulers.io())
    		.map(n->CryptoUtil.decryptFile(importFile.getAbsolutePath()))
    		.flatMap(importTableData->{
    			String[] seriers = importTableData.split("\r\n");
    			total.set(seriers.length);
    			return Observable.fromArray(seriers)
    				.map(this::transferPiCodeInfo)
    	    		.doOnNext(this::updatePiCodeInfo)
    	    		.doOnComplete(()->server.refreshPiMasks());
    		})
    		.observeOn(JavaFxScheduler.platform())   
    		.doOnError(ex->DeXipherUtil.logAndShowErrorDialog(logger, "failed to import the πCode file.", ex))
    		.doOnComplete(()->refreshTable())
    		.doFinally(()->UICoordinator.getInstance().hideWaitingMasker())
    		.subscribe(n->{
    			
    			UICoordinator.getInstance().getWaitingMasker().setProgress((double)count.incrementAndGet()/(double)total.get());
    		});
    }
    
    private PiCodeInfo transferPiCodeInfo(String data) {
    	String[] temp = data.split(",");
    	PiCodeInfo info = new PiCodeInfo();
    	
    	info.setID(temp[2]);
    	info.setMaskGroup(temp[0]);
    	info.setMaskId(temp[1]);
    	
    	return info;
    }

	private void updatePiCodeInfo(PiCodeInfo newInfo) {

		Boolean existed = false;

		PiMask mask = new PiMask();
		mask.setId(newInfo.getMaskId());
		mask.setMaskGroup(newInfo.getMaskGroup());
		mask.setBeadCode(newInfo.getBeadCode());

		// Check the index is exist
		for (PiCodeInfo info : PiCodeInfoList) {
			if (info.getMaskId().equals(newInfo.getMaskId())) {
				existed = true;
				// update picode
				server.updatePiMask(mask);
				break;
			}
		}

		// create picode
		if (!existed) {
			server.createPiMask(mask);
		}
	}
    
    private void refreshTable() {
    	
   		PiCodeInfoList.clear();
    	
    	List<PiMask> list = server.getPiMasks();
    	for(PiMask item : list) {
    		piCodeInfoAdd(item);
    	}
    }
    
    private void piCodeInfoAdd(PiMask mask) {
    	PiCodeInfo info = new PiCodeInfo();
    	
    	info.setID(mask.getBeadCode());
    	info.setMaskId(mask.getId());
    	info.setMaskGroup(mask.getMaskGroup());
    	
    	PiCodeInfoList.add(info);
    }
    

}
