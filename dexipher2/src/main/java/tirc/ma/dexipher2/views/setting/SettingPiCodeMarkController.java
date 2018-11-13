package tirc.ma.dexipher2.views.setting;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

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
import javafx.geometry.Insets;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.GridPane;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.ServerManager;
import tirc.ma.dexipher2.components.TitleBorder;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher2.views.report.AssaysController;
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
    	ahpane_root.setStyle("-fx-border-color: lightgrey; -fx-border-width:0 1 1 1;");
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
    	AnchorPane ahpane_border = new AnchorPane();
    	ahpane_border.getChildren().add(gd_root);
    	
    	//
    	TitleBorder piCode_Border = new TitleBorder();
    	piCode_Border.titleProperty().bind(I18N.createStringBinding("setting.picodemark.pi_code_mark_table_border"));
    	piCode_Border.setContent(ahpane_border,0);
    	ahpane_root.getChildren().add(piCode_Border);
    	
    	AnchorPane.setRightAnchor(gd_root, 20.0);
		AnchorPane.setLeftAnchor(gd_root, 20.0);
		AnchorPane.setTopAnchor(gd_root, 10.0);
		AnchorPane.setBottomAnchor(gd_root, 30.0);
    	
    	AnchorPane.setRightAnchor(piCode_Border, 20.0);
		AnchorPane.setLeftAnchor(piCode_Border, 20.0);
		AnchorPane.setTopAnchor(piCode_Border, 30.0);
		AnchorPane.setBottomAnchor(piCode_Border, 50.0);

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
		.subscribe(ae->{			
			File file = FileDirPathWindow_Open("Import Pi Mask", "*.d2x", "Import files (*.d2x)");
			if(file!=null) {
				try {
					UICoordinator.getInstance().showWaitingMasker(null, -1);
					piCodeMarkUpdate(file);
				} catch (Exception ex) {
					logger.error("failed to import pi mask", ex);
				} finally {
					UICoordinator.getInstance().hideWaitingMasker();
				}
			}
		});
    }
    
    //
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
            logger.info("open file Name : " + file.getName());
            return file;
        }
        else
        	return null;
    }
    
    private void piCodeMarkUpdate(File importFile) {
    	String importTableData = "";
		try {
			importTableData = CryptoUtil.decryptFile(importFile.getAbsolutePath());
		} catch (IOException e) {
			logger.error("failed to decrtpt pimask file("+importFile.getPath()+")", e);
		} 
    	
    	if(!importTableData.isEmpty()) {
    		Observable.fromArray(importTableData.split("\r\n"))
    		.subscribeOn(Schedulers.io())
    		.map(piMarkString->transferPiCodeInfo(piMarkString))
    		.doOnNext(info->{
    			updatePiCodeInfo(info);
    		})
    		.doFinally(()->{
    			server.refreshPiMasks();
    			refreshTable();
    			//System.out.println("Finally");
    		})
    		.subscribe();
    	}
    }
    
    private PiCodeInfo transferPiCodeInfo(String data) {
    	String[] temp = data.split(",");
    	PiCodeInfo info = new PiCodeInfo();
    	
    	info.setID(temp[2]);
    	info.setMaskGroup(temp[0]);
    	info.setMaskId(temp[1]);
    	
    	return info;
    }
    
    private Boolean piCodeInfoExist(PiCodeInfo newInfo) {
    	for(PiCodeInfo info : PiCodeInfoList) {
    		if(info.getID().equals(newInfo.getID())) {
    			if((info.getMaskGroup().equals(newInfo.getMaskGroup())) && (info.getMaskId().equals(newInfo.getMaskId())))
    				return true;
    			else
    				return false;
    		}
    	}
    	
    	//
		System.out.println("New Info :" + newInfo.getID() + " " + newInfo.getMaskGroup() + " " + newInfo.getMaskId());
    	return false;
    }
    
    private void updatePiCodeInfo(PiCodeInfo newInfo) {
    	if(!piCodeInfoExist(newInfo)) {
    		
    		Boolean flag = false;
    		
    		PiMask mask = new PiMask();
    		mask.setId(newInfo.getMaskId());
    		mask.setMaskGroup(newInfo.getMaskGroup());
    		mask.setBeadCode(newInfo.getID());
    		
    		// Check the index is exist
    		for(PiCodeInfo info : PiCodeInfoList) {
    			if(info.getID().equals(newInfo.getID())) {
    				flag = true;
    				
    				// update picode
    				server.updatePiMask(mask);
    			}
    			break;
    		}
    		
    		// create picode
    		if(!flag)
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
