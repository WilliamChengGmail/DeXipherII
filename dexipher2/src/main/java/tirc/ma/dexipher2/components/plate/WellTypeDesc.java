package tirc.ma.dexipher2.components.plate;

import javafx.scene.image.Image;

public enum WellTypeDesc {
	
	GENERIC_WELL(0,"","images/generic-well.png"),
	SAMPLE_WELL(1,"U","images/sample-well.png"),
	STANDARD_WELL(2,"S","images/standard-well.png"),
	CONTROL_WELL(3,"C","images/control-well.png"),
	POSTIVE_CONTROL_WELL(4,"PC","images/control-well.png"),
	NEGATIVE_CONTROL_WELL(5,"NC","images/negative-well.png"),
	RAW_WELL(6,"R","images/generic-well.png"),
	CALIB_WELL(10,"","images/calib-well.png"),
	CALIB_SUCCESS(11,"", "images/calib-success.png"),
	CALIB_ERROR(12,"","images/calib-error.png"),
	CALIB_DARK(13,"","images/calib-dark.png"),
	EMPTY_WELL(20,"EW","images/empty-well.png"),
	SCANNED_WELL(21,"SW","images/scanned-well.png"),
	FAILED_WELL(22,"FW","images/failed-well.png");
	
	private int type;
	private String prefix;
	private String path;
	private Image image;
	
	private WellTypeDesc(int type, String prefix, String path) {
		this.type = type;
		this.prefix = prefix;
		this.path = path;
		//System.out.println("-->"+path);
		image = new Image(getClass().getClassLoader().getResource(path).toString());
	}
	
	public int type() {
		return type;
	}
	public String prefix() {
		return prefix;
	}
	public String path() {
		return path;
	}	
	public Image image() {
		return image;
	}
	public static WellTypeDesc findByType(int type) {
		for (WellTypeDesc w: values()) {
			if (type ==w.type) return w;
		}
		return null;
	}
	
	public static WellTypeDesc findByPrefix(String prefix) {
		for (WellTypeDesc w: values()) {
			if (w.prefix.equals(prefix)) return w;
		}
		return null;		
	}
}
