package tirc.ma.dexipher2.views.report;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.jfoenix.svg.SVGGlyph;

import io.reactivex.Observable;
import io.reactivex.rxjavafx.observables.JavaFxObservable;
import javafx.application.Platform;
import javafx.css.PseudoClass;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeTableCell;
import javafx.scene.control.TreeTableColumn;
import javafx.scene.control.TreeTableColumn.SortType;
import javafx.scene.control.TreeTableRow;
import javafx.scene.control.TreeTableView;
import javafx.scene.control.cell.TreeItemPropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.SVGIcons;
import tirc.ma.dexipher2.SVGIcons.Type;
import tirc.ma.dexipher_config.DeXipherSettings;
import tirc.ma.dexipher_model.EAssayStatus;

//#468 - [CR20190417-2.5.1] 修改 Assay table 欄位顯示，將同一筆Assay(以Raw Data為基準)以樹狀結構收納
public class AssayHistoryTableController {
    public static final String FXML_PATH = "fxml/report/AssayHistoryTable.fxml"; 	
	private static final Logger logger = LoggerFactory.getLogger(AssayHistoryTableController.class);
	
    @FXML
    private Pane rootPane;
    
    @FXML
    private TreeTableView<AssayHistoryRecord> tb_DataList;

    @FXML
    private TreeTableColumn<AssayHistoryRecord, EAssayStatus> tc_status;
    
    @FXML
    private TreeTableColumn<AssayHistoryRecord, String> tc_assayname;

    @FXML
    private TreeTableColumn<AssayHistoryRecord, Number> tc_sn;

    @FXML
    private TreeTableColumn<AssayHistoryRecord, String> tc_type;

    @FXML
    private TreeTableColumn<AssayHistoryRecord, LocalDateTime> tc_createdtime;

    private Label statusLabel = new Label();
    
    private TreeItem<AssayHistoryRecord> rootItem = new TreeItem<>(new AssayHistoryRecord()); 
    
    private PseudoClass rawAssayClass = PseudoClass.getPseudoClass("child-assay");
    
    //#540 - History - Type下拉選單功能無法正確呈現(除了Raw Data之外都無法找到Data)
    private HashMap<String, TreeItem<AssayHistoryRecord>> parentTreeItems = new HashMap<>();    
    
    @FXML
	private void initialize() {
    	logger.debug("AssayHistoryTableController initialize");    	
    	
    	init_lang();
    	
    	init();
    	
    }
    
    private void init_lang() {
    	tb_DataList.setPlaceholder(new Label(""));
    	
    	tc_assayname.textProperty().bind(I18N.createStringBinding("assays.assay_name_tablecolumn"));
    	tc_sn.textProperty().bind(I18N.createStringBinding("assays.sn_tablecolumn"));
    	tc_type.textProperty().bind(I18N.createStringBinding("assays.type_tablecolumn"));
    	tc_createdtime.textProperty().bind(I18N.createStringBinding("assays.created_time_tablecolumn"));
    	
    	//tc_status.textProperty().bind(I18N.createStringBinding("assays.status_tablecolumn"));
    	tc_status.setText("");
    	statusLabel.textProperty().bind(I18N.createStringBinding("assays.status_tablecolumn"));
    	
    }
    
