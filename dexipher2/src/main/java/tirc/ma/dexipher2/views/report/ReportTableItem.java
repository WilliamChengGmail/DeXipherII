package tirc.ma.dexipher2.views.report;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.apache.commons.math3.stat.descriptive.DescriptiveStatistics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import tirc.ma.dexipher2.tools.BeadConvUtil;
import tirc.ma.dexipher_model.AssaySample;
import tirc.ma.dexipher_model.AssayWell;
import tirc.ma.dexipher_model.Bead;
import tirc.ma.reader.CalibrationParameter;
import tirc.ma.reader.Plate96Info;

public class ReportTableItem {
	
	private static final Logger logger = LoggerFactory.getLogger(ReportTableItem.class);
	
	private StringProperty wellType;
	private StringProperty piCode;
	private StringProperty wellName;
	private StringProperty beadType;
	private StringProperty beadDesc;
	private StringProperty sampleDesc;
	private IntegerProperty beadCount;
	private IntegerProperty mfi;
	private IntegerProperty mfiSD;
	private DoubleProperty mfiCV;
	private StringProperty specimenID;
	private StringProperty cancerType;
	private StringProperty patientName;
	private ObjectProperty<LocalDate> patientDOB; //#551 - 所有時區統一美式顯示:”月/日/年,時間
	
	private String beadCode;
	private AssaySample sample;
	private AssayWell assayWell;
	private List<Bead> beads = null;	
	private List<ReportTableItem> childItems = new ArrayList<>();
		
	public void setSample(AssaySample sample) {
		this.sample = sample;
	}
	public AssaySample getSample() {
		return sample;
	}
	public void setAssayWell(AssayWell assayWell) {
		this.assayWell = assayWell;
	}
	public AssayWell getAssayWell() {
		return this.assayWell;
	}
	public void setBeads(List<Bead> beads) {
		this.beads = beads;
		this.beadCount.set(beads.size());
	}
	public List<Bead> getBeads() {

		return this.beads;
	}

	public void setBeadCode(String beadCode) {
		this.beadCode = beadCode;
	}
	public String getBeadCode() {
		return beadCode;
	}

	public List<ReportTableItem> getChildItems() {
		return childItems;
	}
	
	// used by a parent item only 
	public void addChildItem(AssayWell well, List<Bead> beads) {

		ReportTableItem item = new ReportTableItem();
		item.setSample(sample);
		item.setSampleDesc(sampleDesc.get());
		item.setWellType(wellType.get());
		item.setBeadCode(beadCode);
		item.setPiCode(piCode.get());
		item.setBeadDesc(beadDesc.get());
		item.setBeadType(beadType.get());
		item.setWellName(Plate96Info.Index2Name(well.getWellIdx()));
		item.setAssayWell(well);
		item.setBeads(beads);
		
		// #370： Report excel report中，在raw sheet中mfi值應該是各bead的原始值;在summary report sheet中，一重複只需顯示一筆資料
		item.setSpecimenID(specimenID.get());
		item.setCancerType(cancerType.get());
		item.setPatientName(patientName.get());
		//item.setPatientDOB(patientDOB.get());
		item.patientDOBProperty().set(patientDOB.get()); //#551 - 所有時區統一美式顯示:”月/日/年,時間
		
		childItems.add(item);
	}
	
	// used by a parent item only 
	public void calculate(/*FramePattern pattern, int distanceFilter,*/ CalibrationParameter calibParam) {
		
		String wellstr = "";
		
		// get the following info from child items.
		beads = new ArrayList<>();
		
		Collections.sort(childItems, 
			(item1, item2)->{
				int wellIdx1 = ((ReportTableItem)item1).getAssayWell().getWellIdx();
				int wellIdx2 = ((ReportTableItem)item2).getAssayWell().getWellIdx();
				if (wellIdx1 < wellIdx2) return -1;
				if (wellIdx1 > wellIdx2) return 1;
				return 0;
		});
		
		//double total_mfi = 0;
		
		// Get a DescriptiveStatistics instance using factory method  
		DescriptiveStatistics stats = new DescriptiveStatistics();  
		
		for (int i=0; i<childItems.size(); i++) {
			ReportTableItem childItem = childItems.get(i);
			
			AssayWell childWell = childItem.getAssayWell();
			int childWellIdx = childWell.getWellIdx();
			String childWellName = Plate96Info.Index2Name(childWellIdx);
			
			// combine well idx
			wellstr += childWellName;
			if (i+1!=childItems.size()) wellstr += ",";
			
			// all beads
			beads.addAll(childItem.getBeads());
			
			// calculate mfi
			double mfi = BeadConvUtil.getMedianMfiValue(childItem.getBeads()/*childFiltereBeads*/);
			// calibrate mfi
			double calib_mfi = calibParam.calibrate(mfi);
			
			// testing
			/*
			Bead b1 = childItem.getBeads().get(0);
			String piCode = UICoordinator.getInstance().getServerManager().bead2PiCode(b1.getBeadCode());
			if (piCode.equals("ZE_29")) {				
				childItem.getBeads().forEach(b->{
					logger.debug("***bead raw data:{}({}), F1:{}, F2:{}", piCode, b.getBeadCode(), b.getFl1(), b.getFl2() );
				});
				logger.debug("***well:{} bead:{} orig-mfi:{} calib-mfi:{}", childWellName, b1.getBeadCode(), mfi, calib_mfi);
			}
			if (0==childItem.getBeads().get(0).getBeadCode().compareTo("166")) {
				logger.debug("166::well:{} orig-mfi:{} calib-mfi:{}", childWellName, mfi, calib_mfi);
				for (Bead bead: childItem.getBeads()) {
					logger.debug("***{}", BeadUtil.getMfiValue(bead));
				}
			}
			logger.debug("well:{} bead:{} orig-mfi:{} calib-mfi:{}", childWellName, childItem.getBeads().get(0).getBeadCode(), mfi, calib_mfi);
			*/
			
			// update the calib mfi to the relative field in the child item
			childItem.setMfi((int)calib_mfi);
			
			stats.addValue(calib_mfi);
			//total_mfi += calib_mfi;
		}		
		wellName.set(wellstr);
		beadCount.set((int)Math.ceil(beads.size()/childItems.size()));
		double std = stats.getStandardDeviation();
		double mean = stats.getMean();
		double cv = Math.round(std / mean * 100);
		mfi.set((int)mean);
		mfiSD.set((int)std);
		mfiCV.set(cv);				
	}	
	
