package tirc.ma.dexipher2.views.report;

import java.io.IOException;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.reactivex.Observable;
import io.reactivex.disposables.Disposable;
import io.reactivex.rxjavafx.observables.JavaFxObservable;
import io.reactivex.rxjavafx.schedulers.JavaFxScheduler;
import io.reactivex.schedulers.Schedulers;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.scene.control.TreeTableCell;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.util.StringConverter;
import tirc.ma.dexipher2.DeXipherUtil;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.ServerManager;
import tirc.ma.dexipher2.components.TitleBorder;
import tirc.ma.dexipher2.components.UIModule;
import tirc.ma.dexipher2.tools.AssayConvUtil;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher2.views.wm.ChildWindow;
import tirc.ma.dexipher2.views.wm.IChildWindowContent;
import tirc.ma.dexipher2.views.wm.Workspace;
import tirc.ma.dexipher_config.DeXipherSettings;
import tirc.ma.dexipher_model.EProtocolStatus;
import tirc.ma.dexipher_model.EProtocolType;
import tirc.ma.dexipher_model.ProtocolAbstract;
import tirc.tool.rdbasst.ObjectConverter;

public class Assays_applyprotocolController implements IChildWindowContent {

	public static String FXML_PATH = "fxml/report/Assays_applyprotocol.fxml";
	
	private ServerManager server = UICoordinator.getInstance().getServerManager();
	
	//private AssaysController ParentController;
	
	private Workspace workspace;
	private ChildWindow myWindow;
	
	
	// the data as an observable list of Assay Record
    private ObservableList<AssayHistoryRecord> ProtocolRecord = FXCollections.observableArrayList();
    
    private Disposable protocolDisposable;
	
	private static final Logger logger = LoggerFactory.getLogger(AssaysController.class);
		
    @FXML
    private AnchorPane ahpane_root;
    
    @FXML
    private Label lb_to;

    @FXML
    private Button btn_search;
    
    @FXML
    private Button btn_apply;
    

    @FXML
    private DatePicker dp_datefrom;
    
    @FXML
    private DatePicker dp_dateto;

    @FXML
    private TextField tf_protocolname;

    @FXML
    private TitledPane filterTitledPane;
    
    @FXML
    private TableView<AssayHistoryRecord> tb_data;
    
    @FXML
    private TableColumn<AssayHistoryRecord, String> tc_name;
    
    @FXML
    private TableColumn<AssayHistoryRecord, String> tc_type;

    @FXML
    private TableColumn<AssayHistoryRecord, LocalDateTime> tc_time;
    
    @FXML
    private TableColumn<AssayHistoryRecord, String> tc_group;

    @FXML
    private TableColumn<AssayHistoryRecord, String> tc_owner;

    @FXML
	private void initialize() {
		logger.debug("AssaysController initialize");
		
		//
		//UI_BackgroundSetting();
		
		//
		UI_FilterBar_init();
		
		//
		UI_TableSetting();
		
		//
		UI_TextLanguage_init();
		
		//
		//registCancelBtn();
		registSearchBtn();
		registApplyBtn();
		
		//
		DataPerList();
		
		// limit length for text field
		UICoordinator.getInstance().registTextFeildWordLimit(tf_protocolname, UICoordinator.getInstance().normalTextFeildWordLimitSize);
    	//UICoordinator.getInstance().registTextFeildWordLimit(tf_datefrom, UICoordinator.getInstance().DateTextFeildWordLimitSize);
    	//UICoordinator.getInstance().registTextFeildWordLimit(tf_dateto, UICoordinator.getInstance().DateTextFeildWordLimitSize);
	}

