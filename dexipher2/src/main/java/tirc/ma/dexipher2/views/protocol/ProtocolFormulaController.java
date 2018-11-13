package tirc.ma.dexipher2.views.protocol;


import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.reactivex.rxjavafx.observables.JavaFxObservable;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Pane;
import javafx.util.StringConverter;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.ServerManager;
import tirc.ma.dexipher2.tools.DialogUtil;
import tirc.ma.dexipher2.tools.ScriptChecker;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher_model.ProtocolBeadDef;

public class ProtocolFormulaController {
		
	private static final Logger logger = LoggerFactory.getLogger(ProtocolFormulaController.class);

	
	   @FXML
	    private Button deleteBtn;

	    @FXML
	    private TextField formulaText;

	    @FXML
	    private AnchorPane formulaTableArea;

	    @FXML
	    private Button addFormulaBtn;

	    @FXML
	    private Button addMFIBtn;

	    @FXML
	    private ComboBox<ProtocolBeadDef> cbBead;

	    @FXML
	    private Label lbDesc;

	    @FXML
	    private ComboBox<String> cbCond;

	    @FXML
	    private TextField mfiValue;

	    // formula table
	    private TableView<FormulaItem> formulaTable;
	    private ObservableList<FormulaItem> formulaItemList;
	    private CheckBox selectAllChkBox = new CheckBox();
	    	    
	    ScriptChecker sc = new ScriptChecker();
	    
	    @FXML
		private void initialize() {
	    	
	    	init_formulaPane();	    	
	    	init_cbBead();	
	    			    		
	    	init_language();
	    	
	    	cbCond.getItems().add(">");
	    	cbCond.getItems().add("<");
	    	cbCond.getItems().add("==");  //fix issue - should be a boolean expression
	    	cbCond.getItems().add(">=");
	    	cbCond.getItems().add("<=");
	    	cbCond.getItems().add("!=");
	    		    	
	    	registerAction_cbBead();
	    	registerAction_buttons();
	    	registerAction_selectAllChkBox();
	    	
	    	setEditable(false);
	
	    }
	    
		private void registerAction_selectAllChkBox() {
			JavaFxObservable.valuesOf(selectAllChkBox.selectedProperty())
			.subscribe(b->{
    			for (FormulaItem item: formulaItemList) {
    				item.selectedProperty().set(b);
    			}
			});
		}

		private void init_language() {
			addMFIBtn.textProperty().bind(I18N.createStringBinding("protocol_detail.formula_tab.add_btn"));
			addFormulaBtn.textProperty().bind(I18N.createStringBinding("protocol_detail.formula_tab.add_btn"));
			deleteBtn.textProperty().bind(I18N.createStringBinding("protocol_detail.formula_tab.delete_btn"));
						
		}

		private void init_cbBead() {
	    	ServerManager server = UICoordinator.getInstance().getServerManager();

	    	cbBead.setConverter(new StringConverter<ProtocolBeadDef>() {
	    		@Override
	    		public String toString(ProtocolBeadDef beadDef) {	    			
	    			return beadDef.getMaskId();
	    		}
				@Override
				public ProtocolBeadDef fromString(String piCode) {
					for (ProtocolBeadDef beadDef:cbBead.getItems()) {
						if (beadDef.getMaskId().equals(piCode)) {
							return beadDef;
						}
					}
					return null;
				}
	    			
	    	});			
		}

		private void init_formulaPane() {
	    	formulaTable = new TableView<>();
	    	
	    	formulaTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
	    	
			AnchorPane.setTopAnchor(formulaTable, 5.0);
			AnchorPane.setBottomAnchor(formulaTable, 5.0);
			AnchorPane.setLeftAnchor(formulaTable, 5.0);
			AnchorPane.setRightAnchor(formulaTable, 5.0);
			formulaTableArea.getChildren().add(formulaTable);
			
			formulaTable.setPlaceholder(new Label(""));
			
			formulaTable.setEditable(true);
			
			TableColumn<FormulaItem, Boolean> selectCol = new TableColumn<>();	
			selectCol.setCellValueFactory(v->v.getValue().selectedProperty());
			selectCol.setCellFactory(CheckBoxTableCell.forTableColumn(selectCol));
			//Use box as column header
			selectCol.setGraphic(selectAllChkBox);
			selectCol.setMaxWidth(1000);
			
			TableColumn<FormulaItem, String> formulaCol = new TableColumn<>();
			formulaCol.textProperty().bind(I18N.createStringBinding("protocol_detail.formula_tab.formula_col"));
			formulaCol.setCellValueFactory(v->v.getValue().formulaProperty());		
			formulaCol.setMaxWidth(10000);
			
			formulaTable.getColumns().addAll(
					selectCol,
					formulaCol );

			formulaItemList =  FXCollections.observableArrayList(new ArrayList<FormulaItem>());
			formulaTable.setItems(formulaItemList);
	    }
	    