	public ReportTableItem() {
		wellType = new SimpleStringProperty("");
		piCode = new SimpleStringProperty("");
		wellName = new SimpleStringProperty("");
		beadType = new SimpleStringProperty("");
		beadDesc = new SimpleStringProperty("");
		sampleDesc = new SimpleStringProperty("");
		beadCount = new SimpleIntegerProperty();
		mfi = new SimpleIntegerProperty();
		mfiSD = new SimpleIntegerProperty();
		mfiCV = new SimpleDoubleProperty();
		specimenID = new SimpleStringProperty("");
		cancerType = new SimpleStringProperty("");
		patientName = new SimpleStringProperty("");
		patientDOB = new SimpleObjectProperty<>();
	}	
	
	public String getWellType() {
		return wellType.get();
	}
	public void setWellType(String welltype) {
		wellType.set(welltype);
	}
	public StringProperty wellTypeProperty() {
		return wellType;
	}
	
	public String getPiCode() {
		return piCode.get();
	}
	public void setPiCode(String number) {
		piCode.set(number);
	}
	public StringProperty piCodeProperty() {
		return piCode;
	}	
	public String getWellName() {
		return wellName.get();
	}
	public void setWellName(String well) {
		wellName.set(well);
	}
	public StringProperty wellNameProperty() {
		return wellName;
	}	
	public String getBeadType() {
		return beadType.get();
	}
	public void setBeadType(String type) {
		beadType.set(type);
	}
	public StringProperty beadTypeProperty() {
		return beadType;
	}	
	public String getBeadDesc() {
		return beadDesc.get();
	}
	public void setBeadDesc(String desc) {
		beadDesc.set(desc);
	}
	public StringProperty beadDescProperty() {
		return beadDesc;
	}
	
	public String getSampleDesc() {
		return sampleDesc.get();
	}
	public void setSampleDesc(String desc) {
		sampleDesc.set(desc);
	}
	public StringProperty SampleDescProperty() {
		return sampleDesc;
	}	
	public int getBeadCount() {
		return beadCount.get();
	}
	public IntegerProperty beadCountProperty() {
		return beadCount;
	}	
	public int getMfi() {
		return mfi.get();
	}
	public void setMfi(int value) {
		mfi.set(value);
	}
	public IntegerProperty mfiProperty() {
		return mfi;
	}	
	public int getMfiSD() {
		return mfiSD.get();
	}
	public void setMfiSD(int value) {
		mfiSD.set(value);
	}
	public IntegerProperty mfiSDProperty() {
		return mfiSD;
	}	
	public double getMfiCV() {
		return mfiCV.get();
	}
	public void setMfiCV(double value) {
		mfiCV.set(value);
	}
	public DoubleProperty mfiCVProperty() {
		return mfiCV;
	}
	public String getSpecimenID() {
		return specimenID.get();
	}
	public void setSpecimenID(String value) {
		specimenID.set(value);
	}
	public StringProperty SpecimenIDProperty() {
		return specimenID;
	}
	public String getCancerType() {
		return cancerType.get();
	}
	public void setCancerType(String value) {
		cancerType.set(value);
	}
	public StringProperty CancerTypeProperty() {
		return cancerType;
	}
	public String getPatientName() {
		return patientName.get();
	}
	public void setPatientName(String value) {
		patientName.set(value);
	}
	public StringProperty PatientNameProperty() {
		return patientName;
	}
	
	public LocalDate getPatientDOB() {
		return patientDOB.get();
	}
	public void setPatientDOB(LocalDate value) {
		patientDOB.set(value);
	}
	
	public ObjectProperty<LocalDate> patientDOBProperty() {
		return patientDOB;
	}
}
