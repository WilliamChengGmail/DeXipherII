package tirc.ma.dexipher2.views.protocol;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.controlsfx.control.spreadsheet.GridBase;
import org.controlsfx.control.spreadsheet.GridChange;
import org.controlsfx.control.spreadsheet.SpreadsheetCell;
import org.controlsfx.control.spreadsheet.SpreadsheetCellBase;
import org.controlsfx.control.spreadsheet.SpreadsheetCellType;
import org.controlsfx.control.spreadsheet.SpreadsheetView;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.jfoenix.controls.JFXPopup;
import com.jfoenix.controls.JFXPopup.PopupHPosition;
import com.jfoenix.controls.JFXPopup.PopupVPosition;

import io.reactivex.rxjavafx.observables.JavaFxObservable;
import javafx.beans.property.BooleanProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.SVGIcons;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher2.views.protocol.ProtocolParamQuickFillController.FillRule;
import tirc.ma.dexipher_model.EBeadType;
import tirc.ma.dexipher_model.ECurveFitting;
import tirc.ma.dexipher_model.EWeight;
import tirc.ma.dexipher_model.Protocol;
import tirc.ma.dexipher_model.ProtocolBeadDef;

public class ProtocolParamController {
	
	private static final Logger logger = LoggerFactory.getLogger(ProtocolParamController.class);
	
	public enum ProtocolParamType {
		Stardard,
		Control
	}
	private static int MAX_WELL_SIZE = 20; // #388: [CR20190104-8#4] MAX_WELL_SIZE 10->20 
	private static int BEAD_ROW_IDX = 0;
	private static int UNIT_ROW_IDX = 1;
	private static int WELL_ROW_IDX = 2;
	private static int DATA_START_COL_IDX = 1;
	private static double ROW_HEIGHT = 35;
	
	// fix #350 - 8/17CR(#8)  - 定量protocal之最少 standard 數為7
	private static int STD_CONC_MIN_SIZE = 7;
	private static int CTRL_CONC_MIN_SIZE = 0; // #388: [CR20190104-8#4] CTRL_CONC_MIN_SIZE 1->0

	@FXML
	private AnchorPane rootPane;
    
	@FXML
    private AnchorPane quickFillArea;

    @FXML
    private Label lbConcentration;

    @FXML
    private ComboBox<Integer> cbConcentrationNum;

    @FXML
    private Label lbCurveFittingMethod;

    @FXML 
    private ComboBox<String> cbCurveFittingMethod;
        
    @FXML
    private Label lbWeightMethod;

    @FXML
    private ComboBox<String> cbWeightMethod;
       
    @FXML
    private Button clearBtn;

    @FXML
    private AnchorPane paramTableArea;
    
    @FXML
    private Pane methodPane;
    
    @FXML
    private Button weightingHelpBtn;
    

    private JFXPopup weightingHelpPopup;
    
    
    private ProtocolParamQuickFillController quickFillController;
    
    private ProtocolParamType analyteType = ProtocolParamType.Stardard;
    
    private Protocol protocol;
    private List<ProtocolBeadDef> analyteList = new ArrayList<>();

    private SpreadsheetView spreadSheetView = new SpreadsheetView();
    private GridBase grid;
    private Map<Integer, Double> rowHeight = new HashMap<>(); //callback for row height

    
    private EWeight[] weights = {
        EWeight.BEST,
    	EWeight.ONE_DIVIVE_Y,
    	EWeight.ONE_DIVIVE_X,
    	EWeight.ONE_DIVIVE_Y_SQUARE,
    	EWeight.ONE_DIVIVE_X_SQUARE,
    	EWeight.NONE
    };

    private ECurveFitting[] curveFittings = {
      	ECurveFitting.BEST,
      	ECurveFitting.LINEAR, //#436 - [CR20190417-1.10.2] 新增 Curve Fitting Method 選項新增一選項Linear
       	ECurveFitting.FOUR_PL,
       	ECurveFitting.FIVE_PL1,
       	ECurveFitting.FIVE_PL2,
    };

    private List<EWeight> weightOptions = new ArrayList<>(Arrays.asList(weights));
    private List<ECurveFitting> curveFittingsOptions = new ArrayList<>(Arrays.asList(curveFittings));

