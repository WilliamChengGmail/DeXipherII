package tirc.ma.dexipher2.views.protocol;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.jfoenix.controls.JFXButton;

import io.reactivex.Observable;
import io.reactivex.disposables.Disposable;
import io.reactivex.rxjavafx.observables.JavaFxObservable;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import tirc.ma.dexipher2.DeXipherUtil;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.tools.DialogUtil;
import tirc.ma.dexipher2.tools.FormulaDesc;
import tirc.ma.dexipher2.tools.FormulaEvaluator;
import tirc.ma.dexipher2.tools.JsonUtil;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher_model.ProtocolBeadDef;
import tirc.ui.controls.CssTextEditor;

public class ProtocolFormulaController {
		
	private static final Logger logger = LoggerFactory.getLogger(ProtocolFormulaController.class);
		
		@FXML
		private Pane expressionPane;
		
		@FXML
		private Pane resultPane;		
		
	    @FXML
	    private Label ifLabel;

	    @FXML
	    private Label yesLabel;
	
	    @FXML
	    private Label noLabel;
	    
	    @FXML
	    private StackPane leftExprPane;
	
	    @FXML
	    private StackPane rightExprPane;

	    @FXML
	    private ComboBox<String> cmpCb;
		
	    @FXML
	    private TextField yesMappingText;	
	
	    @FXML
	    private TextField noMappingText;
	
	    @FXML
	    private JFXButton addFormulaBtn;

	    @FXML
	    private JFXButton deleteBtn;

	    @FXML
	    private HBox calculatorPane;
	
	    @FXML
	    private AnchorPane formulaTableArea;
	    
	    @FXML
	    private CheckBox nonNegativeCb;
	    
	    @FXML
	    private TableView<FormulaItem> formulaTable; 

	    //#589 - 建立公式時，為每一公式建立一個編號，並在excel中使用此編號當成欄位說明 
	    @FXML
	    private TableColumn<FormulaItem, String> formulaSn;

	    @FXML
	    private TableColumn<FormulaItem, String> formulaCol;

	    @FXML
	    private TableColumn<FormulaItem, String> yesMsgCol;

	    @FXML
	    private TableColumn<FormulaItem, String> noMsgCol;

	    @FXML
	    private TableColumn<FormulaItem, Boolean> nonnegativeCol;
		    
	    // formula table
	    private ObservableList<FormulaItem> formulaItemList =  
	    	FXCollections.observableArrayList(
	    		item->new ObservableValue[] {
    					item.selectedProperty()
    		});
	    	    	    
	    private CssTextEditor leftExprEditor = new CssTextEditor();
	    private CssTextEditor rightExprEditor = new CssTextEditor();	    
	    
		private FormulaCalculatorController calculatorController;
		
    	private Label leftExprPrompt = new Label("Expression 1");
    	private Label rightExprPrompt = new Label("Expression 2");
    	
    	private FormulaEvaluator evaluator = new FormulaEvaluator();
			    
	    private boolean editable = false;
	    	    
	    @FXML
		private void initialize() {
	    	
	    	init_cmpCb();
	    	init_formulaPane();	    	
	    	init_calculator();
	    		    			    	
	    	init_exprEditor(leftExprPane,  leftExprEditor, leftExprPrompt);	    	
	    	init_exprEditor(rightExprPane, rightExprEditor, rightExprPrompt);
	    	
	    	init_language();	    		    	
	    	
	    	setEditable(false);
	    	
	    	registerAction_buttons();	    	
	    	registerAction_calculator();
	    	
	    	resetFormulaFields(); //given default values
	    	
	    }
	    

