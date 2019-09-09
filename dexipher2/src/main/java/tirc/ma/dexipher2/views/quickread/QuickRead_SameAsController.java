package tirc.ma.dexipher2.views.quickread;

import java.io.IOException;
import java.time.DateTimeException;
import java.time.LocalDate;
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
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.css.PseudoClass;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.util.StringConverter;
import tirc.ma.dexipher2.DeXipherUtil;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.ServerManager;
import tirc.ma.dexipher2.tools.AssayConvUtil;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher2.views.report.AssayHistoryRecord;
import tirc.ma.dexipher2.views.wm.ChildWindow;
import tirc.ma.dexipher2.views.wm.IChildWindowContent;
import tirc.ma.dexipher2.views.wm.Workspace;
import tirc.ma.dexipher_config.DeXipherSettings;
import tirc.ma.dexipher_model.AssayAbstract;
import tirc.ma.dexipher_model.EAnalyzerType;
import tirc.tool.rdbasst.ObjectConverter;

public class QuickRead_SameAsController implements IChildWindowContent {

	public static String FXML_PATH = "fxml/quickread/QuickRead_SameAs.fxml";
	
	private static final Logger logger = LoggerFactory.getLogger(QuickRead_SameAsController.class);
	
	//private QuickReadController parent_Controller;

	private ServerManager server = UICoordinator.getInstance().getServerManager();
	
	PseudoClass errorCss = PseudoClass.getPseudoClass("invalid-value"); 
	
	private Workspace workspace;

	// the data as an observable list of Assay Record
    private ObservableList<AssayHistoryRecord> AssayRecord = FXCollections.observableArrayList();

    private ObservableList<String> Type_list = FXCollections.observableArrayList();
    private ObservableList<String> Owner_list = FXCollections.observableArrayList();
    private ObservableList<String> Group_list = FXCollections.observableArrayList();

    //
    private String selectRawAssayName = null;

    //
    //private double FilterItem_HeightRatio = 0.6;

	@FXML
    private AnchorPane ahpana_root;

	@FXML
    private Button btn_search;

	@FXML
    private Button btn_reset;

	@FXML
    private Button btn_apply;

    @FXML
    private TableView<AssayHistoryRecord> tb_DataList;

    @FXML
    private TableColumn<AssayHistoryRecord, Boolean> tc_selected;

    @FXML
    private TableColumn<AssayHistoryRecord, String> tc_assayname;

    @FXML
    private TableColumn<AssayHistoryRecord, Number> tc_sn;

    @FXML
    private TableColumn<AssayHistoryRecord, String> tc_type;

    @FXML
    private TableColumn<AssayHistoryRecord, String> tc_protocol;

    @FXML
    private TableColumn<AssayHistoryRecord, String> tc_owner;

    @FXML
    private TableColumn<AssayHistoryRecord, String> tc_group;

    @FXML
    private TableColumn<AssayHistoryRecord, LocalDateTime> tc_createdtime;

    @FXML
    private GridPane gp_filter;

    @FXML
    private GridPane gp_totalselect;

    @FXML
    private Label lb_from;

    @FXML
    private Label lb_to;

    @FXML
    private TextField tf_AssayName;

    @FXML
    //private TextField tf_datefrom;
    private DatePicker dp_datefrom;

    @FXML
    //private TextField tf_dateto;
    private DatePicker dp_dateto;

    @FXML
    private TextField tf_sampledesc;

    @FXML
    private ChoiceBox<String> cb_type;

    @FXML
    private ChoiceBox<String> cb_owner;

    @FXML
    private ChoiceBox<String> cb_group;

    @FXML 
    private TitledPane filterPane;
    