    @FXML
	private void initialize() {
    	init_QuickFillArea();	
    	init_AnalyteTable();  
    	
    	init_cbCurveFittingMethod();
    	init_cbWeightMethod();
    	
    	init_language();
    	
    	registerAction_clearBtn();  

    	//#435 - [CR20190417-1.10.1] 新增 Weight Method欄位旁新增一個I字樣的圖示，點擊觸發後，會跳出prompt視窗，說明此欄位各選項
    	init_weightingHelpPopup();
    	registerAction_weightingHelpBtn();
    	
    	//#547 - [Protocol] 編輯protocol時，目前點擊”Save”選項會直接關掉視窗，改成只儲存變更，點”X”才關閉視窗	
    	JavaFxObservable.changesOf(cbCurveFittingMethod.valueProperty())
    	.subscribe(change->{
    		if (null!=this.dataDirty) this.dataDirty.set(true);
    	});
    	//#547 - [Protocol] 編輯protocol時，目前點擊”Save”選項會直接關掉視窗，改成只儲存變更，點”X”才關閉視窗	
    	JavaFxObservable.changesOf(cbWeightMethod.valueProperty())
    	.subscribe(change->{
    		if (null!=this.dataDirty) this.dataDirty.set(true);
    	});

    	
	}
    
    //#435 - [CR20190417-1.10.1] 新增 Weight Method欄位旁新增一個I字樣的圖示，點擊觸發後，會跳出prompt視窗，說明此欄位各選項
    private void init_weightingHelpPopup() {

    	weightingHelpPopup = new JFXPopup();
    	weightingHelpPopup.setPopupContent(buildWeightingMethodHelp());
    	weightingHelpPopup.getStyleClass().add("weighting-help-pane");
		
	}

    //#435 - [CR20190417-1.10.1] 新增 Weight Method欄位旁新增一個I字樣的圖示，點擊觸發後，會跳出prompt視窗，說明此欄位各選項
    private void registerAction_weightingHelpBtn() {
		weightingHelpBtn.setGraphic(SVGIcons.getInstance().get(SVGIcons.Type.Info));
		weightingHelpBtn.disableProperty().bind(cbWeightMethod.disabledProperty());
		
		JavaFxObservable.actionEventsOf(weightingHelpBtn)
		.subscribe(ae->{
			weightingHelpPopup.show(weightingHelpBtn, PopupVPosition.TOP, PopupHPosition.RIGHT, -10, 10);
		});
		
	}

	private String getString(EWeight method) {
    	switch(method) {
    	case ONE_DIVIVE_Y:
    		return I18N.get("quantitative.weighting_method.1_div_y");
    	case ONE_DIVIVE_X:
    		return I18N.get("quantitative.weighting_method.1_div_x");
    	case ONE_DIVIVE_Y_SQUARE:
    		return I18N.get("quantitative.weighting_method.1_div_y_sqr");
    	case ONE_DIVIVE_X_SQUARE:
    		return I18N.get("quantitative.weighting_method.1_div_x_sqr");
    	case NONE:
    		return I18N.get("quantitative.weighting_method.none");
    	case BEST:
    		return I18N.get("quantitative.weighting_method.best");
    	}
    	return "";
    }

    private String getString(ECurveFitting method) {
    	switch(method) {
    	case FOUR_PL:
    		return I18N.get("quantitative.curve_fitting_method.4PL");
    	case FIVE_PL1:
    		return I18N.get("quantitative.curve_fitting_method.5PL");
    	case FIVE_PL2:
    		return I18N.get("quantitative.curve_fitting_method.5PL_V2");		
    	case BEST:
    		return I18N.get("quantitative.curve_fitting_method.best");
		case LINEAR:
			return I18N.get("quantitative.curve_fitting_method.linear");
    	}
    	return ""; 
    }
    
	private void init_cbWeightMethod() {		
		for (EWeight weight: weightOptions) {
			cbWeightMethod.getItems().add(getString(weight));
		}		
		reset_cbWeightMethod();
		cbWeightMethod.setDisable(true);
	}
	
	private void reset_cbWeightMethod() {
		int idx = weightOptions.indexOf(EWeight.BEST);
		cbWeightMethod.getSelectionModel().select(idx);		
	}
	

