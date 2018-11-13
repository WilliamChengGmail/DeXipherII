package tirc.ma.dexipher2.views.analyze;

import java.awt.image.BufferedImage;
import java.awt.image.DataBufferByte;
import java.io.File;
import java.io.IOException;
import java.text.MessageFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import org.opencv.core.Mat;
import org.opencv.imgcodecs.Imgcodecs;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.reactivex.Observable;
import io.reactivex.disposables.Disposable;
import io.reactivex.rxjavafx.observables.JavaFxObservable;
import io.reactivex.rxjavafx.schedulers.JavaFxScheduler;
import javafx.embed.swing.SwingFXUtils;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TitledPane;
import javafx.scene.image.Image;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import tirc.ma.dexipher2.DeXipherUtil;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.components.PhotoGridPane;
import tirc.ma.dexipher2.tools.DialogUtil;
import tirc.ma.dexipher2.views.StatusBarHelper;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher2.views.StatusBarHelper.MessageLevel;
import tirc.ma.dexipher_config.DeXipherSettings;
import tirc.ma.modules.reader.bmb.intf.RBMotorStepInfoResp.Type;
import tirc.ma.modules.reader.bmb.intf.RBMotorStepInfoResp;
import tirc.ma.reader.FramePattern;
import tirc.ma.reader.ReaderManager;
import tirc.ma.reader.WellCenterDetInfo;

public class CalibA1HomeController{
	
	private static final Logger logger = LoggerFactory.getLogger(CalibA1HomeController.class);

	private static float UM_PER_STEP = 0.3125f; //um 

    @FXML
    private AnchorPane rootPane;    
        
    @FXML    
    private Button btnStartWellCenter;
    
    @FXML
    private TitledPane imageTitledPane;
    @FXML
    private StackPane photoPane;
    
    @FXML 
    private Label lbStatusTitle;
    @FXML
    private Label lbStatus;

    @FXML
    private TitledPane InfoTitledPane;
    
    @FXML
    private Label lbWellCenterXTitle;    
    @FXML
    private Label lbWellCenterX;

    @FXML
    private Label lbWellCenterYTitle;    
    @FXML
    private Label lbWellCenterY;

    @FXML
    private TitledPane resultTitledPane;

    @FXML
    private Label lbResultOffsetXTitle;
    @FXML
    private Label lbResultOffsetX;

    @FXML
    private Label lbResultOffsetYTitle;
    @FXML
    private Label lbResultOffsetY;

    @FXML
    private Label lbResultWellCenterXTitle;
    @FXML
    private Label lbResultWellCenterX;

    @FXML
    private Label lbResultWellCenterYTitle;
    @FXML
    private Label lbResultWellCenterY;

    
    private ReaderManager reader;
    
    private FramePattern pattern;
    
    private PhotoGridPane photoGrid;
        
	private int a1StepX = 0;
	private int a1StepY = 0;
	private int a1StepZ = 0;
	
	private int resultStepX = 0;
	private int resultStepY = 0;
	private int resultStepZ = 0;
	
	private int resultOffsetStepX = 0;
	private int resultOffsetStepY = 0;
	
    
    @FXML
	private void initialize() {
    	logger.debug("ServiceWellCenterController initialize");  
    	
    	reader = UICoordinator.getInstance().getReaderManager();

    	// initialize button state
    	btnStartWellCenter.setDisable(true);
    	clearResult();

    	setFramePattern(); 
    	
    	init_photoGrid();
    	    	
    	registerAction_photoPane();

    	registerAction_btnStartWellCenter();
    	
    	updateA1Info();
    	registerAction_a1HomeProeprty();
    }

	public AnchorPane getRootPane() {
		return rootPane;
	}

	public void clearResult() {
		
    	this.lbStatus.setText("");
    	this.lbStatus.setStyle(
    		"-fx-background-color: none; "+
    		"-fx-text-fill: BLACK;"
    	);
    	this.lbResultOffsetX.setText("");
    	this.lbResultOffsetY.setText("");
    	this.lbResultWellCenterX.setText("");
    	this.lbResultWellCenterY.setText("");
    	this.lbWellCenterX.setText("");
    	this.lbWellCenterY.setText("");
    	
	}

	private void resizePhotoGrid() {
		final double margin = 5;
		final double ratio = ((double)4/3) * ((double)pattern.getColNum()/pattern.getRowNum()); // width|height ratio
					
		double w = photoPane.widthProperty().doubleValue()-margin*2;
		double h = photoPane.heightProperty().doubleValue()-margin*2;
				
		if (w<=0||h<=0) return;
		
		double new_w = w;
		double new_h = h;
		
		if ( new_w/ratio > new_h) new_w = new_h*ratio;
		else new_h = new_w/ratio;
		
		//photoGrid.setGridLinesVisible(true);
		
		StackPane.setMargin(photoGrid, new Insets(
				(h-new_h)/2+margin,
				(w-new_w)/2+margin,
				(h-new_h)/2+margin,
				(w-new_w)/2+margin
				));		
	}
	
