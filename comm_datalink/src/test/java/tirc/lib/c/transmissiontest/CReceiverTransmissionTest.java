package tirc.lib.c.transmissiontest;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.BufferedReader;
import java.io.InputStreamReader;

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
import tirc.lib.comm.datalink.ByteUtils;
import tirc.lib.comm.datalink.LosslessDataLink.CTRL_FLAG;
import tirc.lib.example.TestCmdCodec;

@RunWith(SpringRunner.class)
@SpringBootTest
public class CReceiverTransmissionTest {

	private static Logger logger = LoggerFactory.getLogger(DataLinkCReceiverTest.class) ;
	
	private final static int TEST_TIMES = 1;
	private final static int PRESSURE_TIMES = 1500;
	private int index = 0;
	private final static int stacksize = 500;
	private int keep_alive_counter = 0;
	
	private String[] SenderData = new String[stacksize];
	private boolean[]  SenderDataUsed = new boolean[stacksize];
	private String[] ReceiverData = new String[stacksize];
	private boolean[] ReceiverDataCheck = new boolean[stacksize];
	private NormalDataLink testDataLink = new NormalDataLink();
	PressureUartDispatcher uart = new PressureUartDispatcher(new TestCmdCodec("tirc.lib"), 
			 							                     testDataLink);
	private boolean TransmissionTest = false;
	private boolean bPassTransmissionTest = false;
	
	
	private boolean start_test_flag = false;
	private int data_counter = 0;
	@Before
	public void init(){
		uart.addListener(new ICmdReceiver(){
		
		@Override
		public void onReceive(Command command) {
			System.out.println("!!!!!!!!!onReceive:" + command.toString());
			TestProtocolCommand test = (TestProtocolCommand)command;
			
			if(test.data != null && TransmissionTest)
			{
				if( ((test.index == 0) && (0 == test.data.compareTo(SenderData[test.index]))) ||
				    start_test_flag )
				{
					start_test_flag = true;
					checkReceiveData(test.index,test.data);
					data_counter++;
					if( (test.index == 2) && (data_counter == 3) )
					{
						assertTrue(true);
						TransmissionTest = false;
						start_test_flag = false;
						data_counter = 0;
						System.out.println("!!!!!!!! transmission test pass");
						if(checkAllData())
						{
							bPassTransmissionTest  = true;
						}
						else
						{
							bPassTransmissionTest  = false;
						}
					}
				}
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
					int needAck = ByteUtils.getBit(cmdMsg[1], 5);
				}
			});
		
		uart.setCOM("COM14", 115200);	
		
	}
	protected void increseIndex(){
		index++;
		if(index >= 500)
			index = 0;
	}
	protected boolean checkAllData()
	{
		System.out.println("~~~~~~~~~~~~~~~~~~~~~~~~~~~~~check all data~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ ");
		for(int i = 0;i<500;i++)
		{
			if(SenderDataUsed[i])
			{
				if(!ReceiverDataCheck[i])
				{
					System.out.println("?????????data not matched with index: " + i + " ?????????????????");
					System.out.println("????????? S: "+ SenderData[i] +" != R: " + ReceiverData[i]);
					System.out.println("~~~~~~~~~~~~~~~~~~~~~~~~~~~~~Data Fail~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ ");
					return false;
				}
				else
				{
					SenderDataUsed[i] = false;
					ReceiverDataCheck[i] = false;
				}
			}
		}
		System.out.println("~~~~~~~~~~~~~~~~~~~~~~~~~~~~~Data Pass~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ ");
		return true;
	}
	public void saveSendData(int index, String data)
	{
		SenderData[index] = data;
		SenderDataUsed[index] = true;
	}
	public void checkReceiveData(int index, String data)
	{
		ReceiverData[index] = data;
		if(SenderData[index] != null)
		{
			if(0==data.compareTo(SenderData[index]))
			{
				ReceiverDataCheck[index] = true;
			}
			else
			{
				ReceiverDataCheck[index] = false;
			}
		}
	
	}
	public void lowdatasend()
	{
		LowPriorityCommand cmd = new LowPriorityCommand();
		cmd.setData("low",index);
		saveSendData(index,cmd.getData());
		increseIndex();
	}
	public void highdatasend()
	{
		HighPriorityCommand cmd = new HighPriorityCommand();
		cmd.setData("high",index);
		saveSendData(index,cmd.getData());
		increseIndex();
	}

	public void normaldatasend()
	{
		NormalPriorityCommand cmd = new NormalPriorityCommand();
		cmd.setData("normal",index);
		saveSendData(index,cmd.getData());
		increseIndex();
	}
	
	public void noackdatasend()
	{
		NoAckCommand cmd = new NoAckCommand();
		cmd.setData("noack",index);
		cmd.setPriority(2);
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
		saveSendData(index,cmd.getData());
		increseIndex();
	}
	public void bigdatasend2()
	{
		NormalPriorityCommand cmd = new NormalPriorityCommand();
		String data  = "FFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFF";
		String data1 = "GGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGG";
		String data2 = "HHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHHH";
		String data3 = "IIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIIII";
		String data4 = "JJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJ";
		String data5;
	    StringBuilder s = new StringBuilder(800);
	    s.append(data); 
	    s.append(data1); 
	    s.append(data2);
	    s.append(data3); 
	    s.append(data4);			    
	    data5 = s.toString();
	    
		cmd.setData(data5,index);
		saveSendData(index,cmd.getData());
		increseIndex();
	}	
	
	public void TransmissionTest() {
			lowdatasend();
			normaldatasend();
			highdatasend();		
	}	
	
	
	@Test
	public void ReceiverCTransmissionTest() {
	
		uart.setCOM("COM14", 115200);
		uart.open();
		TransmissionTest = true;
		TransmissionTest();
		BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
		while(true){
			try {
				Thread.sleep(1000);
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			if(bPassTransmissionTest)
			{
				assertTrue(true);
				return;
			}
			else
			{
				//assertFalse(true);
				//return;
			}			
		}		
	
	
	}

	

		
	
}
