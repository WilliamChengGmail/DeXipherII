package tirc.ma.service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import tirc.ma.service.model.PreLicense;

public class LogDB {
	
	private static Path logPath = Paths.get(System.getProperty("user.dir"), "log.db");

	private List<PreLicense> data = new ArrayList<>();
		
	public void load() throws IOException {
		if (logPath.toFile().exists()) {
		    byte[] bytes = Files.readAllBytes(logPath);
		    String sz = new String(bytes, StandardCharsets.UTF_8);
		    Gson gson = new Gson();
			data = gson.fromJson(sz, new TypeToken<List<PreLicense>>(){}.getType());		   
		} 
	}
	
	public void update(PreLicense item) throws IOException {
		
		data.add(item);
		Gson gson = new Gson();		
		String sz = gson.toJson(data);
		Files.write(logPath, sz.getBytes(), StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);	
	}
		
	public List<PreLicense> getData(){
		return this.data;
	}
	
	public static void main(String[] args) throws IOException{
		
		Gson gson = new Gson();		
		
		PreLicense item = new PreLicense();
		item.setCreator("Ryan");
		item.setCompany("TIRC");
		item.setDate(LocalDateTime.now());
		item.setNumber(5);
		item.setIndex(1);
		item.setUuid("2567895dafdbaad");
		item.setSwVersion("1.99.99.99");
		
		LogDB db = new LogDB();
		db.load();
		System.out.println("1 db load:" + gson.toJson(db.data));
		
		db.data.clear();
		System.out.println("2 clear db:" + gson.toJson(db.data));
		
		db.update(item);
		System.out.println("3 udate db:" + gson.toJson(db.data));

		db.data.clear();
		System.out.println("4 clear db:" + gson.toJson(db.data));

		db.load();
		System.out.println("5 db load:" + gson.toJson(db.data));

	}
}
