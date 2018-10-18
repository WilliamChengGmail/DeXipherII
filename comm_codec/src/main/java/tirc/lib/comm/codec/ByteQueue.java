package tirc.lib.comm.codec;

import java.util.concurrent.Semaphore;

//Thread safe byte buffer queue
public class ByteQueue {
	private byte[] buff;
	private volatile int head, tail, count, size;
	private Semaphore appendsem, readsem, countsem;

	// Constructor
	public ByteQueue(int size) {
		appendsem = new Semaphore(1, true);
		readsem = new Semaphore(1, true);
		countsem = new Semaphore(1, true);
		buff = new byte[size];
		this.size = size;
		head = 0;
		tail = 0;
		count = 0;
	}

	// Get the number of bytes in the buffer
	public int getCount() {
		return count;
	}

	// Append bytes to the buffer
	public void append(byte[] data) {
		if (data != null)
			append(data, 0, data.length);
	}

	public void append(byte[] data, int offset, int length) {
		if (data == null)
			return;
		if (data.length < offset + length) {
			throw new RuntimeException(
					"array index out of bounds. offset + length extends beyond the length of the array.");
		}

		appendsem.acquireUninterruptibly() ;

		// We need to acquire the semaphore so that this.tail doesn't change.
		for (int i = 0; i < length; i++)
			buff[(i + this.tail) % this.size] = data[i + offset];
		this.tail = (length + this.tail) % this.size;
		
		countsem.acquireUninterruptibly() ; 
		// We need to acquire the semaphore so that this.count doesn't change.
		this.count = this.count + length;
		if (this.count > this.size)
			throw new RuntimeException("Buffer overflow error.");
		countsem.release();
		appendsem.release();
	}

	// Read bytes from the buffer
	public int read(byte[] data) {
		if (data != null)
			return read(data, 0, data.length);
		else
			return 0;
	}

	public int read(byte[] data, int offset, int length) {
		if (data == null)
			return 0;
		if (data.length < offset + length)
			throw new RuntimeException(
					"array index out of bounds. offset + length extends beyond the length of the array.");

		int readlength = 0;

		readsem.acquireUninterruptibly() ;
		// We need to acquire the semaphore so that this.head doesn't change.
		for (int i = 0; i < length; i++) {
			if (i == count)
				break;
			data[i + offset] = buff[(i + head) % this.size];
			readlength++;
		}
		this.head = (readlength + this.head) % this.size;
		countsem.acquireUninterruptibly() ;
		// We need to acquire the semaphore so that this.count doesn't change.
		this.count = this.count - readlength;
		countsem.release();
		readsem.release();

		return readlength;
	}

	public int peek(byte[] data) {
		if (data != null)
			return peek(data, 0, data.length);
		else
			return 0;
	}

	public int peek(byte[] data, int offset, int length) {
		if (data == null)
			return 0;
		if (data.length < offset + length)
			throw new RuntimeException(
					"array index out of bounds. offset + length extends beyond the length of the array.");

		int readlength = 0;

		readsem.acquireUninterruptibly() ;
		// We need to acquire the semaphore so that this.head doesn't change.
		for (int i = 0; i < length; i++) {
			if (i == count)
				break;
			data[i + offset] = buff[(i + head) % this.size];
			readlength++;
		}

		readsem.release();

		return readlength;
	}

	public byte[] readAllBytes() {
		byte[] data = new byte[count];
		try {
			read(data);
		} catch (Exception ex) {
		}
		return data;
	}
	
	//----- below methods added by befoo
	public byte[] dropBefore( byte[] header ) {
		if ( header == null || header.length > count ) return null;
		int ret = seek( header ) ;
		byte[] dropData = null;
		if ( ret > 0 ) {
			dropData = new byte[ret] ;
			read( dropData ) ;
		} else if ( ret < 0 ) {
			dropData = new byte[getCount()] ;
			read( dropData ) ;
		}
		return dropData ;
	}
	
