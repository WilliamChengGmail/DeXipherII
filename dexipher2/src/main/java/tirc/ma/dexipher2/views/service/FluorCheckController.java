package tirc.ma.dexipher2.views.service;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import org.aspectj.util.FileUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.reactivex.Observable;
import io.reactivex.rxjavafx.observables.JavaFxObservable;
import io.reactivex.rxjavafx.schedulers.JavaFxScheduler;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import tirc.ma.dexipher2.tools.DialogUtil;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher_config.DeXipherSettings;
import tirc.ma.modules.reader.bmb.intf.RBMotorStepInfoResp.Type;
import tirc.ma.modules.reader.camera.intf.RCCameraSetFeatureReq.PixelFormat;
import tirc.ma.reader.CalibrationOperator;
import tirc.ma.reader.ImageUtil;
import tirc.ma.reader.Plate96Info;
import tirc.ma.reader.ReaderManager;
import tirc.ma.reader.ReaderManager.EnableState;
import tirc.ma.reader.ReaderManager.OpenState;

public class FluorCheckController {
	public static String FXML_PATH = "fxml/service/FluorCheck.fxml";
	
	private static final Logger logger = LoggerFactory.getLogger(FluorCheckController.class);
	
	@FXML
	private GridPane rootPane;

	@FXML
	private Pane photoPane;

	@FXML
	private Pane photoStackPane;

	
	@FXML
	private ImageView imgView;

	@FXML
	private Button executeBtn;

	@FXML
	private ComboBox<String> wellNumComboBox;

	@FXML
	private Button saveRawImgBtn;

	@FXML
	private Button saveJpgImgBtn;

	@FXML
	private Label mfiValue;
	
	@FXML
	private Label rawMfiValue;
	
	
    @FXML
    private TextField expTimeTextField;
    @FXML
    private TextField zposTextField;
	@FXML
    private TextField mfiFactorTextField;
	@FXML	
	private Button loadFileBtn;

	
	private int wellIdx = -1;
	private String rawImgPath = null;
	private String jpgImgPath = null;
	private ReaderManager reader = null;
	private int jpg_quality = 60;
	private String folder = "fluorcheck";
	private int mfi = -1;
	private int rawMfi = -1;
	private int exposureTime;
	private int zPosition;
	private double mfiFactory; 
	 

    @FXML
	private void initialize() {
    	
    	 reader = UICoordinator.getInstance().getReaderManager();
    	
    	init_wellNumComboBox(); 
    	registerAction_imgView();
    	registerAction_wellNumCombo();
    	
    	registerAction_executeBtn();    	
    	registerAction_saveRawImgBtn();
    	registerAction_saveJpgImgBtn();   
    	
    	registerAction_mfiFactorTextField();
    	registerAction_loadFileBtn();
    }

	private void registerAction_loadFileBtn() {
		JavaFxObservable.actionEventsOf(loadFileBtn)
		.doOnNext(ae->{
			this.mfi = -1;
			this.rawMfi = -1;
			this.jpgImgPath = null;
			this.rawImgPath = null;
			this.loadMfiFactor();
			refreshUI();
		})
		.map(ae->DialogUtil.openFileChooser("Select a raw tiff", "*.tiff", "tiff files(*.tiff)"))
		.filter(opt->opt.isPresent())
		.map(opt->opt.get().getAbsolutePath())
		.doOnNext(path->{
			calculateMfi(path, this.mfiFactory);
			refreshUI();
			this.imgView.setImage(tirc.ma.dexipher2.tools.ImageUtil.getImageFromTiff(path));
		})
		.doOnError(ex->{
	    	UICoordinator.getInstance().showNotificationBar("error message: " + ex.getMessage());
		})
		.retry()
		.subscribe();
	}

	private void registerAction_mfiFactorTextField() {
		JavaFxObservable.valuesOf(mfiFactorTextField.textProperty())
		.doOnNext(s->{
			try {
				double factor = Double.valueOf(mfiFactorTextField.getText().trim());
				if (rawMfi>=0) {
					mfi = CalibrationOperator.fixResult(rawMfi, factor);
					this.mfiValue.setText(String.valueOf(mfi));
				}
			} catch (Exception ex) {
				this.mfiValue.setText("--");
			}
		})
		.subscribe();
		
	}