	private void registerAction_photoPane() {
		Observable.merge(
				JavaFxObservable.valuesOf(photoPane.widthProperty()),
				JavaFxObservable.valuesOf(photoPane.heightProperty()))
		.subscribe(v->resizePhotoGrid());
	}

    private void registerAction_a1HomeProeprty() {
    	
    	Disposable d = JavaFxObservable.valuesOf(reader.a1HomeProeprty())
    	.observeOn(JavaFxScheduler.platform())
    	.subscribe(calibParam->{
    		updateA1Info();
    	});
    }

	private void init_photoGrid() {
		
		if (null != photoGrid) photoPane.getChildren().remove(photoGrid);
		
		photoGrid = new PhotoGridPane();
		photoPane.getChildren().add(photoGrid);
		
		photoGrid.init(pattern.getRowNum(), pattern.getColNum());
		
	}



	private void setFramePattern() {
		pattern = reader.getFramePatternFactory().get("take35");
	}


    private boolean isRunStatusReady() {
    	// reader status
		if (UICoordinator.getInstance().isReaderBusy()) return false; 
		
    	return true;
    }
 
    private void updateA1Info() {
		RBMotorStepInfoResp a1Home = reader.a1HomeProeprty().get();		
		if (null != a1Home) {
			a1StepX = a1Home.getValue(Type.A1Home_X);
			a1StepY = a1Home.getValue(Type.A1Home_Y);
			a1StepZ = a1Home.getValue(Type.A1Home_Z);
			this.lbWellCenterX.setText(String.valueOf(a1StepX));
			this.lbWellCenterY.setText(String.valueOf(a1StepY));
		}
    }
    
    private void showA1ConfirmDialog() {
			float offsetX_um = UM_PER_STEP * resultOffsetStepX;
			float offsetY_um = UM_PER_STEP * resultOffsetStepY;
						
			String title   = I18N.get("dialog.title.confirm");			
			String content = I18N.get("dialog.content.a1_calib_done", 
					String.valueOf(resultOffsetStepX),
					String.valueOf(offsetX_um),
					String.valueOf(resultOffsetStepY),
					String.valueOf(offsetY_um)); 
			Optional<ButtonType> result = DialogUtil.showConfirmDialog(title, null, content);
			if (result.isPresent() && ButtonType.CANCEL!=result.get()) {
				logger.info("apply new a1 calib values({},{},{})", resultStepX, resultStepY, resultStepZ);
				// 當reader motor busy時，雖然寫入A1 home setting回報成功，但內容並沒有被更新(seems p100 firmware issue)
				// 為確保更新成功，使用timer檢查reader status，當reader idle時，才更新a1 home
				Observable.interval(1, TimeUnit.SECONDS)
					.filter(n->!UICoordinator.getInstance().isReaderBusy())
					.flatMap(n->reader.setA1Home(resultStepX, resultStepY, resultStepZ))
					.take(1)
					.subscribe();				
			} 			
    }
    
    private void updateWellCenterDetInfo(WellCenterDetInfo info) {
		switch(info.getState()) {
		case DET_INIT:
			logger.debug("*** INITIAL ***");
			lbStatus.setText("initialize");
			break;
			
		case PHOTO_CAPTURE:
			logger.debug("*** PHOTO CAPTURE ***");
			logger.debug("frame idx:{}", info.getFrameIdx());
			logger.debug("frame path:{}", info.getphotoPath());
			
			lbStatus.setText(String.format("capture frame(%d)",info.getFrameIdx()));
			
			if(info.getphotoSaveFlag()) {
				Image img = getImage(info.getphotoPath());
				photoGrid.setImage(info.getFrameIdx(),img);
			}
			
			break;
			
		case DET_RESULT:
			
			resultOffsetStepX = (int)info.getrealWellCenterX();
			resultOffsetStepY = (int)info.getrealWellCenterY();
			
			resultStepX = a1StepX + resultOffsetStepX;
			resultStepY = a1StepY + resultOffsetStepY;
			resultStepZ = a1StepZ;
			
			logger.debug("*** FINISH offset:({},{}) pos:({},{})***", 
					resultOffsetStepX,
					resultOffsetStepY,
					resultStepX,
					resultStepY);
			
			lbStatus.setText("SUCCESS");	
			/*
	    	lbStatus.setStyle(
	        		"-fx-background-color: GREEN; "+
	        		"-fx-text-fill: WHITE;"
	        	);
			*/
			lbResultOffsetX.setText(String.valueOf(resultOffsetStepX));
			lbResultOffsetY.setText(String.valueOf(resultOffsetStepY));
								
			lbResultWellCenterX.setText(String.valueOf(resultStepX));
			lbResultWellCenterY.setText(String.valueOf(resultStepY));
			
			showA1ConfirmDialog();
			
			break;
			
		case ERROR:
			lbStatus.setText("ERROR");
			/*
	    	lbStatus.setStyle(
	        		"-fx-background-color: RED; "+
	        		"-fx-text-fill: WHITE;"
	        	);
	        */
			break;	
		}
    }    
        