    @FXML
    private void initialize() {

    	System.out.println("Same As controler initialize");

    	//
    	UI_FilterSectionSetting();

    	//
    	UI_TableSetting();

    	//
    	UI_TextLanguage_init();

    	//
    	registApplyBtn();
    	//registCancelBtn();
    	registSearchBtn();
    	registResetBtn();

    	registTableSelectCheckBox();
    	
    	// limit length for text field
    	UICoordinator.getInstance().registTextFeildWordLimit(tf_AssayName, UICoordinator.getInstance().normalTextFeildWordLimitSize);
    	UICoordinator.getInstance().registTextFeildWordLimit(tf_sampledesc, UICoordinator.getInstance().normalTextFeildWordLimitSize);
    	//UICoordinator.getInstance().registTextFeildWordLimit(tf_datefrom, UICoordinator.getInstance().DateTextFeildWordLimitSize);
    	//UICoordinator.getInstance().registTextFeildWordLimit(tf_dateto, UICoordinator.getInstance().DateTextFeildWordLimitSize);
    }

    private void UI_TextLanguage_init() {

    	// I18N Setting
    	btn_search.textProperty().bind(I18N.createStringBinding("quickread.sameas.search_btn"));
    	btn_reset.textProperty().bind(I18N.createStringBinding("quickread.sameas.reset_btn"));
    	btn_apply.textProperty().bind(I18N.createStringBinding("quickread.sameas.apply_btn"));

    	lb_from.textProperty().bind(I18N.createStringBinding("quickread.sameas.from_label"));
    	lb_to.textProperty().bind(I18N.createStringBinding("quickread.sameas.to_label"));

    	tc_assayname.textProperty().bind(I18N.createStringBinding("quickread.sameas.assay_name_tablecolumn"));
    	tc_sn.textProperty().bind(I18N.createStringBinding("quickread.sameas.sn_tablecolumn"));
    	tc_type.textProperty().bind(I18N.createStringBinding("quickread.sameas.type_tablecolumn"));
    	tc_protocol.textProperty().bind(I18N.createStringBinding("quickread.sameas.protocolname_tablecolumn"));
    	tc_owner.textProperty().bind(I18N.createStringBinding("quickread.sameas.owner_tablecolumn"));
    	tc_group.textProperty().bind(I18N.createStringBinding("quickread.sameas.group_tablecolumn"));
    	tc_createdtime.textProperty().bind(I18N.createStringBinding("quickread.sameas.created_time_tablecolumn"));

    	tf_AssayName.promptTextProperty().bind(I18N.createStringBinding("quickread.sameas.filter_rawassay_name_textfield"));
    	dp_datefrom.promptTextProperty().bind(I18N.createStringBinding("quickread.sameas.filter_date_from_textfield"));
    	dp_dateto.promptTextProperty().bind(I18N.createStringBinding("quickread.sameas.filter_date_to_textfield"));
    	tf_sampledesc.promptTextProperty().bind(I18N.createStringBinding("quickread.sameas.filter_sample_description_textfield"));
    }

    // UI Filter Section Setting
    private void UI_FilterSectionSetting() {

    	//
    	lb_from = new Label();
    	lb_to = new Label();

    	filterPane.textProperty().bind(I18N.createStringBinding("quickread.sameas.filter_border"));

    	// Apply Button Setting
    	applyBtnEnableProcess();

    	//
    	cb_type.setItems(Type_list);
    	cb_owner.setItems(Owner_list);
    	cb_group.setItems(Group_list);
    	
    	//
    	tf_AssayName.getStyleClass().add("input-check");
    	tf_AssayName.pseudoClassStateChanged(errorCss, false);
    	tf_sampledesc.getStyleClass().add("input-check");
    	tf_sampledesc.pseudoClassStateChanged(errorCss, false);
    	
    	//
    	dp_datefrom.getStyleClass().add("input-check");
    	dp_datefrom.pseudoClassStateChanged(errorCss, false);
    	dp_dateto.getStyleClass().add("input-check");
    	dp_dateto.pseudoClassStateChanged(errorCss, false);
    	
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

    	//
    	initialTypeBox();
    	initialOwnerBox();
    	initialGroupBox();
    }

