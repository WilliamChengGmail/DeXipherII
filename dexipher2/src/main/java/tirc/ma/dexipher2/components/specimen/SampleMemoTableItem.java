package tirc.ma.dexipher2.components.specimen;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.apache.poi.util.ArrayUtil;

import com.graphhopper.jsprit.core.util.ArrayUtils;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import tirc.ma.reader.Plate96Info;

public class SampleMemoTableItem {
	
	private StringProperty name = new SimpleStringProperty("");
	private StringProperty wells = new SimpleStringProperty("");
	private StringProperty desc = new SimpleStringProperty("");
	private StringProperty patientname = new SimpleStringProperty("");
	private ObjectProperty<LocalDate> dayofbirth = new SimpleObjectProperty<>();
	private StringProperty cancertype = new SimpleStringProperty("");
	private StringProperty specimentype = new SimpleStringProperty("");
	//#360 -  dilution for RUO/MD quantitative
	private DoubleProperty dilution = new SimpleDoubleProperty(1.0); 
	
	private String prefix;
	private int sn;
	private List<Integer> wellIdxList = new ArrayList<>();
	
	private String sampleId;
	private String last_desc = "";
	private String last_patientname = "";
	private LocalDate last_dayofbirth;
	private String last_cancertype = "";
	private String last_specimentype = "";
	//#360 -  dilution for RUO/MD quantitative
	private double last_dilution = 1;
	
	public SampleMemoTableItem() {		
	}
	
	public StringProperty nameProperty() {
		return name;
	}

	public void setName(String prefix, int sn) {
		this.prefix = prefix;
		this.sn = sn;
		name.set(buildSampleName(prefix,sn));
	}
	
	public String getPrefix() {
		return prefix;
	}
	
	public int getSn() {
		return sn;
	}
		
	public StringProperty wellsProperty() {
		return wells;
	}

	public StringProperty descProperty() {
		return desc;
	}
	
	public StringProperty patientnameProperty() {
		return patientname;
	}
	
	public ObjectProperty<LocalDate> dayofbirthProperty() {
		return dayofbirth;
	}
	
	public StringProperty cancertypeProperty() {
		return cancertype;
	}
	
	public StringProperty specimenProperty() {
		return specimentype;
	}
	//#360 -  dilution for RUO/MD quantitative
	public DoubleProperty dilutionProperty() {
		return dilution;
	}
	
	public void addWell(int wellIdx) {
		if (wellIdxList.contains(wellIdx)) return;
		wellIdxList.add(wellIdx);
		wellIdxList.sort(null);
		updateWellsProperty();
	}
	
	public int removeWell(int wellIdx) {
		wellIdxList.remove(new Integer(wellIdx));
		updateWellsProperty();
		return wellIdxList.size();
	}
	
	private void updateWellsProperty() {
		List<String> names = new ArrayList<>();
		wellIdxList.forEach(idx->{
			String name = Plate96Info.Index2Name(idx);
			names.add(name);
		});
		wells.set(String.join(",", names));
	}
	
	public static String buildSampleName(String prefix, int sn) {
		return String.format("%s%d", prefix, sn);
	}

	
	public boolean isChanged() {
		return !desc.isEqualTo(last_desc).get() ||
			   !patientname.isEqualTo(last_patientname).get() ||
			   !dayofbirth.isEqualTo(last_dayofbirth).get() ||
			   !cancertype.isEqualTo(last_cancertype).get() ||
			   !specimentype.isEqualTo(last_specimentype).get()
			   //#360 -  dilution for RUO/MD quantitative
			   || (this.dilution.get() != this.last_dilution)
			   ;
	}
	public void commit() {
		last_desc = desc.get();
		last_patientname = patientname.get(); 
		last_dayofbirth = dayofbirth.get();
		last_cancertype = cancertype.get();
		last_specimentype = specimentype.get();		
		//#360 -  dilution for RUO/MD quantitative
		last_dilution = this.dilution.get();
	}
	
	public void restore() {
		desc.set(last_desc);
		patientname.set(last_patientname);
		dayofbirth.set(last_dayofbirth);
		cancertype.set(last_cancertype);
		specimentype.set(last_specimentype);
		//#360 -  dilution for RUO/MD quantitative
		this.dilution.set(last_dilution);
		
	}

	public String getSampleId() {
		return sampleId;
	}

	public void setSampleId(String sampleId) {
		this.sampleId = sampleId;
	}
	
	public String getPatientName() {
		return patientname.get();
	}
	public void setParientName(String name) {
		patientname.set(name);
	}
	/*
	public String getPatientDOB() {
		return dayofbirth.get();
	}
	public void setPatientDOB(String date) {
		dayofbirth.set(date);
	}
	*/
	
	public String getCancerType() {
		return cancertype.get();
	}
	public void setCancerType(String type) {
		cancertype.set(type);
	}
	
	public String getSpecimenID() {
		return specimentype.get();
	}
	public void setSpecimenID(String id) {
		specimentype.set(id);
	}
	
	//#360 -  dilution for RUO/MD quantitative
	public double getDilution() {
		return dilution.get();
	}
	public void setDilution(double dilution) {
		this.dilution.set(dilution);
	}
	
	public List<Integer> getWellIdxList() {
		return this.wellIdxList;
	}
}