    public Observable<WellCenterDetInfo> calibrateA1Home() {

    	return Observable.just(1)
    	.observeOn(JavaFxScheduler.platform())
    	.doOnNext(n->clearResult())
    	.doOnNext(n->{
			String msg = I18N.get("status.msg.a1_calibrating");
			StatusBarHelper.updateMessage(MessageLevel.High, msg);
    	})
    	.doOnNext(n->init_photoGrid()) //rebuild photoGrid	
		.doOnNext(n->resizePhotoGrid())
		.doOnNext(n->updateA1Info())
    	.flatMap(n->{

    		// get image location
    		String wellCalibImgPath = getWellCalibImagePath(DeXipherSettings.getInstance().getReader_image_location());
    		logger.debug("calib image path: {}", wellCalibImgPath);
    			
    		reader.setWellCenterParams(
    				this.a1StepX,
    				this.a1StepY,
    				this.a1StepZ,
    				0,
    				wellCalibImgPath,
    				pattern,
    				null);
    		
    		return reader.detectWellCenter();		
    	})
    	.observeOn(JavaFxScheduler.platform())
		.doOnNext(this::updateWellCenterDetInfo)
		.doOnSubscribe(d->{
			logger.debug("a1 calib execute doSubscribe");	    	
			UICoordinator.getInstance().readerOccupiedProperty().set(true);
			UICoordinator.getInstance().scanningProperty().set(true);
			StatusBarHelper.setMessageLevel(MessageLevel.High); //調高訊息等級 

		})
		.doFinally(()->{
			logger.debug("a1 calib execute doFinally");
			UICoordinator.getInstance().readerOccupiedProperty().set(false);
			UICoordinator.getInstance().scanningProperty().set(false);
			StatusBarHelper.setMessageLevel(MessageLevel.Low); //還原訊息等級
		})    		
		.doOnError(e->{
			logger.error(e.getMessage(), e);
			lbStatus.setText("ERROR");
	    	lbStatus.setStyle(
	        		"-fx-background-color: RED; "+
	        		"-fx-text-fill: WHITE;"
	        	);
	    	DeXipherUtil.logAndShowErrorDialog(logger, "a1 calib failed", e);
		});				
    }
    
	private void registerAction_btnStartWellCenter() {

    	// update execute button status 
		UICoordinator.getInstance().rxGetReaderBusyStatus()
    	.observeOn(JavaFxScheduler.platform())
    	.subscribe(b->{
    		btnStartWellCenter.setDisable(!isRunStatusReady());
    	});
    	
    	// register button action
		JavaFxObservable.actionEventsOf(btnStartWellCenter)
		.flatMap(ae->calibrateA1Home())
		.retry()
		.subscribe();
	}
	
    private Image getImage(String path) {
		Image img = null;
    	try {
    		Mat mat = Imgcodecs.imread(path, Imgcodecs.CV_LOAD_IMAGE_UNCHANGED);
    		
    		// Create an empty image in matching format
    		//BufferedImage buffer = new BufferedImage((int)pattern.getWidth(), (int)pattern.getHeight(), BufferedImage.TYPE_BYTE_GRAY);
    		//使用圖片的寬高設定，確保一致性
    		BufferedImage buffer = new BufferedImage((int)mat.width(), (int)mat.height(), BufferedImage.TYPE_BYTE_GRAY);
    		
    		//logger.info("mat width:{}, height:{}, {}, {}", mat.width(), mat.height(), mat.rows(), mat.cols());
    		//logger.info("pattern: {}, {}", pattern.getWidth(), pattern.getHeight());

    		// Get the BufferedImage's backing array and copy the pixels directly into it
    		byte[] data = ((DataBufferByte) buffer.getRaster().getDataBuffer()).getData();
    		mat.get(0, 0, data);
    		
    		img = SwingFXUtils.toFXImage(buffer, null);
    		
    	} catch (Exception e) {

    		e.printStackTrace();
    	}

    	return img;
	}
    
    private String getWellCalibImagePath(String path) {
    	try {
		    Date date = new Date();
		    String pattern = "yyyyMMddHHmmss";	
		    SimpleDateFormat sdf = new SimpleDateFormat(pattern);
		    File file = new File(path, String.format("wellcalib_%s",sdf.format(date)));
		    return file.getCanonicalPath();
    	} catch (Exception ex) {
    		logger.error("calib path error({},{})", path, ex.toString());
    	}
    	return "";
    }
	
	
	public static CalibA1HomeController create() {
    	FXMLLoader loader = UICoordinator.getInstance().createFXMLoader("fxml/analyze/CalibA1Home.fxml");    	
        if (null != loader) {
        	try {
        		Pane pane = (Pane)loader.load();
        		CalibA1HomeController controller = loader.<CalibA1HomeController>getController();
        		return controller;    			
       		} catch (IOException e) {
       			logger.error(e.getMessage(), e);
   			}
       	}  
        return null;
		
	}
    
}