    // UI Table Setting
    private void UI_TableSetting() {

    	//
    	tb_DataList.setItems(AssayRecord);

    	//
    	tc_assayname.setCellValueFactory(cellData -> cellData.getValue().AssayNameProperty());
    	tc_sn.setCellValueFactory(cellData -> cellData.getValue().SNProperty());
    	tc_type.setCellValueFactory(cellData -> cellData.getValue().typeDescProperty());
    	tc_protocol.setCellValueFactory(cellData -> cellData.getValue().ProtocolNameProperty());
    	tc_owner.setCellValueFactory(cellData -> cellData.getValue().OwnerProperty());
    	tc_group.setCellValueFactory(cellData -> cellData.getValue().GroupProperty());
    	tc_createdtime.setCellValueFactory(cellData -> cellData.getValue().createdTimeProperty());

    	//
    	tc_selected.setCellValueFactory(cellData -> cellData.getValue().SelectedProperty());
    	tc_selected.setCellFactory(CheckBoxTableCell.forTableColumn(tc_selected));
    	
    	tb_DataList.setPlaceholder(new Label(""));
    }

    //
    private void initialTypeBox() {

    	//
    	Type_list.add(I18N.get("common.select_type")); //#393: 多國語言修正

    	Type_list.addAll(AssayConvUtil.getAnalyzerTypeNames());

    	//
    	cb_type.setValue(Type_list.get(0));
    }

    private void initialOwnerBox() {
    	if(!Owner_list.isEmpty())
    		Owner_list.clear();

    	Owner_list.add(I18N.get("common.select_owner")); //#393: 多國語言修正

    	Observable.just(1)
    	.observeOn(Schedulers.io())
    	.flatMap(n->Observable.fromIterable(server.findAllUsers()))
		.observeOn(JavaFxScheduler.platform())
		.subscribe(user->{
			Owner_list.add(user.getAccount());
		});

    	cb_owner.setValue(Owner_list.get(0));
    }

    private void initialGroupBox() {
    	if(!Group_list.isEmpty())
    		Group_list.clear();

    	Group_list.add(I18N.get("common.select_group"));  //#393: 多國語言修正
    	
    	Observable.just(1)
    	.observeOn(Schedulers.io())
    	.flatMap(n->Observable.fromIterable(server.findUsedDataGroups()))
		.observeOn(JavaFxScheduler.platform())
		.subscribe(group->{
			Group_list.add(group);
		});

    	cb_group.setValue(Group_list.get(0));
    }

    // Event Register Function
    private void registApplyBtn() {
    	JavaFxObservable.actionEventsOf(btn_apply)
    	.observeOn(JavaFxScheduler.platform())
    	.doOnNext((ae)->{

    		Boolean flag = false;
    		
    		List<String> subAssays = new ArrayList<String>();

    		// Assign Well Information
    		for(int index=0;index<AssayRecord.size();index++) {
    			if(AssayRecord.get(index).getSelected()) {
    				if(AssayRecord.get(index).getAnalyzerType() == EAnalyzerType.RAW_ASSAY) {
    					//parent_Controller.setSameAsRawAssay(AssayRecord.get(index).getAssayID());
    					flag = true;
    				}
    				else {
    					subAssays.add(AssayRecord.get(index).getAssayID());
    				}
    			}
    		}
    		
    		// Avoid the Select item have no raw assay
    		if(!flag) {
    			for(int index=0;index<AssayRecord.size();index++) {
        			if(AssayRecord.get(index).getSelected()) {
        				if(AssayRecord.get(index).getAnalyzerType() != EAnalyzerType.RAW_ASSAY) {
        					List<AssayAbstract> list_tmp = server.getAssayAbstracts(AssayRecord.get(index).getAssayName(), null, null, EAnalyzerType.RAW_ASSAY, null, null, null);
        					if((list_tmp!=null) && (list_tmp.size()!=0)) {
        						//parent_Controller.setSameAsRawAssay(list_tmp.get(0).getAssayID());
        					}
        					break;
        				}
        			}
    			}
    		}

    		//parent_Controller.setSubAssays(subAssays);
    		workspace.removeChildWindow(this);
		})
		.subscribe();
    }

    private void registSearchBtn() {
    	JavaFxObservable.actionEventsOf(btn_search)
    	.flatMap(ae->getAssayAbstracts()
    		.doOnSubscribe(d->UICoordinator.getInstance().showWaitingMasker(null, -1))
    		.doFinally(()->UICoordinator.getInstance().hideWaitingMasker()))
		.observeOn(JavaFxScheduler.platform())
    	.doOnError(ex->{    		
        	DeXipherUtil.logAndShowErrorDialog(logger,null,ex);
    	})
    	.retry()
		.subscribe(this::AssayTableAdd);
    }

