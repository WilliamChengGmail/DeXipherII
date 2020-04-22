package tirc.ma.dexipher2.views.protocol;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.reactivex.Observable;
import io.reactivex.disposables.Disposable;
import io.reactivex.rxjavafx.observables.JavaFxObservable;
import io.reactivex.rxjavafx.schedulers.JavaFxScheduler;
import io.reactivex.schedulers.Schedulers;
import javafx.beans.binding.StringBinding;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Pane;
import tirc.ma.dexipher2.ErrorDefTable;
import tirc.ma.dexipher2.ErrorMessage;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.ServerManager;
import tirc.ma.dexipher2.DeXipherUtil;
import tirc.ma.dexipher2.ErrorDef.ErrorType;
import tirc.ma.dexipher2.tools.AssayIO;
import tirc.ma.dexipher2.tools.DialogUtil;
import tirc.ma.dexipher2.views.ObjectPermissionController;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher2.views.panel.PanelRecord;
import tirc.ma.dexipher2.views.protocol.ProtocolDetailController.ProtocolSaveResult;
import tirc.ma.dexipher2.views.wm.WorkspaceController;
import tirc.ma.dexipher_config.DeXipherSettings;
import tirc.ma.dexipher_model.DexipherModelException;
import tirc.ma.dexipher_model.EPrivilege;
import tirc.ma.dexipher_model.EProtocolStatus;
import tirc.ma.dexipher_model.EProtocolType;
import tirc.ma.dexipher_model.Protocol;
import tirc.ma.dexipher_model.ProtocolAbstract;
import tirc.ma.dexipher_model.DexipherModelException.Reason;
import tirc.tool.rdbasst.ObjectConverter;

public class ProtocolController extends WorkspaceController  {

	private static final Logger logger = LoggerFactory.getLogger(ProtocolController.class);
	
	public static String FXML_PATH = "fxml/protocol/Protocol.fxml";
	
	@FXML
	private AnchorPane root_pane;

	@FXML
	private TitledPane filterTitledPane;

	@FXML
	private AnchorPane result_pane;

	@FXML
	private Button new_qualitative_button;

	@FXML
	private Button new_quantitative_button;

	@FXML
	private Button clone_button;

	@FXML
	private Button modify_button;

	@FXML
	private Button delete_button;

	@FXML
	private Button view_button;

	@FXML
	private Button import_button;

	@FXML
	private Button export_button;
	
	@FXML
	private Button permission_button;

	@FXML
	private Pane buttonPane;
	
	// filter condition
	@FXML
    private ComboBox<String> filter_type;
	@FXML
    private TextField filter_protocol_name;
	@FXML
    private ComboBox<String> filter_owner;
	@FXML
    private ComboBox<String> filter_group;
	@FXML
    private Button filter_search;
	@FXML
    private Button filter_reset;

	@FXML
	private TableColumn<ProtocolItem, String> typeCol;
	@FXML
	private TableColumn<ProtocolItem, String> nameCol;
	@FXML
	private TableColumn<ProtocolItem, String> descCol;
	@FXML
	private TableColumn<ProtocolItem, String> statusCol;
	@FXML
	private TableColumn<ProtocolItem, LocalDateTime> ctCol;
	@FXML
	private TableColumn<ProtocolItem, String> ownerCol;
	@FXML
	private TableColumn<ProtocolItem, String> groupCol;
	@FXML
	private TableColumn<ProtocolItem, String> permCol;
	@FXML
    private TableView<ProtocolItem> protocolTable;
	
    private ObservableList<ProtocolItem> protocolItemList;
    //private CheckBox selectAllChkBox = new CheckBox();

    private boolean init = false;
    private Disposable searchDisposable;

	@FXML
	private void initialize() {
		logger.debug("ProtocolController initialize");

		protocolSelected(null);
		
		//init_FilterPane();
		init_ResultPane();
		
		setup_ui_privilege();

		registerAction_protocolTable();
		registerAction_filterBar();
		registerAction_newProtocolBtn(EProtocolType.QUALITATIVE, new_qualitative_button);
		registerAction_newProtocolBtn(EProtocolType.QUANTITATIVE, new_quantitative_button);
		registerAction_cloneBtn();
		registerAction_deleteBtn();
		registerAction_permissionBtn();
		registerAction_modifyAndViewBtn(modify_button, true);
		registerAction_modifyAndViewBtn(view_button, false);
		
		registerAction_importBtn();
		registerAction_exportBtn();
		
		init_language();
	}