	private void registerAction_saveJpgImgBtn() {
		
		JavaFxObservable.actionEventsOf(saveJpgImgBtn)
		.doOnError(e->{
			UICoordinator.getInstance().showNotificationBar("error message: " + e.getMessage());
		})
		.retry()
		.subscribe(ae->{
			String filename = Paths.get(this.jpgImgPath).getFileName().toString();
			Optional<File> opt = DialogUtil.showSaveFileDialog("Save Image", filename , "jpg", "JPEG Format(*.jpg;*.jpeg");
			if (opt.isPresent()) {
				File f = new File(jpgImgPath);
				FileUtil.copyFile(f, opt.get());
			}
		});
	}

	private void registerAction_saveRawImgBtn() {
		JavaFxObservable.actionEventsOf(saveRawImgBtn)
		.doOnError(e->{
			UICoordinator.getInstance().showNotificationBar("error message: " + e.getMessage());
		})
		.retry()
		.subscribe(ae->{
			String filename = Paths.get(this.rawImgPath).getFileName().toString();
			Optional<File> opt = DialogUtil.showSaveFileDialog("Save Image", filename , "tiff", "TIFF Format(*.tiff");
			if (opt.isPresent()) {
				File f = new File(rawImgPath);
				FileUtil.copyFile(f, opt.get());
			}
		});
	}

	private void registerAction_imgView() {
		
		
		photoStackPane.prefWidthProperty().bind(photoPane.widthProperty());
		photoStackPane.prefHeightProperty().bind(photoPane.heightProperty());
				
		Observable.merge(
				JavaFxObservable.valuesOf(photoPane.widthProperty()),
				JavaFxObservable.valuesOf(photoPane.heightProperty()))		
		.subscribe(n->{
			
			adjustImageViewSize();
			
		});
	}
	
	private void adjustImageViewSize() {
		imgView.setFitWidth(photoPane.getWidth()-20);
		imgView.setFitHeight(photoPane.getHeight()-20);		
	}

	private void registerAction_executeBtn() {
		UICoordinator.getInstance().rxGetReaderBusyStatus()
		.subscribe(d->this.refreshUI());
		
		JavaFxObservable.actionEventsOf(executeBtn)
		.doOnNext(n->this.loadFileBtn.setDisable(true))
		.flatMap(n->executeRx())
		.observeOn(JavaFxScheduler.platform())
		.doOnNext(n->this.loadFileBtn.setDisable(false))
		.doOnError(e->{
	    	UICoordinator.getInstance().showNotificationBar("error message: " + e.getMessage());
	    	logger.error("failed to excecute fluorcheck", e);
	    	this.loadFileBtn.setDisable(false);
		})
		.retry()
		.subscribe();
		
	}

	private void init_wellNumComboBox() {
		for (int i=0; i<96; i++) {
			wellNumComboBox.getItems().add(Plate96Info.Index2Name(i));
		}
	}
	
	private void registerAction_wellNumCombo() {
		
		Observable.merge(
				JavaFxObservable.valuesOf(wellNumComboBox.getEditor().textProperty()),
				JavaFxObservable.valuesOf(wellNumComboBox.valueProperty()))		
		.subscribe(value->{
			wellIdx = -1;
			
			try {
				wellIdx = Integer.valueOf(value);
			} catch (Exception e) {}
			
			if (wellIdx < 0) {
				try {
					wellIdx = Plate96Info.Name2Index(value);
				} catch (Exception e) {}
			}
			
			if (wellIdx < 0 || wellIdx >= 96) {
				wellIdx = -1;
			}
			
			refreshUI();
			
		});		
	}
	
	private void refreshUI() {
		boolean busy = UICoordinator.getInstance().isReaderBusy();
		
		if (!busy && wellIdx >= 0) {
			this.executeBtn.setDisable(false);
		} else {
			this.executeBtn.setDisable(true);
		}
		
		this.saveRawImgBtn.setDisable(null==this.rawImgPath);
		this.saveJpgImgBtn.setDisable(null==this.jpgImgPath);
		
		if (null==jpgImgPath) {
			this.imgView.setImage(null);
		} else {
			this.imgView.setImage(tirc.ma.dexipher2.tools.ImageUtil.getImage(jpgImgPath));
		}
		
		if (mfi < 0) {
			this.mfiValue.setText("--");			
		} else {			
			this.mfiValue.setText(String.valueOf(mfi));
		}

		if (rawMfi < 0) {
			this.rawMfiValue.setText("--");			
		} else {
			this.rawMfiValue.setText(String.valueOf(rawMfi));
		}

	}
	