	    private void registerAction_cbBead() {
			JavaFxObservable.valuesOf(cbBead.valueProperty())
			.subscribe(bead->{
				if (null!=bead) {
					String desc = String.format("%s, %s", bead.getBeadType().name(), bead.getBeadDesc());
					lbDesc.setText(desc);
				}
			});		
		}

		private void registerAction_buttons() {
	    	ServerManager server = UICoordinator.getInstance().getServerManager();
	    	
    		JavaFxObservable.actionEventsOf(addMFIBtn)
    		.filter(ae->!cbBead.getSelectionModel().isEmpty())
    		.filter(ae->!cbCond.getSelectionModel().isEmpty())
    		.filter(ae->!mfiValue.getText().isEmpty())
    		.subscribe(ae->{
    			String piCode = cbBead.getValue().getMaskId();
    			String formula = String.format("%s %s %s", 
    					piCode,
    	    			cbCond.getValue(),
    	    			mfiValue.getText());	    		
    			try {			
    				//檢查運算式
    				sc.check(formula);
    				
        			FormulaItem item = new FormulaItem(formula);
        			formulaItemList.add(item);
        			cbBead.setValue(null);
        			cbCond.setValue(null);
        			mfiValue.setText(null);
        			lbDesc.setText("");        			
        			
    			}catch (Exception ex) {
    				String title = I18N.get("dialog.title.error");
    				DialogUtil.showErrorDialog(title, null, ex.getMessage(), null);
    			}
    			
    		});
    		
    		JavaFxObservable.actionEventsOf(addFormulaBtn)
    		.filter(ae->!formulaText.getText().isEmpty())
    		.subscribe(ae->{    			
    			String formula = formulaText.getText();
    			try {
    				//檢查運算式
    				sc.check(formula);

    				FormulaItem item = new FormulaItem(formula);
        			formulaItemList.add(item);
        			formulaText.setText("");
    			} catch (Exception ex) {
    				String title = I18N.get("dialog.title.error");
    				DialogUtil.showErrorDialog(title, null, ex.getMessage(), null);
    			}
    			
    		});
    		
    		JavaFxObservable.actionEventsOf(deleteBtn)
    		.subscribe(ae->{
    			List<FormulaItem> removeList = new ArrayList<>();
    			for (FormulaItem item: formulaItemList) {
    				if (item.selectedProperty().get()) {
    					removeList.add(item);
    				}
    			}
    			formulaItemList.removeAll(removeList);
    		});
		}		
	    private void setBeads(List<ProtocolBeadDef> protocolBeads) {	    	
	    	
	    	cbBead.getItems().clear();
	    	
	    	for (int i=0; i<protocolBeads.size(); i++) {
	    		ProtocolBeadDef bead = protocolBeads.get(i);	    		
	    		cbBead.getItems().add(bead);
	    		
	    		//將PiMaskId加入ScriptEngine當成變數，供檢查使用
	    		int randInt = ThreadLocalRandom.current().nextInt();
	    		sc.setVariable(bead.getMaskId(), randInt);
	    	}
	    		    	
	    }
	    
	    public void load(List<ProtocolBeadDef> protocolBeads, String[] formulae) {	    		
	    	
	    	setEditable(true);
	    				
	    	setBeads(protocolBeads);	    	
	    	
	    	formulaItemList.clear();	    	
	    	if (null != formulae) {
	    		for (String s: formulae) {
	    			FormulaItem item = new FormulaItem(s);
	    			formulaItemList.add(item);
	    		}
	    	}
	    }

	    public List<String> getFormulae() {
			List<String> result = new ArrayList<>();
			
			for (FormulaItem item: formulaItemList) {
				result.add( item.formulaProperty().getValue() );
			}
			
			return result;
		}

		public void setEditable(boolean b) {
			this.cbBead.setDisable(!b);
			this.cbCond.setDisable(!b);
			this.mfiValue.setDisable(!b);
			this.addMFIBtn.setDisable(!b);
			this.formulaText.setDisable(!b);
			this.addFormulaBtn.setDisable(!b);
			this.deleteBtn.setDisable(!b);	
			this.formulaTable.setEditable(b);
		}
		
	    public class FormulaItem {
			private BooleanProperty selected = new SimpleBooleanProperty();
			private StringProperty formula = new SimpleStringProperty();
			
			public FormulaItem(String s) {
				formula.set(s);
			}
			public BooleanProperty selectedProperty() {
				return selected;
			}
			public StringProperty formulaProperty() {
				return formula;
			}
		}
	
	    private Pane rootPane;
		public static ProtocolFormulaController create() {
	    	FXMLLoader loader = UICoordinator.getInstance().createFXMLoader("fxml/protocol/ProtocolFormula.fxml");    	
	        if (null != loader) {
	        	try {
	        		Pane pane = (Pane)loader.load();
	        		ProtocolFormulaController controller = loader.<ProtocolFormulaController>getController();
	        		controller.rootPane = pane;
	        		return controller;    			
	       		} catch (IOException e) {
	       			logger.error(e.getMessage(), e);
	   			}
	       	}  
	        return null;
		}

		public Pane getRootPane() {
			return rootPane;
		}

}
