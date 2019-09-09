package tirc.ma.dexipher2.views.panel;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.reactivex.Observable;
import io.reactivex.rxjavafx.observables.JavaFxObservable;
import io.reactivex.rxjavafx.schedulers.JavaFxScheduler;
import io.reactivex.schedulers.Schedulers;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.StringBinding;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TreeTableCell;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.ServerManager;
import tirc.ma.dexipher2.tools.AssayConvUtil;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher2.views.report.AssayHistoryRecord;
import tirc.ma.dexipher2.views.wm.ChildWindow;
import tirc.ma.dexipher2.views.wm.IChildWindowContent;
import tirc.ma.dexipher2.views.wm.WorkspaceController;
import tirc.ma.dexipher2.views.wm.ChildWindow.MarginRule;
import tirc.ma.dexipher_config.DeXipherSettings;
import tirc.ma.dexipher_model.EPanelStatus;
import tirc.ma.dexipher_model.EPrivilege;
import tirc.ma.dexipher_model.Panel;

public class PanelController extends WorkspaceController {

	public static String FXML_PATH = "fxml/panel/Panel.fxml";
	
	private static final Logger logger = LoggerFactory.getLogger(PanelController.class);
	
	private ServerManager server = UICoordinator.getInstance().getServerManager();
	
	// the data as an observable list 
    private ObservableList<PanelRecord> PanelRecordList = FXCollections.observableArrayList();
    private List<String> ID_CacheList = new ArrayList<String>();
    
    private AnchorPane SubPagePane;
	
	@FXML
    private AnchorPane ahpane_root;

	//@FXML
    //private AnchorPane ahpane_left;
	
	@FXML
    private AnchorPane ahpane_right;
	
	//@FXML
    //private SplitPane spane_root;
	
	//@FXML
    //private GridPane gd_left;
	
	@FXML
	private VBox btnPane;
	
	@FXML
	private Button btn_create;
	
	@FXML
    private Button btn_clone;

	@FXML
    private Button btn_modify;

	@FXML
    private Button btn_delete;
	
	@FXML
	private Button btn_view;
	
	@FXML
	private Button btn_reload;
	
	@FXML
    private TableView<PanelRecord> tb_data;
	
    @FXML
    private TableColumn<PanelRecord, String> tc_desc;

    @FXML
    private TableColumn<PanelRecord, String> tc_name;

    @FXML
    private TableColumn<PanelRecord, LocalDateTime> tc_time;
    
    @FXML
    private TableColumn<PanelRecord, String> tc_status;
    
    @FXML
	private void initialize() {
		logger.debug("PanelController initialize"); 
		
		UI_Button_init();
		UI_Table_init();
		//UI_SplitPane_init();
		UI_TextLanguage_init();
		UI_Function_Select();
		
		
    }
    
    private void UI_TextLanguage_init() {
    	
    	// I18N Setting
    	btn_create.textProperty().bind(I18N.createStringBinding("Panel.create_btn"));
    	btn_clone.textProperty().bind(I18N.createStringBinding("Panel.clone_btn"));
    	btn_modify.textProperty().bind(I18N.createStringBinding("Panel.modify_btn"));
    	btn_delete.textProperty().bind(I18N.createStringBinding("Panel.delete_btn"));
    	btn_view.textProperty().bind(I18N.createStringBinding("Panel.view_btn"));
    	btn_reload.textProperty().bind(I18N.createStringBinding("common.reload")); //#393: 多國語言修正	
    	
    	tc_name.textProperty().bind(I18N.createStringBinding("Panel.panel_name_tablecolumn"));
    	tc_time.textProperty().bind(I18N.createStringBinding("Panel.created_time_tablecolumn"));
    	tc_desc.textProperty().bind(I18N.createStringBinding("Panel.description_tablecolumn"));
    	tc_status.textProperty().bind(I18N.createStringBinding("Panel.status_tablecolumn"));
    }
    
