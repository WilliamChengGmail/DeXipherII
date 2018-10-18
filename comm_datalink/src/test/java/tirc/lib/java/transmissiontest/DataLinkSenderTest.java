package tirc.lib.java.transmissiontest;

import static org.junit.Assert.assertFalse;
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
import tirc.lib.comm.datalink.ByteUtils;
import tirc.lib.comm.datalink.CommDispatcher2Application;
import tirc.lib.comm.datalink.LosslessDataLink.CTRL_FLAG;
import tirc.lib.example.TestCmdCodec;

@RunWith(SpringRunner.class)
@SpringBootTest(classes = CommDispatcher2Application.class)
public class DataLinkSenderTest {

	private static Logger logger = LoggerFactory.getLogger(DataLinkSenderTest.class) ;
	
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
	private boolean keepalivetest = false;
	private boolean noacktest = false;
	private boolean resettest = false;
	private boolean prioritytest = false;
	private boolean transmissiontest = false;
	private boolean bigdatatest = false;
	private boolean pressuretest = false;
	
	private boolean bPasskeepalivetest = false;
	private boolean bPassnoacktest = false;
	private boolean bPassresettest = false;
	private boolean bPassprioritytest = false;
	private boolean bPasstransmissiontest = false;
	private boolean bPassbigdatatest = false;
	private boolean bPasspressuretest = false;	
	private int order_index = 0;
	private int data_counter = 0;
	@Before
	public void init(){
		uart.addListener(new ICmdReceiver(){
		
		@Override
		public void onReceive(Command command) {
			System.out.println("!!!!!!!!!onReceive:" + command.toString());
			TestProtocolCommand test = (TestProtocolCommand)command;
			
			if(test.data != null && prioritytest)
			{
				checkReceiveData(test.index,test.data);
				if(test.index == index - 1)
				{
					order_index = 1;
				}
				if( (test.index == index - 2) && 
				    (order_index == 1) )
				{
					order_index = 2;
				}
				if((test.index == index - 3) && 
					    (order_index == 2))
				{
					assertTrue(true);
					prioritytest = false;
					order_index = 0;
					System.out.println("!!!!!!!! priority test pass");
					if(checkAllData())
					{
						bPassprioritytest = true;
					}
				}
			}
			if(test.data != null && transmissiontest)
			{
				checkReceiveData(test.index,test.data);
				data_counter ++;
				if( (test.index == index - 1) && (data_counter == 3) )
				{
					assertTrue(true);
					transmissiontest = false;
					data_counter = 0;
					System.out.println("!!!!!!!! transmission test pass");
					if(checkAllData())
					{
						bPasstransmissiontest  = true;
					}
				}
			}
			if(test.data != null && bigdatatest)
			{
				checkReceiveData(test.index,test.data);
				data_counter ++;
				if( (test.index == index - 1) && (data_counter == 2) )
				{
					bigdatatest = false;
					data_counter = 0;
					if(checkAllData())
					{
						bPassbigdatatest = true;
					}
					System.out.println("!!!!!!!! bigdata test pass");

				} 
				
			}
			if(test.data != null && pressuretest)
			{
				checkReceiveData(test.index,test.data);
			}
			else if(test.data != null)
			{
				checkReceiveData(test.index,test.data);
			}
			else
			{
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
					int needAck = ByteUtils.getBit(cmdMsg[1], 5);
					if(flag == CTRL_FLAG.KEEP_ALIVE && keepalivetest)
					{
						keep_alive_counter++;
						System.out.println("!!!!!!!!accepted keep alive cmd");
						if(keep_alive_counter > 1)
						{
							keepalivetest = false;
							bPasskeepalivetest = true;
						}
					}
					if(flag == CTRL_FLAG.TRANSMISSION && noacktest && (needAck == 0))
					{
						System.out.println("!!!!!!!!accepted noack cmd");
						noacktest = false;
						bPassnoacktest = true;	
					}				
					if(flag == CTRL_FLAG.RESET && resettest)
					{
						System.out.println("!!!!!!!!accepted reset cmd");
						resettest = false;
						bPassresettest = true;
					}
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
		System.out.println("~~~~~~~~~~~~~~~~~~~~~~~~~~~~~check all data~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ ");
		for(int i = 0;i<500;i++)
		{
			if(SenderDataUsed[i])
			{
				if(!ReceiverDataCheck[i])
				{
					System.out.println("?????????data not matched with index: " + i+"?????????????????");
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
		if(0==data.compareTo(SenderData[index]))
		{
			ReceiverDataCheck[index] = true;
		}
		else
		{
			ReceiverDataCheck[index] = false;
		}
	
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
		uart.send(cmd);
		saveSendData(index,cmd.getData());
		increseIndex();
	}	
	
	
	//@Test
	public void PriorityTest() {
		try {
				int checksn = 0;
				uart.open();
				prioritytest = true;
				int i = 0;
				while(i<TEST_TIMES){
					lowdatasend();
					normaldatasend();
					highdatasend();
					Thread.sleep(1000);
					i++;
				}
		} catch (Exception e) {
			e.printStackTrace();
		}
		if(bPassprioritytest)
		{
			assertTrue(true);
		}
		uart.close();
		
		
	}

	//@Test
	public void TransmissionTest() {
		try {
				uart.open();
				transmissiontest = true;
				int i = 0;
				while(i<TEST_TIMES){					
					lowdatasend();
					Thread.sleep(100);
					normaldatasend();
					Thread.sleep(100);
					highdatasend();
					Thread.sleep(1000);
					i++;
				}
		} catch (Exception e) {
			e.printStackTrace();
		}
		if(bPasstransmissiontest)
		{
			assertTrue(true);
		}
		uart.close();
	}	
	
	
	//@Test
	public void BigDataTest() {
		
		try {
			uart.open();
			bigdatatest = true;
			
			int i = 0;
			while(i<TEST_TIMES){
				bigdatasend();
				bigdatasend2();
				Thread.sleep(1000);
				i++;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		if(bPassbigdatatest)
		{
			assertTrue(true);
		}		
		
		//uart.close();
		
	}
	//@Test
	public void PressureTest()
	{

		uart.open();
		
		int i = 0;
		int count = 0;
		boolean checkresult = false;
		count = PRESSURE_TIMES/ stacksize;
		int success_time = 0;
		while(i < count){
			for(int j = 0; j < stacksize; j=j+5)
			{
				lowdatasend();
				noackdatasend();
				bigdatasend();
				highdatasend();
				bigdatasend2();
				try {
					Thread.sleep(1500);
				} 
				catch (Exception e) {
					e.printStackTrace();
				}

			}
			try {
				Thread.sleep(1500);
			} 
			catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}

			
			checkresult = checkAllData();
			
			if(checkresult)
			{
				System.out.println("~~~~~~~~~~~~~~~~~~~~~~~~~~~~~Data Pass~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ ");
				success_time++;
			}
			else
			{
				System.out.println("~~~~~~~~~~~~~~~~~~~~~~~~~~~~~Data FAIL~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ ");
				assertFalse(true);
			}
			
			i++;
		}
		if(success_time == count)
		{
			System.out.println("!!!!!!!! pressure test pass");
			pressuretest = false;
			assertTrue(true);
		}
		uart.close();		
	}
	//@Test
	public void NOACKTest() {
		
		try {
				uart.open();
				noacktest = true;
				int i = 0;
				while(i<TEST_TIMES){
					noackdatasend();
					Thread.sleep(1000);
					i++;
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
		if(bPassnoacktest)
		{
			assertTrue(true);
		}
		else
		{
			assertFalse(true);
		}
		uart.close();
		
	}

	@Test
	public void KeepAliveTest() {
		
		try {
			uart.open();
			keepalivetest = true;
			int i = 0;
			while(i<TEST_TIMES){
				if(bPasskeepalivetest)
				{
					assertTrue(true);
				}
				Thread.sleep(12000);
				i++;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		if(!bPasskeepalivetest)
		{
			assertFalse(true);
		}
		uart.close();
		
	}	
	
	//@Test
	public void ResetTest() {
		
		try {
			uart.open();
			resettest = true;
			try {
				Thread.sleep(1500);
			} 
			catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}			
			uart.close();
			try {
				Thread.sleep(1500);
			} 
			catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}			
			uart.open();
			try {
				Thread.sleep(1500);
			} 
			catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			uart.close();
			try {
				Thread.sleep(1500);
			} 
			catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		if(bPassresettest)
		{
			assertTrue(true);
		}
		else
		{
			assertFalse(true);
		}
		
		uart.close();
	}
		
	
}