    private void registResetBtn() {
    	JavaFxObservable.actionEventsOf(btn_reset)
    	.observeOn(JavaFxScheduler.platform())
    	.doOnNext((ae)->{
    		tf_AssayName.setText("");
    		tf_sampledesc.setText("");
    		
    		dp_dateto.setValue(null);
    		dp_datefrom.setValue(null);

    		cb_type.setValue(cb_type.getItems().get(0));
    		cb_owner.setValue(cb_owner.getItems().get(0));
    		cb_group.setValue(cb_group.getItems().get(0));

    		// Clear Table
			AssayTableReset();
		})
		.subscribe();
    }

    private void registTableSelectCheckBox() {
    	JavaFxObservable.actionEventsOf(tb_DataList)
    	.observeOn(JavaFxScheduler.platform())
    	.subscribe((ae)->{
    		for(AssayHistoryRecord item : AssayRecord) {
    			if(item.getSelectChange()) {

    				System.out.println("Select item :" + item.getAssayName() + " "
    						+ item.getSelected() + " " + item.getSN());

    				if(item.getSelected()) {
    					if(item.getAnalyzerType() == EAnalyzerType.RAW_ASSAY) {
    						selectRawAssayName = item.getAssayName();
    						for(AssayHistoryRecord item_check : AssayRecord) {
    							if(item_check.getSelected() && (!item_check.getAssayName().equals(selectRawAssayName))) {
    								item_check.setSelected(false);
    								item_check.clearSelectChange();
    							}
    						}
    					}
    					else {
    						if(selectRawAssayName==null) {
    							selectRawAssayName = item.getAssayName();
    							for(AssayHistoryRecord item_check : AssayRecord) {
    								if((item_check.getAnalyzerType() == EAnalyzerType.RAW_ASSAY) && (item_check.getAssayName().equals(selectRawAssayName))) {
    									item_check.setSelected(true);
    									item_check.clearSelectChange();
    									break;
    								}
    							}
    						}
    						else {
    							if(!item.getAssayName().equals(selectRawAssayName)) {
    								item.setSelected(false);
    								item.clearSelectChange();
    							}
    						}
    					}
    					break;
    				}
    				else {
    					if(item.getAnalyzerType() == EAnalyzerType.RAW_ASSAY) {
    						for(AssayHistoryRecord item_check : AssayRecord) {
    							if(item_check.getSelected() && (item_check.getAssayName().equals(selectRawAssayName))) {
    								item_check.setSelected(false);
    								item_check.clearSelectChange();
    							}
    						}
    						selectRawAssayName = null;
    					}
    					break;
    				}
    			}
    		}
    		
    		//
    		applyBtnEnableProcess();
		});
    }
    