    private void init() {  
    	
    	tc_assayname.setCellValueFactory(cellData -> cellData.getValue().getValue().AssayNameProperty());
    	tc_sn.setCellValueFactory(cellData -> cellData.getValue().getValue().SNProperty());
    	tc_type.setCellValueFactory(cellData -> cellData.getValue().getValue().typeDescProperty());
    	tc_createdtime.setCellValueFactory(cellData -> cellData.getValue().getValue().createdTimeProperty());
		//#551 - 所有時區統一美式顯示:”月/日/年,時間
    	tc_createdtime.setCellFactory(tc-> new TreeTableCell<AssayHistoryRecord, LocalDateTime>(){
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
    	
    	tc_status.setGraphic(statusLabel);
    	statusLabel.setTooltip(this.buildAssayStatusTooltip());
    	
    	tc_status.setCellValueFactory(new TreeItemPropertyValueFactory<AssayHistoryRecord, EAssayStatus>("assayStatus"));
    	tc_status.setCellFactory(tc-> new TreeTableCell<AssayHistoryRecord, EAssayStatus>(){
    		@Override
			protected void updateItem(EAssayStatus status, boolean empty) {
				super.updateItem(status, empty);
				if (status == null || empty) {
					setText(null);
					setGraphic(null);
					setTooltip(null); // fix tooltip bug
				} else {
					setText(null);
					SVGGlyph icon = null;
					switch (status) {
					case ASSAYED:
					   	icon = SVGIcons.getInstance().get(Type.AssayCompleted);
						icon.getStyleClass().add("assay-status");
						setGraphic(icon);
						//#572 - 表格中的文字一律置中對齊
						this.setStyle("-fx-alignment: CENTER_LEFT;");
						this.setTooltip(new Tooltip(I18N.get("assay.status_icon.completed.help")));
						break;
					case FINISHED:
					   	icon = SVGIcons.getInstance().get(Type.AssayFinished);
						icon.getStyleClass().add("assay-status");
						setGraphic(icon);
						//#572 - 表格中的文字一律置中對齊
						this.setStyle("-fx-alignment: CENTER_LEFT;");
						this.setTooltip(new Tooltip(I18N.get("assay.status_icon.finished.help")));
						break;
					default:
						setGraphic(null);						
						this.setTooltip(new Tooltip(I18N.get("assay.status_icon.empty.help")));
						break;
					}

				}
			}  		
    	});	
    	
    	
    			
		tb_DataList.setRoot(rootItem);
		tb_DataList.setShowRoot(false);
		
		//fix javafx treetableview sorting bug 
		tb_DataList.setOnSort(event -> {
			 TreeItem<AssayHistoryRecord> lastSelectedItem = tb_DataList.getSelectionModel().getSelectedItem();
	    	 tb_DataList.getSelectionModel().clearSelection(); 	    	 
	    	 Platform.runLater(()->{
		    	 tb_DataList.getSelectionModel().select(lastSelectedItem);
	    	 });
		});
		
		//render row color
		tb_DataList.setRowFactory(ttv -> new TreeTableRow<AssayHistoryRecord>() {
			
	        {
	        	tb_DataList.getSelectionModel().selectedItemProperty().addListener(
	                        (obs, oldSelection, newSelection) -> updateStyleClass());
	        }
	           
            @Override
            protected void updateItem(AssayHistoryRecord item, boolean empty) {
                super.updateItem(item, empty);
                updateStyleClass();
            }

            private void updateStyleClass() {
                pseudoClassStateChanged(rawAssayClass, false);          

                TreeItem<AssayHistoryRecord> elem = this.getTreeItem();
                if (null!=elem) {
                	// is a selected row?
                	if (elem==tb_DataList.getSelectionModel().getSelectedItem()) return;
                	// render rawassay row
                	if (0!=elem.getValue().getSN()) {
                		pseudoClassStateChanged(rawAssayClass, true);
                	}

                }	
            }
        });
				
    }
    
    
    public Pane getRootPane() {
    	return rootPane;
    }
        
    public void clear() {
    	rootItem.getChildren().clear();
    	//#540 - History - Type下拉選單功能無法正確呈現(除了Raw Data之外都無法找到Data)
    	parentTreeItems.clear(); 
    }
    
    public void refresh() {
    	this.tb_DataList.refresh();
    }
    
    
    public void add(AssayHistoryRecord data) {
    	    			
    	TreeItem<AssayHistoryRecord> item = new TreeItem<>(data);
    	if (0==data.getSN()) {
        	rootItem.getChildren().add(item);
        	//#540 - History - Type下拉選單功能無法正確呈現(除了Raw Data之外都無法找到Data)
        	parentTreeItems.put(data.getAssayName(), item);
        	//#543 - History - 目前所有Data資料夾預設為打開，各版本皆改成預設為收合
        	item.setExpanded(false);    		
    	} else {
        	//#540 - History - Type下拉選單功能無法正確呈現(除了Raw Data之外都無法找到Data)
    		TreeItem<AssayHistoryRecord> parenetItem = parentTreeItems.get(data.getAssayName());
    		if (null != parenetItem) {
    			parenetItem.getChildren().add(item);
    		} else {
    			rootItem.getChildren().add(item);
    		}
    	}
    	
    }    
    
    public boolean isEmpty() {
    	return tb_DataList.getSelectionModel().isEmpty();
    }
    
    public Observable<?> rxItemSelected() {
    	return JavaFxObservable.valuesOf(tb_DataList.getSelectionModel().selectedItemProperty());
    }
    
    public AssayHistoryRecord getSelectedValue() {
    	if (tb_DataList.getSelectionModel().isEmpty()) return null;
    	return tb_DataList.getSelectionModel().getSelectedItem().getValue();
    }
    public void removeSelectedItem() {
    	TreeItem<AssayHistoryRecord> item = tb_DataList.getSelectionModel().getSelectedItem();
    	if (null==item) return;
    	tb_DataList.getSelectionModel().clearSelection();
    	item.getParent().getChildren().remove(item);    	
    }
    
    public void clearSelection() {
    	tb_DataList.getSelectionModel().clearSelection();
    }
    
    public List<AssayHistoryRecord> getChildren(AssayHistoryRecord parent) {
    	List<AssayHistoryRecord> children = new ArrayList<>();
    	TreeItem<AssayHistoryRecord> parentItem = null;
    	
    	for (int i=0; i<rootItem.getChildren().size(); i++) {
    		AssayHistoryRecord data = rootItem.getChildren().get(i).getValue();
    		if (data==parent) {
    			parentItem = rootItem.getChildren().get(i);
    			break;
    		}
    	}
    	
    	if (null != parentItem) {
    		for (int i=0; i<parentItem.getChildren().size(); i++) {
    			TreeItem<AssayHistoryRecord> childItem = parentItem.getChildren().get(i);
    			children.add(childItem.getValue());
    		}
    	}
    	
    	return children;
    }
    
    public void applyOrigSortingRule() {
        //We retain the previous sort applied if any.
    	List<TreeTableColumn> sortColumnList = new ArrayList<>();
    	List<SortType> sortTypeList = new ArrayList<>();
        
		if (tb_DataList.getSortOrder().size() > 0) {
        	for (int i=0; i<tb_DataList.getSortOrder().size(); i++) {
        		TreeTableColumn column = tb_DataList.getSortOrder().get(i);
        		sortColumnList.add(column);
        		sortTypeList.add(column.getSortType());
        	}
        }
        
        tb_DataList.getSortOrder().clear();
        		 
		//Then, we re-apply the sort if necessary.
        if (sortColumnList.size()>0) {
        	for (int i=0; i<sortColumnList.size(); i++) {
        		TreeTableColumn column = sortColumnList.get(i);
        		SortType sortType = sortTypeList.get(i);
        		tb_DataList.getSortOrder().add(column);
        		column.setSortType(sortType); 
        		column.setSortable(true); // This performs a sort
        	}        	
        } else {
        	//#423 - [CR20190417-1.7.4]	修改 Assay Table 排序順序預設為Created Time 的先後順序(最新(上)->最舊(下))
        	tb_DataList.getSortOrder().add(tc_createdtime);
        	tc_createdtime.setSortType(SortType.DESCENDING);
        	tc_createdtime.setSortable(true); // This performs a sort        	
            tb_DataList.getSortOrder().clear();        	
        }
    }
    
    
    private Tooltip buildAssayStatusTooltip() {
    	Tooltip tooltip = new Tooltip();
    	    	
    	SVGGlyph completedIcon = SVGIcons.getInstance().get(Type.AssayCompleted);
    	completedIcon.getStyleClass().add("assay-status");    			
		SVGGlyph finishedIcon = SVGIcons.getInstance().get(Type.AssayFinished);
		finishedIcon.getStyleClass().add("assay-status");
		
    	Label emptyLabel = new Label();
    	emptyLabel.textProperty().bind(I18N.createStringBinding("assay.status_icon.empty.help"));
    	Label completedLabel = new Label();
    	completedLabel.textProperty().bind(I18N.createStringBinding("assay.status_icon.completed.help"));
		Label finishedLabel = new Label();
    	finishedLabel.textProperty().bind(I18N.createStringBinding("assay.status_icon.finished.help"));
    	
    	GridPane gridPane = new GridPane();

    	gridPane.setHgap(5.0);
    	gridPane.setVgap(5.0);
    	
    	gridPane.add(completedIcon, 0,1,1,1);
    	gridPane.add(finishedIcon,  0,2,1,1);
    	
    	gridPane.add(emptyLabel, 1,0,1,1);
    	gridPane.add(completedLabel, 1,1,1,1);
    	gridPane.add(finishedLabel,  1,2,1,1);
    	
    	tooltip.setGraphic(gridPane);
    	
    	return tooltip;
    }
}
