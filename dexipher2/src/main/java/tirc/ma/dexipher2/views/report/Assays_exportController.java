package tirc.ma.dexipher2.views.report;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.reactivex.disposables.Disposable;
import io.reactivex.rxjavafx.observables.JavaFxObservable;
import io.reactivex.rxjavafx.schedulers.JavaFxScheduler;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TreeTableCell;
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.stage.DirectoryChooser;
import tirc.ma.dexipher2.DeXipherPrefs;
import tirc.ma.dexipher2.DeXipherUtil;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.tools.AssayIO;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher2.views.wm.ChildWindow;
import tirc.ma.dexipher2.views.wm.IChildWindowContent;
import tirc.ma.dexipher2.views.wm.Workspace;
import tirc.ma.dexipher_config.DeXipherSettings;
import tirc.ma.dexipher_model.EAnalyzerType;
import tirc.ma.dexipher_model.ECreateType;
import tirc.ma.dexipher_model.EProtocolType;

public class Assays_exportController implements IChildWindowContent {
	
	public static String FXML_PATH = "fxml/report/Assays_export.fxml";
	
	private static final Logger logger = LoggerFactory.getLogger(Assays_exportController.class);
	
	private AssaysController Parent_Controller;
	
	private Workspace workspace;
	
	private AssayHistoryRecord rawassayInfo = new AssayHistoryRecord();

	// the data as an observable list of Assay Record
    private ObservableList<AssayHistoryRecord> protocolRecord = 
    		FXCollections.observableArrayList(item->new ObservableValue[] {
    					item.SelectedProperty()
    		});
    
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
    
    //@FXML
    //private Label lb_wells;

    @FXML
    private Label lb_assaynamesol;
    
    @FXML
    private Label lb_createsol;
    
    //@FXML
    //private Label lb_wellsol;
    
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
    
    private Disposable protocolSelectedEventListener = null;
    
    // #557 - 匯出ASSAY時，為了完整性，有些child assay必需預設被加入(如layoutKIT, RUO SN#1) 
    private AssayHistoryRecord requiredItem = null;
	private ECreateType createType;
    
    @FXML
    private void initialize() {
    	
    	ui_Button_init();
    	
    	ui_TableSetting();
    	
    	ui_CheckBox_init();
    	
    	ui_TextLanguage_init();
    	
    	registerEvent_protocoalSelected();
    	registerEvent_protocolCb();
    }
    
    
    private void registerEvent_protocoalSelected() {
    	if (null != protocolSelectedEventListener) {
    		protocolSelectedEventListener.dispose();
    		protocolSelectedEventListener = null;
    	}
    	
    	protocolSelectedEventListener = JavaFxObservable.changesOf(protocolRecord)
		.doOnNext(changes->{						
			
			Optional<AssayHistoryRecord> found = protocolRecord.stream().filter(item->!item.getSelected()).findFirst();
			
			if (found.isPresent()) {
				cb_protocol.setSelected(false);
			} else {
				cb_protocol.setSelected(true);
			}
		})
		.subscribe();
		
	}

    private void registerEvent_protocolCb() {
    	JavaFxObservable.actionEventsOf(cb_protocol)
    	.observeOn(JavaFxScheduler.platform())
    	.subscribe((ae)->{
 
    		if (null != protocolSelectedEventListener) { 
    			protocolSelectedEventListener.dispose();
    		}
    		protocolRecord.forEach(item->item.setSelected(cb_protocol.isSelected()));
    		
    		registerEvent_protocoalSelected();
		});
    }
    
	private void ui_TextLanguage_init() {
    	
		tb_protocol.setPlaceholder(new Label(""));
		
		// I18N Setting
    	tc_sn.textProperty().bind(I18N.createStringBinding("assays.export.sn_tablecolumn"));
    	tc_type.textProperty().bind(I18N.createStringBinding("assays.export.type_tablecolumn"));

        lb_assayname.textProperty().bind(I18N.createStringBinding("assays.export.assay_name_label"));
        lb_created.textProperty().bind(I18N.createStringBinding("assays.export.created_by_label"));
        //lb_wells.textProperty().bind(I18N.createStringBinding("assays.export.wells_label"));
        
        lb_rawdata.textProperty().bind(I18N.createStringBinding("assays.export.raw_data_checkbox"));
        cb_image.textProperty().bind(I18N.createStringBinding("assays.export.image_checkbox"));
        cb_protocol.textProperty().bind(I18N.createStringBinding("assays.export.protocol_checkbox"));
        
        btn_apply.textProperty().bind(I18N.createStringBinding("assays.export.apply_btn"));
    }
    
    private void ui_TableSetting() {
    	
    	//
    	tb_protocol.setItems(protocolRecord);
    	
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

    	registApplyBtn();
    }
    
    private void ui_CheckBox_init() {
    	
    	cb_image.setSelected(true);
    	cb_protocol.setSelected(true);

    }
    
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
    			
    			// #557 - 匯出ASSAY時，為了完整性，有些child assay必需預設被加入(如layoutKIT, RUO SN#1) 
    			if (null!=this.requiredItem) { idList.add(requiredItem.getAssayID()); }
    			
    			for(AssayHistoryRecord item : protocolRecord) {
    				if(item.getSelected()) {
    					idList.add(item.getAssayID());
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
        
    //
    private File selectDirectoryPath(String Title_Name) {
    	
    	DirectoryChooser chooser = new DirectoryChooser(); 
    	
    	chooser.setTitle(Title_Name);
    	chooser.setInitialDirectory(DeXipherPrefs.getRecentFolderFile());
    	
    	File dir = chooser.showDialog(UICoordinator.getInstance().getMainStage());
        if (dir != null) {
        	 // Make sure it has the correct extension
            logger.debug("Open Directory Name : " + dir.getName());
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
    
    // #557 - 匯出ASSAY時，為了完整性，有些child assay必需預設被加入(如layoutKIT, RUO SN#1) 
    public void setAssayInfo(AssayHistoryRecord Info, ECreateType createType) {
    	lb_assaynamesol.setText(Info.getAssayName());
    	lb_createsol.setText(Info.getOwner());
    	//lb_wellsol.setText(String.valueOf(Info.getSelectedWellNumber()));
    	
    	//
    	rawassayInfo = Info;
    	
    	// #557 - 匯出ASSAY時，為了完整性，有些child assay必需預設被加入(如layoutKIT, RUO SN#1) 
    	this.createType = createType;
    }
    

    public void addProtocolInfo(AssayHistoryRecord Info, Boolean Select) {
    	Info.setSelected(Select);
    	  
    	// #557 - 匯出ASSAY時，為了完整性，有些child assay必需預設被加入(如layoutKIT, RUO SN#1) 
    	switch(createType) {
		case MD_QUALITATIVE:
		case MD_QUANTITATIVE:
		case RUO_QUALITATIVE:
		case RUO_QUANTITATIVE:
			if (1 == Info.getSN()) {
				requiredItem = Info;
				return;
			}
			break;
		default:
			break;    	
    	}
    	
    	protocolRecord.add(Info);
    	
    }

    //====================================================
  	//
  	// implement IChildWindowContent interface
  	//
  	//====================================================	
//	@Override
//	public void setWorkspace(Workspace workspace) {
//		this.workspace = workspace;
//	}

	@Override
	public Node getContentNode() {
		return ahpane_root;
	}

	@Override
	public void onWindowAdded(Workspace workspace, ChildWindow owner) {
		this.workspace = workspace;
	}

	@Override
	public int onWindowRemoved() {
		if (null != protocolSelectedEventListener) { 
			protocolSelectedEventListener.dispose();
		}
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
