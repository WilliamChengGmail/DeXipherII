package tirc.ma.dexipher2.components.plate;

import java.io.IOException;
import java.text.MessageFormat;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.reactivex.Observable;
import io.reactivex.disposables.Disposable;
import io.reactivex.rxjavafx.schedulers.JavaFxScheduler;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.Pane;
import javafx.util.Duration;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.views.UICoordinator;

public class PlateScanProgressController {
	
	public static String FXML_PATH = "fxml/components/PlateScanProgress.fxml";
	
	private static final Logger logger = LoggerFactory.getLogger(PlateScanProgressController.class);
	
	public enum E_LABEL {
		TOP_1,
		TOP_2,
		BOTTOM_1,
		BOTTOM_2
	}
	
    @FXML
    private Label topText1;

    @FXML
    private Label topText2;

    @FXML
    private Label bottomText1;
    
    @FXML
    private Label bottomText2;

    @FXML
    private ProgressBar progressBar;

    private long startTime = 0;
    private int remainingTime = 0;
    private Disposable timer = null;
    
    private Timeline timeline = new Timeline();    

    private int totalWellNum = 0;
    
	@FXML
	private void initialize() {
		topText1.setText("");
		topText2.setText("");
		//#602 - 視窗多國語系修改
		bottomText1.textProperty().bind(new SimpleStringProperty(""));
		bottomText2.textProperty().bind(new SimpleStringProperty(""));
		
		progressBar.setProgress(0.0);				

	}
	
	public Label getLabel(E_LABEL e) {
		switch (e) {
		case BOTTOM_1:
			return this.bottomText1;
		case BOTTOM_2:
			return this.bottomText2;
		case TOP_1:
			return this.topText1;
		case TOP_2:
			return this.topText2;
		}
		return null;
	}
		
	public void clearAllText() {
		topText1.setText("");
		topText2.setText("");
		//#602 - 視窗多國語系修改
		bottomText1.textProperty().bind(new SimpleStringProperty(""));
		bottomText2.textProperty().bind(new SimpleStringProperty(""));		
	}
	
	public void initAssayText(int totalWellNum) {
		
		this.totalWellNum = totalWellNum;
		
		topText1.setText("");
		//topText1.setAlignment(Pos.CENTER_LEFT);
		topText2.setText(MessageFormat.format("0/{0}", totalWellNum));
		//topText2.setAlignment(Pos.CENTER_RIGHT);
		//#602 - 視窗多國語系修改
		//bottomText1.setText(I18N.get("progress.time_left","00:00:00"));
		bottomText1.textProperty().bind(I18N.createStringBinding("progress.time_left","00:00:00"));
		//bottomText1.setAlignment(Pos.CENTER_LEFT);
		//#602 - 視窗多國語系修改
		//bottomText2.setText(I18N.get("progress.time_elapsed","00:00:00"));
		bottomText2.textProperty().bind(I18N.createStringBinding("progress.time_elapsed","00:00:00"));
		//bottomText2.setAlignment(Pos.CENTER_RIGHT);
	}
	
	public void startTimer() {
		
		stopTimer();
		startTime = System.currentTimeMillis();
		
		timer = Observable.interval(1, TimeUnit.SECONDS)
		.observeOn(JavaFxScheduler.platform())
		.subscribe(t->{
			if (remainingTime>0) remainingTime--;
			updateTimeText();

		});
	}
	
	public void stopTimer() {
		if (null != timer) {
			timer.dispose();
			timer = null;		
		}
		timeline.stop();
	}
	
	public void setWellText(int cur, int total) {
		topText2.setText(MessageFormat.format("{0}/{1}",cur, totalWellNum));
	}
	
	public void setRemainingTimeText(String text) {
		remainingTime = -1;	
		//#602 - 視窗多國語系修改
		//bottomText1.setText(I18N.get("progress.time_left", text));
		bottomText1.textProperty().bind(I18N.createStringBinding("progress.time_left", text));
	}
	
	public void updateRemaingTime(int time) {
		this.remainingTime = time;
	}
	
	private void updateTimeText() {
		int hour = 0;
		int min = 0;
		int sec = 0;
		if (remainingTime>0) {
			hour = remainingTime/3600;
			min = remainingTime%3600/60;
			sec = remainingTime%60;
		}
		String sz = "";
		if (remainingTime>=0) {
			sz = String.format("%02d:%02d:%02d", hour, min, sec);	
			//#602 - 視窗多國語系修改
			//bottomText1.setText(I18N.get("progress.time_left", sz));
			bottomText1.textProperty().bind(I18N.createStringBinding("progress.time_left", sz));
		}
		
		long executeTime = (System.currentTimeMillis() - this.startTime) /1000;  //second
		hour = (int) (executeTime/3600);
		min = (int) (executeTime%3600/60);
		sec = (int) (executeTime%60);
		
		sz = String.format("%02d:%02d:%02d", hour, min, sec);
		//#602 - 視窗多國語系修改
		//bottomText2.setText(I18N.get("progress.time_elapsed", sz));
		bottomText2.textProperty().bind(I18N.createStringBinding("progress.time_elapsed", sz));
		
	}	
	
	public void setProgress(double value, boolean ani) {		
		this.timeline.stop();
		
		if (!ani) {
			this.progressBar.setProgress(value);
		} else {
			timeline.getKeyFrames().clear();
			timeline.getKeyFrames().add(new KeyFrame(Duration.millis(2000), new KeyValue(this.progressBar.progressProperty(), value)));
			timeline.playFromStart();
		}
	}

	private Pane rootPane;
    public Pane getRootPane() {
    	return rootPane;
    }
    public static PlateScanProgressController create() {
    	FXMLLoader loader = UICoordinator.getInstance().createFXMLoader(FXML_PATH);    	
        if (null != loader) {
        	try {
        		Pane pane = (Pane)loader.load();
        		PlateScanProgressController controller = loader.<PlateScanProgressController>getController();
        		controller.rootPane = pane;
        		return controller;    			
       		} catch (IOException e) {
       			logger.error(e.getMessage(), e);
   			}
       	}  
        return null;
		
	}
	
	
}
