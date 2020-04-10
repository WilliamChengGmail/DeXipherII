package tirc.ma.dexipher2.views.panel;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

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
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableColumn.CellEditEvent;
import javafx.scene.control.TablePosition;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.ChoiceBoxTableCell;
import javafx.scene.control.cell.ComboBoxTableCell;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import tirc.ma.dexipher2.DeXipherUtil;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.ServerManager;
import tirc.ma.dexipher2.DeXipherException;
import tirc.ma.dexipher2.DeXipherException.Reason;
import tirc.ma.dexipher2.components.table.ComboxCell;
import tirc.ma.dexipher2.components.table.EditCell;
import tirc.ma.dexipher2.tools.AssayConvUtil;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher2.views.wm.ChildWindow;
import tirc.ma.dexipher2.views.wm.IChildWindowContent;
import tirc.ma.dexipher2.views.wm.Workspace;
import tirc.ma.dexipher_model.EBeadType;
import tirc.ma.dexipher_model.PiMask;

public class Panel_edit2Controller implements IChildWindowContent {

	public static String FXML_PATH = "fxml/panel/Panel_edit_2.fxml";
	
	public enum WorkMode {
		Create,
		Modify,
		View
	}

	private static final Logger logger = LoggerFactory.getLogger(Panel_edit2Controller.class);
	
	private ServerManager server = UICoordinator.getInstance().getServerManager();
	
	private Workspace workspace;
	
	private ObservableList<PanelInfo> PanelInfoList = FXCollections.observableArrayList();
	
	private PanelController ParentController;
	private PanelRecord ModifyRecord = new PanelRecord();
	private WorkMode editWorkMode = WorkMode.Create;
	private Boolean Name_ExistFlag = false;
	
	private ObservableList<String> PiMaskNameList = FXCollections.observableArrayList();
	private ObservableList<String> PiCodeTypeList = FXCollections.observableArrayList("Analyte", "Control", "Blank");
	
	PseudoClass errorCss = PseudoClass.getPseudoClass("invalid-value"); 
	
	@FXML
    private AnchorPane ahpane_root;
    
    @FXML
    private GridPane gd_root;
    
    @FXML
    private TextField tf_name;
    
    @FXML
    private TextField tf_paneldesc;

    @FXML
    private TableView<PanelInfo> tc_data;
    
    @FXML
    private TableColumn<PanelInfo, String> tc_code;
    
    @FXML
    private TableColumn<PanelInfo, String> tc_type;
    
    @FXML
    private TableColumn<PanelInfo, String> tc_desc;

    @FXML
    private Button btn_add;

    @FXML
    private Button btn_save;
    
    @FXML
    private Button btn_delete;

    @FXML
    private Label lb_number;
    
    @FXML
    private Label lb_panelname;
    
    @FXML
    private Label lb_paneldesc;
    
    @FXML
    private ComboBox<String> cb_picode;

    @FXML
    private HBox hb_btn;

    @FXML
	private void initialize() {
		logger.debug("Panel_edit2Controller initialize");
		
		//
		UI_init();
		
		//
		UI_TextLanguage_init();

		//
		UI_Table_init();

		//
		registAddBtn();
		registDeleteBtn();
		registSaveBtn();
		registPanelNameTF();
		
		// limit length for text field
		UICoordinator.getInstance().registTextFeildWordLimit(tf_name, UICoordinator.getInstance().normalTextFeildWordLimitSize);
		UICoordinator.getInstance().registTextFeildWordLimit(tf_paneldesc, UICoordinator.getInstance().normalTextFeildWordLimitSize);
    }
    
    private void UI_TextLanguage_init() {
    	
    	// I18N Setting
    	btn_add.textProperty().bind(I18N.createStringBinding("Panel.edit.add_btn"));
    	btn_save.textProperty().bind(I18N.createStringBinding("Panel.edit.save_btn"));
    	btn_delete.textProperty().bind(I18N.createStringBinding("Panel.edit.delete_btn"));
    	
    	tc_code.textProperty().bind(I18N.createStringBinding("Panel.edit.picode_no_tablecolumn"));
    	tc_type.textProperty().bind(I18N.createStringBinding("Panel.edit.type_tablecolumn"));
    	tc_desc.textProperty().bind(I18N.createStringBinding("Panel.edit.microdisc_description_tablecolumn"));
    	
    	lb_panelname.textProperty().bind(I18N.createStringBinding("Panel.edit.panel_name_label"));
    	lb_paneldesc.textProperty().bind(I18N.createStringBinding("Panel.edit.panel_description_label"));
    	lb_number.textProperty().bind(I18N.createStringBinding("Panel.edit.picode_number_label"));
    }
    
