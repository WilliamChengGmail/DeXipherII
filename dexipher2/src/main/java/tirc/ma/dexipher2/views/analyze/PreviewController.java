package tirc.ma.dexipher2.views.analyze;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.jfoenix.svg.SVGGlyph;

import io.reactivex.Observable;
import io.reactivex.disposables.Disposable;
import io.reactivex.rxjavafx.schedulers.JavaFxScheduler;
import io.reactivex.subjects.PublishSubject;
import io.reactivex.subjects.Subject;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import tirc.ma.dexipher2.SVGIcons;
import tirc.ma.dexipher2.views.UICoordinator;

public class PreviewController {
	
	private static final Logger logger = LoggerFactory.getLogger(PreviewController.class);
	
    @FXML
    private StackPane rootPane;

    @FXML
    private ImageView imgView;
    
	private Subject<String> imgSubject = PublishSubject.create();
	private Disposable disposable;
	    
	//private Image defaultImg;
	
	@FXML
	private void initialize() {	
		
        //InputStream svgFile = getClass().getResourceAsStream("/images/default_preview.svg");          
        //defaultImg = new Image(svgFile);	
        //imgView.setImage(defaultImg);
		
		subscribe();
	}
	
	private void subscribe() {
		disposable = imgSubject
		.flatMap(path->{
			return Observable.timer(300, TimeUnit.MILLISECONDS).map(n->path);				
		},1)
		.subscribeOn(JavaFxScheduler.platform())
		.doOnNext(path->{
			FileInputStream is = new FileInputStream(path);
			Image img = new Image(is);
			imgView.setImage(img);
		})
		.doOnError(e->{
			e.printStackTrace();
		})
		.retry()
		.subscribe();
	}
	
	public void destroy() {
		disposable.dispose();
		imgSubject.onComplete();		
	}
		
	public void addImage(String path) {
		imgSubject.onNext(path);
	}
	
	public void clear() {
		//imgView.setImage(defaultImg);
	}
	
	public Pane getRootPane() {
		return this.rootPane;
	}
	
	public static PreviewController create() {
    	FXMLLoader loader = UICoordinator.getInstance().createFXMLoader("fxml/analyze/Preview.fxml");
    	if (null != loader) {
    		try {
    			Pane pane = (Pane)loader.load();
    			PreviewController controller = loader.<PreviewController>getController();    		    			
    			return controller;
    		} catch (IOException e) {
				e.printStackTrace();
			}
    	}  
    	return null;
	}
    
}
