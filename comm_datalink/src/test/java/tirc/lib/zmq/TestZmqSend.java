//package tirc.lib.zmq;
//
//import org.junit.After;
//import org.junit.Before;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.test.context.junit4.SpringRunner;
//
//import tirc.lib.comm.ZMQCommDispatcher;
//import tirc.lib.comm.codec.ATCmdCodec;
//import tirc.lib.comm.codec.Command;
//import tirc.lib.comm.codec.Event;
//import tirc.lib.comm.codec.ICmdReceiver;
//import tirc.lib.comm.datalink.ByPassDataLink;
//
//@RunWith(SpringRunner.class)
//@SpringBootTest
//public class TestZmqSend {
//	private static Logger logger = LoggerFactory.getLogger(TestZmqSend.class) ;
//
//	ZMQCommDispatcher disp;
//
//	@Before
//	public void setUp() throws InterruptedException {
//		disp = new ZMQCommDispatcher(new ATCmdCodec("tirc.lib.zmq"), new ByPassDataLink()) ;
//		disp.setPubUrl("tcp://*:5555");
//		disp.setPullUrl("tcp://*:5554");
//		disp.open();
//		Thread.sleep(1000);
//	}
//
//	@After
//	public void shutDown() {
//		disp.close();
//	}
//
//	@Test
//	public void positionAccuracyTest() throws InterruptedException {
//		disp.addListener(new ICmdReceiver() {
//
//			@Override
//			public void onReceive(Command command) {
//				System.out.println(command.attributeDump());
//			}
//
//			@Override
//			public void onEvent(Event event) {
//				// TODO Auto-generated method stub
//
//			}
//		});
//		CameraGetEdgeValueCmd cmd = new CameraGetEdgeValueCmd();
//		cmd.setData(7869685);
//		disp.send(cmd);
//		Thread.sleep(1000);
//	}
//}