	private void init_cbCurveFittingMethod() {
		for (ECurveFitting curveFitting: curveFittingsOptions) {
			cbCurveFittingMethod.getItems().add(getString(curveFitting));
		}
		reset_cbCurveFittingMethod();
		cbCurveFittingMethod.setDisable(true);
	}

	private void reset_cbCurveFittingMethod() {
		int idx = curveFittingsOptions.indexOf(ECurveFitting.BEST);
		cbCurveFittingMethod.getSelectionModel().select(idx);		
	}

	private void init_language() {
		clearBtn.textProperty().bind(I18N.createStringBinding("protocol_detail.param.clear_btn"));
		lbCurveFittingMethod.textProperty().bind(I18N.createStringBinding("protocol_detail.param.curve_fitting_method"));
		lbWeightMethod.textProperty().bind(I18N.createStringBinding("protocol_detail.param.weight_method"));
		
	}


	private void init_cbConcentrationNum(int min) {
    	ObservableList<Integer> options = FXCollections.observableArrayList();
    	for (int i=min; i<=MAX_WELL_SIZE;i++) {
    		options.add(i);
    	}
    	cbConcentrationNum.setItems(options);    	
    	cbConcentrationNum.setDisable(true);
    	
    	JavaFxObservable.valuesOf(cbConcentrationNum.valueProperty())    	
    	.subscribe(newWellNum->{
    		logger.debug("dest. well num:{}", newWellNum);
    		
    		int curWellNum = grid.getRows().size() - WELL_ROW_IDX;
    		logger.debug("cur. well num:{}", curWellNum);
    		
    		if (curWellNum==newWellNum) return; //no change		
    		if (curWellNum>newWellNum) { // need to remove some columns
    			int startRowIdx = WELL_ROW_IDX + newWellNum;
        		logger.debug("remove from:{} to:{}", startRowIdx, grid.getRowCount());
    			grid.getRows().remove(startRowIdx, grid.getRowCount()); 
    		} else { //need to add some columns
    			for (int i=curWellNum; i<newWellNum; i++) {
            		logger.debug("add well row:{}", i);
    				grid.getRows().add(buildWellRow(i, true));
    			}
    		}  
    		//#547 - [Protocol] 編輯protocol時，目前點擊”Save”選項會直接關掉視窗，改成只儲存變更，點”X”才關閉視窗	
    		if (null != this.dataDirty) dataDirty.set(true); 
    	});
    	
    	
    }
    private void init_AnalyteTable() {
        spreadSheetView = new SpreadsheetView();
        
        spreadSheetView.setPlaceholder(new Label(""));
        
		grid = new GridBase(0,0);
		spreadSheetView.setGrid(grid);
		
		spreadSheetView.setShowRowHeader(false);
		spreadSheetView.setShowColumnHeader(false);
		
        AnchorPane.setTopAnchor(spreadSheetView, 0.0);
		AnchorPane.setBottomAnchor(spreadSheetView, 0.0);
		AnchorPane.setLeftAnchor(spreadSheetView, 0.0);
		AnchorPane.setRightAnchor(spreadSheetView, 0.0);
		
		paramTableArea.getChildren().add(spreadSheetView);
		
		spreadSheetView.setContextMenu(null);  //turn off popup menu
	
	}
        
	private void init_QuickFillArea() {
    	
   		quickFillController = ProtocolParamQuickFillController.create();
    	Pane pane = quickFillController.getRootPane();
    	AnchorPane.setTopAnchor(pane, 0.0);
    	AnchorPane.setBottomAnchor(pane, 0.0);
    	AnchorPane.setLeftAnchor(pane, 0.0);
    	AnchorPane.setRightAnchor(pane, 0.0);
    	    	
    	quickFillArea.getChildren().add(pane);    	
    	
    	quickFillArea.setDisable(true);
    	
    	quickFillController.applyButtonObservable()
    	.subscribe(rule->{
    		
    		if (rule.applyAll) {
    			for (int col = DATA_START_COL_IDX; col < grid.getColumnCount(); col++) {
    				applyRule(col, rule);
    			}
    		} else {
    			// get the current selected row
    			if (this.spreadSheetView.getSelectionModel().getSelectedCells().isEmpty()) return;    			
    			int col = this.spreadSheetView.getSelectionModel().getSelectedCells().get(0).getColumn();
    			if (col<DATA_START_COL_IDX) return;    			
    			applyRule(col, rule);
    		}
    		
    	});
    	
    }
	
