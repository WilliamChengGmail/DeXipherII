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
@TestReportInfo( target=tirc.lib.comm.codec.ByteArrayConverter.class, type=TestType.Unit )
public class ByteArrayConverterUT extends TestMethodCollector {
	
	private static final int MAX_BUFFER_LENGTH = 128;
	
	private static final int MAX_BYTE_NUMBER = 256;
	
	private static final int CONVERTER_SHIFT_MAX = 8;
	
	@Test
	public void CoverterCreateTest(){
		
		int bufLength = (int) (Math.random() * (MAX_BUFFER_LENGTH - 1) + 1);
		byte[] bufRaw = new byte[bufLength];
		for(int i = 0;i < bufLength;i++)
		{
			bufRaw[i] = (byte) ((int)(Math.random() * MAX_BYTE_NUMBER));
		}
		ByteArrayConverter byteArrayConverter = new ByteArrayConverter(bufRaw);
		
		byte[] bufOut = byteArrayConverter.getAllBytes();
		assertThat( bufOut.length, is(bufRaw.length) ) ;
		assertThat( byteArrayConverter.getAllLength(), is(bufRaw.length) ) ;
		for(int i = 0;i < bufOut.length;i++)
		{
			assertThat( bufOut[i], is(bufRaw[i]) ) ;
			//System.out.printf("%x, ", bufOut[i]);
		}
		//System.out.printf("\n");
	}
	
	@Test
	public void CoverterFillTest(){
		
		int bufLength = (int) (Math.random() * (MAX_BUFFER_LENGTH - 1) + 1);
		byte[] bufRaw = new byte[bufLength];
		for(int i = 0;i < bufLength;i++)
		{
			bufRaw[i] = (byte) ((int)(Math.random() * MAX_BYTE_NUMBER));
		}
		ByteArrayConverter byteArrayConverter = new ByteArrayConverter(bufRaw);
		
		byte bufData = (byte) ((int)(Math.random() * MAX_BYTE_NUMBER));
		byteArrayConverter.fill(bufData);
		
		byte[] bufOut = byteArrayConverter.getAllBytes();
		assertThat( bufOut.length, is(bufRaw.length) ) ;
		for(int i = 0;i < bufOut.length;i++)
		{
			assertThat( bufOut[i], is(bufData) ) ;
			//System.out.printf("%x, ", bufOut[i]);
		}
		//System.out.printf("\n");
		
	}
	
	@Test
	public void OneByteTest(){
		
		int bufLength = (int) (Math.random() * (MAX_BUFFER_LENGTH - 1) + 1);
		byte[] bufRaw = new byte[bufLength];
		for(int i = 0;i < bufLength;i++)
		{
			bufRaw[i] = (byte) ((int)(Math.random() * MAX_BYTE_NUMBER));
		}
		ByteArrayConverter byteArrayConverter = new ByteArrayConverter(bufRaw);
			
		int converterOffset = (int)(Math.random() * bufLength);
		byte bufData = (byte)(Math.random() * MAX_BYTE_NUMBER);
		byteArrayConverter.set1Byte(converterOffset, bufData);

		int bufDataOut = byteArrayConverter.get1ByteUnsigned(converterOffset);
		assertThat(bufData & 0xFF, is(bufDataOut & 0xFF));
		
		converterOffset = (int)(Math.random() * bufLength);
		bufData = (byte)(Math.random() * (MAX_BYTE_NUMBER / 2) * (-1));
		byteArrayConverter.set1Byte(converterOffset, bufData);

		bufDataOut = byteArrayConverter.get1ByteSigned(converterOffset);
		assertThat(bufData & 0xFF, is(bufDataOut & 0xFF));
		
	}
	
