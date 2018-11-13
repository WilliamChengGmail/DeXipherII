package tirc.ma.dexipher2.views.service;

import java.awt.image.BufferedImage;
import java.awt.image.DataBufferByte;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.opencv.core.Mat;
import org.opencv.imgcodecs.Imgcodecs;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.reactivex.Observable;
import io.reactivex.rxjavafx.observables.JavaFxObservable;
import io.reactivex.rxjavafx.schedulers.JavaFxScheduler;
import javafx.embed.swing.SwingFXUtils;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import tirc.ma.dexipher2.components.PhotoGridPane;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher_config.DeXipherSettings;
import tirc.ma.modules.reader.bmb.intf.RBMotorStepInfoResp;
import tirc.ma.modules.reader.bmb.intf.RBMotorStepInfoResp.Type;
import tirc.ma.reader.FramePattern;
import tirc.ma.reader.LocationInPlate;
import tirc.ma.reader.Plate96Info;
import tirc.ma.reader.ReaderManager;
import tirc.ma.reader.WellCenterDetInfo;


public class ServiceWellCenterController{

	public static String FXML_PATH = "fxml/service/ServiceWellCenterPane.fxml";
	
	private static final Logger logger = LoggerFactory.getLogger(ServiceWellCenterController.class);
	
	private static float UM_PER_STEP = 0.3125f; //um 
    
	@FXML
    private ComboBox<String> cbWellNum;

    @FXML
    private TextField tfWellCenterX;

    @FXML
    private TextField tfWellCenterY;

    @FXML
    private TextField tfWellCenterZ;
    
    @FXML
    private TextField tfResultWellCenterX;

    @FXML
    private TextField tfResultWellCenterY;
    
    @FXML    
    private Button btnStartWellCenter;
    
    @FXML
    private StackPane photoPane;
    
    @FXML
    private CheckBox chkEnablePlateCalib;

    @FXML
    private Button btnSetA1Home;

    @FXML
    private Button btnSetPlateCalib;

    @FXML
    private Label lbResultOffsetY;

    @FXML
    private Label lbResultOffsetX;

    @FXML
    private Label lbStatus;

    @FXML
    private Label lbResultWellCenterX;

    @FXML
    private Label lbResultWellCenterY;

    @FXML
    private Label lbResultWellCenterZ;    
    
    private ReaderManager reader;
    
    private FramePattern pattern;
    private Plate96Info plateInfo;
    
    private PhotoGridPane photoGrid;
        
	private int startStepX = 0;
	private int startStepY = 0;
	private int startStepZ = 0;
	
	private int resultStepX = 0;
	private int resultStepY = 0;
	private int resultStepZ = 0;
	
	private int resultOffsetStepX = 0;
	private int resultOffsetStepY = 0;
	
	private int wellIdx = 0;
    
    @FXML
	private void initialize() {
    	logger.debug("ServiceWellCenterController initialize");  
    	
    	reader = UICoordinator.getInstance().getReaderManager();
    	
        tfWellCenterX.setEditable(false);
        tfWellCenterY.setEditable(false);
        tfWellCenterZ.setEditable(false);
    	
    	// initialize button state
    	btnStartWellCenter.setDisable(true);
    	btnSetA1Home.setDisable(true);
    	btnSetPlateCalib.setDisable(true);
    	clearResult();

    	setFramePattern(); 
    	
    	init_wellNumCombo();    	
    	init_photoGrid();
    	    	
    	registerAction_wellNumCombo();
    	registerAction_photoPane();

    	registerAction_btnStartWellCenter();
    	registerAction_btnSetA1Home();
    	registerAction_btnSetPlateCalib();
    	
    }