	private void init_language() {
		new_qualitative_button.textProperty().bind(I18N.createStringBinding("protocol.button.new_qualitative"));
		new_quantitative_button.textProperty().bind(I18N.createStringBinding("protocol.button.new_quantitative"));
		clone_button.textProperty().bind(I18N.createStringBinding("protocol.button.clone"));
		modify_button.textProperty().bind(I18N.createStringBinding("protocol.button.modify"));
		delete_button.textProperty().bind(I18N.createStringBinding("protocol.button.delete"));
		view_button.textProperty().bind(I18N.createStringBinding("protocol.button.view"));
		import_button.textProperty().bind(I18N.createStringBinding("protocol.button.import"));
		export_button.textProperty().bind(I18N.createStringBinding("protocol.button.export"));
		permission_button.textProperty().bind(I18N.createStringBinding("protocol.button.permission"));
		filter_search.textProperty().bind(I18N.createStringBinding("protocol.button.filter_search"));
	    filter_reset.textProperty().bind(I18N.createStringBinding("protocol.button.filter_reset"));
		filter_protocol_name.promptTextProperty().bind(I18N.createStringBinding("protocol.table.col_name")); //#393: 多國語言修正

	}

	private void registerAction_exportBtn() {
		
		
		JavaFxObservable.actionEventsOf(export_button)
		.doOnNext((ae)->{
			//#393: 多國語言修正
    		File file = UICoordinator.getInstance().openDirectoryChooser(I18N.get("filedialog.title.exprot_protocol"));
    		if(file!=null) {
    			AssayIO assayIO = new AssayIO(file);
    			ProtocolItem item = protocolTable.getSelectionModel().getSelectedItem();
    			assayIO.exporProtocol(file, item.getProtocol().getId());
    		} 
		})
		.doOnError(e->{
			e.printStackTrace();
		})
		.retry()
		.subscribe();
	}

	private void registerAction_importBtn() {
		JavaFxObservable.actionEventsOf(import_button)
    	.doOnNext((ae)->{
    		File file = UICoordinator.getInstance().openFileChooser(
    				I18N.get("filedialog.title.import_protocol"), //#393: 多國語言修正
    				"*.zip", "Import files (*.zip)");
    		if(file!=null) {
	    		AssayIO assayIO = new AssayIO();
	    		assayIO.importProtocol(file);
    		}
    	})
    	.retry()
    	.observeOn(JavaFxScheduler.platform())
		.subscribe();
	}

	private void setup_ui_privilege() {
		ServerManager server = UICoordinator.getInstance().getServerManager();

    	if(!server.isLoginUserPrivilegeEnabled(EPrivilege.F_Protocol_Clone)) {
    		buttonPane.getChildren().remove(this.clone_button);
    	}
    	if(!server.isLoginUserPrivilegeEnabled(EPrivilege.F_Protocol_Delete)) {
    		buttonPane.getChildren().remove(this.delete_button);
    	}
    	if(!server.isLoginUserPrivilegeEnabled(EPrivilege.F_Protocol_Export)) {
    		buttonPane.getChildren().remove(this.export_button);
    	}
    	if(!server.isLoginUserPrivilegeEnabled(EPrivilege.F_Protocol_Import)) {
    		buttonPane.getChildren().remove(this.import_button);
    	}
    	if(!server.isLoginUserPrivilegeEnabled(EPrivilege.F_Protocol_Modify)) {
    		buttonPane.getChildren().remove(this.modify_button);
    	}
    	if(!server.isLoginUserPrivilegeEnabled(EPrivilege.F_Protocol_NewQualitative)) {
    		buttonPane.getChildren().remove(this.new_qualitative_button);
    	}
    	if(!server.isLoginUserPrivilegeEnabled(EPrivilege.F_Protocol_NewQuantitative)) {
    		buttonPane.getChildren().remove(this.new_quantitative_button);
    	}
    	if(!server.isLoginUserPrivilegeEnabled(EPrivilege.F_Protocol_Permission)) {
    		buttonPane.getChildren().remove(this.permission_button);
    	}
    	if(!server.isLoginUserPrivilegeEnabled(EPrivilege.F_Protocol_View)) {
    		buttonPane.getChildren().remove(this.view_button);
    	}
	}

