package test;

import java.io.File;

import org.junit.Before;
import org.junit.Test;

public class TestProcessBuilder {
	
	@Before
	public void startPB(){
		try {
			ProcessBuilder pb = new ProcessBuilder("D:\\Google\\Release\\PMS1_camera\\TmpExecute\\PMS1_Camera\\runConsole.bat");
			pb.directory(new File("D:\\Google\\Release\\PMS1_camera\\TmpExecute\\PMS1_Camera"));
			pb.start();
			Thread.sleep(3000);
		} catch (Exception e){
			e.printStackTrace();
		}
		
	}
	
	@Test
	public void closeProgram(){
		try {
			String name = "PMS1_Camera_no_window";
			Runtime.getRuntime().exec("taskkill /F /IM "+name+".exe");
		} catch (Exception e){
			e.printStackTrace();
		}
	}
}
