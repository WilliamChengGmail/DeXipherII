package tirc.lib.comm.codec;

import java.util.Arrays;

public class ByteArrayConverter {
	private byte[] buf ;
	private int offset ;
	private int length ;
	private int lastIdx ;

	public ByteArrayConverter( byte[] buf ) {
		this( buf, 0, buf.length ) ;
	}

	public ByteArrayConverter( byte[] buf, int offset, int length ) {
		this.buf = buf ;
		this.offset = offset ;
		this.length = length ;
		this.lastIdx = offset + length-1 ;
		if ( offset<0 || length<=0 || offset+length > buf.length )
			throw new RuntimeException( "index out off range" );
	}

	public synchronized void fill( byte value ) {
		Arrays.fill( buf, offset, lastIdx+1, value ) ;
	}

	private void checkRange( int idx, int length ) {
		if ( idx<0 || (idx+length)>this.length )
			throw new RuntimeException("index out off range");
	}

	public synchronized void set1Byte( int idx, int value ) {
		checkRange(idx, 1) ;
		buf[idx+offset] = (byte) value ;
	}

	public byte get1ByteSigned( int idx ) {
		checkRange(idx, 1) ;
		return buf[idx+offset] ;
	}

	public int get1ByteUnsigned( int idx ) {
		checkRange(idx, 1) ;
		return (buf[idx+offset] & 0x000000ff) ;
	}

	public synchronized void set2Byte( int idx, int value ) {
		checkRange(idx, 2) ;
        for (int i = 2-1; i>=0; i--) {
            buf[idx+offset+i] = (byte) (value & 0x000000ff);
            value >>= 8;
        }
	}

	public synchronized void set3Byte( int idx, long value ) {
		checkRange(idx, 3) ;
        for (int i = 3-1; i>=0; i--) {
            buf[idx+offset+i] = (byte) (value & 0x000000ff);
            value >>= 8;
        }
	}

	public synchronized void setBytes( int idx, byte[] data, int offset, int length ) {
		checkRange(idx, length ) ;
		System.arraycopy(data, offset, buf, idx+this.offset, length) ;
	}

	public void getBytes( int idx, byte[] buf, int offset, int length ) {
		checkRange(idx, length) ;
		System.arraycopy(this.buf, idx+this.offset, buf, offset, length ) ;
	}

	public byte[] getBytes( int idx, int length ) {
		checkRange(idx, length) ;
		byte[] newBuf = new byte[length] ;
		System.arraycopy(buf, idx+this.offset, newBuf, 0, length ) ;
		return newBuf;
	}

	public int get2ByteUnsigned( int idx ) {
		checkRange(idx, 2) ;
		int ret =0;
        for (int i = 0; i < 2; i++) {
            ret <<= 8;
            ret |= (buf[idx+offset+i] & 0x000000ff);
          }
		return ret ;
	}

	public short get2ByteSigned( int idx ) {
		checkRange(idx, 2) ;
		short ret =0;
        for (int i = 0; i < 2; i++) {
            ret <<= 8;
            ret |= (buf[idx+offset+i] & 0x000000ff);
          }
		return ret ;
	}

	public synchronized void set4Byte( int idx, long value ) {
		checkRange(idx, 4) ;
        for (int i = 4-1; i>=0; i--) {
            buf[idx+offset+i] = (byte) (value & 0x000000ff);
            value >>= 8;
        }
	}

	public int get3ByteSigned( int idx ) {
		checkRange(idx, 3) ;
		int ret =0;
        for (int i = 0; i < 3; i++) {
            ret <<= 8;
            ret |= (buf[idx+offset+i] & 0x000000ff);
          }
		return ret ;
	}

	public long get3ByteUnsigned( int idx ) {
		checkRange(idx, 3) ;
		long ret =0;
        for (int i = 0; i < 3; i++) {
            ret <<= 8;
            ret |= (buf[idx+offset+i] & 0x000000ff);
          }
		return ret ;
	}

	public int get4ByteSigned( int idx ) {
		checkRange(idx, 4) ;
		int ret =0;
        for (int i = 0; i < 4; i++) {
            ret <<= 8;
            ret |= (buf[idx+offset+i] & 0x000000ff);
          }
		return ret ;
	}

	public long get4ByteUnsigned( int idx ) {
		checkRange(idx, 4) ;
		long ret =0;
        for (int i = 0; i < 4; i++) {
            ret <<= 8;
            ret |= (buf[idx+offset+i] & 0x000000ff);
          }
		return ret ;
	}

	public byte[] getAllBytes() {
		return buf ;
	}

	public int getAllLength() {
		return buf.length;
	}

	public synchronized byte byteCheckSum() {
		byte ret =0;
		for( int i=offset; i<length; i++ )
			ret += buf[i] ;
		return ret ;
	}

	public synchronized void dump() {
		for ( int i=0; i<buf.length; i++ ) {
			System.out.printf("%02X ",buf[i]) ;
		}
		System.out.println();
	}

	public static void main(String[] args) {
		ByteArrayConverter payload = new ByteArrayConverter( new byte[12], 2, 8 );
		payload.dump();
		payload.fill( (byte) 0xFF ) ;
		payload.dump();
		payload.set1Byte(0, 0x33 ) ;
		payload.set1Byte(7, 0x33 ) ;
		payload.dump();
		payload.set4Byte( 0, 0xFFFFFFFF) ;
		payload.set4Byte( 4, -56) ;
		System.out.println( payload.get4ByteUnsigned(0) + "," + payload.get4ByteSigned(4));
		payload.dump();

		payload.set2Byte( 0, 65535) ;
		payload.set2Byte( 4, -3) ;
		System.out.println( payload.get2ByteUnsigned(0) + "," + payload.get2ByteSigned(4));
		payload.dump();

		payload.set1Byte( 0, 0xFF ) ;
		payload.set1Byte( 4, -3) ;
		System.out.println( payload.get1ByteUnsigned(0) + "," + payload.get1ByteSigned(4));
		payload.dump();
	}
}
