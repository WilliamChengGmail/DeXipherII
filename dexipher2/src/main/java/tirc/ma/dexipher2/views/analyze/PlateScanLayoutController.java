package tirc.ma.dexipher2.views.analyze;

import java.io.File;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.jfoenix.controls.JFXPopup;
import com.jfoenix.controls.JFXPopup.PopupHPosition;
import com.jfoenix.controls.JFXPopup.PopupVPosition;
import com.jfoenix.svg.SVGGlyph;

import io.reactivex.Observable;
import io.reactivex.rxjavafx.observables.JavaFxObservable;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundImage;
import javafx.scene.layout.BackgroundPosition;
import javafx.scene.layout.BackgroundRepeat;
import javafx.scene.layout.BackgroundSize;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.SVGIcons;
import tirc.ma.dexipher2.components.plate.PlateScanProgressController;
import tirc.ma.dexipher2.components.plate.PlateUI;
import tirc.ma.dexipher2.components.plate.PlateUITypeInfo;
import tirc.ma.dexipher2.components.plate.SelectionMode;
import tirc.ma.dexipher2.components.plate.WellTypeDesc;
import tirc.ma.dexipher2.views.IconResizeOption;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.reader.Plate96Info;

public class PlateScanLayoutController {
	
	private static final Logger logger = LoggerFactory.getLogger(PlateScanLayoutController.class);
	    
    @FXML
    private Pane plateContainerPane;
       
    @FXML 
    private AnchorPane infoContainerPane;
            
    @FXML
    private Pane progressContainerPane;
    
    @FXML
    private Pane legendPane;

    @FXML
    private Pane assayLegend;
        
    @FXML
    private Button previewBtn;
    
    @FXML
    private Label lbNoDisc; //#393: 多國語言修正
    
    @FXML
    private Label lbCompleted; //#393: 多國語言修正
    
    @FXML
    private Label lbSelected; //#393: 多國語言修正
    
    @FXML
    private Pane extraPane;
        
    //guide pane
    @FXML
    private Pane guidePane;
    @FXML
    private Button btnGuideClose;
    @FXML
    private Label lbGuide;
    
    private AnchorPane platePane;
    private PlateUI plateUI;
        
    private Pane progressPane; 
    private PlateScanProgressController progressController;
        
    private JFXPopup previewPopup = new JFXPopup();
    private PreviewController previewController;
            
    private Pane rootPane;

    public Pane getRootPane() {
    	return this.rootPane;
    }
    
    public PlateUI getPlateUI() {
    	return plateUI;
    }
    
    public PlateScanProgressController getProgressController() {
    	return progressController;
    }
    
    public PreviewController getPreviewController() {
    	return previewController;
    }
    public Button getPreviewBtn() {
    	return this.previewBtn;
    }
    public JFXPopup getPreviewPopup() {
    	return previewPopup;
    }
        
    public void addInfoPane(Pane infoPane) {
    	infoContainerPane.getChildren().add(infoPane);
		AnchorPane.setTopAnchor(infoPane, 0.0);
		AnchorPane.setRightAnchor(infoPane, 0.0);
		AnchorPane.setBottomAnchor(infoPane, 0.0);
		AnchorPane.setLeftAnchor(infoPane, 0.0);
    	
    }
    
	@FXML
	private void initialize() {
		logger.debug("PlateScanLayoutController initialize");		
		
		init_language();				
		init_progress();
		init_plate();    	
		init_guide();
				
		registerAction_plateLayout();		
		registerAction_guide();
		
		init_preview();
		registerAction_preview();
		
		
	}

	private void init_language() {
	    lbNoDisc.textProperty().bind(I18N.createStringBinding("plate.legend.no_disc"));  //#393: 多國語言修正
	    lbCompleted.textProperty().bind(I18N.createStringBinding("plate.legend.completed"));  //#393: 多國語言修正
	    lbSelected.textProperty().bind(I18N.createStringBinding("plate.legend.selected"));  //#393: 多國語言修正
	    lbGuide.textProperty().bind(I18N.createStringBinding("plate.guide"));  //#393: 多國語言修正
	    
	    //#605 - 隨多國語系變更更新"提示放置盤子圖檔"
	    JavaFxObservable.valuesOf(lbGuide.textProperty())
	    .doOnNext(v->{
	    	try {
		    	Pane pane = (Pane) guidePane.lookup( ".plate-guide-image" );
		    	if (null != pane) {
		    		String localStr = I18N.getLocale().toString();
		    		
		    		File f = new File(System.getProperty("user.dir"), "locale/guide_"+localStr+".png");
		    		logger.info("update guide image:{}",f.toURI().toString());
		    		if (f.exists()) {
		    			logger.info("guide image found");
		    			pane.setStyle("-fx-background-image: url('"+f.toURI().toString()+"')");
		    		} else {
		    			logger.info("guide image not found, use default");
			    		pane.setStyle("-fx-background-image: url(\"images/analyze/guide.png\")");		    			
		    		}
		    	} else {
		    		logger.error("failed to find pane with the guide image");
		    	}
	    	} catch (Exception ex) {
	    		logger.error("failed to update guide image.", ex);
	    	}
	    })
	    .subscribe();
	}

	private void init_guide() {
		
		btnGuideClose.setGraphic(SVGIcons.getInstance().get(SVGIcons.Type.Close));
		btnGuideClose.getStyleClass().add("close-button");
		
		this.guidePane.setVisible(false);

	}

