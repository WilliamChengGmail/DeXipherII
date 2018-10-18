package tirc.lib;

import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import tirc.lib.comm.UartDispatcher;
import tirc.lib.comm.codec.Command;
import tirc.lib.comm.codec.Event;
import tirc.lib.comm.codec.ICmdReceiver;
import tirc.lib.comm.datalink.CommDispatcher2Application;
import tirc.lib.comm.datalink.LosslessDataLink;
import tirc.lib.comm.physical.UartPhysical;
import tirc.lib.example.TestCmdCodec;
import tirc.lib.example.TestCommand;

@RunWith(SpringRunner.class)
@SpringBootTest(classes = CommDispatcher2Application.class)
public class DataLinkSender {

	private static Logger logger = LoggerFactory.getLogger(DataLinkSender.class) ;
	
	private final static int TEST_TIMES = 1;
	
	UartDispatcher uart = new UartDispatcher(new TestCmdCodec("tirc.lib.example"), 
			 							     new LosslessDataLink());
	
	@Before
	public void init(){
		uart.addListener(new ICmdReceiver(){
		
		@Override
		public void onReceive(Command command) {
			System.out.println("onReceive:" + command.toString());
		}
		
		@Override
		public void onEvent(Event event) {
			System.out.println("onEvent:" + event.toString());
		}
		
		});
		uart.setCOM("COM4", 115200);	
	}
	
	
	@Test
	public void dataLinkSenderTest() {
		try {
			uart.open();
			
			
			int i = 0;
			while(i<TEST_TIMES){
				
				TestCommand cmd = new TestCommand();
				cmd.setData("Hello");
				cmd.setPriority(3);
				uart.send(cmd);
				
				cmd = new TestCommand();
				cmd.setData("World");
				cmd.setPriority(2);
				uart.send(cmd);
				
				cmd = new TestCommand();
				cmd.setData("!");
				uart.send(cmd);
				
				Thread.sleep(100000);
				i++;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		uart.close();
		
		assertTrue(true);
	}
	
	//@Test
	public void bigDataTest() {
		
		try {
			uart.open();
			
			
			int i = 0;
			while(i<1){
				
				//AAAAAAAAAAAAAAAA
				TestCommand cmd = new TestCommand();
				String data = "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAABB";
				cmd.setData(data);
				cmd.setPriority(3);
				uart.send(cmd);
				
				cmd = new TestCommand();
				cmd.setData("Hello world");
				cmd.setPriority(0);
				uart.send(cmd);
				
				
				Thread.sleep(100000);
				i++;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		uart.close();
		
		assertTrue(true);
	}
	
	//@Test
	public void NOACKTest() {
		
		try {
			uart.open();
			
			
			int i = 0;
			while(i<TEST_TIMES){
				
				//AAAAAAAAAAAAAAAA
				TestCommand cmd = new TestCommand();
				cmd.setData("!");
				cmd.setPriority(3);
				//cmd.setAllowPacketLoss(true);
				uart.send(cmd);
				
				cmd = new TestCommand();
				cmd.setData("Hello world");
				cmd.setPriority(0);
				cmd.setAllowPacketLoss(true);
				uart.send(cmd);
				
				
				Thread.sleep(100000);
				i++;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		uart.close();
		
		assertTrue(true);
	}
	
	//@Test
	public void openCloseTest() {
		
		try {
			uart.open();
			Thread.sleep(1500);
			uart.close();
			Thread.sleep(1500);
			uart.open();
			Thread.sleep(1500);
			uart.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		assertTrue(true);
	}
	
}