    private void registerAction_clearBtn() {
    	JavaFxObservable.actionEventsOf(clearBtn)
    	.subscribe(ae->{    		
    		if (null == grid)  return;

    		for (int ri = UNIT_ROW_IDX; ri < grid.getRowCount(); ri++) {
    			for (int ci = DATA_START_COL_IDX; ci < grid.getColumnCount(); ci++) {
        			SpreadsheetCell cell = grid.getRows().get(ri).get(ci);
        			cell.setItem(""); // clear content
                	cellValidation(cell);        			
    			}
    		}
    		
    	});		
	}
	
	
	private void applyRule(int col, FillRule rule) {
		// unit
		grid.setCellValue(UNIT_ROW_IDX, col, rule.unit);
		// wells
		int wellNum = this.cbConcentrationNum.getValue();
		
		for (int i=0; i<wellNum; i++) {
			float value  = 0;
			if (rule.ascendingOrder) {
				value = (float) (rule.initValue * Math.pow(rule.factorValue,i));
			} else {
				value = (float) (rule.initValue / Math.pow(rule.factorValue,i));
			}
			grid.setCellValue(WELL_ROW_IDX+i, col, String.valueOf(value));
		}
		
	}
	
	public void setType(ProtocolParamType type) {
		this.analyteType = type;
		if (ProtocolParamType.Stardard==type) {
			lbConcentration.textProperty().bind(I18N.createStringBinding("protocol_detail.param.standard_wells"));	//TODO
			methodPane.setVisible(true);	
			
	    	init_cbConcentrationNum(STD_CONC_MIN_SIZE);
			
		} else {		
			lbConcentration.textProperty().bind(I18N.createStringBinding("protocol_detail.param.control_wells")); //TODO
			methodPane.setVisible(false);			

			init_cbConcentrationNum(CTRL_CONC_MIN_SIZE);

		}
	}
	 
	
	public void load(Protocol protocol) {

		int wellNum = 0;
		this.analyteList.clear();
		
		this.protocol = protocol;		
		List<ProtocolBeadDef> protocolBeads = protocol.getBeadDefs();
		
		// CurveFitting & Weight Settings
		if (ProtocolParamType.Stardard==this.analyteType) {
			EWeight weight = protocol.getWeight();		
			ECurveFitting curveFitting = protocol.getCurveFitting();

			if (null==weight) weight = EWeight.BEST;
			if (null==curveFitting) curveFitting = ECurveFitting.BEST; 
			
			int weightIdx = weightOptions.indexOf(weight);
			int curveFittingIdx = curveFittingsOptions.indexOf(curveFitting);					
			this.cbWeightMethod.getSelectionModel().select(weightIdx);
			this.cbCurveFittingMethod.getSelectionModel().select(curveFittingIdx);
		}
		
		// 檢查protocol中每一個bead
		for (int i=0; i<protocolBeads.size(); i++) {
			ProtocolBeadDef protocolBead = protocolBeads.get(i);
			
			if (EBeadType.ANALYTE!=protocolBead.getBeadType()) continue;
			
			if (ProtocolParamType.Stardard==this.analyteType) {
				if (null != protocolBead.getStandardConcentration()) {
					wellNum = protocolBead.getStandardConcentration().length;
				}
			}else {
				if (null != protocolBead.getControlConcentration()) {
					wellNum = protocolBead.getControlConcentration().length;
				}
			}
			this.analyteList.add(protocolBead);			
		}
		
		if (ProtocolParamType.Stardard==this.analyteType) {			
			if (wellNum<STD_CONC_MIN_SIZE) wellNum = STD_CONC_MIN_SIZE;
		} else {
			if (0==wellNum) wellNum = CTRL_CONC_MIN_SIZE; //given a default value
		}	
		// calculate table size
		int row = WELL_ROW_IDX + wellNum;
		int col = DATA_START_COL_IDX + analyteList.size();
		
		logger.debug("total bead size:{}", protocolBeads.size());
		logger.debug("analyte size: {}", analyteList.size());
		logger.debug("table size:({},{})", row, col);
		
		grid = new GridBase(row, col);
		
		grid.getRows().add(buildBeadRow());        	
		grid.getRows().add(buildUnitRow());
		
		
		for (int i=0; i<wellNum; i++) {
			grid.getRows().add(buildWellRow(i, false));
		}
		
    	grid.addEventHandler(GridChange.GRID_CHANGE_EVENT, new EventHandler<GridChange>() {    		
			@Override
			public void handle(GridChange event) {
                SpreadsheetCell cell = grid.getRows().get(event.getRow()).get(event.getColumn());
                cellValidation(cell);
			}        		
    	});
       
    	grid.setRowHeightCallback(new GridBase.MapBasedRowHeightFactory(generateRowHeight()));
    	
    	spreadSheetView.setGrid(grid);
    	spreadSheetView.setShowRowHeader(false);
    	spreadSheetView.setShowColumnHeader(false);
       
    	spreadSheetView.getFixedRows().add(BEAD_ROW_IDX);
    	spreadSheetView.getColumns().get(0).setFixed(true);
    	for (int ci=0; ci<spreadSheetView.getColumns().size();ci++) {
    		spreadSheetView.getColumns().get(ci).setMinWidth(100);
    	}

		cbConcentrationNum.setValue(wellNum);
		setEditable(true);  //根據內容，啟用編輯模式		
	}
	