	private void registerAction_guide() {
		JavaFxObservable.actionEventsOf(btnGuideClose)
		.subscribe(ae->{
			this.guidePane.setVisible(false);
		});
	}
	
	private void init_progress() {
		
		progressController = PlateScanProgressController.create();
		progressPane = progressController.getRootPane();

		progressContainerPane.getChildren().add(progressPane);

	}	
	
	private void init_plate() {
    	
    	plateUI = new PlateUI();
    	plateUI.setSelectionMode(SelectionMode.Multi);
    	 
    	Image wellBgImg = WellTypeDesc.EMPTY_WELL.image();
    	for(int i = 0;i<PlateUI.plateTotal;i++){
    		plateUI.setBackgroundIcon(i, wellBgImg, Plate96Info.Index2Name(i), true);
    	}		
    	
    	//setup front info
    	WellTypeDesc[] wellTypeList = { 
    			WellTypeDesc.GENERIC_WELL,
    			WellTypeDesc.SAMPLE_WELL,
    			WellTypeDesc.STANDARD_WELL,
    			WellTypeDesc.CONTROL_WELL,
    			WellTypeDesc.POSTIVE_CONTROL_WELL,
    			WellTypeDesc.NEGATIVE_CONTROL_WELL,
    			WellTypeDesc.RAW_WELL,
    	};
    	for (int i=0; i<wellTypeList.length; i++) {
    		WellTypeDesc w = wellTypeList[i];
    		plateUI.setTypeInfo(w.type(), new PlateUITypeInfo(w.prefix(), w.image()));
    	}
    	    	
    	platePane = plateUI.initUI();
    	
    	//setup animation
    	for (int i=0; i<=17; i++) {
    		String path = String.format("images/scan_ani/frame_%02d.png", i);
    		System.out.println(path);
    		Image img =  new Image(getClass().getClassLoader().getResource(path).toString());    		
    		plateUI.setupAnimation( i*100, img);
    	}
    	plateUI.buildAnimation();    	
    	
    	platePane.getStyleClass().add("plate");
    	
		plateContainerPane.getChildren().add(platePane);
    }	

	
	private void init_preview() {
		
		SVGGlyph icon = SVGIcons.getInstance().get(SVGIcons.Type.Preview);
		icon.setSize(16);
		previewBtn.setGraphic(icon);
		
		IconResizeOption option = new IconResizeOption(icon,16,18,20);
		UICoordinator.getInstance().getIconResizeOptions().add(option);
				
		//previewBtn.setDisable(true);
		
		previewController = PreviewController.create();		
		previewPopup.setPopupContent(previewController.getRootPane());
		
		previewPopup.getStyleClass().add("preview-popup");
		
	}

	private void registerAction_preview() {
		JavaFxObservable.actionEventsOf(previewBtn)		
		.subscribe(ae->{
			previewPopup.show(previewBtn, PopupVPosition.TOP, PopupHPosition.RIGHT,
					-previewBtn.getWidth()/2, previewBtn.getHeight()/2 );
		});		
		
		//#566 - 掃描約10~14個well後，掃盤的動作就停止，最後camera斷線
		JavaFxObservable.valuesOf(previewPopup.showingProperty())		
		.subscribe(isShowing->{
			if (isShowing) {
				this.previewController.start();
			} else {
				this.previewController.stop();
			}
		});
	}	

	private void registerAction_plateLayout() {		
		Observable.merge(
				JavaFxObservable.valuesOf(plateContainerPane.widthProperty()),
    			JavaFxObservable.valuesOf(plateContainerPane.heightProperty()))
		.subscribe(v->{
			calculatePlateSize();
		});
	}

	private void calculatePlateSize() {
    	double plateWidth = plateContainerPane.getWidth();
    	double plateHeight = plateContainerPane.getWidth() / (1.44);
    	
    	if (plateHeight > plateContainerPane.getHeight()) {
    		plateWidth = plateContainerPane.getHeight() * 1.44;
    	}
    	
    	platePane.setMaxSize(plateWidth, plateHeight);
    	
    	//System.out.println("plate widith:"+plateWidth+", height:"+plateHeight);		
    	
    	double ty = (plateContainerPane.getHeight()-plateHeight)/2;
    	if (ty < 0) ty = 0;
    	legendPane.setTranslateY(ty);
    	legendPane.setMaxWidth(plateWidth);
    	    	
    	this.progressPane.setMaxWidth(plateWidth);    	    	
	}
	
    public void setPlateGuide(boolean visible) {
		this.guidePane.setVisible(visible);
    }
    
    public Pane getAssayLegendPane() {
    	return this.assayLegend;
    }
    
    public Pane getExtraPane() {
    	return this.extraPane;
    }
		
    public static PlateScanLayoutController create() {    	
    	FXMLLoader loader = UICoordinator.getInstance().createFXMLoader("fxml/analyze/PlateScanLayout.fxml");    	
        if (null != loader) {
        	try {
        		Pane pane = (Pane)loader.load();
        		PlateScanLayoutController controller = loader.<PlateScanLayoutController>getController();
        		controller.rootPane = pane;
        		return controller;    			
       		} catch (IOException e) {
       			logger.error(e.getMessage(), e);
   			}
       	}  
        return null;
    }
 
}
