package tirc.lib.java.transmissiontest;
import tirc.lib.comm.UartDispatcher;
import tirc.lib.comm.codec.ICmdCodec;
import tirc.lib.comm.codec.IDataLink;
public class PressureUartDispatcher extends UartDispatcher{
	public PressureUartDispatcher(ICmdCodec cmdCodec, IDataLink dataLink) {
		super(cmdCodec, dataLink);
		// TODO Auto-generated constructor stub
	}
}