    private void UI_init() {
    	
    	double widthratio = 0.10;
    	double heightratio = 0.08;
    	
    	
    	btn_save.prefWidthProperty().bind(ahpane_root.widthProperty().multiply(0.2));
    	btn_save.prefHeightProperty().bind(ahpane_root.heightProperty().multiply(0.15));
    	
    	btn_add.prefWidthProperty().bind(ahpane_root.widthProperty().multiply(widthratio));
    	btn_add.prefHeightProperty().bind(ahpane_root.heightProperty().multiply(heightratio));
    	
    	btn_delete.prefWidthProperty().bind(ahpane_root.widthProperty().multiply(widthratio));
    	btn_delete.prefHeightProperty().bind(ahpane_root.heightProperty().multiply(heightratio));
    	/*
    	tf_name.prefHeightProperty().bind(ahpane_root.heightProperty().multiply(0.04));
    	tf_paneldesc.prefHeightProperty().bind(ahpane_root.heightProperty().multiply(0.04));
    	*/
    	
    	//
    	Name_ExistFlag = false;
    	tf_name.getStyleClass().add("input-check");
    	tf_name.pseudoClassStateChanged(errorCss, true);
    	tf_paneldesc.getStyleClass().add("input-check");
    	tf_paneldesc.pseudoClassStateChanged(errorCss, false);
    	
    	//
    	cb_picode.setItems(PiMaskNameList);
    	cb_picode.getEditor().getStyleClass().add("input-check");
    	cb_picode.getEditor().pseudoClassStateChanged(errorCss, false);
    }
    
    private void UI_Table_init() {
    	
    	tc_data.setPlaceholder(new Label(""));
    	
    	//
    	tc_data.setItems(PanelInfoList);
    	//tc_data.setEditable(true);

    	//
    	tc_code.setCellValueFactory(cellData -> cellData.getValue().CodeProperty());
    	tc_type.setCellValueFactory(cellData -> cellData.getValue().TypeProperty());
    	tc_desc.setCellValueFactory(cellData -> cellData.getValue().DescriptionProperty());
    	tc_desc.setCellFactory(column-> EditCell.createStringEditCell());
    	
    	//#573 - panel 編輯畫面中，picode號碼不應該重覆，且型態不可編輯
    	tc_type.setCellFactory(ComboBoxTableCell.forTableColumn(PiCodeTypeList));
    	tc_type.setOnEditCommit((CellEditEvent<PanelInfo, String> event) -> {
             TablePosition<PanelInfo, String> pos = event.getTablePosition();
  
             String type = event.getNewValue();
  
             int row = pos.getRow();
             PanelInfo info = event.getTableView().getItems().get(row);
  
             info.setType(type);
             
             //
             if(type.equals(PiCodeTypeList.get(0))) {
            	 info.setTypeCode(EBeadType.ANALYTE);
             }
             else if(type.equals(PiCodeTypeList.get(1))) {
            	 info.setTypeCode(EBeadType.CONTROL);
             }
             else if(type.equals(PiCodeTypeList.get(2))) {
            	 info.setTypeCode(EBeadType.BLANK);
             }
         });    	
    	
    	//
    	tc_desc.setCellFactory(column-> EditCell.createStringEditCell());
    	tc_desc.setOnEditCommit((CellEditEvent<PanelInfo, String> event) -> {
            TablePosition<PanelInfo, String> pos = event.getTablePosition();
 
            String desc = event.getNewValue();
 
            int row = pos.getRow();
            PanelInfo info = event.getTableView().getItems().get(row);
 
            info.setDescription(desc);
        });
    }

    
    private boolean isPiCodeChosen (String s) {
		for (int i=0; i<PanelInfoList.size(); i++) {
			PanelInfo item = PanelInfoList.get(i);
			if (s.contentEquals(item.getCode())) {
				return true;
			}
		}
		return false;
    }
    
