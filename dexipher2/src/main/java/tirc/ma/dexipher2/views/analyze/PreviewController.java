package tirc.ma.dexipher2.views.analyze;

import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StopWatch;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.memoryshare.ImageListener;
import tirc.memoryshare.ImageMemoryReader;

public class PreviewController {
	
	private static final Logger logger = LoggerFactory.getLogger(PreviewController.class);
	
    @FXML
    private StackPane rootPane;

	@FXML 
	private Canvas preview_canvas;
    	    
	@FXML
	public void initialize() {
		
	}
	
	public void start() {
		ImageMemoryReader.getInstance().setImageListener(new ImageListener() {
			@Override
			public void onUpdate(Image image) {	
				//#566 - 掃描約10~14個well後，掃盤的動作就停止，最後camera斷線
				 Platform.runLater(()->{
					GraphicsContext g = preview_canvas.getGraphicsContext2D();
					g.drawImage(image, 0, 0, preview_canvas.getWidth(), preview_canvas.getHeight());
				 });
			}			
		});
	}
	public void stop() {
		ImageMemoryReader.getInstance().setImageListener(null);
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
