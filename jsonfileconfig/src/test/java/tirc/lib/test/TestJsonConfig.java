package tirc.lib.test;

import tirc.lib.json.BasicJsonConfig;

public class TestJsonConfig extends BasicJsonConfig {

	public String name = "abc";
	
	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}
}
