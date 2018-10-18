package tirc.lib.java.transmissiontest;

import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import tirc.lib.comm.physical.UartPhysical;

@RunWith(SpringRunner.class)
@SpringBootTest
public class UartPhysicalSender {

	private static Logger logger = LoggerFactory.getLogger(UartPhysicalSender.class) ;
	
	private final static int TEST_TIMES = 10000*10000;
	private byte[] sendByte;
	private int successTime = 0;
	//private AtomicBoolean bReceive = new AtomicBoolean(true);
	
	@Test
	public void uartPhysicalTest() {
		UartPhysical uart = new UartPhysical();
		uart.setCOM("COM4", 115200);		
		
		try {
			uart.open();
			
			
			int i = 0;
			while(i<TEST_TIMES){
				
//				if(!bReceive.get()){
//					Thread.sleep(10);
//					continue;
//				}
//				bReceive.set(false);
				//產生隨機碼
				//產生隨機大小 公式: minimum + (int)(Math.random() * maximum); 
				int arraySize = 0 + (int)(Math.random()*128);
				sendByte = new byte[arraySize];
				for(int aryIdx = 0; aryIdx<arraySize; aryIdx++){
					sendByte[aryIdx] = (byte) (Math.random()*255);
				}
				logger.info("sendSize:" + arraySize);
								
				if(uart.write(sendByte, 0 , sendByte.length) == 0)
					logger.info("success");
				i++;				
				Thread.sleep(1000);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		uart.close();
		
		assertTrue(successTime == TEST_TIMES);
	}	
	
}
