package tirc.lib.java.transmissiontest;

import static org.junit.Assert.assertTrue;

import org.junit.Before;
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
import tirc.lib.cmd.TestProtocolCommand;
import tirc.lib.comm.codec.Command;
import tirc.lib.comm.codec.Event;
import tirc.lib.comm.codec.ICmdReceiver;
import tirc.lib.comm.datalink.CommDispatcher2Application;
import tirc.lib.comm.datalink.LosslessDataLink.CTRL_FLAG;
import tirc.lib.example.TestCmdCodec;

@RunWith(SpringRunner.class)
@SpringBootTest(classes = CommDispatcher2Application.class)
public class DataLinkSenderTest_drop_data_test_emulator {

	private static Logger logger = LoggerFactory.getLogger(DataLinkSenderTest_drop_data_test_emulator.class) ;
	
	private final static int TEST_TIMES = 1;
	private int index = 0;
	private final static int stacksize = 500;
	private String[] SenderData = new String[stacksize];
	private boolean[]  SenderDataUsed = new boolean[stacksize];
	private String[] ReceiverData = new String[stacksize];
	private boolean[] ReceiverDataCheck = new boolean[stacksize];
	private DropDataLink testDataLink = new DropDataLink();
	PressureUartDispatcher uart = new PressureUartDispatcher(new TestCmdCodec("tirc.lib"), 
			                                                     testDataLink);
	
	@Before
	public void init(){
		uart.addListener(new ICmdReceiver(){
			@Override
			public void onReceive(Command command) {
				System.out.println("!!!!!!!!!onReceive:" + command.toString());
				if(command instanceof TestProtocolCommand){
					TestProtocolCommand test = (TestProtocolCommand)command;
					if(test.data != null)
					{
						boolean drop_result = false;
						drop_result = checkReceiveData(test.index,test.data);
						if(drop_result)
						{
							System.out.println("drop data succeeded");
							assertTrue(true);
						}
						else
						{
							System.out.println("drop data failed");
						}
					}
					else
						System.out.println("test.data is null");
				}
				//ReceiverData[test.index] = test.data;
			}
		
			@Override
			public void onEvent(Event event) {
				System.out.println("!!!!!!!!onEvent:" + event.toString());
			}
		});
		testDataLink.setTestCmdReceiver(new ITestCmdReceiver(){
			@Override
				public void onReceive(CTRL_FLAG flag,byte[] cmdMsg) {
					System.out.println("!!!!!!!!!onFlagReceive:" + flag);

				}
		});	
		uart.setCOM("COM4", 115200);	
	}
	protected void increseIndex(){
		index++;
		if(index >= 500)
			index = 0;
	}
	protected boolean checkAllData()
	{
		for(int i = 0;i<500;i++)
		{
			if(SenderDataUsed[i])
			{
				if(!ReceiverDataCheck[i])
				{
					System.out.println("?????????data not matched with index: " + i+"?????????????????");
					System.out.println("????????? S: "+ SenderData[i] +" != R: " + ReceiverData[i]);
					return false;
				}
				else
				{
					SenderDataUsed[i] = false;
					ReceiverDataCheck[i] = false;
				}
			}
		}
		return true;
	}
	public void saveSendData(int index, String data)
	{
		SenderData[index] = data;
		SenderDataUsed[index] = true;
	}
	public boolean checkReceiveData(int index, String data)
	{
		ReceiverData[index] = data;
		if(0==data.compareTo(SenderData[index]))
		{
			ReceiverDataCheck[index] = true;
			return true;
		}
		else
		{
			ReceiverDataCheck[index] = false;
			return false;
		}
	
	}
	public void dropdatasend()
	{
		NormalPriorityCommand cmd = new NormalPriorityCommand();
		cmd.setData("normal ",index);
		uart.send(cmd);
		saveSendData(index,cmd.getData());
		increseIndex();
	}
	public void lowdatasend()
	{
		LowPriorityCommand cmd = new LowPriorityCommand();
		cmd.setData("low ",index);
		uart.send(cmd);
		saveSendData(index,cmd.getData());
		increseIndex();
	}
	
	public void highdatasend()
	{
		HighPriorityCommand cmd = new HighPriorityCommand();
		cmd.setData("high ",index);
		uart.send(cmd);
		saveSendData(index,cmd.getData());
		increseIndex();
	}

	public void normaldatasend()
	{
		NormalPriorityCommand cmd = new NormalPriorityCommand();
		cmd.setData("normal ",index);
		uart.send(cmd);
		saveSendData(index,cmd.getData());
		increseIndex();
	}
	
	public void noackdatasend()
	{
		NoAckCommand cmd = new NoAckCommand();
		cmd.setData("noack ",index);
		cmd.setPriority(2);
		uart.send(cmd);
		saveSendData(index,cmd.getData());
		increseIndex();
	}
	
	
	public void bigdatasend()
	{
		NormalPriorityCommand cmd = new NormalPriorityCommand();
		String data  = "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA";
		String data1 = "BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB";
		String data2 = "CCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCC";
		String data3 = "DDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDD";
		String data4 = "EEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEE";
		String data5;
	    StringBuilder s = new StringBuilder(800);
	    s.append(data); 
	    s.append(data1); 
	    s.append(data2);
	    s.append(data3); 
	    s.append(data4);			    
	    data5 = s.toString();
	    
		cmd.setData(data5,index);
		uart.send(cmd);
		saveSendData(index,cmd.getData());
		increseIndex();
	}
	public void bigdatasend2()
	{
		NormalPriorityCommand cmd = new NormalPriorityCommand();
		String data  = "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA";
		String data1 = "BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB";
		String data2 = "CCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCC";
		String data3 = "DDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDD";
		String data4 = "EEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEE";
		String data5;
	    StringBuilder s = new StringBuilder(800);
	    s.append(data4); 
	    s.append(data3); 
	    s.append(data2);
	    s.append(data1); 
	    s.append(data);			    
	    data5 = s.toString();
	    
		cmd.setData(data5,index);
		uart.send(cmd);
		saveSendData(index,cmd.getData());
		increseIndex();
	}	
	@Test
	public void data_drop_test()
	{
		//need to mark the column(directSend(CTRL_KEEP_ALIVE, current_sn);) of onNeedSend
		uart.open();
		
		int i = 0;
		while(i < 1){
			try {
				dropdatasend();
				Thread.sleep(5000);
			} 
			catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}			
			i++;		
		}	
	}
	

	
}