    private void UI_Function_Select() {

    	if(!server.isLoginUserPrivilegeEnabled(EPrivilege.F_Panel_Create)) {
    		this.btnPane.getChildren().remove(btn_create);
    	}
    	if(!server.isLoginUserPrivilegeEnabled(EPrivilege.F_Panel_Clone)) {
    		this.btnPane.getChildren().remove(btn_clone);
    	}
    	if(!server.isLoginUserPrivilegeEnabled(EPrivilege.F_Panel_Modify)) {
    		this.btnPane.getChildren().remove(btn_modify);
    	}
    	if(!server.isLoginUserPrivilegeEnabled(EPrivilege.F_Panel_Delete)) {
    		this.btnPane.getChildren().remove(btn_delete);
    	}
    	if(!server.isLoginUserPrivilegeEnabled(EPrivilege.F_Panel_View)) {
    		this.btnPane.getChildren().remove(btn_view);
    	}

    }
    
    //
    private void UI_Button_init() {
    	
    	//double widthratio = 0.8;
    	//double heightratio = 0.2;
    	//double maxWidth = 100;
    	/*
    	UIModule.ListButton_UISetting(btn_create);
    	UIModule.ListButton_UISetting(btn_clone);
    	UIModule.ListButton_UISetting(btn_modify);
    	UIModule.ListButton_UISetting(btn_delete);
    	UIModule.ListButton_UISetting(btn_view);
    	UIModule.ListButton_UISetting(btn_reload);
    	*/
    	//btn_create.prefWidthProperty().bind(ahpane_left.widthProperty().multiply(widthratio));
    	//btn_clone.prefWidthProperty().bind(ahpane_left.widthProperty().multiply(widthratio));
    	//btn_modify.prefWidthProperty().bind(ahpane_left.widthProperty().multiply(widthratio));
    	//btn_delete.prefWidthProperty().bind(ahpane_left.widthProperty().multiply(widthratio));
    	//btn_view.prefWidthProperty().bind(ahpane_left.widthProperty().multiply(widthratio));
    	//btn_reload.prefWidthProperty().bind(ahpane_right.widthProperty().multiply(0.12));
    	
    	//btn_create.setMaxWidth(maxWidth);
    	//btn_clone.setMaxWidth(maxWidth);
    	//btn_modify.setMaxWidth(maxWidth);
    	//btn_delete.setMaxWidth(maxWidth);
    	//btn_view.setMaxWidth(maxWidth);
    	//btn_reload.setMaxWidth(maxWidth);
    	
    	
    	//btn_create.prefHeightProperty().bind(ahpane_left.heightProperty().multiply(heightratio));
    	//btn_clone.prefHeightProperty().bind(ahpane_left.heightProperty().multiply(heightratio));
    	//btn_modify.prefHeightProperty().bind(ahpane_left.heightProperty().multiply(heightratio));
    	//btn_delete.prefHeightProperty().bind(ahpane_left.heightProperty().multiply(heightratio));
    	//btn_view.prefHeightProperty().bind(ahpane_left.heightProperty().multiply(heightratio));
    	//btn_reload.prefHeightProperty().bind(ahpane_right.heightProperty().multiply(0.8));
    	
    	//
    	registCreateBtn();
    	registCloneBtn();
    	registModifyBtn();
    	registDeleteBtn();
    	registViewBtn();
    	registReloadBtn();
    }

