package tirc.ma.plexbio.p1000.camera;

import java.util.HashMap;
import java.util.Map;

public class CommunicationData {
	
	private final static String ACK = "ACK";
	private final static String NAK = "NAK";
	public final static String RESPONSE = "RESPONSE";
	
	private String cmd;
	private String type;
	private int error_code;
	private String error_message;
	public Object extra = null;
	private Map<String, Object> data;
	
	public CommunicationData (){}
	
	public CommunicationData (String cmd){
		this.cmd = cmd;
	}
	
	public String getCmd() {
		return cmd;
	}
	public void setCmd(String cmd) {
		this.cmd = cmd;
	}
	public String getType() {
		return type;
	}
	public void setType(String type) {
		this.type = type;
	}
	public int getError_code() {
		return error_code;
	}
	public void setError_code(int error_code) {
		this.error_code = error_code;
	}
	
	public String getError_message() {
		return error_message;
	}

	public void setError_message(String message) {
		this.error_message = message;
	}

	public Map<String, Object> getData() {
		return data;
	}

	public void setData(Map<String, Object> data) {
		this.data = data;
	}
	
	public void setAttr(String key, Object data){
		if(this.data == null)
			this.data = new HashMap<String, Object>();
		this.data.put(key, data);
	}
	
	public Object getAttr(String key){
		if(this.data == null)
			return null;
		return this.data.get(key);
	}
	
	public static CommunicationData showUsage( String cmd, String str ){
		CommunicationData cd = new CommunicationData( cmd );
		cd.setType(ACK); // should change?
		cd.setError_code(0);
		cd.setError_message( str );
		return cd;
	}

	public static CommunicationData ok( String cmd ){
		CommunicationData cd = new CommunicationData( cmd );
		cd.setType(ACK);
		cd.setError_code(0);
		cd.setError_message("OK");
		return cd;
	}
	
	public static CommunicationData singleParamString( String cmd, String str){
		CommunicationData cd = new CommunicationData( cmd );
		cd.setType(RESPONSE); // should change?
		cd.setError_code(0);
		cd.setError_message(str);
		return cd;
	}
	
	public static CommunicationData unknowRequest( String cmd, int errcode ){
		CommunicationData cd = new CommunicationData( cmd );
		cd.setType(NAK);
		cd.setError_code(errcode);
		cd.setError_message("Unknown request!");
		return cd;
	}
	
	public static CommunicationData jsonParseException( String cmd, int errcode ){
		CommunicationData cd = new CommunicationData( cmd );
		cd.setType(NAK);
		cd.setError_code(errcode);
		cd.setError_message("JsonParseException!");
		return cd;
	}
	
	public static CommunicationData busy( String cmd, int errcode ){
		CommunicationData cd = new CommunicationData( cmd );
		cd.setType(NAK);
		cd.setError_code(errcode);
		cd.setError_message("BUSY");
		return cd;
	}
	
	public static CommunicationData buildError( String cmd, int errcode, String errmsg ){
		CommunicationData cd = new CommunicationData( cmd );
		cd.setType(NAK);
		cd.setError_code(errcode);
		cd.setError_message(errmsg);
		return cd;
	}
	
	public static CommunicationData rejectEmergency( String cmd, int errcode ){
		CommunicationData cd = new CommunicationData( cmd );
		cd.setType(NAK);
		cd.setError_code(errcode);
		cd.setError_message("REJECT_EMERGENCY");
		return cd;
	}
	
	public static CommunicationData keepalive(){
		CommunicationData cd = new CommunicationData( "KEEPALIVE" );
		cd.setType("NOTIFICATION");
		cd.setError_code(0);
		cd.setError_message("KEEPALIVE");
		return cd;
	}
	
	public static CommunicationData done( String cmd, int errcode){
		CommunicationData cd = new CommunicationData();
		cd.setError_code(errcode);
		cd.setCmd(cmd);
		cd.setType(RESPONSE);
		cd.setError_message("Done");
		return cd;
	}
}