    private Map<Integer, Double> generateRowHeight() {
        return rowHeight;
    }
    
	private void cellValidation(SpreadsheetCell cell) {
		int row = cell.getRow();
		int col = cell.getColumn();
		boolean validation = false;
		if (UNIT_ROW_IDX==row && col>=DATA_START_COL_IDX) {
			//validation = nonEmptyValidation(cell);  //#388: [CR20190104-8#4] remove unit nonempty check 
			validation = true;
		} else if (row>=WELL_ROW_IDX && col>=DATA_START_COL_IDX) {
			validation = numberValidation(cell);
		}
		
		if (validation) {
			cell.getStyleClass().remove("error");
		} else {
			cell.getStyleClass().add("error");
		}
		//#547 - [Protocol] 編輯protocol時，目前點擊”Save”選項會直接關掉視窗，改成只儲存變更，點”X”才關閉視窗	
		if (null != this.dataDirty) dataDirty.set(true); 
		
	}
	private boolean nonEmptyValidation(SpreadsheetCell cell) {
		if (null==cell.getText() || cell.getText().isEmpty()) return false;
		if (cell.getText().trim().isEmpty()) return false;
		return true;
	}
	
	private boolean numberValidation(SpreadsheetCell cell) {
		
		if (!nonEmptyValidation(cell)) return false;
		
		try {	
			// check format
			//Pattern pattern = Pattern.compile("^(\\d+(\\.\\d+)?)$");
			//Pattern pattern = Pattern.compile("^([0-9]*\\.?[0-9]+([eE][-+]?[0-9]+)?)$");
			//Matcher matcher = pattern.matcher(cell.getText());
       	   	//if (!matcher.find()) return false;
			
       	    // finally check
			float f = Float.valueOf(cell.getText());
		} catch (Exception e) {
			return false;
		}
		return true;
	}
	
	private ObservableList<SpreadsheetCell>  buildWellRow(int wellIdx, boolean isNewRow) {
        ObservableList<SpreadsheetCell> row = FXCollections.observableArrayList();
        int rowIdx = WELL_ROW_IDX+wellIdx;
        // name field
        String name = "";
		if (ProtocolParamType.Stardard==this.analyteType) {
			name = "Standard-"+(wellIdx+1);
		} else {
			name = "Control-"+(wellIdx+1);
		}
        SpreadsheetCell cell = SpreadsheetCellType.STRING.createCell(rowIdx, 0, 1, 1, name);
        cell.setEditable(false);
        cell.getStyleClass().add("title-cell");        
        row.add(cell);
        
        // data fields
        for (int bi = 0; bi < analyteList.size(); bi++) {
        	String data = "";
        	if (!isNewRow) {
	        	float[] values;
	    		if (ProtocolParamType.Stardard==this.analyteType) {
	    			values = analyteList.get(bi).getStandardConcentration();
	    		} else {
	    			values = analyteList.get(bi).getControlConcentration();
	    		}
	    		if (null!=values && values.length>0 && wellIdx<values.length) {
	    			data = String.valueOf(values[wellIdx]);
	    		}
        	}
        	cell = SpreadsheetCellType.STRING.createCell(rowIdx, DATA_START_COL_IDX+bi, 1, 1, data);        	
            cell.getStyleClass().add("input-check");
            cellValidation(cell);
            row.add(cell);
        }	
        
       this.rowHeight.put(rowIdx, ROW_HEIGHT);
        
	    return row;
	}

