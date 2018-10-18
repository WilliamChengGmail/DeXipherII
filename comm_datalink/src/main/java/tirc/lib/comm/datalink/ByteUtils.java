package tirc.lib.comm.datalink;

public class ByteUtils {

	public static String dumpBytes(byte[] buf, int offset, int size ) {
		StringBuffer sb = new StringBuffer(2048) ;
		for( int i=offset; i<offset+size; i++ ) {
			sb.append( String.format("0x%02X ", buf[i]) ) ;
		}
		return sb.toString() ;
	}

	public static String byteToString(String prefix, byte[] data){
		StringBuilder sb = new StringBuilder(256);
        sb.append(prefix);
        for(int i = 0;i<data.length;i++){
        	sb.append(String.format("0x%02X,", data[i]));
        }
        return sb.toString();
	}


	public static int getBit(byte b, int position)
	{
	   return (b >> position) & 1;
	}


	/**From small to big. ex:(0,3);
	 * @param b
	 * @param from
	 * @param to
	 * @return
	 */
	public static int getBitsToInt(byte b, int from, int to){
		int ret = 0;
		int idx = 0;
		for(int i = from;i<=to;i++){
			int bit = getBit(b, i);
			ret =  (ret  | (bit << idx++)) ;
		}
		return ret;
	}
}