    //
    private void registAddBtn() {
    	
    	//#573 - panel 編輯畫面中，picode號碼不應該重覆，且型態不可編輯
    	JavaFxObservable.valuesOf(cb_picode.getEditor().textProperty())
    	.doOnNext(s->{
    		//#586 - 建立Panel時，PiCode可以手動輸入，並自動轉成大寫
    		cb_picode.getEditor().setText(s.toUpperCase());
    	})
    	.doOnNext(s->{
    		btn_add.setDisable(true);
    		if (s.isEmpty()) {
    			cb_picode.getEditor().pseudoClassStateChanged(errorCss, true);
    			
    		} else {
    			// not matched
    			if (!PiMaskNameList.contains(s)) {
    				cb_picode.getEditor().pseudoClassStateChanged(errorCss, true);
    				return;
    			}
    			// already chosen
    			if (isPiCodeChosen(s)) {
    					cb_picode.getEditor().pseudoClassStateChanged(errorCss, true);
    					return;
    			}
    			    			
        		btn_add.setDisable(false);
    			cb_picode.getEditor().pseudoClassStateChanged(errorCss, false);
    		}
    	})
    	.subscribe();
    	
    	
    	//#573 - panel 編輯畫面中，picode號碼不應該重覆，且型態不可編輯
    	JavaFxObservable.actionEventsOf(btn_add)
    	.observeOn(JavaFxScheduler.platform())
    	.subscribe((ae)->{
    		if (!PiMaskNameList.contains(cb_picode.getValue())) return;
    		if (isPiCodeChosen(cb_picode.getValue())) return;
    			
    		PanelInfo new_item = new PanelInfo();
    		new_item.setCode(cb_picode.getValue());
    		new_item.setType(PiCodeTypeList.get(0));
    		new_item.setTypeCode(EBeadType.ANALYTE);
    		PanelInfoList.add(new_item);
    		
    		cb_picode.setValue("");
    	});
    }
    
    private void registDeleteBtn() {
    	JavaFxObservable.actionEventsOf(btn_delete)
    	.observeOn(JavaFxScheduler.platform())
    	.subscribe((ae)->{
    		if(!tc_data.getSelectionModel().isEmpty()) {
    			int idx = tc_data.getSelectionModel().getSelectedIndex();
    			PanelInfoList.remove(idx);
    		}
    	});
    }
    
    //#598 - CR20200206 - CreatePanel Blank數目檢查
    private boolean isBlankCountValid() {
    	int blankCount = 0;
    	for(PanelInfo item : PanelInfoList) {
    		EBeadType type = item.getTypeCode();
    		if (type==EBeadType.BLANK) {
    			blankCount++;
    		}
    	}
    	if (blankCount<=1) {
    		return true;
    	} else {    	
    		return false;
    	}
    }
    
    private void registSaveBtn() {
    	JavaFxObservable.actionEventsOf(btn_save)
        //#598 - CR20200206 - CreatePanel Blank數目檢查
    	.doOnNext(i->{
    		if (!isBlankCountValid()) {
    			throw new DeXipherException(Reason.BLANK_COUNT_ERROR);
    		}
    	})
    	.observeOn(Schedulers.io())
    	.flatMap(resp-> {
    		if(Name_ExistFlag) {
    			if(editWorkMode == WorkMode.Modify) {
    				if(ModifyRecord!=null) {
    					List<PanelInfo> info_list = new ArrayList<PanelInfo>();
    					for(PanelInfo item : PanelInfoList) 
    						info_list.add(item);
        		
    					return server.rxUpdatePanel(ModifyRecord.getID(), tf_name.getText(), tf_paneldesc.getText(), info_list);
    				}
    				else
    					return Observable.empty();
    			}
    			else {
    				List<PanelInfo> info_list = new ArrayList<PanelInfo>();
    				for(PanelInfo item : PanelInfoList) 
    					info_list.add(item);
    		
    				return server.rxCreatePanel(tf_name.getText(), tf_paneldesc.getText(), info_list);
    			}
    		}
    		else 
    			return Observable.empty();
    	})
    	.observeOn(JavaFxScheduler.platform())
    	.doOnNext((ae)->{
    		if(Name_ExistFlag) {
    			if(editWorkMode == WorkMode.Modify) {
    				if(ModifyRecord!=null)
    					ParentController.PanelRecord_ModifyDataReload(ModifyRecord.getID());
    			}
    		
    			// table reload
    			ParentController.PanelRecord_Reflash();
    		
    			//
    			workspace.removeChildWindow(this);
    		}
		})
    	.doOnError(ex->{
    		DeXipherUtil.logAndShowErrorDialog(logger, "falied to save panel", ex);
    	})
    	.retry()
		.subscribe();
    }    
    
