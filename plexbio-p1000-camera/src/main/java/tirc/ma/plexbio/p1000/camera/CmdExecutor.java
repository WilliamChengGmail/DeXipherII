package tirc.ma.plexbio.p1000.camera;

public abstract class CmdExecutor {
	
	public class Notification {
		public boolean stopWaiting = false;
	}
	
	public enum E_STATE { 
		READY, 
		BUSY, 
		ERROR
	}
	
	protected E_STATE state = E_STATE.READY;
	protected int executeErrorCode; 
	
	public E_STATE getState() {
		return state;
	}
	
	public void setState(E_STATE s) {
		state = s;
	}
	
	public int waitForReady(int nTimeout, CmdExecutor.Notification notification) {
		
		long startTime = System.currentTimeMillis();	
		while (E_STATE.READY!=state && E_STATE.ERROR!=state) {
			if ( System.currentTimeMillis() - startTime >= nTimeout) return -2;
			try {
				Thread.sleep(10);
				if ( null!=notification && true==notification.stopWaiting ) break;
			} catch (InterruptedException e) {				
				e.printStackTrace();
			}
		}
		return 0;
	}
	
	public void initExecution(int resetErrorCode){
		setState(E_STATE.BUSY);
		executeErrorCode = resetErrorCode;
	}
	
	public void setErrorCode(int errorCode){
		executeErrorCode = errorCode;
	}
	
	public int getErrorCode(){
		return executeErrorCode;
	}
	
	public void finishExecution(int errorCode){
		executeErrorCode = errorCode;
		setState(E_STATE.READY);
	}
}
