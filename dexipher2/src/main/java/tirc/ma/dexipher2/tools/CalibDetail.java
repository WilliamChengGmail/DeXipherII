package tirc.ma.dexipher2.tools;

public class CalibDetail {
	
	public enum CalibState {
		NONE,
		PROCESSING,
		SUCCESS,
		FAIL,
		CANCEL
	}
	
	private CalibState a1CalibState = CalibState.NONE;
	private CalibState fluorCalibState = CalibState.NONE;	
	  
	private String calibSwVer;
	private String dexipherVer;
	  
	private int a1HomeX;
	private int a1HomeY;
	private int a1HomeZ;
	private int offsetX;
	private int offsetY;
	 
	private double[] currentValues;
	private double[] expectedValues;
	private double[] calibResults;
	private double[] cvResults;
	
	private String calibKitExpiredDate;
	
	private String errorMessage;
	  
	  public CalibDetail() {
		  
	  }

	public CalibState getA1CalibState() {
		return a1CalibState;
	}

	public void setA1CalibState(CalibState a1CalibState) {
		this.a1CalibState = a1CalibState;
	}

	public CalibState getFluorCalibState() {
		return fluorCalibState;
	}

	public void setFluorCalibState(CalibState fluorCalibState) {
		this.fluorCalibState = fluorCalibState;
	}

	public int getA1HomeX() {
		return a1HomeX;
	}

	public void setA1HomeX(int a1HomeX) {
		this.a1HomeX = a1HomeX;
	}

	public int getA1HomeY() {
		return a1HomeY;
	}

	public void setA1HomeY(int a1HomeY) {
		this.a1HomeY = a1HomeY;
	}

	public int getA1HomeZ() {
		return a1HomeZ;
	}

	public void setA1HomeZ(int a1HomeZ) {
		this.a1HomeZ = a1HomeZ;
	}

	public String getDexipherVer() {
		return dexipherVer;
	}

	public void setDexipherVer(String dexipherVer) {
		this.dexipherVer = dexipherVer;
	}

	public String getCalibSwVer() {
		return calibSwVer;
	}

	public void setCalibSwVer(String calibSwVer) {
		this.calibSwVer = calibSwVer;
	}

	public double[] getCurrentValues() {
		return currentValues;
	}

	public void setCurrentValues(double[] currentValues) {
		this.currentValues = currentValues;
	}

	public double[] getExpectedValues() {
		return expectedValues;
	}

	public void setExpectedValues(double[] expectedValues) {
		this.expectedValues = expectedValues;
	}

	public double[] getCalibResults() {
		return calibResults;
	}

	public void setCalibResults(double[] calibResults) {
		this.calibResults = calibResults;
	}

	public double[] getCvResults() {
		return cvResults;
	}

	public void setCvResults(double[] cvResults) {
		this.cvResults = cvResults;
	}

	public int getOffsetX() {
		return offsetX;
	}

	public void setOffsetX(int offsetX) {
		this.offsetX = offsetX;
	}

	public int getOffsetY() {
		return offsetY;
	}

	public void setOffsetY(int offsetY) {
		this.offsetY = offsetY;
	}

	public String getErrorMessage() {
		return errorMessage;
	}

	public void setErrorMessage(String errorMessage) {
		this.errorMessage = errorMessage;
	}

	public String getCalibKitExpiredDate() {
		return calibKitExpiredDate;
	}

	public void setCalibKitExpiredDate(String calibKitExpiredDate) {
		this.calibKitExpiredDate = calibKitExpiredDate;
	}
	
}
