package tirc.lib.json;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import tirc.lib.err.ret.Result;

public abstract class BasicJsonConfig {
	
	protected int ver = 0;
	
	public int getVer() {
		return ver;
	}

	public void setVer(int ver) {
		this.ver = ver;
	}

	@JsonIgnore
	public String getWatchFileName() {
		return null;
	}
	
	@JsonIgnore
	public String getWatchFileFullPath() {
		return null;
	}
	
	@JsonIgnore
	public Result<? extends BasicJsonConfig> onFileChange() {
		return reload(getWatchFileFullPath());
	}
	
	@JsonIgnore
	public Result<? extends BasicJsonConfig> reload(String str){
		Result<? extends BasicJsonConfig> result = JsonFileManager.read(str, this.getClass());
		if(!result.isSuccess()) {
			System.out.println(result.getErrToString());
			return result;
		}
		copy(result.getData());
		return result;
	}
	
	@JsonIgnore
	public void copy(BasicJsonConfig config) {
		Class cls = this.getClass();
		
		while(cls != null) {
			Field[] fields = cls.getDeclaredFields();			
			// print field names paired with their values
			for (Field field : fields) {
				if(field.getName().compareTo("instance") == 0)
					continue;			
				try {
					if(!Modifier.isFinal(field.getModifiers())) {
						// requires access to private field:
						field.setAccessible(true);
						field.set(this, field.get(config));
					}
				} catch (Exception ex) {
					System.out.println(ex);
				}
			}
			
			if(cls == BasicJsonConfig.class)
				break;
			
			cls = cls.getSuperclass();
		}
	}

	@JsonIgnore
	public String toString() {
		try {
			ObjectMapper objectMapper = new ObjectMapper();
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
			objectMapper.writeValue(baos, this);
			return baos.toString();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return "";
	}
}