    private void registPanelNameTF() {
    	JavaFxObservable.changesOf(tf_name.textProperty())
    	.observeOn(Schedulers.io())
    	.flatMap(resp->{
    		return server.rxNameExistPanel(tf_name.getText());
    	})
    	.observeOn(JavaFxScheduler.platform())
    	.subscribe(resp -> {
    		PanelNameTF_valuecheck(resp);
    	});
    }
    
    //
    private void UpdatePiMaskNameList() {
    	PiMaskNameList.clear();
    	
    	List<PiMask> list = server.getPiMasks();
    	for(PiMask item : list) {
    		PiMaskNameList.add(item.getId());
    		//System.out.println("PiCode Name :" + item.getMaskID());
    	}
    }
    
    private void PanelNameTF_valuecheck(Boolean exist_flag) {
    	if(exist_flag) {
			if((editWorkMode==WorkMode.Modify) || (editWorkMode==WorkMode.View)) {
				if(tf_name.getText().equals(ModifyRecord.getName())) {
					tf_name.pseudoClassStateChanged(errorCss, false);
					Name_ExistFlag = true;
				}
				else {
					tf_name.pseudoClassStateChanged(errorCss, true);
					Name_ExistFlag = false;
				}
			}
			else {
				tf_name.pseudoClassStateChanged(errorCss, true);
				Name_ExistFlag = false;
			}
		}
    	else if(tf_name.getText().isEmpty()) {
    		tf_name.pseudoClassStateChanged(errorCss, true);
    		Name_ExistFlag = false;
    	}
		else {
			tf_name.pseudoClassStateChanged(errorCss, false);
			Name_ExistFlag = true;
		}
    	
    	// fix save button not disabled in view mode.
    	if (WorkMode.View!=this.editWorkMode) {
    		btn_save.setDisable(!Name_ExistFlag);
    	}
    }
    
    //
    public void setParentController(PanelController parentCtrl) {
    	ParentController = parentCtrl;
    }
    
    public void setPageMode(WorkMode edit) {
    	editWorkMode = edit;
    }
    
    public void setModifyRecord(String Panel_ID) {
    	server.rxfindInfoPanel(Panel_ID)
    	.observeOn(JavaFxScheduler.platform())
    	.subscribe((resp)->{
    		AssayConvUtil.PanelTransferRecord(resp, ModifyRecord);
    		tf_name.setText(ModifyRecord.getName());
        	tf_paneldesc.setText(ModifyRecord.getDescription());
        	for(PanelInfo item : ModifyRecord.getInfoList()) {
        		PanelInfoList.add(item);
        	}
    	});
    }
    
    public void setInfoView(String Panel_ID) {
    	server.rxfindInfoPanel(Panel_ID)
    	.observeOn(JavaFxScheduler.platform())
    	.doOnNext((resp)->{
    		AssayConvUtil.PanelTransferRecord(resp, ModifyRecord);
    		tf_name.setText(ModifyRecord.getName());
        	tf_paneldesc.setText(ModifyRecord.getDescription());
        	for(PanelInfo item : ModifyRecord.getInfoList()) {
        		PanelInfoList.add(item);
        	}
    	})
    	.doFinally(()->{
    		
    		// Disable Button
        	btn_save.setDisable(true);
        	btn_add.setDisable(true);
        	btn_delete.setDisable(true);
     	
        	//
        	tf_name.setEditable(false);
        	tf_paneldesc.setEditable(false);
        	tc_data.setEditable(false);
        	
        	//
        	cb_picode.setDisable(true);
        	
    	})
    	.subscribe();
    }

    //====================================================
  	//
  	// implement IChildWindowContent interface
  	//
  	//====================================================	
//	@Override
//	public void setWorkspace(Workspace workspace) {
//		this.workspace = workspace;
//		
//		//
//		UpdatePiMaskNameList();
//	}

	@Override
	public Node getContentNode() {
		return ahpane_root;
	}

	@Override
	public void onWindowAdded(Workspace workspace, ChildWindow owner) {
		this.workspace = workspace;
		UpdatePiMaskNameList();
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
    public static Panel_edit2Controller create() {
    	FXMLLoader loader = UICoordinator.getInstance().createFXMLoader(FXML_PATH);    	
        if (null != loader) {
        	try {
        		Pane pane = (Pane)loader.load();
        		Panel_edit2Controller controller = loader.<Panel_edit2Controller>getController();
        		controller.rootPane = pane;
        		return controller;    			
       		} catch (IOException e) {
       			logger.error(e.getMessage(), e);
   			}
       	}  
        return null;
		
	}
}
