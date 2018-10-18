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

import tirc.lib.cmd.HighPriorityCommand;
import tirc.lib.cmd.LowPriorityCommand;
import tirc.lib.cmd.NoAckCommand;
import tirc.lib.cmd.NormalPriorityCommand;
import tirc.lib.comm.UartDispatcher;
import tirc.lib.comm.codec.Command;
import tirc.lib.comm.codec.Event;
import tirc.lib.comm.codec.ICmdReceiver;
import tirc.lib.comm.datalink.CommDispatcher2Application;
import tirc.lib.comm.datalink.LosslessDataLink;
import tirc.lib.example.TestCmdCodec;

@RunWith(SpringRunner.class)
@SpringBootTest(classes = CommDispatcher2Application.class)
public class DataLinkReceiverTest {

	private static Logger logger = LoggerFactory.getLogger(DataLinkReceiverTest.class) ;
	
	@Test
	public void dataLinkReceiverTest() {
		
		UartDispatcher uart = new UartDispatcher(new TestCmdCodec("tirc.lib"), 
												 new LosslessDataLink());
		
		uart.addListener(new ICmdReceiver(){

			@Override
			public void onReceive(Command command) {
				System.out.println("******** onReceive: " + command.toString());
				if(command instanceof NoAckCommand){
					NoAckCommand retCmd = new NoAckCommand();
					retCmd.setData(((NoAckCommand)command).getData(),((NoAckCommand) command).index);
					uart.send(retCmd);
				}
				if(command instanceof NormalPriorityCommand){
					NormalPriorityCommand retCmd = new NormalPriorityCommand();
					retCmd.setData(((NormalPriorityCommand)command).getData(),((NormalPriorityCommand) command).index);
					uart.send(retCmd);
				}				
				if(command instanceof HighPriorityCommand){
					HighPriorityCommand retCmd = new HighPriorityCommand();
					retCmd.setData(((HighPriorityCommand)command).getData(),((HighPriorityCommand) command).index);
					uart.send(retCmd);
				}	
				if(command instanceof LowPriorityCommand){
					LowPriorityCommand retCmd = new LowPriorityCommand();
					retCmd.setData(((LowPriorityCommand)command).getData(),((LowPriorityCommand) command).index);
					uart.send(retCmd);
				}					
				
				
			
			
			}

			@Override
			public void onEvent(Event event) {
				System.out.println("******** onEvent: " + event.toString());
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
				System.out.println("COM6 out");
				uart.close();
				break;
			}
		}
		
		assertTrue(true);

	}	
	
}