    private void UI_TextLanguage_init() {
    	
		// I18N Setting
    	btn_search.textProperty().bind(I18N.createStringBinding("assays.applyprotocol.search_btn"));
    	btn_apply.textProperty().bind(I18N.createStringBinding("assays.applyprotocol.apply_btn"));
    	lb_to.textProperty().bind(I18N.createStringBinding("assays.applyprotocol.to_label"));

    	tc_name.textProperty().bind(I18N.createStringBinding("assays.applyprotocol.protocol_name_tablecolumn"));
    	tc_type.textProperty().bind(I18N.createStringBinding("assays.applyprotocol.type_tablecolumn"));
    	tc_owner.textProperty().bind(I18N.createStringBinding("assays.applyprotocol.owner_tablecolumn"));
    	tc_group.textProperty().bind(I18N.createStringBinding("assays.applyprotocol.group_tablecolumn"));
    	tc_time.textProperty().bind(I18N.createStringBinding("assays.applyprotocol.created_time_tablecolumn"));
    	
    	tf_protocolname.promptTextProperty().bind(I18N.createStringBinding("assays.applyprotocol.filter_protocol_name_textfield"));
    	dp_datefrom.promptTextProperty().bind(I18N.createStringBinding("assays.applyprotocol.filter_date_from_textfield"));
    	dp_dateto.promptTextProperty().bind(I18N.createStringBinding("assays.applyprotocol.filter_date_to_textfield"));
    	
    	filterTitledPane.textProperty().bind(I18N.createStringBinding("assays.applyprotocol.filter_border"));

    }
    
    
    private void UI_FilterBar_init() {
    	    	
    	
    	//
    	dp_datefrom.setConverter(new StringConverter<LocalDate>() {
        	//#551 - 所有時區統一美式顯示:”月/日/年,時間
        	DateTimeFormatter formatter = DeXipherSettings.getInstance().getDateFormatter();
    		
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
        	//#551 - 所有時區統一美式顯示:”月/日/年,時間
        	DateTimeFormatter formatter = DeXipherSettings.getInstance().getDateFormatter();
    		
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
    }
    
    private void UI_TableSetting() {
    	
    	ahpane_root.heightProperty().addListener(
    		    (ObservableValue<? extends Number> observable, Number oldValue, Number newValue) -> {
    		    	AnchorPane.setTopAnchor(tb_data, (ahpane_root.getHeight()*0.1 + 40));
    		});
  
    	//
    	tb_data.setItems(ProtocolRecord);
    	
    	//
    	tc_name.setCellValueFactory(cellData -> cellData.getValue().ProtocolNameProperty());
    	tc_type.setCellValueFactory(cellData -> cellData.getValue().typeDescProperty());
    	tc_owner.setCellValueFactory(cellData -> cellData.getValue().OwnerProperty());
    	tc_group.setCellValueFactory(cellData -> cellData.getValue().GroupProperty());
    	tc_time.setCellValueFactory(cellData -> cellData.getValue().createdTimeProperty());
		//#551 - 所有時區統一美式顯示:”月/日/年,時間
    	tc_time.setCellFactory(tc-> new TableCell<AssayHistoryRecord, LocalDateTime>(){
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
    }
    
    // Event Register Function
    /*
    private void registCancelBtn() {
    	JavaFxObservable.actionEventsOf(btn_cancel)
    	.subscribe((ae)->{
    		ParentController.clearChildrenNode(ahpane_root);
		});
    }
    */
    
    private void registApplyBtn() {
    	JavaFxObservable.actionEventsOf(btn_apply)
    	.doOnNext(e->{
    		// get the selected item
    		if(!tb_data.getSelectionModel().isEmpty()) {
    			AssayHistoryRecord record = tb_data.getSelectionModel().getSelectedItem();
    			
    			ApplyProtocolData data = new ApplyProtocolData();
    			data.type = record.getProtocolType();
    			data.protocolId = record.getAnalyzerID();
    			
    			myWindow.sendEvent(ApplyProtocolEvent.APPLY_PROTOCOL, data);
    		}    		
    		workspace.removeChildWindow(this);    		
    	})
    	.retry()
    	.subscribe();
    	
    }
    
    private void registSearchBtn() {
    	JavaFxObservable.actionEventsOf(btn_search)
    	.observeOn(JavaFxScheduler.platform())
    	.doOnNext((ae)->{
    		// Assign to Search
			ProtocolTableSearch(
					tf_protocolname.getText(),
					dp_datefrom.getValue(),
					dp_dateto.getValue());
		})
		.subscribe();
    }
    
    //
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
    
    private void ProtocolTableSearch(String Name,LocalDate TimeFrom,LocalDate TimeTo)
    {
    	// Get data to Write Table
    	getlistProtocols(null, Name, null, null, TimeFrom, TimeTo);
    	
    	/*
    	if(!DateFormatCheck(tf_datefrom.getText())) {
			tf_datefrom.setStyle("-fx-control-inner-background: red;");
			if(!DateFormatCheck(tf_dateto.getText()))
				tf_dateto.setStyle("-fx-control-inner-background: red;");
		}
		else if(!DateFormatCheck(tf_dateto.getText())) {
			tf_dateto.setStyle("-fx-control-inner-background: red;");
		}
		else {
			// clear
			tf_datefrom.setStyle("-fx-control-inner-background: white;");
			tf_dateto.setStyle("-fx-control-inner-background: white;");
			
			// Debug
	    	System.out.println("Assay Name : " + Name);
	    	System.out.println("TimeFrom : " + TimeFrom);
	    	System.out.println("TimeTo : " + TimeTo);
			
			// Get data to Write Table
	    	getlistProtocols(null, Name, null, null, StrtoLocalDate(TimeFrom), StrtoLocalDate(TimeTo));
		}
		*/
    }
    
    private void ProtocolData_Add(ProtocolAbstract abstract_data) {
    	
    	AssayHistoryRecord data = new AssayHistoryRecord();
    	data.setProtocolName(abstract_data.getName());
    	data.setAnalyzerID(abstract_data.getId());
    	data.setGroup(abstract_data.getDataGroupName());
    	data.setOwner(abstract_data.getOwner());
    	data.setTypeDesc(AssayConvUtil.getProtocolTypeName(abstract_data.getType()));
    	
    	//#551 - 所有時區統一美式顯示:”月/日/年,時間
    	data.createdTimeProperty().set(ObjectConverter.convert(abstract_data.getCreatedTS(), LocalDateTime.class));
    	
    	data.setProtocolType(abstract_data.getType());
    	ProtocolRecord.add(data);
    }
    
    //
    /*
    public void setParentController(AssaysController parentCtrl) {
    	ParentController = parentCtrl;
    }
    */
    //
    private void getlistProtocols(EProtocolType type, String protocolName, String ownerID, String dataGroupName, LocalDate begin, LocalDate end) {
    	if (null!=protocolDisposable) protocolDisposable.dispose();
    	
    	ProtocolRecord.clear();
    	
		protocolDisposable = Observable.defer(()->Observable.fromIterable(server.getProtocolIDList(type, protocolName, ownerID, dataGroupName, begin, end)))
		.map(server::findAbstractProtocolByID)
		.subscribeOn(Schedulers.io())
		.observeOn(JavaFxScheduler.platform())
		.subscribe(abstractProtocol->{
			if(abstractProtocol.getStatus()!=EProtocolStatus.EDIT)
				ProtocolData_Add(abstractProtocol);	
		},
		e->{						
			e.printStackTrace();		
		});
	}
    
    //
    private void DataPerList() {
    	getlistProtocols(null,null,null,null,null,null);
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
		this.myWindow = owner;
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
    public static Assays_applyprotocolController create() {
    	FXMLLoader loader = UICoordinator.getInstance().createFXMLoader(FXML_PATH);    	
        if (null != loader) {
        	try {
        		Pane pane = (Pane)loader.load();
        		Assays_applyprotocolController controller = loader.<Assays_applyprotocolController>getController();
        		controller.rootPane = pane;
        		return controller;    			
       		} catch (IOException e) {
       			logger.error(e.getMessage(), e);
   			}
       	}  
        return null;
		
	}
    
    /**
     *  
     *
     */
	public enum ApplyProtocolEvent {
		APPLY_PROTOCOL
	}
	
	public class ApplyProtocolData{
		EProtocolType type;
		String protocolId;
	}
	
   
	
}
