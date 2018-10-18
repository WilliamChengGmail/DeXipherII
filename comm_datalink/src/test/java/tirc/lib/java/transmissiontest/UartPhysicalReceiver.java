package tirc.lib.java.transmissiontest;

import static org.junit.Assert.assertTrue;

import java.io.BufferedReader;
import java.io.InputStreamReader;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import tirc.lib.comm.physical.UartPhysical;

@RunWith(SpringRunner.class)
@SpringBootTest
public class UartPhysicalReceiver {

	private static Logger logger = LoggerFactory.getLogger(UartPhysicalReceiver.class) ;
	private boolean bExit = false;
	
	@Test
	public void uartPhysicalTest() {
		
		UartPhysical uartReceiver = new UartPhysical();
		uartReceiver.setCOM("COM5", 115200);
		uartReceiver.open();
		System.out.println("COM5 in");

		BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
		while(true){
			String s = null;
			try {
				s = br.readLine();
			} catch (Exception e){
				e.printStackTrace();
			}
			
			if("q".equals(s)){
				System.out.println("COM5 out");
				uartReceiver.close();
				break;
			}
		}
		
		assertTrue(true);
	}	
	
}
