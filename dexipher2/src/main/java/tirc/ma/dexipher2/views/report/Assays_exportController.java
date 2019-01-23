package tirc.ma.dexipher2.views.report;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.reactivex.rxjavafx.observables.JavaFxObservable;
import io.reactivex.rxjavafx.schedulers.JavaFxScheduler;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.stage.DirectoryChooser;
import tirc.ma.dexipher2.DeXipherPrefs;
import tirc.ma.dexipher2.DeXipherUtil;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.components.UIModule;
import tirc.ma.dexipher2.tools.AssayIO;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher2.views.wm.IChildWindowContent;
import tirc.ma.dexipher2.views.wm.Workspace;

public class Assays_exportController implements IChildWindowContent {
	
	public static String FXML_PATH = "fxml/report/Assays_export.fxml";
	
	private static final Logger logger = LoggerFactory.getLogger(Assays_exportController.class);
	
	private AssaysController Parent_Controller;
	
	private Workspace workspace;
	
	private AssayHistoryRecord rawassayInfo = new AssayHistoryRecord();

	// the data as an observable list of Assay Record
    private ObservableList<AssayHistoryRecord> ProtocolRecord = FXCollections.observableArrayList();
    
	@FXML
    private AnchorPane ahpane_root;
	
	@FXML
    private GridPane gd_root;
	
	@FXML
    private GridPane gd_rawdata;
	
	@FXML
    private GridPane gd_rawdatadetail;

    //@FXML
    //private CheckBox cb_rawdata;
	@FXML
	private Label lb_rawdata;
    
    @FXML
    private Label lb_assayname;
    
    @FXML
    private Label lb_created;
    
    @FXML
    private Label lb_wells;

    @FXML
    private Label lb_assaynamesol;
    
    @FXML
    private Label lb_createsol;
    
    @FXML
    private Label lb_wellsol;
    
    @FXML
    private CheckBox cb_image;
    
    @FXML
    private GridPane gd_protocol;
    
    @FXML
    private CheckBox cb_protocol;
    
    @FXML
    private GridPane gd_protocoldetail;

    @FXML
    private TableView<AssayHistoryRecord> tb_protocol;

    @FXML
    private TableColumn<AssayHistoryRecord, Boolean> tc_select;
    
    @FXML
    private TableColumn<AssayHistoryRecord, Number> tc_sn;

    @FXML
    private TableColumn<AssayHistoryRecord, String> tc_type;

    @FXML
    private Button btn_apply;
    
    @FXML
    private void initialize() {
    	
    	//ui_BackgroundSetting();
    	
    	ui_Button_init();
    	
    	ui_TableSetting();
    	
    	ui_CheckBox_init();
    	
    	ui_TextLanguage_init();
    }
    
    private void ui_TextLanguage_init() {
    	
		// I18N Setting
    	tc_sn.textProperty().bind(I18N.createStringBinding("assays.export.sn_tablecolumn"));
    	tc_type.textProperty().bind(I18N.createStringBinding("assays.export.type_tablecolumn"));

        lb_assayname.textProperty().bind(I18N.createStringBinding("assays.export.assay_name_label"));
        lb_created.textProperty().bind(I18N.createStringBinding("assays.export.created_by_label"));
        lb_wells.textProperty().bind(I18N.createStringBinding("assays.export.wells_label"));
        
        lb_rawdata.textProperty().bind(I18N.createStringBinding("assays.export.raw_data_checkbox"));
        cb_image.textProperty().bind(I18N.createStringBinding("assays.export.image_checkbox"));
        cb_protocol.textProperty().bind(I18N.createStringBinding("assays.export.protocol_checkbox"));
        
        btn_apply.textProperty().bind(I18N.createStringBinding("assays.export.apply_btn"));
    }

    private void ui_BackgroundSetting() {
    	ahpane_root.setBackground(new Background(new BackgroundFill(Color.web("white"), CornerRadii.EMPTY, Insets.EMPTY)));
    	
    	AnchorPane.setRightAnchor(ahpane_root, 150.0);
		AnchorPane.setLeftAnchor(ahpane_root, 150.0);
		AnchorPane.setBottomAnchor(ahpane_root, 50.0);
		AnchorPane.setTopAnchor(ahpane_root, 60.0);
    	
		ahpane_root.setStyle(UIModule.SubPageBackground_StyleSetting());
		ahpane_root.setEffect(UIModule.SubPageBackground_ShadowEffectSetting());
    }
    
    private void ui_TableSetting() {
    	
    	//
    	tb_protocol.setItems(ProtocolRecord);
    	
    	//
    	tc_sn.setCellValueFactory(cellData -> cellData.getValue().SNProperty());
    	tc_type.setCellValueFactory(cellData -> cellData.getValue().typeDescProperty());
    	
    	//
    	tc_select.setCellFactory(CheckBoxTableCell.forTableColumn(tc_select));
    	tc_select.setCellValueFactory(cellData -> cellData.getValue().SelectedProperty());
    }
    
    private void ui_Button_init() {
    	
    	double width_ratio = 0.15;
    	double height_ratio = 0.08;
    	double maxHeight = 40;
    	double maxWidth = 125;
    	
    	//
    	btn_apply.prefWidthProperty().bind(ahpane_root.widthProperty().multiply(width_ratio));
    	btn_apply.prefHeightProperty().bind(ahpane_root.heightProperty().multiply(height_ratio));
    	btn_apply.setMaxHeight(maxHeight);
    	btn_apply.setMaxWidth(maxWidth);
    	//UIModule.SimpleButton_UISetting(btn_apply);
    	
    	// Cancel Button Setting
    	//btn_exit.setStyle(UIModule.SubPageExitButton_StyleSetting());
    	//ahpane_root.getChildren().remove(btn_exit);
    	
    	//
    	//registExitBtn();
    	registApplyBtn();
    }
    