	private ObservableList<SpreadsheetCell> buildBeadRow() {
        ObservableList<SpreadsheetCell> row = FXCollections.observableArrayList();   
        int rowIdx = BEAD_ROW_IDX;
        // name field
        SpreadsheetCell cell = SpreadsheetCellType.STRING.createCell(rowIdx, 0, 1, 1, "Analyte");
        cell.setEditable(false);
        cell.getStyleClass().add("title-cell");
        row.add(cell);
        // data fields
        for (int bi = 0; bi < analyteList.size(); bi++) {   
        	String piCode = analyteList.get(bi).getMaskId();
        	cell = SpreadsheetCellType.STRING.createCell(rowIdx, DATA_START_COL_IDX+bi, 1, 1, piCode);        	
        	logger.debug("bead desc==>{}", analyteList.get(bi).getBeadDesc());
        	 ((SpreadsheetCellBase) cell).setTooltip(analyteList.get(bi).getBeadDesc());        	 
            cell.setEditable(false);
            cell.getStyleClass().add("title-cell");
            row.add(cell);
        }	    
        this.rowHeight.put(rowIdx, ROW_HEIGHT);
	    return row;
	}

	private ObservableList<SpreadsheetCell> buildUnitRow() {
		ObservableList<SpreadsheetCell> row = FXCollections.observableArrayList();     
		int rowIdx = UNIT_ROW_IDX;
        // name field
		SpreadsheetCell cell = SpreadsheetCellType.STRING.createCell(rowIdx, 0, 1, 1, "Unit");
        cell.getStyleClass().add("title-cell"); 
        cell.setEditable(false);
        row.add(cell);        
        // data fields
        for (int bi = 0; bi < analyteList.size(); bi++) {
        	String data = "";
    		if (ProtocolParamType.Stardard==this.analyteType) {
    			data = analyteList.get(bi).getStandardUnit();
    		} else {
    			data = analyteList.get(bi).getControlUnit();
    		}
        	cell = SpreadsheetCellType.STRING.createCell(rowIdx, DATA_START_COL_IDX+bi, 1, 1, data);
        	cellValidation(cell);
        	row.add(cell);
        }
        this.rowHeight.put(rowIdx, ROW_HEIGHT);
		return row;
	}
	
	// commit changes
	public boolean commit() {
		boolean dataCompleted = true;
		
		int wellNum = grid.getRowCount() - WELL_ROW_IDX;
		
		for (int ai=0; ai<analyteList.size(); ai++) {
			int colIdx = DATA_START_COL_IDX+ai;
			//==========================================
			// Unit
			//==========================================
			SpreadsheetCell cell = grid.getRows().get(UNIT_ROW_IDX).get(colIdx);
			ProtocolBeadDef protocolBead = analyteList.get(ai);			
			if (nonEmptyValidation(cell)) {			
				if (ProtocolParamType.Stardard==this.analyteType) {
					protocolBead.setStandardUnit(cell.getText());
				} else {
					protocolBead.setControlUnit(cell.getText());
				}
			} else {
				if (ProtocolParamType.Stardard==this.analyteType) {
					protocolBead.setStandardUnit(null);
				} else {
					protocolBead.setControlUnit(null);
				}
				//dataCompleted = false; //#388: [CR20190104-8#4] remove unit nonempty check
			}
			//==========================================			
			// Concentrations.
			//==========================================
			float[] concsList = new float[wellNum];
			for (int wi=0; wi<concsList.length; wi++) {
				int rowIdx = WELL_ROW_IDX+wi;
				cell = grid.getRows().get(rowIdx).get(colIdx);
				if (numberValidation(cell)) {
					concsList[wi] = Float.valueOf(cell.getText());
				} else {
					dataCompleted = false;
				}
			}			
			if (ProtocolParamType.Stardard==this.analyteType) {				
				protocolBead.setStandardConcentration(concsList);
			} else {
				protocolBead.setControlConcentration(concsList);
			}						
		}	

		// CurveFitting & Weight Settings 
		if (ProtocolParamType.Stardard==this.analyteType) {
			int weightIdx = this.cbWeightMethod.getSelectionModel().getSelectedIndex();
			int curveFittingIdx = this.cbCurveFittingMethod.getSelectionModel().getSelectedIndex();
			EWeight weight = weightOptions.get(weightIdx);
			ECurveFitting curveFitting = curveFittingsOptions.get(curveFittingIdx);
			protocol.setWeight(weight);
			protocol.setCurveFitting(curveFitting);
		}
		
		return dataCompleted;
	}


