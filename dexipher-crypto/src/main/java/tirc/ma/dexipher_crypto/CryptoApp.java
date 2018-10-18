package tirc.ma.dexipher_crypto;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.net.URL;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

public class CryptoApp extends Application {
	
	private static String SW_VER = "v0.1";
	
	private Stage stage;
	
	@Override
	public void start(Stage primaryStage) {
		stage = primaryStage;
		
		Pane pane = setLayout();
		
        Scene scene = new Scene(pane);
        primaryStage.setScene(scene);
        
        primaryStage.setTitle("DeXipher2 Crypto Tool "+SW_VER);
        primaryStage.initStyle(StageStyle.UTILITY);
        primaryStage.setResizable(false);
        primaryStage.show();		
	}
	
	private Pane setLayout() {
	
		Pane pane = null;
		URL url = getClass().getClassLoader().getResource("MainLayout.fxml");
		
		System.out.println(url.getPath());
		
		try {
			FXMLLoader loader = new FXMLLoader(url);				
			pane = (Pane)loader.load();
			MainLayoutController controller = (MainLayoutController)loader.getController();
			controller.setStage(stage);
		} catch (IOException  e) {		
			e.printStackTrace();
		}
		
		return pane;
	}

	public static void main(String[] args) {
		launch(args);
	}
}
