package tirc.ma.dexipher2;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.prefs.Preferences;

public class DeXipherPrefs {
	private static Preferences prefs = Preferences.userNodeForPackage(DeXipherPrefs.class);
	
	private static String KEY_RECENT_FOLDER = "RECENT_FOLDER";
	private static String KEY_SERVER_LIST = "SERVER_LIST";
	
	private static String getRecentFolder() {
		return prefs.get(KEY_RECENT_FOLDER, "c:\\");
	}
	
	public static File getRecentFolderFile() {
		String path = getRecentFolder();
		File file = new File(path);
		if (!file.exists() || !file.isDirectory()) {
			file = new File("C:\\");
		}
		return file;
	}
	
	public static void setRecentFolder(String folder) {
		prefs.put(KEY_RECENT_FOLDER, folder);
	}
	
	public static void addServer(String server) {
		String str = prefs.get(KEY_SERVER_LIST, "");
		List<String> servers = new ArrayList<>(Arrays.asList(str.split(",")));
		if (servers.contains(server)) {
			servers.remove(server);
		}
		servers.add(0, server);		

		while (servers.size()>5) {
			servers.remove(servers.size()-1);
		}
		
		String result = String.join(",", servers);
		
		prefs.put(KEY_SERVER_LIST, result);
	}
	
	public static List<String> getServers() {
		String str = prefs.get(KEY_SERVER_LIST, "127.0.0.1");
		List<String> servers = Arrays.asList(str.split(","));
		
		return servers;
	}
	
	public static void main(String[] args) {
		prefs.remove(KEY_SERVER_LIST);
		/*
		addServer("192.168.158.178");
		addServer("192.168.158.176");
		addServer("127.0.0.1");
		addServer("192.168.158.173");
		addServer("192.168.158.174");
		addServer("192.168.158.175");
		addServer("nas");
		addServer("temp");
		
		List<String> servers = getServers();
		System.out.println(String.join(",", servers));
		
		addServer("127.0.0.1");
		servers = getServers();
		System.out.println(String.join(",", servers));
		*/		
	}
	
}