	public void setEditable(boolean editable) {
		
		if (this.analyteList.isEmpty()) {
			this.clearBtn.setVisible(false);
			this.spreadSheetView.setEditable(false);
			this.cbConcentrationNum.setDisable(true);
			this.quickFillArea.setDisable(true);
			cbCurveFittingMethod.setDisable(true);
			cbWeightMethod.setDisable(true);			
		} else {
			this.clearBtn.setVisible(editable);
			this.spreadSheetView.setEditable(editable);
			this.cbConcentrationNum.setDisable(!editable);
			this.quickFillArea.setDisable(!editable);
			cbCurveFittingMethod.setDisable(!editable);
			cbWeightMethod.setDisable(!editable);
		}
		
	}

	public static ProtocolParamController create() {
    	FXMLLoader loader = UICoordinator.getInstance().createFXMLoader("fxml/protocol/ProtocolParam.fxml");    	
        if (null != loader) {
        	try {
        		Pane pane = (Pane)loader.load();
        		ProtocolParamController controller = loader.<ProtocolParamController>getController();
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


    //#435 - [CR20190417-1.10.1] 新增 Weight Method欄位旁新增一個I字樣的圖示，點擊觸發後，會跳出prompt視窗，說明此欄位各選項
	private Pane buildWeightingMethodHelp() {
		AnchorPane pane = new AnchorPane();
		

    	GridPane gridPane = new GridPane();

		AnchorPane.setTopAnchor(gridPane, 10.0);
		AnchorPane.setRightAnchor(gridPane, 10.0);
		AnchorPane.setBottomAnchor(gridPane, 10.0);
		AnchorPane.setLeftAnchor(gridPane, 10.0);
		
		pane.getChildren().add(gridPane);

    	gridPane.setHgap(5.0);
    	gridPane.setVgap(5.0);
    	
        Label weightingBestHelpLabel = new Label(I18N.get("quantitative.weighting_method.best.help"));
        Label weighting1divYHelpLabel = new Label(I18N.get("quantitative.weighting_method.1_div_y.help"));
        Label weighting1divXHelpLabel = new Label(I18N.get("quantitative.weighting_method.1_div_x.help"));
        Label weighting1divYSqrHelpLabel = new Label(I18N.get("quantitative.weighting_method.1_div_y_sqr.help"));
        Label weighting1divXSqrHelpLabel = new Label(I18N.get("quantitative.weighting_method.1_div_x_sqr.help"));
        Label weightingNoneHelpLabel = new Label(I18N.get("quantitative.weighting_method.none.help"));
		
        gridPane.add(weightingBestHelpLabel, 0, 0);
        gridPane.add(weighting1divYHelpLabel, 0, 1);
        gridPane.add(weighting1divXHelpLabel, 0, 2);
        gridPane.add(weighting1divYSqrHelpLabel, 0, 3);
        gridPane.add(weighting1divXSqrHelpLabel, 0, 4);
        gridPane.add(weightingNoneHelpLabel, 0, 5);
        
        return pane;

	}
	//#547 - [Protocol] 編輯protocol時，目前點擊”Save”選項會直接關掉視窗，改成只儲存變更，點”X”才關閉視窗	
	private BooleanProperty dataDirty = null;
	public void setDitryProperty(BooleanProperty dataDirty) {
		this.dataDirty = dataDirty;
	}
	
}