    private void ui_CheckBox_init() {
    	
    	//
    	//cb_rawdata.setSelected(true);
    	cb_protocol.setSelected(true);
    	
    	//
    	//registRawDataCb();
    	registProtocolCb();
    }
    
    // Event Register Function
    /*
    private void registExitBtn() {
    	JavaFxObservable.actionEventsOf(btn_exit)
    	.observeOn(JavaFxScheduler.platform())
    	.subscribe((ae)->{
    		//Parent_Controller.clearChildrenNode(ahpane_root);
    		workspace.removeChildWindow(this);
		});
    }
    */
    private void registApplyBtn() {
    	JavaFxObservable.actionEventsOf(btn_apply)
    	.doOnNext(ae->UICoordinator.getInstance().showWaitingMasker(null, -1)) 
    	.doOnNext((ae)->{
    		File file = selectDirectoryPath(I18N.get("filedialog.title.export_assay")); //#393: 多國語言修正
    		if(file!=null) {    			
    			AssayIO assayIO = new AssayIO(file);
    			List<String> idList = new ArrayList<String>();
    
    			//
    			idList.add(rawassayInfo.getAssayID());
    			if((cb_protocol.isSelected()) && (!ProtocolRecord.isEmpty())) {
    				for(AssayHistoryRecord item : ProtocolRecord) {
    					if(item.getSelected()) {
    						idList.add(item.getAssayID());
    					}
    				}
    			}    			
    			//
    			int idx = 0;
    			String[] assayIDcollect = new String[idList.size()];
    			for(String item : idList) {
    				assayIDcollect[idx++] = item;
    			}
    			assayIO.exportAssayFile(file, rawassayInfo.getAssayName(), assayIDcollect, cb_image.isSelected());
    		}    		
    		workspace.removeChildWindow(this);
		})
		.observeOn(JavaFxScheduler.platform())
		.doOnNext(ae->UICoordinator.getInstance().hideWaitingMasker())
    	.doOnError(ex->{
    		UICoordinator.getInstance().hideWaitingMasker();
    		DeXipherUtil.logAndShowErrorDialog(logger, "failed to export assay", ex);
    	})
    	.retry()
		.subscribe();
    }
    
    /*
    private void registRawDataCb() {
    	
    	JavaFxObservable.actionEventsOf(cb_rawdata)
    	.observeOn(JavaFxScheduler.platform())
    	.subscribe((ae)->{
    		gd_rawdatadetail.setDisable(!cb_rawdata.isSelected());
		});
    }
    */
    
    private void registProtocolCb() {
    	JavaFxObservable.actionEventsOf(cb_protocol)
    	.observeOn(JavaFxScheduler.platform())
    	.subscribe((ae)->{
    		gd_protocoldetail.setDisable(!cb_protocol.isSelected());
		});
    }
    
    //
    private File selectDirectoryPath(String Title_Name) {
    	
    	DirectoryChooser chooser = new DirectoryChooser(); 
    	
    	chooser.setTitle(Title_Name);
    	chooser.setInitialDirectory(DeXipherPrefs.getRecentFolderFile());
    	
    	File dir = chooser.showDialog(UICoordinator.getInstance().getMainStage());
        if (dir != null) {
        	 // Make sure it has the correct extension
            System.out.println("Open Directory Name : " + dir.getName());
            DeXipherPrefs.setRecentFolder(dir.getAbsolutePath());
            return dir;
        } else {
        	return null;
        }
    }
    
    //
    public void setParentController(AssaysController parentCtrl) {
    	Parent_Controller = parentCtrl;
    }
    
    public void setAssayInfo(AssayHistoryRecord Info) {
    	lb_assaynamesol.setText(Info.getAssayName());
    	lb_createsol.setText(Info.getOwner());
    	lb_wellsol.setText(String.valueOf(Info.getSelectedWellNumber()));
    	
    	//
    	rawassayInfo = Info;
    }
    
    public void addProtocolInfo(AssayHistoryRecord Info, Boolean Select) {
    	Info.setSelected(Select);
    	ProtocolRecord.add(Info);
    }

    //====================================================
  	//
  	// implement IChildWindowContent interface
  	//
  	//====================================================	
	@Override
	public void setWorkspace(Workspace workspace) {
		this.workspace = workspace;
	}

	@Override
	public Node getContentNode() {
		return ahpane_root;
	}

	@Override
	public void onWindowAdded() {
		// TODO Auto-generated method stub
		
	}

	@Override
	public int onWindowRemoved() {
		// TODO Auto-generated method stub
		return 0;
	}
	
    private Pane rootPane;
    public Pane getRootPane() {
    	return rootPane;
    }
    public static Assays_exportController create() {
    	FXMLLoader loader = UICoordinator.getInstance().createFXMLoader(FXML_PATH);    	
        if (null != loader) {
        	try {
        		Pane pane = (Pane)loader.load();
        		Assays_exportController controller = loader.<Assays_exportController>getController();
        		controller.rootPane = pane;
        		return controller;    			
       		} catch (IOException e) {
       			logger.error(e.getMessage(), e);
   			}
       	}  
        return null;
		
	}
}
