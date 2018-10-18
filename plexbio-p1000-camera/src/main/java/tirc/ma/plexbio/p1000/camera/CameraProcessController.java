package tirc.ma.plexbio.p1000.camera;

import java.io.File;
import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CameraProcessController {
	
	private static Logger logger = LoggerFactory.getLogger(CameraProcessController.class) ;
	
	private String workingDir;
	private String exePath;
	private String imageName;
	
	private boolean b_camera_system_online = false;
	
	private boolean b_abort_init = false;
	
	public CameraProcessController() {
		
	}
	
	public void init(String workingDir, String exePath, String imageName) {
		this.workingDir = workingDir;
		this.exePath = exePath;
		this.imageName = imageName;
		new Thread() {
			public void run() {
				int i = 0;
				while(i<50 && !b_abort_init) {
					if(b_camera_system_online)
						break;
					try {
						Thread.sleep(100);
					} catch (InterruptedException e) {
						e.printStackTrace();
					}
					i++;
				}
				if(b_abort_init) {
					logger.trace("== abort init camera program! ==");
				}else {
					if(!b_camera_system_online) {
						open();
					}else {
						logger.trace("== camera already opened! ignore open procedure! ==");
					}
				}
			}
		}.start();
	}
	
	public void deinit() {
		b_abort_init = true;
	}
	
	public void setCameraSystemStatus(boolean b_online) {
		b_camera_system_online = b_online;
	}
	
	public void open() {
		try {
			logger.trace("== init camera exe ==");
			executeExe(workingDir, exePath);
			//executeExeWithCmd(workingDir, exePath); //cannot open file in c://program files//...
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	
	public void shutdown() {
		try {
			killProcessByName(imageName);
			logger.trace("== shutdown camera exe ==");
		} catch (IOException e) {
			e.printStackTrace();
		} //就算沒有window，用這個都可以關
	}
	
	public static Process executeExe(String workingFolder, String exeFile) throws IOException {
		ProcessBuilder pb = new ProcessBuilder(exeFile);
		pb.directory(new File(workingFolder));

		//pb.inheritIO();
		//pb.redirectErrorStream(true);
		return pb.start();
	}
	
	public static Process executeExeWithCmd(String workingDir, String exeFile) throws IOException {
		return Runtime.getRuntime().exec("cmd.exe /C start " + exeFile, null, new File(workingDir));
	}
	
	private static void killProcessByName(String name) throws IOException {
		Runtime.getRuntime().exec("taskkill /F /IM "+name+".exe");
	}
	
	private static void killProcessByPID(String pid) throws IOException {
		Runtime.getRuntime().exec("taskkill /F /PID "+pid);
	}
}