    private void UI_Table_init() {
    	
    	tb_data.setPlaceholder(new Label(""));
    	
    	//
    	tb_data.setItems(PanelRecordList);
    	  	
    	//
    	tc_name.setCellValueFactory(cellData -> cellData.getValue().NameProperty());
    	tc_desc.setCellValueFactory(cellData -> cellData.getValue().DescriptionProperty());
    	tc_time.setCellValueFactory(cellData -> cellData.getValue().createdTimeProperty());
		//#551 - 所有時區統一美式顯示:”月/日/年,時間
    	tc_time.setCellFactory(tc-> new TableCell<PanelRecord, LocalDateTime>(){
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
    	tc_status.setCellValueFactory(cellData -> cellData.getValue().StatusInfoProperty());
    	
    	//
    	registTableEvent();
    }
    
    //
    private void registCreateBtn() {
    	JavaFxObservable.actionEventsOf(btn_create)
    	.subscribe((ae)->{
    		openSubPage(Panel_edit2Controller.WorkMode.Create);
    	});
    }
    
    private void registCloneBtn() {
    	JavaFxObservable.actionEventsOf(btn_clone)
    	.flatMap(resp->{
    		if(!tb_data.getSelectionModel().isEmpty()) {
    			LocalDateTime item_now = LocalDateTime.now();
    			String new_panelname = new String(tb_data.getSelectionModel().getSelectedItem().getName() + "_"  + item_now.toString());
    			return server.rxCreatePanel(new_panelname, "", tb_data.getSelectionModel().getSelectedItem().getInfoList()).subscribeOn(Schedulers.io());
    		}
    		else
    			return Observable.empty();
    	})
    	.observeOn(JavaFxScheduler.platform())
    	.doOnNext((ae)->{
    		if(!tb_data.getSelectionModel().isEmpty()) {
    			TableInfoUpdate();
    		}
    	})
		.subscribe();
    }
    
    private void registModifyBtn() {
    	JavaFxObservable.actionEventsOf(btn_modify)
    	.subscribe((ae)->{
    		if(!tb_data.getSelectionModel().isEmpty())
    			openSubPage(Panel_edit2Controller.WorkMode.Modify);
    	});
    }
    
    private void registDeleteBtn() {
    	JavaFxObservable.actionEventsOf(btn_delete)
    	.observeOn(JavaFxScheduler.platform())
    	.flatMap(resp->{
    		if(!tb_data.getSelectionModel().isEmpty()) {
    			String id_tmp = tb_data.getSelectionModel().getSelectedItem().getID();
    			ID_CacheList.remove(id_tmp);
    			return server.rxdeletePanel(id_tmp).subscribeOn(Schedulers.io());
    		}
    		else {
    			return Observable.empty();
    		}
    	})
    	.doOnNext((ae)->{
    		if((!tb_data.getSelectionModel().isEmpty())&&(ae)) {
    			int idx = tb_data.getSelectionModel().getSelectedIndex();
    			PanelRecordList.remove(idx);
    		}
    	})
		.subscribe();
    }
    
    private void registViewBtn() {
    	JavaFxObservable.actionEventsOf(btn_view)
    	.subscribe((ae)->{
    		if(!tb_data.getSelectionModel().isEmpty())
    			openSubPage(Panel_edit2Controller.WorkMode.View);
    	});
    }
    
    private void registReloadBtn() {
    	JavaFxObservable.actionEventsOf(btn_reload)
    	.flatMap(resp->{
    		List<String> ID_List = new ArrayList<String>();
    		
    		Observable<Boolean> getIDObj = server.rxfindAllIdPanel(ID_List)
        	    	.subscribeOn(Schedulers.io())
        	    	.doOnNext(flag->{
        	    		for(String item : ID_List) 
        	    			System.out.println("panel ID : " + item);
        	    	})
        	    	.doFinally(()->{
        	    		btn_reload.setDisable(true);
        	    		PanelRecordList.clear();
        	    		
        	    		// Reset the cache list
        	    		ID_CacheList.clear();
        	    		ID_CacheList.addAll(ID_List);
        	    		
        	    		System.out.println("Read ID Complete");
        	    	});
    		
    		Observable<Panel> getInfoObj = Observable.fromIterable(ID_List)
        			.flatMap(item->{
        				return server.rxfindInfoPanel(item)
        						.subscribeOn(Schedulers.io())
        						.observeOn(JavaFxScheduler.platform())
        						.doOnNext((info)->{
        							PanelRecord panel_item = new PanelRecord();
        							AssayConvUtil.PanelTransferRecord(info, panel_item);
        							PanelRecordList.add(panel_item);
        						});
        			})
        			.observeOn(JavaFxScheduler.platform())
        			.doFinally(()->{
        	    		btn_reload.setDisable(false);
        	    		System.out.println("Reload Complete");
        	    	});
    		
    		return Observable.concat(getIDObj, getInfoObj).subscribeOn(Schedulers.io());
    	})
		.subscribe();
    }
    
    private void registTableEvent() {
    	JavaFxObservable.changesOf(tb_data.getSelectionModel().selectedItemProperty())
    	.observeOn(JavaFxScheduler.platform())
    	.doOnNext((ae)->{
    		if(tb_data.getSelectionModel().getSelectedItem().getStatus()==EPanelStatus.READ_ONLY) {
    			btn_modify.setDisable(true);
    			btn_delete.setDisable(true);
    		}
    		else {
    			btn_modify.setDisable(false);
    			btn_delete.setDisable(false);
    		}
    	})
		.subscribe();
    }
    
    //
    private void openSubPage(Panel_edit2Controller.WorkMode Mode) {
    		Panel_edit2Controller controller = Panel_edit2Controller.create();
    		controller.setParentController(this);
    		controller.setPageMode(Mode);
    		if(Mode==Panel_edit2Controller.WorkMode.Modify) {
    			PanelRecord data = tb_data.getSelectionModel().getSelectedItem();
    			System.out.println("Open ID :" + data.getID() + "len : " + data.getID().length());
    			controller.setModifyRecord(data.getID());
    		}
    		else if(Mode==Panel_edit2Controller.WorkMode.View) {
    			PanelRecord data = tb_data.getSelectionModel().getSelectedItem();
    			controller.setInfoView(data.getID());
    		}
    		
			StringBinding sb = Bindings.createStringBinding(()->"Panel Edit"); //TODO: I18N
			showChildWindow(sb, controller);
    }
    
    private void showChildWindow(StringBinding binding, IChildWindowContent content) {
		ChildWindow childWindow = new ChildWindow(this);
		childWindow.getTitleLabel().textProperty().bind(binding);
		childWindow.setContent(content);
		childWindow.setMarginRule(MarginRule.TOP, 20);
		childWindow.setMarginRule(MarginRule.BOTTOM, 20);
		childWindow.setMarginRule(MarginRule.LEFT_PERCENT, 0.1);
		childWindow.setMarginRule(MarginRule.RIGHT_PERCENT, 0.1);
		this.addChildWindow(childWindow);
	}
    
	private void TableInfoUpdate() {
    	List<String> ID_List = new ArrayList<String>();
    	List<String> ID_List_Add = new ArrayList<String>();
    	List<String> ID_List_Del = new ArrayList<String>();
    	
    	Observable<Boolean> getIDObj = server.rxfindAllIdPanel(ID_List)
    	    	.subscribeOn(Schedulers.io())
    	    	.doOnNext(resp->{
    	    		for(String item : ID_List) 
    	    			System.out.println("panel ID : " + item);

    	    		if(ID_CacheList.size()!=0) {
    	    			
    	    			// Find NEW Item
    	    			ID_List_Add.addAll(ID_List);
    	    			ID_List_Add.removeAll(ID_CacheList);
    	    			
    	    			// Find Delete Item
    	    			ID_List_Del.addAll(ID_CacheList);
    	    			ID_List_Del.removeAll(ID_List);
    	    			
    	    			// remove the delete item from table
    	    			if(!ID_List_Del.isEmpty()) {
    	    				for(int idx=0;idx<PanelRecordList.size();idx++) {
    	    					if(ID_List_Del.contains(PanelRecordList.get(idx).getID())) {
    	    						PanelRecordList.remove(idx);
    	    					}
    	    				}
    	    			}
    	    			
    	    			// update the cache id list
    	    			ID_CacheList.addAll(ID_List_Add);
    	    			ID_CacheList.removeAll(ID_List_Del);    	    			
    	    		}
    	    		else {
    	    			ID_CacheList.addAll(ID_List);
    	    			ID_List_Add.addAll(ID_List);
    	    		}
    	    	})
    	    	.doFinally(()->{
    	    		System.out.println("Finally");
    	    	});
    	
    	Observable<Panel> getInfoObj = Observable.fromIterable(ID_List_Add)
    			.flatMap(item->{
    				return server.rxfindInfoPanel(item)
    						.subscribeOn(Schedulers.io())
    						.observeOn(JavaFxScheduler.platform())
    						.doOnNext((info)->{
    							PanelRecord panel_item = new PanelRecord();
    							AssayConvUtil.PanelTransferRecord(info, panel_item);
    							PanelRecordList.add(panel_item);
    						});
    			})
    			.subscribeOn(Schedulers.io());

    	Observable.concat(getIDObj, getInfoObj).subscribe();
    }
    
    //
    public void PanelRecord_Reflash() {
    	TableInfoUpdate();
    }
    
    public void PanelRecord_ModifyDataReload(String Panel_ID) {
    	String temp = Panel_ID.trim();	
    	ID_CacheList.remove(temp);
    	for(int idx=0;idx<PanelRecordList.size();idx++) {
			if(PanelRecordList.get(idx).getID().equals(Panel_ID)) {
				PanelRecordList.remove(idx);
				break;
			}
		}
    }
    
    public void clearChildrenNode(Node page) {
    	ahpane_root.getChildren().remove(page);
    	//spane_root.setDisable(false);
    }

	@Override
	public void onFirstSelected() {
		super.onFirstSelected();
		
		TableInfoUpdate();
	}
    
    
	
}
