package tirc.lib.comm;

import tirc.lib.comm.codec.CommDispatcher;
import tirc.lib.comm.codec.ICmdCodec;
import tirc.lib.comm.codec.IDataLink;
import tirc.lib.comm.physical.UartPhysical;

public class UartDispatcher extends CommDispatcher{

	public UartDispatcher(ICmdCodec cmdCodec, IDataLink dataLink){
		super(cmdCodec, dataLink, new UartPhysical());
	}

	public void setCOM(String com, int port){
		UartPhysical uart = (UartPhysical)this.physical;
		uart.setCOM(com, port);
	}

}