	@Test
	public void TwoBytesTest(){
		
		int bufLength = (int) (Math.random() * (MAX_BUFFER_LENGTH - 1) + 1);
		byte[] bufRaw = new byte[bufLength];
		for(int i = 0;i < bufLength;i++)
		{
			bufRaw[i] = (byte) ((int)(Math.random() * MAX_BYTE_NUMBER));
		}
		ByteArrayConverter byteArrayConverter = new ByteArrayConverter(bufRaw);
			
		int converterOffset = (int)(Math.random() * bufLength);
		short bufData = (short)(Math.random() * 0xFFFF);
		byteArrayConverter.set2Byte(converterOffset, bufData);

		int bufDataOut = byteArrayConverter.get2ByteUnsigned(converterOffset);
		assertThat(bufData & 0xFFFF, is(bufDataOut & 0xFFFF));
		
		converterOffset = (int)(Math.random() * bufLength);
		bufData = (short)(Math.random() * (0xFFFF / 2) * (-1));
		byteArrayConverter.set2Byte(converterOffset, bufData);

		bufDataOut = byteArrayConverter.get2ByteSigned(converterOffset);
		assertThat(bufData & 0xFFFF, is(bufDataOut & 0xFFFF));
		
	}
	@Test
	public void ThreeBytesTest(){
		
		int bufLength = (int) (Math.random() * (MAX_BUFFER_LENGTH - 5) + 5);
		byte[] bufRaw = new byte[bufLength];
		for(int i = 0;i < bufLength;i++)
		{
			bufRaw[i] = (byte) ((int)(Math.random() * MAX_BYTE_NUMBER));
		}
		ByteArrayConverter byteArrayConverter = new ByteArrayConverter(bufRaw);
			
		int converterOffset = (int)(Math.random() * (bufLength - 2));
		long bufData = (long)(Math.random() * 0xFFFFFF);
		byteArrayConverter.set3Byte(converterOffset, bufData);

		long bufDataOut = byteArrayConverter.get3ByteUnsigned(converterOffset);
		assertThat(bufData & 0xFFFFFF, is(bufDataOut & 0xFFFFFF));
		
		converterOffset = (int)(Math.random() * (bufLength - 2));
		bufData = (long)(Math.random() * (0xFFFFFF / 2) * (-1));
		byteArrayConverter.set3Byte(converterOffset, bufData);

		bufDataOut = byteArrayConverter.get3ByteSigned(converterOffset);
		assertThat(bufData & 0xFFFFFF, is(bufDataOut & 0xFFFFFF));
		
	}	
	@Test
	public void FourBytesTest(){
		
		int bufLength = (int) (Math.random() * (MAX_BUFFER_LENGTH - 5) + 5);
		byte[] bufRaw = new byte[bufLength];
		for(int i = 0;i < bufLength;i++)
		{
			bufRaw[i] = (byte) ((int)(Math.random() * MAX_BYTE_NUMBER));
		}
		ByteArrayConverter byteArrayConverter = new ByteArrayConverter(bufRaw);
			
		int converterOffset = (int)(Math.random() * (bufLength - 3));
		long bufData = (long)(Math.random() * 0xFFFFFFFF);
		byteArrayConverter.set4Byte(converterOffset, bufData);

		long bufDataOut = byteArrayConverter.get4ByteUnsigned(converterOffset);
		assertThat(bufData & 0xFFFFFFFF, is(bufDataOut & 0xFFFFFFFF));
		
		converterOffset = (int)(Math.random() * (bufLength - 3));
		bufData = (long)(Math.random() * (0xFFFFFFFF / 2) * (-1));
		byteArrayConverter.set4Byte(converterOffset, bufData);

		bufDataOut = byteArrayConverter.get4ByteSigned(converterOffset);
		assertThat(bufData & 0xFFFFFFFF, is(bufDataOut & 0xFFFFFFFF));
		
	}
	
	@Test
	public void BytesTest(){
		
		int bufLength = (int) (Math.random() * (MAX_BUFFER_LENGTH - 2) + 2);
		byte[] bufRaw0 = new byte[bufLength];
		for(int i = 0;i < bufLength;i++)
		{
			bufRaw0[i] = (byte) ((int)(Math.random() * MAX_BYTE_NUMBER));
		}
		ByteArrayConverter byteArrayConverter = new ByteArrayConverter(bufRaw0);
			
		int converterOffset = (int)(Math.random() * (bufLength - 1));
		int converterLength = (int)(Math.random() * (bufLength - converterOffset) + 1);
		int converterIndex = (int)(Math.random() * (bufLength - converterLength + 1));
		byte[] bufRaw = new byte[bufLength];
		for(int i = converterOffset;i < converterOffset + converterLength;i++)
		{
			bufRaw[i] = (byte) ((int)(Math.random() * MAX_BYTE_NUMBER));
		}
		/*
		System.out.println("bufLength: " + bufLength);
		System.out.println("converterOffset: " + converterOffset);
		System.out.println("converterLength: " + converterLength);
		System.out.println("converterIndex: " + converterIndex);
		System.out.println("bufRaw");
		for(int i = 0;i < bufRaw.length;i++)
		{
			
			System.out.println("[" + i + "] " + bufRaw[i]);
		}*/
		byte[] bufOut0 = byteArrayConverter.getAllBytes();
		byteArrayConverter.setBytes(converterIndex, bufRaw, converterOffset, converterLength);
		byte[] bufOut = byteArrayConverter.getBytes(converterIndex, converterLength);
		byte[] bufOut2 = byteArrayConverter.getAllBytes();
		assertThat( bufOut.length, is(converterLength) ) ;
		//System.out.println("converterLength = " + converterLength);
		/*for(int i = 0;i < bufOut.length;i++)
		{
			
			System.out.println(bufOut[i] + " -> " + bufRaw[converterOffset + i]);
		}
		System.out.println("bufOut0");
		for(int i = 0;i < bufOut0.length;i++)
		{
			
			System.out.println("[" + i + "] " + bufOut0[i]);
		}
		System.out.println("bufOut2");
		for(int i = 0;i < bufOut2.length;i++)
		{
			
			System.out.println("[" + i + "] " + bufOut2[i]);
		}
		
		for(int i = 0;i < bufOut.length;i++)
		{
			
			assertThat( bufOut[i], is(bufRaw[converterOffset + i]) ) ;
		}
		
		/*
		int converterShift = (int)(Math.random() * CONVERTER_SHIFT_MAX + 1);
		byte[] bufOut2 = new byte[bufLength + converterShift];
		byteArrayConverter.getBytes(converterIndex, bufOut2, converterOffset + converterShift, converterLength);
		for(int i = converterOffset;i < converterOffset + converterLength;i++)
		{
			assertThat( bufOut2[i + converterShift], is(bufRaw[i]) ) ;
		}
		*/
			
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
