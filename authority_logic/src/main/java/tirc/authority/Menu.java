package tirc.authority;

public class Menu {

	private String programGroup ;
	private String program ;
	private String privilege ;
	private boolean enabled = false ;
	public String getProgramGroup() {
		return programGroup;
	}
	public void setProgramGroup(String mainMenu) {
		this.programGroup = mainMenu;
	}
	public String getProgram() {
		return program;
	}
	public void setProgram(String subMenu) {
		this.program = subMenu;
	}
	public String getPrivilege() {
		return privilege;
	}
	public void setPrivilege(String privilegeName) {
		this.privilege = privilegeName;
	}
	public boolean isEnabled() {
		return enabled;
	}
	public void setEnabled(boolean enabled) {
		this.enabled = enabled;
	}
	public String toString() {
		return programGroup + "." + program + "#" + privilege + "=>" + enabled ;
	}
}