	private void clearResult() {
		
    	this.lbStatus.setText("--");
    	this.lbStatus.setStyle(
    		"-fx-background-color: none; "+
    		"-fx-text-fill: BLACK;"
    	);
    	this.lbResultOffsetX.setText("--");
    	this.lbResultOffsetY.setText("--");
    	this.lbResultWellCenterX.setText("--");
    	this.lbResultWellCenterY.setText("--");
    	this.lbResultWellCenterZ.setText("--");
    	
	}

	private void registerAction_btnSetPlateCalib() {
		JavaFxObservable.actionEventsOf(btnSetPlateCalib)
		.subscribe(ae->{
			float x = UM_PER_STEP * resultOffsetStepX;
			float y = UM_PER_STEP * resultOffsetStepY;
			
			logger.debug("plate calib ({},{})", x, y);

			List<Double> calibData = Arrays.asList(new Double[]{(double)x,(double)y});
			DeXipherSettings.getInstance().setReader_plate_calib_data(calibData);
			DeXipherSettings.getInstance().save();
			
			// 更新至預設的plateinfo物件中
			reader.getPlateInfo().setCalibration(x, y);			
			
			UICoordinator.getInstance().showNotification("INFO", "success to set plate calibration.");
			
			logger.info("SET PLATE CALIB - COMPLETED, OFFSET X:{}(um), OFFSET Y:{}(um)", x, y);
			
		});
	}

