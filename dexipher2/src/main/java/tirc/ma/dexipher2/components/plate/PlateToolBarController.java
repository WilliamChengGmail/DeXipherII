package tirc.ma.dexipher2.components.plate;


import java.io.IOException;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.jfoenix.controls.JFXToggleNode;
import io.reactivex.Observable;
import io.reactivex.rxjavafx.observables.JavaFxObservable;
import io.reactivex.rxjavafx.schedulers.JavaFxScheduler;
import javafx.beans.binding.StringBinding;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Bounds;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TitledPane;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.views.UICoordinator;

public class PlateToolBarController {
	
	public static String FXML_PATH = "fxml/components/PlateToolBar.fxml";
	
	private static final Logger logger = LoggerFactory.getLogger(PlateToolBarController.class);
	  
	static int REP_WELL_NUM_MAX = 10;
	
	private static int DIR_NO_SELECT = 0;
	private static int DIR_SELECT = 1;
	
	@FXML
	private AnchorPane rootPane;
	
	@FXML
	private HBox barPane;
	
    @FXML
    private ComboBox<Integer> cbRepNum;

    @FXML
    private JFXToggleNode btnDirV;

    @FXML
    private JFXToggleNode btnDirH;
    
    @FXML
    private JFXToggleNode btnT1;

    @FXML
    private JFXToggleNode btnT2;

    @FXML
    private JFXToggleNode btnT3;

    @FXML
    private ToggleGroup dirGroup;

    @FXML
    private ToggleGroup typeGroup;
    
    @FXML
    private Button btnRemove;

    @FXML
    private Button btnReset;
    
    @FXML
    private HBox dirPane;

    @FXML
    private HBox typePane;
    
    @FXML
    private StackPane repCbPane;

    @FXML
    TitledPane tpReplicate;
    @FXML
    TitledPane tpDirection;
    @FXML
    TitledPane tpWellType;
    
    /*removed for #396: CR20190417-1.1.6, 移除Direction Field
    private SVGIcon hIcon;
    private SVGIcon vIcon;
    */
    
    private Label countLabel1 = new Label("0");
    private Label countLabel2 = new Label("0");
    private Label countLabel3 = new Label("0");
    
    /*
    HashMap<ToggleButton, String> shortNameMap = new HashMap<>();
    HashMap<ToggleButton, StringBinding> longNameMap = new HashMap<>();
    */
    
    //private PlateUI plateUI; 
    /*
    private enum BAR_SIZE {
    	None,
    	Small,
    	Medium,
    	Large
    }    
    private BAR_SIZE curBarSize = BAR_SIZE.None;
	*/
	@FXML
	private void initialize() {		
		init_cbRepNum();		
		//init_dirButtons(); //removed for #396: CR20190417-1.1.6, 移除Direction Field		
		init_countLabels();
		init_language();
		
		btnT1.setGraphicTextGap(0);
		btnT2.setGraphicTextGap(0);
		btnT3.setGraphicTextGap(0);
		
		//registerAction_dirButtons(); 	//removed for #396: CR20190417-1.1.6, 移除Direction Field
		registerAction_typeButtons();
		//registerAction_cbRepNum();
		//registerAction_resize(); //#396: CR20190417-1.1.7, 修改well type button顯示字串
		
		//#396: CR20190417-1.1.6, 移除Direction Field
		barPane.getChildren().remove(tpDirection);
		
		cbRepNum.getSelectionModel().select(0);
		
	}
	
	
	private void init_language() {
		//tpReplicate.textProperty().bind(I18N.createStringBinding("platetoobar.replicate_border"));
		tpReplicate.setText("");
		Label replicateLabel = new Label();
		replicateLabel.textProperty().bind(I18N.createStringBinding("platetoobar.replicate_border"));
		tpReplicate.setGraphic(replicateLabel);
		
		tpDirection.textProperty().bind(I18N.createStringBinding("platetoobar.direction_border"));
		
		//tpWellType.textProperty().bind(I18N.createStringBinding("platetoobar.well_type_border"));
		tpWellType.setText("");
		Label wellLabel = new Label();
		wellLabel.textProperty().bind(I18N.createStringBinding("platetoobar.well_type_border"));
		tpWellType.setGraphic(wellLabel);

		
		btnRemove.textProperty().bind(I18N.createStringBinding("common.remove"));
		btnReset.textProperty().bind(I18N.createStringBinding("common.reset"));
		
		Tooltip tooltip = new Tooltip();
		tooltip.textProperty().bind(I18N.createStringBinding("assay.well_type.help"));
		//tpWellType.setTooltip(tooltip);
		wellLabel.setTooltip(tooltip);		
		
		tooltip = new Tooltip();
		tooltip.textProperty().bind(I18N.createStringBinding("assay.sample_replicate.help"));
		//tpReplicate.setTooltip(tooltip);
		replicateLabel.setTooltip(tooltip);
		
	}

