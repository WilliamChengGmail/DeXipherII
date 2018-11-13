package tirc.ma.dexipher2.views;

import java.util.ArrayList;
import java.util.List;
import javafx.scene.layout.Region;

public class IconResizeOption {
	public enum Method {
		SIZE,
		PATH
	}
	private Region target;
	private List<Integer> sizeOptions = new ArrayList<>();
	private List<String> pathOptions = new ArrayList<>();
	private Method method = Method.SIZE;

	public IconResizeOption (Region target, int smallSize, int mediumSize, int largeSize) {
		setMethod(Method.SIZE);
		this.setTarget(target);
		sizeOptions.add(smallSize);
		sizeOptions.add(mediumSize);
		sizeOptions.add(largeSize);
	}
	public IconResizeOption (Region target, String smallPath, String mediumPath, String largePath) {
		setMethod(Method.PATH);
		this.setTarget(target);
		pathOptions.add(smallPath);
		pathOptions.add(mediumPath);
		pathOptions.add(largePath);
	}
	public Method getMethod() {
		return method;
	}
	public void setMethod(Method method) {
		this.method = method;
	}
	public Region getTarget() {
		return target;
	}
	public void setTarget(Region target) {
		this.target = target;
	}	
	public List<Integer> getSizeOptions() {
		return sizeOptions;
	}
	public void setSizeOptions(List<Integer> sizeOptions) {
		this.sizeOptions = sizeOptions;
	}
	public List<String> getPathOptions() {
		return pathOptions;
	}
	public void setPathOptions(List<String> pathOptions) {
		this.pathOptions = pathOptions;
	}
}