	public int remove(int length) {
		if ( length < 0 ) return 0 ;
		readsem.acquireUninterruptibly() ;
		countsem.acquireUninterruptibly() ;
		int validLength = (length<=count)?length:count ;
		this.head = (validLength + this.head) % this.size;
		this.count = this.count - validLength;
		countsem.release();
		readsem.release();
		return validLength ;
	}
	
	//2017/1/9 add by Jim
	public int clear(){
		return this.remove(getCount());
	}
	
	public int getBufferLength() {
		return buff.length; 
	}
	
	public int seek( byte[] keyword ) {
		if (keyword == null)
			return -1;

		int keyIdx = 0;

		readsem.acquireUninterruptibly() ;
		// We need to acquire the semaphore so that this.head doesn't change.
		for (int i = 0; i < count; i++) {
			byte val = buff[(i + head) % this.size];
			if ( val == keyword[keyIdx++] ) {
				if ( keyIdx == keyword.length ) {
					readsem.release();
					return i-keyword.length+1;
				}
			} else {
				keyIdx=0;
			}
		}

		readsem.release();

		return -1;
	}
	
	public int peek(int idx, byte[] data, int offset, int length) {
		if (data == null)
			return 0;
		if (data.length < offset + length)
			throw new RuntimeException(
					"array index out of bounds. offset + length extends beyond the length of the array.");

		int readlength = 0;

		readsem.acquireUninterruptibly() ;
		// We need to acquire the semaphore so that this.head doesn't change.
		int j=0;
		for (int i = idx; i < idx+length; i++) {
			if (i >= count)
				break;
			data[j+offset] = buff[(i + head) % this.size];
			j++;
			readlength++;
		}

		readsem.release();

		return readlength;		
	}

	private static String getDumpString(byte[] buf) {
		if ( buf == null ) return "\n" ;
		return getDumpString(buf, 0, buf.length) ;
	}
	private static String getDumpString(byte[] buf, int offset, int length ) {
		if ( buf == null ) return "\n" ;
		StringBuffer sb = new StringBuffer(length-offset*3+length/20+1) ;
		for( int i=offset; i<offset+length; i++ ) {
			sb.append(  String.format("%02X ", buf[i] ) ) ;
			if ( (i+1) % 20 == 0 && i != 0 ) {
				sb.append("\n") ;
			}
		}
		if ( length % 20 != 0 )
			sb.append("\n") ;
		return sb.toString() ;
	}
	
	private static void dumpQueue( ByteQueue queue ) {
		byte[] buf = new byte[queue.getCount()] ;
		int size = queue.peek( buf ) ;
		System.out.println("\ndupm Queue:");
		System.out.print( getDumpString(buf,0,size) );
	}
	
	public static void main(String[] p) {

		ByteQueue queue = new ByteQueue(20) ;
		queue.append( "--0123--456789".getBytes() );
		dumpQueue(queue) ;
		
		byte[] header = new byte[] { '-', '-' } ;
		{
			byte[] dropData = queue.dropBefore( header ) ;
			
			dumpQueue(queue) ;
			System.out.println("dropData:") ;
			System.out.print( getDumpString(dropData) ) ;
			System.out.println("------");
		}
		{
			queue.remove(1) ;
			dumpQueue(queue) ;
		}
		{
			byte[] dropData = queue.dropBefore( header ) ;
			
			dumpQueue(queue) ;
			System.out.println("dropData:") ;
			System.out.print( getDumpString(dropData) ) ;
			System.out.println("------");
		}
		{
			queue.remove(1) ;
			dumpQueue(queue) ;
		}
		{
			byte[] dropData = queue.dropBefore( header ) ;
			
			dumpQueue(queue) ;
			System.out.println("dropData:") ;
			System.out.print( getDumpString(dropData) ) ;
			System.out.println("------");
		}
	}
}
