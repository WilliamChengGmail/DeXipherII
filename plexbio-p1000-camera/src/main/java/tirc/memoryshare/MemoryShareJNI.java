package tirc.memoryshare;

public class MemoryShareJNI {	

	public static native int openFileMapping(int buf_size, String name);
	
	public static native byte[] readMemory(int start, int len);
	
	public static native byte readByte(int idx);
	
	public static native int writeByte(byte data, int idx);
	
	public static native int deinit();
}
