package tirc.ma.dexipher2.components;

import java.util.ArrayList;
import java.util.List;

import javafx.scene.Group;
import javafx.scene.layout.StackPane;

public class SVGIcon extends StackPane {
  	
  	private List<Group> iconList = new ArrayList<>();
  	private Group iconWrapper;
  	
  	private double iconSize;
  	private int curIconIdx = 0;

  	public SVGIcon(Group ...icons) {
  		super();
  		
  		for (int i=0;i<icons.length;i++) {
  			iconList.add(icons[i]);
  		}
  		
  		iconWrapper = new Group(icons[0]);
  		this.getChildren().add(iconWrapper);
  		
  		iconSize = icons[0].getLayoutBounds().getHeight();
  	}

  	public void setSize(double size) {
		double scale = size/iconSize;
		
		for (Group icon: iconList) {
			icon.setScaleX(scale);
			icon.setScaleY(scale);
		}

  	}
  	
  	public void setIconIndex(int iconIdx) {
  		if (iconIdx == this.curIconIdx) return;
  		if (iconIdx >= iconList.size()) return;
  		
  		this.curIconIdx = iconIdx;
  		
		iconWrapper.getChildren().clear();
  		iconWrapper.getChildren().add(iconList.get(iconIdx));		
  	}
  	
}