    //
    private LocalDate StrtoLocalDate(String Str_date) {
    	if(!Str_date.isEmpty()) {
    		try {
	    		return LocalDate.of(Integer.parseInt(Str_date.substring(0, 4)),
	        			Integer.parseInt(Str_date.substring(4, 6)),
	        			Integer.parseInt(Str_date.substring(6, 8)));
    		}
    		catch(NumberFormatException e) {
    			return null;
    		}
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
    			if(StrtoLocalDate(Str_date)!=null)
    				return true;
    			else
    				return false;
    		}
    		catch (DateTimeException e) {
    			return false;
    		}
    	}
    }
    
    private Boolean DateFormatCheck(LocalDate date) {
    	return true;
    }

    private void AssayTableAdd(AssayAbstract info) {
    	AssayHistoryRecord data = new AssayHistoryRecord();

    	data.setAssayName(info.getAssayName());
    	data.setSN(info.getAssaySN());
    	data.setTypeDesc(AssayConvUtil.getAnalyzerTypeName(info.getAnalyzerType()));
    	data.setOwner(info.getOwner());
    	data.setGroup(info.getDataGroup());
    	//data.setCreatedTime(info.getCreatedTS());
    	
    	//#551 - 所有時區統一美式顯示:”月/日/年,時間
    	data.createdTimeProperty().set(ObjectConverter.convert(info.getCreatedTS(), LocalDateTime.class));
    	    	

    	data.setAssayID(info.getAssayID());
    	data.setAnalyzerType(info.getAnalyzerType());

    	if((info.getAnalyzerType()==EAnalyzerType.QUALITATIVE_PROTOCOL) || (info.getAnalyzerType()==EAnalyzerType.QUANTITATIVE_PROTOCOL)) {
    		data.setProtocolName(info.getProtocolName());
    		data.setAnalyzerID(info.getProtocolID());
    	}
    	else if((info.getAnalyzerType()==EAnalyzerType.QUALITATIVE_KIT) || (info.getAnalyzerType()==EAnalyzerType.QUANTITATIVE_KIT)) {
    		data.setProtocolName(info.getKitName());
    		data.setAnalyzerID(info.getKitID());
    	}

    	AssayRecord.add(data);
    }

    private Observable<AssayAbstract> getAssayAbstracts() {
    	return Observable.defer(()->{
    		
    	   	if(!DateFormatCheck(dp_datefrom.getValue())) {
    			dp_datefrom.pseudoClassStateChanged(errorCss, true);
    			if(!DateFormatCheck(dp_dateto.getValue()))
    				dp_dateto.pseudoClassStateChanged(errorCss, true);
    		}
    		else if(!DateFormatCheck(dp_dateto.getValue())) {
    			dp_dateto.pseudoClassStateChanged(errorCss, true);
    		}
    		else {
    			// clear
    			dp_datefrom.pseudoClassStateChanged(errorCss, false);
    			dp_dateto.pseudoClassStateChanged(errorCss, false);

    			//
    			String assay_name = tf_AssayName.getText().isEmpty()?null:tf_AssayName.getText();
    			String type =  (cb_type.getSelectionModel().getSelectedIndex()==0)?null:cb_type.getValue();
    			String owner = (cb_owner.getSelectionModel().getSelectedIndex()==0)?null:cb_owner.getValue();
    			String group = (cb_group.getSelectionModel().getSelectedIndex()==0)?null:cb_group.getValue();
    			String desc = tf_sampledesc.getText().isEmpty()?null:tf_sampledesc.getText();

    	    	// Clear Assay Table
    	    	AssayRecord.clear();
    	    	if(!AssayRecord.isEmpty())
    	    		AssayRecord.clear();
        		
        		return Observable.just(1)
        		.observeOn(Schedulers.io())
        		.flatMap(n->{
        			List<AssayAbstract> list = server.getAssayAbstracts(assay_name,
							dp_datefrom.getValue(),
							dp_dateto.getValue(),
							AssayConvUtil.getAnalyzerType(type),
							owner,
							group,
							desc);
        			return Observable.fromIterable(list);
        		});
    		}
    	   	return Observable.empty();
    	});
    }

    private void AssayTableReset() {
    	AssayRecord.clear();
    	selectRawAssayName = null;
    }

    private void applyBtnEnableProcess() {
    	if(selectRawAssayName==null)
    		btn_apply.setDisable(true);
    	else
    		btn_apply.setDisable(false);
    }
    
    //
   // public void setParentController(QuickReadController parentCtrl) {
    	//parent_Controller = parentCtrl;
  //  }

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
		return ahpana_root;
	}

	@Override
	public void onWindowAdded(Workspace workspace, ChildWindow owner) {
		this.workspace = workspace;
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
    public static QuickRead_SameAsController create() {
    	FXMLLoader loader = UICoordinator.getInstance().createFXMLoader(FXML_PATH);    	
        if (null != loader) {
        	try {
        		Pane pane = (Pane)loader.load();
        		QuickRead_SameAsController controller = loader.<QuickRead_SameAsController>getController();
        		controller.rootPane = pane;
        		return controller;    			
       		} catch (IOException e) {
       			logger.error(e.getMessage(), e);
   			}
       	}  
        return null;
		
	}
	
	
	
}
