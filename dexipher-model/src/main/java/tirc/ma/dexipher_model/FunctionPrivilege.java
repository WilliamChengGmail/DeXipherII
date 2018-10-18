package tirc.ma.dexipher_model;

import tirc.tool.rdbasst.ValueObject;

public class FunctionPrivilege extends ValueObject {
	private EPrivilege mainMenu ;
	private EPrivilege subMenu ;
	private EPrivilege function ;
	private boolean enabled ;

	public EPrivilege getMainMenu() {
		return mainMenu;
	}
	public void setMainMenu(EPrivilege mainMenu) {
		this.mainMenu = mainMenu;
	}
	public EPrivilege getSubMenu() {
		return subMenu;
	}
	public void setSubMenu(EPrivilege subMenu) {
		this.subMenu = subMenu;
	}
	public EPrivilege getFunction() {
		return function;
	}
	public void setFunction(EPrivilege function) {
		this.function = function;
	}
	public boolean isEnabled() {
		return enabled;
	}
	public void setEnabled(boolean enabled) {
		this.enabled = enabled;
	}

}
