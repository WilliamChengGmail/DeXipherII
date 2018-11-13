package tirc.ma.dexipher2.views.info;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class ClientInfoTableItem {
	private StringProperty clientName = new SimpleStringProperty();
	private StringProperty instrumentSN = new SimpleStringProperty();
	private StringProperty user = new SimpleStringProperty();
	private StringProperty message = new SimpleStringProperty();
	
	private String clientId;
	private boolean used = false;
	
	public ClientInfoTableItem() {		
	}	
	public StringProperty clientNameProperty() {
		return clientName;
	}
	public StringProperty instrumentSNProperty() {
		return instrumentSN;
	}
	public StringProperty userProperty() {
		return user;
	}
	public StringProperty messageProperty() {
		return message;		
	}	
	public void setUsed(boolean used) {
		this.used = used;
	}
	public boolean isUsed() {
		return used;
	}
	public String getClientId() {
		return clientId;
	}
	public void setClientId(String clientId) {
		this.clientId = clientId;
	}
}