		private void registerAction_calculator() {
			calculatorController.setListener((event, msg)->{
				Node prevFocusNode = UICoordinator.getInstance().getPrevFocusNode();
				
				if (leftExprEditor!=prevFocusNode && rightExprEditor!=prevFocusNode) {
					return;
				}
				
				CssTextEditor focusedEditor = (CssTextEditor)prevFocusNode;

				focusedEditor.requestFocus();
										        
		        switch((FormulaCalculatorController.FormulaCalculatorEvent)event) {
				case BACKSPACE:
				{
					KeyEvent press = new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.BACK_SPACE, false, false, false, false);
					focusedEditor.fireEvent(press);
					KeyEvent typed = new KeyEvent(KeyEvent.KEY_TYPED, "", "", KeyCode.UNDEFINED, false, false, false, false);
					focusedEditor.fireEvent(typed);
					KeyEvent release = new KeyEvent(KeyEvent.KEY_RELEASED, "", "", KeyCode.BACK_SPACE, false, false, false, false);
					focusedEditor.fireEvent(release);			            
				}
					break;
				case CLEAR:
					focusedEditor.clear();
					break;
				case INPUT:
				{
					KeyEvent press = new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.A, false, false, false, false);
					focusedEditor.fireEvent(press);
					KeyEvent typed = new KeyEvent(KeyEvent.KEY_TYPED, (String)msg, "", KeyCode.UNDEFINED, false, false, false, false);
					focusedEditor.fireEvent(typed);
					KeyEvent release = new KeyEvent(KeyEvent.KEY_RELEASED, "", "", KeyCode.A, false, false, false, false);
					focusedEditor.fireEvent(release);		
					
					//KeyCode kc = KeyCode.valueOf("A");									
			        //KeyEvent ke = new KeyEvent(KeyEvent.KEY_TYPED, 
			       // 		(String)msg, "", kc, false, false, false, false);
			        //focusedEditor.fireEvent(ke);
				}
					break;
				default:
					break;
				
				}
				
			});			
		}

		private void init_cmpCb() {
	    	cmpCb.getItems().add(">=");
	    	cmpCb.getItems().add("<=");
	    	//#585 - 公式比較符號，== 改成 =
	    	cmpCb.getItems().add("="); 
	    	cmpCb.getItems().add(">");
	    	cmpCb.getItems().add("<");
	    	cmpCb.getItems().add("!=");
	    	cmpCb.getSelectionModel().select(0);
	    }
	    
	    private void init_calculator() {
	    	calculatorController = FormulaCalculatorController.create();
	    	Pane pane = calculatorController.getRootPane();
	    	calculatorPane.getChildren().add(pane);	 
	    	HBox.setHgrow(pane, Priority.SOMETIMES);
		}

		private void init_exprEditor(StackPane pane, CssTextEditor exprEditor, Label prompt) {
	    		    	
	    	exprEditor.getStyleClass().add("picode-formula-editor");
	    	exprEditor.setMaxHeight(20);
	    	exprEditor.disableMultiLine();
	    	
	    	pane.getChildren().add(exprEditor);
	    	
	    	prompt.setMaxWidth(999999);
	    	prompt.setPadding(new Insets(0,5,0,5));
	    	prompt.setDisable(true);
	    	prompt.setUserData(exprEditor);
	    	pane.getChildren().add(prompt);
	    	
	    	
	    	Observable.merge(
	    			JavaFxObservable.valuesOf(exprEditor.textProperty()),
	    			JavaFxObservable.changesOf(exprEditor.focusedProperty())) 
	    	.subscribe(s->{
	    		if (!exprEditor.isFocused() && exprEditor.getText().isEmpty()) {
	    			if (!pane.getChildren().contains(prompt)) {
	    				pane.getChildren().add(prompt);
	    			}
	    		} else {
	    			if (pane.getChildren().contains(prompt)) {
	    				pane.getChildren().remove(prompt);
	    			}
	    		}
	    	});
	    	
	    }
	    	    		

		private void init_language() {
			addFormulaBtn.textProperty().bind(I18N.createStringBinding("protocol_detail.formula_tab.add_btn"));
			deleteBtn.textProperty().bind(I18N.createStringBinding("protocol_detail.formula_tab.delete_btn"));
			
			ifLabel.textProperty().bind(I18N.createStringBinding("protocol_detail.formula_tab.if_label"));
			yesLabel.textProperty().bind(I18N.createStringBinding("protocol_detail.formula_tab.yes_label"));
			noLabel.textProperty().bind(I18N.createStringBinding("protocol_detail.formula_tab.no_label"));
			nonNegativeCb.textProperty().bind(I18N.createStringBinding("protocol_detail.formula_tab.nonnegative_label"));
			
			formulaCol.textProperty().bind(I18N.createStringBinding("protocol_detail.formula_tab.formula_col"));
			yesMsgCol.textProperty().bind(I18N.createStringBinding("protocol_detail.formula_tab.yes_col"));
			noMsgCol.textProperty().bind(I18N.createStringBinding("protocol_detail.formula_tab.no_col"));
			nonnegativeCol.textProperty().bind(I18N.createStringBinding("protocol_detail.formula_tab.nonnegative_col"));
			
			yesMappingText.promptTextProperty().bind(I18N.createStringBinding("protocol_detail.formula_tab.yes_prompt"));
			noMappingText.promptTextProperty().bind(I18N.createStringBinding("protocol_detail.formula_tab.no_prompt"));
			
			leftExprPrompt.textProperty().bind(I18N.createStringBinding("protocol_detail.formula_tab.left_expr_prompt"));
			rightExprPrompt.textProperty().bind(I18N.createStringBinding("protocol_detail.formula_tab.right_expr_prompt"));
		}
		
		private void init_formulaPane() {

			formulaTable.setPlaceholder(new Label(""));
			
			formulaTable.setEditable(true);
			//#589 - 建立公式時，為每一公式建立一個編號，並在excel中使用此編號當成欄位說明
			formulaSn.setCellValueFactory(v->new SimpleStringProperty(String.valueOf(v.getValue().getSn())));
			formulaCol.setCellValueFactory(v->new SimpleStringProperty(v.getValue().getDesc().getCompleteFormula()));		

			yesMsgCol.setCellValueFactory(v->new SimpleStringProperty(v.getValue().getDesc().getYesMappingMsg()));
			noMsgCol.setCellValueFactory(v->new SimpleStringProperty(v.getValue().getDesc().getNoMappingMsg()));
			
			nonnegativeCol.setCellValueFactory(v->new SimpleBooleanProperty(v.getValue().getDesc().isNonnegativeComparison()));
			nonnegativeCol.setCellFactory(CheckBoxTableCell.forTableColumn(nonnegativeCol));
						
			formulaTable.setItems(formulaItemList);
			
			
	    }
	    
		private boolean isFormulaFieldsReady() {
			return !leftExprEditor.getText().isEmpty() &&
					!rightExprEditor.getText().isEmpty() &&
					!yesMappingText.getText().isEmpty() && 
					!noMappingText.getText().isEmpty();
		}
		
		private void resetFormulaFields() {
			this.leftExprEditor.clear();
			this.rightExprEditor.clear();
			this.yesMappingText.clear();
			this.noMappingText.clear();
			this.cmpCb.getSelectionModel().select(0);
			
			this.yesMappingText.setText("T");
			this.noMappingText.setText("F");
			
		}
		
		private void registerAction_buttons() {

			Observable[] inputChanges = new Observable[] {	    		
	    		JavaFxObservable.valuesOf(leftExprEditor.textProperty()),
	    		JavaFxObservable.valuesOf(rightExprEditor.textProperty()),
	    		JavaFxObservable.valuesOf(yesMappingText.textProperty()),
	    		JavaFxObservable.valuesOf(noMappingText.textProperty())					
			};
			
	    	Observable.mergeArray(inputChanges)
	    	.subscribe(d->{
	    		addFormulaBtn.setDisable(!isFormulaFieldsReady());
	    	});
	    	
	    	
    		JavaFxObservable.actionEventsOf(addFormulaBtn)
    		.filter(ae->isFormulaFieldsReady())
    		.subscribe(ae->{  
    			FormulaDesc fd = new FormulaDesc();
    			fd.setCmp(cmpCb.getValue());
    			fd.setLeftExpr(leftExprEditor.getText());
    			fd.setRightExpr(rightExprEditor.getText());
    			fd.setYesMappingMsg(yesMappingText.getText());
    			fd.setNoMappingMsg(noMappingText.getText());
    			fd.setNonnegativeComparison(this.nonNegativeCb.isSelected());
    			try {
    				//檢查運算式
    				evaluator.setFormulaDesc(fd);
    				evaluator.check(); //#569 - 定性公式錯誤訊息加強
    				
    				FormulaItem item = new FormulaItem(fd); //#416: CR2-7 新增 Formula功能
    				//#589 - 建立公式時，為每一公式建立一個編號，並在excel中使用此編號當成欄位說明 
    				item.setSn(formulaItemList.size()+1);
        			formulaItemList.add(item);
        			resetFormulaFields();
        			//#547 - [Protocol] 編輯protocol時，目前點擊”Save”選項會直接關掉視窗，改成只儲存變更，點”X”才關閉視窗	
        			if (null != this.dataDirty) dataDirty.set(true);   			
        			
    			} catch (Exception ex) {
    				//#569 - 定性公式錯誤訊息加強
    				DeXipherUtil.logAndShowErrorDialog(logger, null, ex);
    			}
    			
    		});
    		
    		JavaFxObservable.changesOf(formulaTable.getSelectionModel().selectedItemProperty())
    		.filter(changes->editable)
    		.subscribe(changes->{
    			deleteBtn.setDisable(false);
    		});
    		
    		JavaFxObservable.actionEventsOf(deleteBtn)
    		.subscribe(ae->{
    			FormulaItem item = this.formulaTable.getSelectionModel().getSelectedItem();
    			if (null != item) {
    				formulaItemList.remove(item);    				
    				if (formulaItemList.isEmpty()) {
    					deleteBtn.setDisable(true);
    				}
    				//#589 - 建立公式時，為每一公式建立一個編號，並在excel中使用此編號當成欄位說明
    				for (int i=0; i<formulaItemList.size(); i++) {
    					formulaItemList.get(i).setSn(i+1);
    				}
    				
    				//#547 - [Protocol] 編輯protocol時，目前點擊”Save”選項會直接關掉視窗，改成只儲存變更，點”X”才關閉視窗	
    				if (null != this.dataDirty) dataDirty.set(true);
    			}
    		});
		}		
	    private void setBeads(List<ProtocolBeadDef> protocolBeads) {	    	
	    	
	    	List<String> piList = new ArrayList<>();
	    	//#592 - 在protocol formula中，picode下拉選項，加入description文字
	    	Map<String, String> piDescMap = new HashMap<>();
	    	
	    	for (int i=0; i<protocolBeads.size(); i++) {
	    		ProtocolBeadDef bead = protocolBeads.get(i);	    		
	    		
	    		//將PiMaskId加入ScriptEngine當成變數，供檢查使用
	    		evaluator.setVariable(bead.getMaskId(), 1);
	    		
	    		piList.add(bead.getMaskId());
	    			    		
	    		//#592 - 在protocol formula中，picode下拉選項，加入description文字
	    		piDescMap.put(bead.getMaskId(), bead.getBeadDesc());
	    	}
	    	
	    	//#592 - 在protocol formula中，picode下拉選項，加入description文字
	    	calculatorController.setPiCodes(piList, piDescMap);
	    	
	    	String[] data = piList.stream().toArray(String[]::new);
	    	
	    	leftExprEditor.newSyntaxPattern(data, "PICODE", "picode-keyword"); //fix bug
	    	leftExprEditor.compileSyntaxPattern();

	    	rightExprEditor.newSyntaxPattern(data, "PICODE", "picode-keyword"); //fix bug
	    	rightExprEditor.compileSyntaxPattern();
	    }
	    
	    public void load(List<ProtocolBeadDef> protocolBeads, String[] formulae) {	    		
	    	
	    	setEditable(true);
	    				
	    	setBeads(protocolBeads);	    	
	    	
	    	resetFormulaFields(); //fix bugs
	    	
	    	formulaItemList.clear();
	    	
	    	if (null != formulae) {
	    		for (String s: formulae) {
	    			FormulaDesc desc = JsonUtil.fromJsonString(s, FormulaDesc.class);
	    			if (null!=desc) {
	    				FormulaItem item = new FormulaItem(desc);	    				
	    				// #589 - 建立公式時，為每一公式建立一個編號，並在excel中使用此編號當成欄位說明	    				
	    				item.setSn(formulaItemList.size()+1);
	    				formulaItemList.add(item);	    				
	    			}
	    		}
	    	}
	    }

	    public List<String> getFormulae() {
			List<String> result = new ArrayList<>();
			
			for (FormulaItem item: formulaItemList) {
				result.add( JsonUtil.toJsonString(item.getDesc()));
			}
			
			return result;
		}

		public void setEditable(boolean b) {
			
			editable = b;
			
			expressionPane.setDisable(!b);
			resultPane.setDisable(!b);
			calculatorPane.setDisable(!b);
			
			this.addFormulaBtn.setDisable(true); //#416: CR2-7 新增 Formula功能
			this.deleteBtn.setDisable(true);
			
			this.formulaTable.setEditable(b);
						
		}
		
	    public class FormulaItem {
			private BooleanProperty selected = new SimpleBooleanProperty();
			private FormulaDesc desc;
			private int sn;	//#589 - 建立公式時，為每一公式建立一個編號，並在excel中使用此編號當成欄位說明 

			public FormulaItem(FormulaDesc desc) {
				this.desc = desc;
			}
			public BooleanProperty selectedProperty() {
				return selected;
			}
			public FormulaDesc getDesc() {
				return desc;
			}
			//#589 - 建立公式時，為每一公式建立一個編號，並在excel中使用此編號當成欄位說明
			public int getSn() {
				return sn;
			}
			//#589 - 建立公式時，為每一公式建立一個編號，並在excel中使用此編號當成欄位說明
			public void setSn(int sn) {
				this.sn = sn;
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

		//#547 - [Protocol] 編輯protocol時，目前點擊”Save”選項會直接關掉視窗，改成只儲存變更，點”X”才關閉視窗	
		private BooleanProperty dataDirty = null;
		public void setDitryProperty(BooleanProperty dataDirty) {
			this.dataDirty = dataDirty;
		}
		
		

 /*
		private void init_formulaToolPopup() {
			
			SVGGlyph calcIcon = SVGIcons.getInstance().get(SVGIcons.Type.Calculator);
			calcIcon.setSize(16);
			btnFormulaTool.setGraphic(calcIcon);
			btnFormulaTool.setText("");
			
			formulaToolPopup = new JFXPopup();
			formulaToolController = FormulaCalculatorController.create();
			formulaToolPopup.setPopupContent(formulaToolController.getRootPane());
			formulaToolController.setListener((event, msg)->{
				switch((FormulaCalculatorController.FormulaCalculatorEvent)event) {
				case BACKSPACE:
					String str = formulaText.getText();
					if (str.length()>0) {
						formulaText.setText(str.substring(0, str.length()-1));
					}
					break;
				case CLEAR:
					formulaText.clear();
					break;
				case INPUT:
					formulaText.appendText((String)msg);
					break;
				default:
					break;
				
				}
			});
		}
		*/
				
		

}
