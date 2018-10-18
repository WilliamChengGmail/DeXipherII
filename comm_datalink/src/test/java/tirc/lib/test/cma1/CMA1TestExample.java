//package tirc.lib.test.cma1;
//
//import static org.junit.Assert.assertTrue;
//
//import org.junit.Before;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.test.context.junit4.SpringRunner;
//
//import tirc.lib.comm.codec.Event;
//import tirc.lib.comm.codec.ICmdCodec;
//import tirc.lib.comm.codec.IDataLink;
//import tirc.lib.comm.codec.IPhysical;
//
//@RunWith(SpringRunner.class)
//@SpringBootTest
//public class CMA1TestExample {
//	ZMQPhysicalForCMA1 zmqPhysical = new ZMQPhysicalForCMA1();
//	@Before
//	public void init(){	
//		zmqPhysical.setPushUrl("tcp://127.0.0.1:6666");
//		zmqPhysical.setSubUrl("tcp://127.0.0.1:6667");
//		
//		zmqPhysical.setDataLink(new IDataLink(){
//			public void setPhysical(IPhysical physical) {}
//			public void setCmdCodec(ICmdCodec cmdCodec) {}
//			public void read(byte[] packet, int offset, int size) {
//				//TODO receive data here
//				String receiveData = new String(packet);
//				System.out.println("onReceive: " + receiveData);
//			}
//			public int write(byte[] payload, int offset, int size, int priority, boolean allowPacketLoss) {return 0;}
//			public void onPhysicalEvent(Event event) {}
//			public int open() {	return 0;}
//			public int close() {return 0;}
//			
//		});
//		
//		zmqPhysical.open();
//	}
//	
//	@Test
//	public void POGetValueTest() {
//		String cmdID = "CAMERA_MOVE";
//		String data = "{\"cmd\":\"" + cmdID + "\",\"type\":\"REQUEST\",\"data\":{\"z_coordinate\":\"10\"}}";
//		//TODO send data here
//		zmqPhysical.sendMore(cmdID);
//		zmqPhysical.write(data.getBytes(), 0, data.length());
//		try {
//			Thread.sleep(3000);
//		} catch (InterruptedException e) {
//			e.printStackTrace();
//		}
//		zmqPhysical.close();
//		assertTrue(true);
//	}
//}