	private void registerAction_deleteBtn() {
		ServerManager server = UICoordinator.getInstance().getServerManager();

		JavaFxObservable.actionEventsOf(delete_button)
		.map(ae->protocolTable.getSelectionModel().getSelectedItem())
		.filter(item->(null!=item))
		.filter(item->{
			ProtocolAbstract protocol = item.getProtocol();
			String protocolId = protocol.getId();
			EProtocolStatus status = protocol.getStatus();
			logger.info("delete protocol id:{}", protocolId);
			if (EProtocolStatus.APPLIED != status) {
				Optional<ButtonType> result = DialogUtil.showConfirmDialog(
						I18N.get("dialog.title.confirm"),
						null,
						I18N.get("dialog.content.delete_confirm"));
				if (result.get() == ButtonType.OK){
					return true;
				}
			}
			return false;			
		})
		.observeOn(Schedulers.io())
		.doOnNext(item->{
			ProtocolAbstract protocol = item.getProtocol();
			String protocolId = protocol.getId();
			server.deleteProtocol(protocolId);
		})
		.observeOn(JavaFxScheduler.platform())
		.doOnError(ex->{
			ErrorMessage msg = ErrorDefTable.getMessage(ex);			
			
			String title = I18N.get("dialog.title.error");
			if (ErrorType.Unknown==msg.getDef().getType()) {
				DialogUtil.showErrorDialog(title, null, msg.getLocalizedMessage(), ex);
			}else {
				DialogUtil.showErrorDialog(title, null, msg.getLocalizedMessage(), null);
			}	
		})
		.retry()
		.subscribe(item->{
			protocolItemList.remove(item);
			if (protocolItemList.isEmpty()) {
				protocolSelected(null);
			}
		});
	}

	private void registerAction_protocolTable() {
		JavaFxObservable.valuesOf(protocolTable.getSelectionModel().selectedItemProperty())
		.subscribe(item->{
			protocolSelected(item);
		});
	}

	private void registerAction_modifyAndViewBtn(Button btn, boolean editable) {
		ServerManager server = UICoordinator.getInstance().getServerManager();

		JavaFxObservable.actionEventsOf(btn)
		.map(ae->Optional.ofNullable(protocolTable.getSelectionModel().selectedItemProperty()))
		.filter(optional->optional.isPresent())
		.map(optional->optional.get().get())
		//#609 - PROTOCOL文件鎖定機制，不允同時編輯同一份PROTOCOL文件
		.filter(item->{
			if (editable) {  //in edit mode, try to lock the resource 
				boolean locked = server.lock(item.getProtocol().getId());
				logger.info("lock the resource({}), result:{}",item.getProtocol().getId(), locked);
				if (!locked) {
					DexipherModelException ex = new DexipherModelException(Reason.LOCK_ERROR);
					DeXipherUtil.logAndShowErrorDialog(logger, "failed to lock the resource", ex);
				}
				return locked;
			}
			return true;
		})
		.observeOn(Schedulers.io())
		.map(item->ProtocolEditorFactory.getProtocolExtData(item, server))
		.observeOn(JavaFxScheduler.platform())
		.subscribe(data->{
			Protocol protocol = data.getProtocol();

			ProtocolEditorFactory.show(
					this, 
					protocol.getProtocolType(), 
					data, 
					editable,
					(event, result)->protocolEditor_onSaved((ProtocolSaveResult)result)
					);
			
		});
	}
	
	private void protocolEditor_onSaved(ProtocolSaveResult data) {
		ServerManager server = UICoordinator.getInstance().getServerManager();
		
		Observable.just(data)
		.observeOn(Schedulers.io())		
		.map(result->{
			Object[] newResult = new Object[2];
			ProtocolAbstract abstractProtocol = server.findAbstractProtocolByID(result.protocolId);
			newResult[0] = result;
			newResult[1] = abstractProtocol;
			return newResult;
		})
		.filter(result->(null!=result[1]))
		.observeOn(JavaFxScheduler.platform())		
		.doOnNext(result->{
			ProtocolSaveResult saveResult = (ProtocolSaveResult) result[0];
			ProtocolAbstract abstractProtocol = (ProtocolAbstract) result[1]; 				
			ProtocolItem item = new ProtocolItem(abstractProtocol);
			if (saveResult.isNew) {
				protocolItemList.add(item);
			} else {
				int index = protocolTable.getSelectionModel().getSelectedIndex();
				protocolItemList.set(index, item);
			}
			protocolTable.getSelectionModel().select(item);
			protocolTable.scrollTo(item);			
		})
		.subscribe();
		
	}
	
