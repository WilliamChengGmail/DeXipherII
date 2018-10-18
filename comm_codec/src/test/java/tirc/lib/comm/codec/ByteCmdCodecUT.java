package tirc.lib.comm.codec;

import java.util.ArrayList;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertNotNull;
import java.util.List;
import java.util.Set;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.reflections.Reflections;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;

import tirc.lib.comm.codec.ResponseCommand;
import tirc.tool.test_tool.TestMethodCollector;
import tirc.tool.test_tool.TestReportInfo;
import tirc.tool.test_tool.TestType;
import static org.hamcrest.MatcherAssert.assertThat;
@SpringBootTest
@RunWith(SpringRunner.class)
@ContextConfiguration("classpath:codec-test-config.xml")
//@TestPropertySource("classpath:test.properties")
@TestReportInfo( target=tirc.lib.comm.codec.ByteCmdCodec.class, type=TestType.Unit )
public class ByteCmdCodecUT extends TestMethodCollector {

	@Test
	public void LoadResponseCommands() {
		CmdCodec cmdCodec = new ByteCmdCodec("tirc.lib.comm.codec") ;
		assertThat( cmdCodec.getResponseCommands().size(), is(1) ) ;
	}

	@Test
	public void WriteCommand() {
		CmdCodec cmdCodec = new ByteCmdCodec("tirc.lib.comm.codec") ;
		TestDataLink dataLink = new TestDataLink() ;
		TestCmdReceiver receiver = new TestCmdReceiver() ;
		cmdCodec.setDataLink(dataLink);
		cmdCodec.setCmdReceiver(receiver);
		TestRes tr = new TestRes() ;
		tr.setMsg("Hi");
		cmdCodec.write(tr) ;
		byte[] buf = dataLink.getWriteBuffer().readAllBytes() ;
		assertThat( buf, is(new byte[] { 0x01, 'H', 'i' }) ) ;
	}

	@Test
	public void ReadCommand() {
		CmdCodec cmdCodec = new ByteCmdCodec("tirc.lib.comm.codec") ;
		TestDataLink dataLink = new TestDataLink() ;
		TestCmdReceiver receiver = new TestCmdReceiver() ;
		cmdCodec.setDataLink(dataLink);
		cmdCodec.setCmdReceiver(receiver);
		byte[] buf = new byte[] { 0x01, 'H', 'i' } ;
		cmdCodec.read(buf, 0, buf.length) ;
		TestRes cmd = (TestRes) receiver.getCommands().get(0) ;
		assertThat( cmd.getCmdID(), is("01") ) ;
		assertThat( cmd.getMsg(), is("Hi") ) ;
	}

	class TestCmdReceiver implements ICmdReceiver {
		private List<Command> commands = new ArrayList<Command>() ;
		private List<Event> events = new ArrayList<Event>();

		@Override
		public void onReceive(Command command) {
			commands.add(command) ;
		}

		public List<Command> getCommands() {
			return commands ;
		}

		@Override
		public void onEvent(Event event) {
			events.add(event) ;
		}

		public List<Event> getEvents() {
			return events ;
		}

	}

	class TestDataLink implements IDataLink {
		ByteQueue queue = new ByteQueue(1024) ;

		public ByteQueue getWriteBuffer() {
			return queue ;
		}

		public TestDataLink() {
		}

		@Override
		public void setPhysical(IPhysical physical) {
			// TODO Auto-generated method stub
		}

		@Override
		public void setCmdCodec(ICmdCodec cmdCodec) {
			// TODO Auto-generated method stub
		}

		@Override
		public void read(byte[] packet, int offset, int size) {
		}

		@Override
		public int write(byte[] payload, int offset, int size, int priority, boolean allowPacketLoss) {
			queue.append(payload, offset, size );
			return 0;
		}

		@Override
		public void onPhysicalEvent(Event event) {
			// TODO Auto-generated method stub

		}

		@Override
		public int open() {
			// TODO Auto-generated method stub
			return 0;
		}

		@Override
		public int close() {
			// TODO Auto-generated method stub
			return 0;
		}

	}
}
