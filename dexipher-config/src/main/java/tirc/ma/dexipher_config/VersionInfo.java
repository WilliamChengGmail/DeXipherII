package tirc.ma.dexipher_config;

import java.io.InputStream;
import java.util.Properties;
/**
 *	取得軟體版本相關資訊
 */
public class VersionInfo extends Properties{

	public enum Item {
		VERSION 		("git.build.version"),
		REVISION 		("git.commit.id.abbrev"),
		COMMIT_ID 		("git.commit.id"),
		BRANCH 			("git.branch"),

		BUILD_TIME 		("git.build.time"),
		BUILD_USER  	("git.build.user.name"),
		BUILD_MACHINE 	("git.build.host");
		
		private String key;
		private Item(String s) {
			key = s;
		}
		
		public String getKey() {
			return key;
		}
	}
	
	private static final long serialVersionUID = -3591701230885210970L;
	private static VersionInfo instance;
	
	public static VersionInfo getInstance() {
		if (null==instance) {
			instance = new VersionInfo();
			instance.load();
		}
		return instance;
	}
	
	private void load() {
		try {
			InputStream in = getClass().getClassLoader().getResourceAsStream("git.properties");			
			instance.load(in);
			in.close();
		} catch (Exception ex) {			
		}				
	}
	
	private String checkNullString(String s) {
		if (null==s) s="";
		return s;
	}
	
	public String getItem(Item item) {
		String s = getProperty(item.getKey());
		return checkNullString(s);
	}
	
	public String toString() {
		StringBuilder sb = new StringBuilder();
		sb.append("project build info:\n");
		Item[] items = Item.values();
		
		for (int i=0; i<items.length; i++) {
			sb.append(String.format("  %s: %s\n", items[i].name(), getItem(items[i]))); 
		}
		
		return sb.toString();
	}
	
}