	private void registerAction_cloneBtn() {
		JavaFxObservable.actionEventsOf(clone_button)
		.map(ae->protocolTable.getSelectionModel().selectedItemProperty().get())
		.filter(item->(null!=item))
		.map(item->item.getProtocol().getId())
		.observeOn(Schedulers.io())
		.map(this::cloneProtocol)
		.observeOn(JavaFxScheduler.platform())
		.subscribe(newAbstract->{
			//System.out.println(newAbstract);
			ProtocolItem item = new ProtocolItem(newAbstract);
			protocolItemList.add(item);
			protocolTable.getSelectionModel().select(item);
			protocolTable.scrollTo(item);
		});
	}

	private void registerAction_filterBar() {
		
		JavaFxObservable.actionEventsOf(filter_search)
		.subscribe(ae->{

			EProtocolType type = null;
			try {
				type = EProtocolType.valueOf(filter_type.getSelectionModel().getSelectedItem());			
			} catch (Exception ex) {	}			
			
			String name = null;
			if (!filter_protocol_name.getText().isEmpty()) {
				name = filter_protocol_name.getText();
			}
			
			String ownerId = null;
			if (filter_owner.getSelectionModel().getSelectedIndex()>0) {
				ownerId = filter_owner.getSelectionModel().getSelectedItem();
			}
			
			String groupId = null;
			if (filter_group.getSelectionModel().getSelectedIndex()>0) {
				groupId = filter_group.getSelectionModel().getSelectedItem();
			}
			
			logger.debug("filter:{},{},{},{}",type, name, ownerId, groupId );
			listProtocols(type, name, ownerId, groupId);
		});

		JavaFxObservable.actionEventsOf(filter_reset)
		.subscribe(ae->{
			filter_type.getSelectionModel().select(0);
			filter_protocol_name.setText("");
			filter_owner.getSelectionModel().select(0);
			filter_group.getSelectionModel().select(0);
		});
	}

	private void registerAction_permissionBtn() {
		JavaFxObservable.actionEventsOf(permission_button)
		.map(ae->protocolTable.getSelectionModel().selectedItemProperty().get())
		.filter(item->(null!=item))
		.observeOn(JavaFxScheduler.platform())
		.subscribe(item->{			
			
			ObjectPermissionController controller = ObjectPermissionController.create();
			controller.setObjecInfo(item.getProtocol().getName(), item.getProtocol().getId(), null);
			StringBinding sb;
			if (item.getProtocol().isWritable()) {
				sb = I18N.createStringBinding("objectpermission.title");
				controller.setEditable(true);
			} else {
				sb = I18N.createStringBinding("objectpermission.title.readonly");
				controller.setEditable(false);
			}
				
			registerAction_permissionWindow(controller);
				
			showChildWindowEx(sb, controller);
		});
	}
	
	
    private Disposable permApplyDisp = null;
    private void registerAction_permissionWindow(ObjectPermissionController controller) {    	
    	if (null != permApplyDisp && !permApplyDisp.isDisposed()) permApplyDisp.dispose();
    	
    	permApplyDisp = controller.getApplySubject()
    	.subscribe(obj->{
    		selectedRowItemupdate();
    	});
		
	}
	
	private void registerAction_newProtocolBtn(EProtocolType type, Button btn) {
		ServerManager server = UICoordinator.getInstance().getServerManager();

		JavaFxObservable.actionEventsOf(btn)
		.observeOn(Schedulers.io())
		.map(ae->ProtocolEditorFactory.getProtocolExtData(null, server))
		.observeOn(JavaFxScheduler.platform())
		.subscribe(data->{
			
			ProtocolEditorFactory.show(
					this, 
					type, 
					data, 
					true, 
					(event,result)->protocolEditor_onSaved((ProtocolSaveResult)result)
					);
			
		});
	}
	private ProtocolAbstract cloneProtocol(String pid) {
		ServerManager server = UICoordinator.getInstance().getServerManager();

		String new_pid = UUID.randomUUID().toString();

		Protocol protocol = server.findProtocolByID(pid);
		protocol.setId(new_pid);
		String name = protocol.getProtocolName();
		protocol.setProtocolName(name+"_"+LocalDateTime.now().toString());

		server.createProtocol(protocol);

		return server.findAbstractProtocolByID(new_pid);
	}

