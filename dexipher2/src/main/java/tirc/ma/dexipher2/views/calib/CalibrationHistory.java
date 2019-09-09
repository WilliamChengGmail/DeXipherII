package tirc.ma.dexipher2.views.calib;

import java.time.LocalDateTime;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.tools.CalibDetail;
import tirc.ma.dexipher2.tools.CalibDetail.CalibState;

public class CalibrationHistory {

	private static String UNUSED_FIELD = "-";
	
	//private BooleanProperty Selected;
	private ObjectProperty<LocalDateTime>  time = new SimpleObjectProperty<>();
	private StringProperty 	KitName = new SimpleStringProperty(UNUSED_FIELD);
	private StringProperty 	LotNumber = new SimpleStringProperty(UNUSED_FIELD);
	//private FloatProperty 	Factor;
	//private IntegerProperty 	Blank;
	
	private StringProperty 	Factor = new SimpleStringProperty(UNUSED_FIELD);
	private StringProperty 	Blank = new SimpleStringProperty(UNUSED_FIELD);
	
	private StringProperty fluorCalibResult = new SimpleStringProperty(UNUSED_FIELD);
	private StringProperty wellCalibResult = new SimpleStringProperty(UNUSED_FIELD);
	private StringProperty wellCalibX = new SimpleStringProperty(UNUSED_FIELD);
	private StringProperty wellCalibY = new SimpleStringProperty(UNUSED_FIELD);
	private StringProperty wellCalibZ = new SimpleStringProperty(UNUSED_FIELD);
	
	
	public CalibrationHistory() {
	}
	
	public CalibrationHistory(LocalDateTime calibraTime, String Kit_Name, String LotNo, float CalibraFactor, int CalibraBlank) {
		time.set(calibraTime);
				
		if (null!=Kit_Name && !Kit_Name.isEmpty()) {
			KitName.set(Kit_Name);
		}
	
		if (null!=LotNo && !LotNo.isEmpty()) {
			LotNumber.set(LotNo);			
		}
		
		if (0!=CalibraFactor || 0!=CalibraBlank) {  
			Factor.set(String.valueOf(CalibraFactor));
			Blank.set(String.valueOf(CalibraBlank));
		}
	}
	
	public CalibrationHistory(LocalDateTime calibraTime, String Kit_Name, String LotNo, float CalibraFactor, int CalibraBlank, CalibDetail detail) {
		this(calibraTime, Kit_Name, LotNo,CalibraFactor, CalibraBlank);
		
		if (null==detail) return ;
		
		if (CalibState.NONE != detail.getFluorCalibState()) {
			if (CalibState.SUCCESS==detail.getFluorCalibState()) {
				fluorCalibResult.set(I18N.get("common.pass"));
			} else {
				fluorCalibResult.set(I18N.get("common.fail"));
			}
		}
		
		if (CalibState.NONE != detail.getA1CalibState()) {
			if (CalibState.SUCCESS==detail.getA1CalibState()) {
				wellCalibResult.set(I18N.get("common.pass"));
			} else {
				wellCalibResult.set(I18N.get("common.fail"));
			}
			
			if (detail.getA1HomeX()>0) wellCalibX.set(String.valueOf(detail.getA1HomeX()));
			if (detail.getA1HomeY()>0) wellCalibY.set(String.valueOf(detail.getA1HomeY()));
			if (detail.getA1HomeZ()>0) wellCalibZ.set(String.valueOf(detail.getA1HomeZ()));
		}
		
	}
		
	public LocalDateTime getTime() {
		return time.get();
	}
	public void setTime(LocalDateTime localDateTime) {
		time.set(localDateTime);
	}
	public ObjectProperty<LocalDateTime> timeProperty() {
		return time;
	}
	
	public String getKitName() {
		return KitName.get();
	}
	public void setKitName(String name) {
		KitName.set(name);
	}
	public StringProperty KitNameProperty() {
		return KitName;
	}
	
	public String getLotNumber() {
		return LotNumber.get();
	}
	public void setLotNumber(String number) {
		LotNumber.set(number);
	}
	public StringProperty LotNumberProperty() {
		return LotNumber;
	}
	
	public String getFactor() {
		return Factor.get();
	}
	public void setFactor(String factor) {
		Factor.set(factor);
	}
	public StringProperty FactorProperty() {
		return Factor;
	}
	
	public String getBlank() {
		return Blank.get();
	}
	public void setBlank(String blank) {
		Blank.set(blank);
	}
	public StringProperty BlankProperty() {
		return Blank;
	}
	
	public StringProperty fluorCalibResultProperty() {
		return this.fluorCalibResult;
	}
	public StringProperty wellCalibResultProperty() {
		return this.wellCalibResult;
	}
	public StringProperty wellCalibXProperty() {
		return this.wellCalibX;
	}
	public StringProperty wellCalibYProperty() { 
		return this.wellCalibY;
	}
	public StringProperty wellCalibZProperty() {
		return this.wellCalibZ;
	}
}