	private void registerAction_btnSetA1Home() {
		JavaFxObservable.actionEventsOf(btnSetA1Home)
		.flatMap(ae->{			
			return reader.setA1Home(resultStepX, resultStepY, resultStepZ)
					.observeOn(JavaFxScheduler.platform())
					.onErrorResumeNext(e->{
						logger.debug("set a1 failed");
						UICoordinator.getInstance().showNotification("Set A1 Home", "failed to set A1 Home");						
						UICoordinator.getInstance().showNotificationBar("error message: "+e.getMessage());
						logger.error("SET A1 HOME - FAILED", e);
						return Observable.empty();
					})
					.doOnComplete(()->{
						logger.debug("set a1 success");
						UICoordinator.getInstance().showNotification("Set A1 Home", "success to set A1 Home");
						this.cbWellNum.setValue("");
						this.cbWellNum.setValue("A1");
						logger.info("SET A1 HOME - COMPLETED, ({},{},{})", resultStepX, resultStepY, resultStepZ);
						
					});
		})
		.subscribe();		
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



	private void init_photoGrid() {
		
		if (null != photoGrid) photoPane.getChildren().remove(photoGrid);
		
		photoGrid = new PhotoGridPane();
		photoPane.getChildren().add(photoGrid);
		
		photoGrid.init(pattern.getRowNum(), pattern.getColNum());
		
	}



	private void setFramePattern() {
		pattern = reader.getFramePatternFactory().get("take35");
	}



	private void init_wellNumCombo() {
		for (int i=0; i<96; i++) {
			cbWellNum.getItems().add(Plate96Info.Index2Name(i));
		}
	}
    
	private void registerAction_wellNumCombo() {
		
		JavaFxObservable.actionEventsOf(cbWellNum)
		.subscribe(ae->updateWellStepInfo());		

		JavaFxObservable.valuesOf(chkEnablePlateCalib.selectedProperty())
		.subscribe(b->updateWellStepInfo());

	}
	
	private void updateWellStepInfo() {
		String value = cbWellNum.getValue();
		
		int num = -1;
		
		try {
			num = Integer.valueOf(value);
		} catch (Exception e) {
		}
		
		if (num < 0) {
			try {
				num = Plate96Info.Name2Index(value);
			} catch (Exception e) {
				
			}
		}
		
		if (num >= 0 && num <96) {
			ReaderManager reader = UICoordinator.getInstance().getReaderManager();
			
			this.wellIdx = num;
			
			plateInfo = null;
			
			// set well calib. value (unit:um)
			if (!chkEnablePlateCalib.isSelected()) {
				// create a new plate96info w/o calib 
				plateInfo = new Plate96Info();
				plateInfo.setCalibration(0, 0);
			} else {
				// use default plate96info	
				plateInfo = reader.getPlateInfo();
				float[] calibData = plateInfo.getCalibration();
				logger.debug("plate calib ({},{})", calibData[0], calibData[1]);
				float[] wellCalibData = plateInfo.getCalibration(num);
				logger.debug("well({}) calib ({},{})", num, wellCalibData[0], wellCalibData[1]);
			}
			
			int a1_stepX = 0;
			int a1_stepY = 0;
			int a1_stepZ = 0;
			RBMotorStepInfoResp a1Home = reader.a1HomeProeprty().get();				
			if (null != a1Home) {
				a1_stepX = a1Home.getValue(Type.A1Home_X);
				a1_stepY = a1Home.getValue(Type.A1Home_Y);
				a1_stepZ = a1Home.getValue(Type.A1Home_Z);					
			}
			
			LocationInPlate location = plateInfo.getWell(num);
			int stepX = (int) (a1_stepX + location.getX()/UM_PER_STEP);
			int stepY = (int) (a1_stepY + location.getY()/UM_PER_STEP);
			int stepZ = a1_stepZ;
			
			tfWellCenterX.setText(String.valueOf(stepX));
			tfWellCenterY.setText(String.valueOf(stepY));
			tfWellCenterZ.setText(String.valueOf(stepZ));
											
			logger.debug("num is {}", num);
		} else {
			logger.debug("unknown input:{}", num);
			tfWellCenterX.setText("");
			tfWellCenterY.setText("");
			tfWellCenterZ.setText("");
		}	
	}

    private boolean isRunStatusReady() {
    	// reader status
		if (UICoordinator.getInstance().isReaderBusy()) return false; 
		
		// check initial position
		String sz_x = (null==tfWellCenterX.getText())?"":tfWellCenterX.getText();
    	if (sz_x.isEmpty()) return false;

		String sz_y = (null==tfWellCenterY.getText())?"":tfWellCenterY.getText();
    	if (sz_y.isEmpty()) return false;

		String sz_z = (null==tfWellCenterZ.getText())?"":tfWellCenterZ.getText();
    	if (sz_z.isEmpty()) return false;

    	return true;
    }
	
    private Observable<WellCenterDetInfo> executeWellCenterDet() {

    	init_photoGrid(); //rebuild photoGrid	
		resizePhotoGrid();
	
		startStepX = Integer.valueOf(tfWellCenterX.getText());
		startStepY = Integer.valueOf(tfWellCenterY.getText());
		startStepZ = Integer.valueOf(tfWellCenterZ.getText());
			
		int a1_stepX = 0;
		int a1_stepY = 0;
		int a1_stepZ = 0;
		RBMotorStepInfoResp a1Home = reader.a1HomeProeprty().get();				

		a1_stepX = a1Home.getValue(Type.A1Home_X);
		a1_stepY = a1Home.getValue(Type.A1Home_Y);
		a1_stepZ = a1Home.getValue(Type.A1Home_Z);					
			
		// get image location
		String wellCalibImgPath = getWellCalibImagePath(DeXipherSettings.getInstance().getReader_image_location());
		logger.debug("calib image path: {}", wellCalibImgPath);
			
		
		reader.setWellCenterParams(a1_stepX, a1_stepY, a1_stepZ, wellIdx, wellCalibImgPath, pattern, plateInfo);
		
		return reader.detectWellCenter()
				.observeOn(JavaFxScheduler.platform())
				.doOnSubscribe(d->{
					logger.debug("wellcenter execute doSubscribe");
			    	btnStartWellCenter.setDisable(true);
			    	btnSetA1Home.setDisable(true);
			    	btnSetPlateCalib.setDisable(true);
			    	clearResult();
					UICoordinator.getInstance().readerOccupiedProperty().set(true);
				})
				.doOnComplete(()->{
					if (0==this.wellIdx) { //只允許用在校正A1
						btnSetA1Home.setDisable(false);
					}
					if (95==this.wellIdx) {  //只允許用在孔盤校正
						btnSetPlateCalib.setDisable(false);
					}
				})
				.doFinally(()->{
					logger.debug("wellcenter execute doFinally");
					UICoordinator.getInstance().readerOccupiedProperty().set(false);
					btnStartWellCenter.setDisable(!isRunStatusReady());
				});
			
    }
    
	private void registerAction_btnStartWellCenter() {

    	// update execute button status 
    	Observable.merge(
    			UICoordinator.getInstance().rxGetReaderBusyStatus(),
    			JavaFxObservable.valuesOf(tfWellCenterX.textProperty()),
    			JavaFxObservable.valuesOf(tfWellCenterY.textProperty()),
    			JavaFxObservable.valuesOf(tfWellCenterZ.textProperty())
    	)
    	.observeOn(JavaFxScheduler.platform())
    	.subscribe(b->{
    		btnStartWellCenter.setDisable(!isRunStatusReady());
    	});
    	
    	// register button action
		JavaFxObservable.actionEventsOf(btnStartWellCenter)
		.flatMap(ae->executeWellCenterDet())
		.observeOn(JavaFxScheduler.platform())
		.doOnError(e->{
			e.printStackTrace();
			logger.error(e.getMessage(), e);
			lbStatus.setText("ERROR");
	    	lbStatus.setStyle(
	        		"-fx-background-color: RED; "+
	        		"-fx-text-fill: WHITE;"
	        	);
	    	UICoordinator.getInstance().showNotificationBar("error message: " + e.getMessage());
	    	logger.error("DO WELL CENTER CALIB - FALIED", e);
		})
		.retry()
		.delay(100, TimeUnit.MILLISECONDS)
		.observeOn(JavaFxScheduler.platform())
		.subscribe(info->{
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
					
					resultStepX = startStepX + resultOffsetStepX;
					resultStepY = startStepY + resultOffsetStepY;
					resultStepZ = startStepZ;
					
					logger.debug("*** FINISH offset:({},{}) pos:({},{})***", 
							resultOffsetStepX,
							resultOffsetStepY,
							resultStepX,
							resultStepY);
					
					lbStatus.setText("SUCCESS");	
			    	lbStatus.setStyle(
			        		"-fx-background-color: GREEN; "+
			        		"-fx-text-fill: WHITE;"
			        	);
					
					lbResultOffsetX.setText(String.valueOf(resultOffsetStepX));
					lbResultOffsetY.setText(String.valueOf(resultOffsetStepY));
										
					lbResultWellCenterX.setText(String.valueOf(resultStepX));
					lbResultWellCenterY.setText(String.valueOf(resultStepY));
					lbResultWellCenterZ.setText(String.valueOf(resultStepZ));
					
			    	logger.info("DO WELL CENTER CALIB - COMPLETED");

					break;
					
				case ERROR:
					lbStatus.setText("ERROR");
			    	lbStatus.setStyle(
			        		"-fx-background-color: RED; "+
			        		"-fx-text-fill: WHITE;"
			        	);
			    	
			    	logger.info("DO WELL CENTER CALIB - FAILED");

					break;	
				}
			
		});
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
  
    
    private Pane rootPane;
    public Pane getRootPane() {
    	return rootPane;
    }
    public static ServiceWellCenterController create() {
    	FXMLLoader loader = UICoordinator.getInstance().createFXMLoader(FXML_PATH);    	
        if (null != loader) {
        	try {
        		Pane pane = (Pane)loader.load();
        		ServiceWellCenterController controller = loader.<ServiceWellCenterController>getController();
        		controller.rootPane = pane;
        		return controller;    			
       		} catch (IOException e) {
       			logger.error(e.getMessage(), e);
   			}
       	}  
        return null;
		
	}
}
