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
import tirc.ma.dexipher2.views.analyze.KitMappingWarnDialog;
import tirc.ma.dexipher_model.EAnalyzerType;
import tirc.ma.dexipher_model.KitEnc;
import tirc.ma.dexipher_model.KitEncAnalysis;
import tirc.ma.dexipher_model.KitEncMappingSummary;

public class TestKitMappingWarnDialog extends Application {

	KitEncMappingSummary summary = new KitEncMappingSummary();
	
	void prepare() {
		List<KitEncAnalysis> kitMappingList = new ArrayList<>();
		
		KitEncAnalysis item  = new KitEncAnalysis();
		kitMappingList.add(item);
		
		Set<Integer> wells = new HashSet<>();
		wells.add(0);
		wells.add(12);
		wells.add(24);
		wells.add(36);
		
		Set<Integer> autoMappingWells = new HashSet<>();
		autoMappingWells.add(24);

		item.setWellIdxSet(wells);
		item.setAutoMappingWellIdxSet(autoMappingWells);
		
		item.setSampleCount(2);
		item.setPcCount(1);
		item.setNcCount(1);
		item.setComplete(true);
		
		KitEnc enc = new KitEnc();
		enc.setKitName("KitA");
		
		item.setKitEnc(enc);
		
		summary.setAnalysisList(kitMappingList);
		
	}
	
	
	@Override
	public void start(Stage primaryStage) throws Exception {
		KitMappingWarnDialog dialog = new KitMappingWarnDialog(true);
		prepare();
		dialog.init(EAnalyzerType.QUANTITATIVE_KIT,  summary.getAnalysisList(), new ArrayList<>(), new ArrayList<>());
		boolean ret = dialog.show();
		
		System.out.println("result:"+ret);
	}
	
	public static void main(String[] args) {
		launch(args);
	}

}
