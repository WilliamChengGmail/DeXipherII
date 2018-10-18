package tirc.lib;

import static org.junit.Assert.assertTrue;

import java.io.BufferedReader;
import java.io.InputStreamReader;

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
import tirc.lib.example.QueryDataCommand;
import tirc.lib.example.TestCmdCodec;
import tirc.lib.example.TestCommand;

@RunWith(SpringRunner.class)
@SpringBootTest(classes = CommDispatcher2Application.class)
public class DataLinkReceiver {

	private static Logger logger = LoggerFactory.getLogger(DataLinkReceiver.class) ;
	
	@Test
	public void dataLinkSenderTest() {
		UartDispatcher uart = new UartDispatcher(new TestCmdCodec("tirc.lib.example"), 
												 new LosslessDataLink());
		
		uart.addListener(new ICmdReceiver(){

			@Override
			public void onReceive(Command command) {
				System.out.println(command.toString());
				if(command instanceof QueryDataCommand){
					QueryDataCommand retCmd = new QueryDataCommand();
					retCmd.setValue(87);
					uart.send(retCmd);
				}else if(command instanceof TestCommand){
					TestCommand cmd = new TestCommand();
					cmd.setData("I");
					cmd.setPriority(3);
					uart.send(cmd);
					
					cmd = new TestCommand();
					cmd.setData("am");
					cmd.setPriority(2);
					uart.send(cmd);
					
					cmd = new TestCommand();
					cmd.setData("Receiver!");
					uart.send(cmd);
				}
			}

			@Override
			public void onEvent(Event event) {
				System.out.println(event.toString());
			}
			
		});
		uart.setCOM("COM6", 115200);
		uart.open();
		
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
				uart.close();
				break;
			}
		}
		
		assertTrue(true);

	}	
	
}
