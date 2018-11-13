package tirc.ma.dexipher2.components.plate;

import javafx.scene.image.Image;

public class PlateUITypeInfo {
	public String text;
	public Image img;
	public int limit = PlateUITypeListManager.TYPE_NO_LIMIT;
	

	public PlateUITypeInfo(String text, Image img){
		this(text, img, PlateUITypeListManager.TYPE_NO_LIMIT);
	}	
	
	public PlateUITypeInfo(String text, Image img, int limit){
		this.text = text;
		this.img = img;
		this.limit = limit;
	}
}
