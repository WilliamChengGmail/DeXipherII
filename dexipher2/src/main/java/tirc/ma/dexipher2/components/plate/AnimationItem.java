package tirc.ma.dexipher2.components.plate;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class AnimationItem {
	int durationMillis;
	ImageView imgView;
	
	public AnimationItem(int durationMillis, Image img){
		this.durationMillis = durationMillis;
		this.imgView = new ImageView(img);
	}
}
