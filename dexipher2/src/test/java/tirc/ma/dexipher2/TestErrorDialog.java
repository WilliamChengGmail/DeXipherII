package tirc.ma.dexipher2;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.Vector;

import javafx.application.Application;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;
import tirc.ma.dexipher2.tools.DialogUtil;
import tirc.ma.dexipher2.views.analyze.KitMappingWarnDialog;
import tirc.ma.dexipher_model.EAnalyzerType;
import tirc.ma.dexipher_model.KitEnc;
import tirc.ma.dexipher_model.KitEncAnalysis;
import tirc.ma.dexipher_model.KitEncMappingSummary;

public class TestErrorDialog extends Application {

	
	@Override
	public void start(Stage primaryStage) throws Exception {
		Exception excep = new Exception("errordfafas");
		DialogUtil.showErrorDialog("error", "header", "content", excep);
	}
	
	public static void main(String[] args) {
		launch(args);
	}

}