	private Observable<String> renameRx(String path, int idx) {
				
		return Observable.just(1)
		.map(n->{
			File origFile = new File(path);

			Path fullPath =  Paths.get(path);
			Path parentPath = fullPath.getParent();		
			Path filePath = fullPath.getFileName();
			
			String destFileName = String.format("%s_%s", Plate96Info.Index2Name(idx), filePath.toString());		
			File destFile = new File(parentPath.toFile(), destFileName);
			int count = 0;
			while (!origFile.renameTo(destFile)) {
				Thread.sleep(100);
				count++;
				logger.debug("image not ready, retry({})", count);
			}
			this.rawImgPath = destFile.getAbsolutePath();
			return destFile.getAbsolutePath();	
		})
		.timeout(5, TimeUnit.SECONDS);
	}

	private void loadExposureTime() {
		int expTime =  DeXipherSettings.getInstance().getReader_fl2_exposure_time();
		if (this.expTimeTextField.getText().trim().isEmpty()) {
			this.expTimeTextField.setText(String.valueOf(expTime));
		} else {
			expTime = Integer.valueOf(this.expTimeTextField.getText());
		}			
		this.exposureTime = expTime;
	}
	
	private void loadMfiFactor() {
		double factor = CalibrationOperator.factorMFI;
		if (this.mfiFactorTextField.getText().trim().isEmpty()) {
			this.mfiFactorTextField.setText(String.valueOf(factor));
		} else {
			factor = Double.valueOf(this.mfiFactorTextField.getText());
		}
		this.mfiFactory = factor;
	}
	
	private void loadZPosition() {
		int zpos = (int)reader.a1HomeProeprty().get().getValue(Type.A1Home_Z);
		if (this.zposTextField.getText().trim().isEmpty()) {
			this.zposTextField.setText(String.valueOf(zpos));
		} else {
			zpos = Integer.valueOf(this.zposTextField.getText());
		}
		this.zPosition = zpos;
	}
	
	
	private Observable<?> executeRx() {
		return Observable.just(1)
		.observeOn(JavaFxScheduler.platform())
		.doOnNext(n->{
			loadExposureTime();
			loadZPosition();
			loadMfiFactor();
		})
		.flatMap(n->setConditionRx(EnableState.DISABLE, OpenState.CLOSE, 18000))
		.flatMap(n->reader.setCameraImagePath(getOutputFolder()))
		.observeOn(JavaFxScheduler.platform())
		.flatMap(n->reader.gotoWell(this.wellIdx, this.zPosition))
		.observeOn(JavaFxScheduler.platform())
		.flatMap(n->setConditionRx(EnableState.DISABLE, OpenState.OPEN, this.exposureTime))
		.flatMap(n->reader.takeCameraImage(PixelFormat.Mono12))
		.flatMap(path->renameRx(path, this.wellIdx))
		.observeOn(JavaFxScheduler.platform())
		.doOnNext(path->calculateMfi(path, this.mfiFactory))
		.doOnNext(this::convertImage)
		.doOnNext(n->refreshUI())
		.doOnSubscribe(d->{
			this.rawImgPath = null;
			this.jpgImgPath = null;
			mfi = -1;
			rawMfi = -1;
			UICoordinator.getInstance().readerOccupiedProperty().set(true);
		})
		.doFinally(()->{
			setConditionRx(EnableState.DISABLE,OpenState.CLOSE, 18000)
			.subscribe();
			UICoordinator.getInstance().readerOccupiedProperty().set(false);
		});		
	}
	

	private Observable<?> setConditionRx(EnableState blState, OpenState flState, int expTime) {
		return Observable.concat(
				reader.setCameraExposure(expTime),
				reader.setBL(blState),
				reader.setFLShutter(flState))
		.toList()
		.toObservable();
	}
	
	private void calculateMfi(String path, double factor) {
		this.rawMfi = CalibrationOperator.getImageMfi(path);
		this.mfi = CalibrationOperator.fixResult(rawMfi, factor);
	}
		
	private void convertImage(String path){		
		this.jpgImgPath = ImageUtil.tiff2Jpg(path, false, this.jpg_quality);				
	}
	
    private File getOutputFolder() {
    	String path = DeXipherSettings.getInstance().getReader_image_location();
		File file = new File(path, folder);
		return file;
    }
    
    public Pane getRootPane() {
    	return this.rootPane;
    }
		
	
}