	private void init_countLabels() {
		
		countLabel1.getStyleClass().add("well-count-label");
		countLabel2.getStyleClass().add("well-count-label");
		countLabel3.getStyleClass().add("well-count-label");
		
		countLabel1.setVisible(false);
		countLabel2.setVisible(false);
		countLabel3.setVisible(false);
		
		rootPane.getChildren().add(countLabel1);
		rootPane.getChildren().add(countLabel2);
		rootPane.getChildren().add(countLabel3);
	
	}
	
	/* removed for #396: CR20190417-1.1.7, 修改well type button顯示字串
	private void registerAction_resize() {		
		Observable.merge(
				JavaFxObservable.valuesOf(rootPane.widthProperty()),
				JavaFxObservable.valuesOf(rootPane.heightProperty()))
		.subscribe(v->{
			double w = rootPane.getWidth();
			double h = rootPane.getHeight();
			//System.out.println(w+":"+h);
			if (w >= 900 && h >= 70) {				
				if (BAR_SIZE.Large != curBarSize) { 				
					curBarSize = BAR_SIZE.Large;
										
					this.dirPane.setSpacing(20);
					this.typePane.setSpacing(20);
					updateTypeButton(btnT1, true);
					updateTypeButton(btnT2, true);
					updateTypeButton(btnT3, true);
					
				}
				
			} else if (w >= 700 && h >= 70) {
				if (BAR_SIZE.Medium != curBarSize) {					
					curBarSize = BAR_SIZE.Medium;
										
					this.dirPane.setSpacing(10);
					this.typePane.setSpacing(10);
					updateTypeButton(btnT1, false);
					updateTypeButton(btnT2, false);
					updateTypeButton(btnT3, false);
				}
				
			} else {
				if (BAR_SIZE.Small != curBarSize) { 				
					curBarSize = BAR_SIZE.Small;

					this.dirPane.setSpacing(5);
					this.typePane.setSpacing(5);
					updateTypeButton(btnT1, false);
					updateTypeButton(btnT2, false);
					updateTypeButton(btnT3, false);
				
				}				
			}
			
		});
		
	}
	*/
	/* removed for #396: CR20190417-1.1.7, 修改well type button顯示字串
	private void updateTypeButton(ToggleButton btn, boolean useLongName) {
		if (useLongName) {
			StringBinding sb = this.longNameMap.get(btn);
			if (null != sb) {
				btn.textProperty().bind(sb);
			}
		} else {
			String s = this.shortNameMap.get(btn);
			if (null != s) {
				btn.textProperty().unbind();
				btn.textProperty().set(s);

			}
		}
		
	}
	*/
	private void registerAction_typeButtons() {
		Observable.merge(
				JavaFxObservable.actionEventsOf(btnT1),
				JavaFxObservable.actionEventsOf(btnT2),
				JavaFxObservable.actionEventsOf(btnT3))
		.subscribe(ae->{
			JFXToggleNode node = (JFXToggleNode)ae.getSource();
    		if(!node.isSelected())
    			node.setSelected(true);
		});
		
		// count label on button
		JavaFxObservable.valuesOf(rootPane.boundsInParentProperty())
		.delay(1, TimeUnit.MILLISECONDS)  // let ui thread do something
		.observeOn(JavaFxScheduler.platform())
		.subscribe(b->{
			adjCountLabelPos(btnT1, countLabel1);
			adjCountLabelPos(btnT2, countLabel2);
			adjCountLabelPos(btnT3, countLabel3);
		});
	}

	private void adjCountLabelPos(JFXToggleNode btn, Label countLabel) {
		Bounds boundsRoot= rootPane.localToScene(rootPane.getBoundsInLocal());
		Bounds bounds = btn.localToScene(btn.getBoundsInLocal());
		
		double x = bounds.getMaxX() - boundsRoot.getMinX() - countLabel.getWidth()+5;
		double y = bounds.getMinY() - boundsRoot.getMinY() - 5;
		
		countLabel.setTranslateX(x);
		countLabel.setTranslateY(y);
	}
	/* removed for #396: CR20190417-1.1.6, 移除Direction Field
	private void toggleDirIcon(SVGIcon icon) {
		if (hIcon==icon) {
			hIcon.setIconIndex(DIR_SELECT);
			vIcon.setIconIndex(DIR_NO_SELECT);
		} else {
			hIcon.setIconIndex(DIR_NO_SELECT);
			vIcon.setIconIndex(DIR_SELECT);
		}
	}
	*/
	/* removed for #396: CR20190417-1.1.6, 移除Direction Field
	private void registerAction_dirButtons() {
		JavaFxObservable.actionEventsOf(btnDirH)
    	.doOnNext((ae)->{
    		if(!btnDirH.isSelected())
    			btnDirH.setSelected(true);
    		toggleDirIcon(hIcon);
    		dirGroupProcess();
		})
		.subscribe();	
		
    	JavaFxObservable.actionEventsOf(btnDirV)
    	.doOnNext((ae)->{
    		if(!btnDirV.isSelected())
    			btnDirV.setSelected(true);
    		toggleDirIcon(vIcon);
    		dirGroupProcess();
		})
		.subscribe();
	}
	*/
	/*
	private void registerAction_cbRepNum() {
    	JavaFxObservable.actionEventsOf(cbRepNum)
    	.doOnNext((ae)->{
    		int number_Re = cbRepNum.getValue();
    		plateUI.setSelectionRepeatNumber(number_Re);
		})
		.subscribe();
    }
	*/
	/* removed for #396: CR20190417-1.1.6, 移除Direction Field
	private void init_dirButtons() {
		
	  	hIcon = new SVGIcon(
	  			SVGIcons.getInstance().get(SVGIcons.FileSource.WELL_DIR_H),
	  			SVGIcons.getInstance().get(SVGIcons.FileSource.WELL_DIR_H_ENABLE)
	  			);	  	
    	btnDirH.setGraphic(hIcon);
    	
    	hIcon.setSize(32);
    	
    	vIcon = new SVGIcon(
    			SVGIcons.getInstance().get(SVGIcons.FileSource.WELL_DIR_V),
    			SVGIcons.getInstance().get(SVGIcons.FileSource.WELL_DIR_V_ENABLE)
    			);	
    	btnDirV.setGraphic(vIcon);
    	
    	vIcon.setSize(32);
    	
    	toggleDirIcon(hIcon);	
	}
	*/
	private void init_cbRepNum() {
    	for (int i=1; i<=REP_WELL_NUM_MAX; i++) {
    		this.cbRepNum.getItems().add(i);
    	}
	}
	/* removed for #396: CR20190417-1.1.6, 移除Direction Field
	private void dirGroupProcess() {
    	Toggle tmp = dirGroup.getSelectedToggle();
    	if(tmp==btnDirH) plateUI.setInsertDirection(InsertDirection.HorizontalFirst);
    	else plateUI.setInsertDirection(InsertDirection.VerticalFirst);	
    }
	*/
	