	private void protocolSelected(ProtocolItem item) {

			clone_button.setDisable(true);
			modify_button.setDisable(true);
			delete_button.setDisable(true);
			view_button.setDisable(true);
			permission_button.setDisable(true);
			export_button.setDisable(true);
			
			if (null==item) return;

			ProtocolAbstract absProtocol = item.getProtocol();

			view_button.setDisable(false);
			permission_button.setDisable(false);
			clone_button.setDisable(false);
			
			if (EProtocolStatus.EDIT != item.getProtocol().getStatus()) {
				export_button.setDisable(false);
			}
						
			// protocol status is applied, delete/modify is disable
			if (EProtocolStatus.APPLIED==item.getProtocol().getStatus()) {
				modify_button.setDisable(true);
				delete_button.setDisable(true);				
			} else {
				// protocol status is not applied, check user permission
				if (absProtocol.isWritable()) { 
					// read/write
					modify_button.setDisable(false);
					delete_button.setDisable(false);				
				} else { 
					// read only, delete/modify is disable
					modify_button.setDisable(true);
					delete_button.setDisable(true);								
				}
			}
			
	}

	private void init_ResultPane() {
		typeCol.textProperty().bind(I18N.createStringBinding("protocol.table.col_type"));
		typeCol.setCellValueFactory(v->new SimpleStringProperty(v.getValue().getProtocol().getType().name()));

		nameCol.textProperty().bind(I18N.createStringBinding("protocol.table.col_name"));
		nameCol.setCellValueFactory(v->new SimpleStringProperty(v.getValue().getProtocol().getName()));
		
		descCol.textProperty().bind(I18N.createStringBinding("protocol.table.col_desc"));
		descCol.setCellValueFactory(v->new SimpleStringProperty(v.getValue().getProtocol().getDesc()));

		statusCol.textProperty().bind(I18N.createStringBinding("protocol.table.col_status"));
		statusCol.setCellValueFactory(v->new SimpleStringProperty(transferStatusName(v.getValue().getProtocol().getStatus().name())));

		ctCol.textProperty().bind(I18N.createStringBinding("protocol.table.col_create_time"));
		ctCol.setCellValueFactory(v->v.getValue().createdTimeProperty());
		//#551 - 所有時區統一美式顯示:”月/日/年,時間
		ctCol.setCellFactory(tc-> new TableCell<ProtocolItem, LocalDateTime>(){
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

		ownerCol.textProperty().bind(I18N.createStringBinding("protocol.table.col_owner"));
		ownerCol.setCellValueFactory(v->new SimpleStringProperty(v.getValue().getProtocol().getOwner()));

		groupCol.textProperty().bind(I18N.createStringBinding("protocol.table.col_group"));
		groupCol.setCellValueFactory(v->new SimpleStringProperty(v.getValue().getProtocol().getDataGroupName()));

		permCol.textProperty().bind(I18N.createStringBinding("protocol.table.col_permission"));
		permCol.setCellValueFactory(v->new SimpleStringProperty(v.getValue().getProtocol().getPermissionString()));

		protocolItemList =  FXCollections.observableArrayList(new ArrayList<ProtocolItem>());
		protocolTable.setItems(protocolItemList);

		protocolTable.setPlaceholder(new Label(""));
	}

	private void init_FilterPane() {
		
		filter_type.getItems().clear();
		filter_owner.getItems().clear();
		filter_group.getItems().clear();
		
		filter_type.getItems().add(I18N.get("common.select_type"));   //#393: 多國語言修正	
		filter_owner.getItems().add(I18N.get("common.select_owner")); //#393: 多國語言修正	
		filter_group.getItems().add(I18N.get("common.select_group")); //#393: 多國語言修正	
		
		filter_type.getSelectionModel().select(0);
		filter_owner.getSelectionModel().select(0);
		filter_group.getSelectionModel().select(0);
		
	    // TYPE filter
		EProtocolType[] protoTypes = EProtocolType.values();
		for (int i=0; i < protoTypes.length; i++) {
			filter_type.getItems().add(protoTypes[i].name());
		}
				
		listUsers();
		listGroups();
	}

	private void listProtocols(EProtocolType type, String protocolName, String ownerID, String dataGroupName) {
		ServerManager server = UICoordinator.getInstance().getServerManager();

		if (null!=searchDisposable) searchDisposable.dispose();

		protocolItemList.clear();
		protocolSelected(null);

		searchDisposable = Observable.just(1)
		.observeOn(Schedulers.io())
		.flatMap(n->Observable.fromIterable(server.getProtocolIDList(type, protocolName, ownerID, dataGroupName, null, null)))
		.map(server::findAbstractProtocolByID)
		.observeOn(JavaFxScheduler.platform())
		.subscribe(abstractProtocol->{
			logger.debug("object is "+abstractProtocol);
			ProtocolItem item = new ProtocolItem(abstractProtocol);
			protocolItemList.add(item);
		});
	}

	private void listUsers() {
		ServerManager server = UICoordinator.getInstance().getServerManager();

		Observable.just(1)
		.observeOn(Schedulers.io())
		.flatMap(n->Observable.fromIterable(server.findAllUsers()))
		.observeOn(JavaFxScheduler.platform())
		.subscribe(user->{
			filter_owner.getItems().add(user.getAccount());
		});
	}

	private void listGroups() {
		ServerManager server = UICoordinator.getInstance().getServerManager();

		Observable.just(1)
		.observeOn(Schedulers.io())
		.flatMap(n->Observable.fromIterable(server.findUsedDataGroups()))		
		.observeOn(JavaFxScheduler.platform())
		.subscribe(group->{
			filter_group.getItems().add(group);
		});
	}

	private String transferStatusName(String name) {
		if(name.equals("EDIT")) {
			return new String("Incomplete");
		}
		else if(name.equals("EDIT_COMPLETED")) {
			return new String("");
		}
		else if(name.equals("APPLIED")) {
			return new String("Used");
		}
		else
			return new String("");
	}
	
	//
	private void selectedRowItemupdate() {
		ServerManager server = UICoordinator.getInstance().getServerManager();
		
		if(!protocolTable.getSelectionModel().isEmpty()) {
			try {
				String protocolId = protocolTable.getSelectionModel().getSelectedItem().getProtocol().getId();
				ProtocolAbstract protocolabs = server.findAbstractProtocolByID(protocolId);
				ProtocolItem item = new ProtocolItem(protocolabs);
				protocolItemList.set(protocolTable.getSelectionModel().getSelectedIndex(), item);
				protocolTable.getSelectionModel().select(item);  //set item selected
			} catch (Exception e) {
				// fix issue: #231,#232 : 假如已經無法存取此protocol，則從表格中移除，並還原預設ui設定
				if (e instanceof SecurityException) {
					ProtocolItem item = protocolTable.getSelectionModel().getSelectedItem();
					protocolItemList.remove(item);
					protocolTable.getSelectionModel().clearSelection();
					this.protocolSelected(null);
				}
			}
		}
	}
	
	@Override
	public void onSelected() {
		super.onSelected();
		if (!init) {
			listProtocols(null, null, null, null);
			init = true;
		}
		init_FilterPane(); //#393: 多國語言修正	
	}

	public class ProtocolItem {
		private BooleanProperty selected = new SimpleBooleanProperty();
		private ProtocolAbstract protocol;
		private ObjectProperty<LocalDateTime> createdTime = new SimpleObjectProperty<LocalDateTime>();

		public ProtocolItem(ProtocolAbstract protocol) {
			this.protocol = protocol;
			createdTime.set(ObjectConverter.convert(protocol.getCreatedTS(), LocalDateTime.class));
		}
		public BooleanProperty selectedProperty() {
			return selected;
		}
		public ProtocolAbstract getProtocol() {
			return protocol;
		}
		public ObjectProperty<LocalDateTime> createdTimeProperty() {
			return createdTime;
		}
		
	}



}