	public ComboBox<Integer> getCbRepNum() {
		return this.cbRepNum;
	}
	public ToggleButton getBtnDirV() {
		return this.btnDirV;
	}

	public ToggleButton getBtnDirH() {
		return this.btnDirH;
	}

	public ToggleButton getBtnT1() {
		return this.btnT1;
	}
	
	public ToggleButton getBtnT2() {
		return this.btnT2;
	}
	
	public ToggleButton getBtnT3() {
		return this.btnT3;		
	}
	
	public ToggleGroup getDirGroup() {
		return this.dirGroup;
	}

	public ToggleGroup getTypeGroup() {
		return this.typeGroup;
	}

	public Button getBtnRemove() {
		return this.btnRemove;
	}
	
	public Button getBtnReset() {
		return this.btnReset;
	}
	
	public void setBtnNum(int n) {
		if (n==1) {
			//btnT2.setVisible(false);
			//btnT3.setVisible(false);
			typePane.getChildren().remove(btnT2);
			typePane.getChildren().remove(btnT3);
			return;
		}
		if (n==2) {
			//btnT3.setVisible(false);
			typePane.getChildren().remove(btnT3);
			return;
		}
	}
	
	public Label getCountLable1() {
		return countLabel1;
	}
	
	public Label getCountLable2() {
		return countLabel2;
	}

	public Label getCountLable3() {
		return countLabel3;
	}
	
	public void setBtnText(ToggleButton btn, String shortName, StringBinding longName) {
		if ( btn!=btnT1 && btn!=btnT2 && btn!=btnT3) return;
		
		btn.textProperty().bind(longName);
		
		/*
		this.shortNameMap.put(btn, shortName);
		this.longNameMap.put(btn, longName);
		*/
		
    	//Label label = (Label)btn.getGraphic(); 
    	//label.setText(shortName);
		/*
		btn.setText(shortName);
    	Tooltip tooltip = new Tooltip();
    	tooltip.textProperty().bind(longName);
    	btn.setTooltip(tooltip);
    	*/	
			
	}
	
	public void setBtnCountText(ToggleButton btn, boolean visible, int num) {
		if ( btn!=btnT1 && btn!=btnT2 && btn!=btnT3) return;
		
		Label label = null;
		
		if (btn==btnT1) label = this.countLabel1;
		if (btn==btnT2) label = this.countLabel2;
		if (btn==btnT3) label = this.countLabel3;
		
		label.setVisible(visible);
		label.setText(String.valueOf(num));
			
	}
	
	//#396: CR20190417-1.1.10, 定性移除Replicate Field
	public void removeReplicateField() {
		barPane.getChildren().remove(tpReplicate);
	}
	
	public void setReplicatePaneVisible(boolean visible) {
		tpReplicate.setVisible(false);
	}
	public void setWellTypePaneVisible(boolean visible) {
		this.tpWellType.setVisible(visible);
	}
	
    public Pane getRootPane() {
    	return rootPane;
    }
    public static PlateToolBarController create() {
    	FXMLLoader loader = UICoordinator.getInstance().createFXMLoader(FXML_PATH);    	
        if (null != loader) {
        	try {
        		Pane pane = (Pane)loader.load();
        		PlateToolBarController controller = loader.<PlateToolBarController>getController();
        		return controller;    			
       		} catch (IOException e) {
       			logger.error(e.getMessage(), e);
   			}
       	}  
        return null;
		
	}
}
