package tirc.lib.comm.physical;

import java.util.Arrays;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jssc.SerialPort;
import jssc.SerialPortEvent;
import jssc.SerialPortEventListener;
import jssc.SerialPortException;
import tirc.lib.comm.codec.Event;
import tirc.lib.comm.codec.IDataLink;
import tirc.lib.comm.codec.IPhysical;
import tirc.lib.comm.datalink.ByteUtils;

public class UartPhysical implements IPhysical, SerialPortEventListener  {
	
	private final static Logger logger = LoggerFactory.getLogger(UartPhysical.class);
	
	private SerialPort serialPort;
	private IDataLink dataLink;
	private String portName;
	private int baudRate;
	private boolean isOpened = false ;
	//private int receiveCount = 0;

	public UartPhysical() {}

	public void setCOM(String portName, int baudRate) {
		this.portName = portName;
		this.baudRate = baudRate;
	}
	
	@Override
	public int open() {
		if ( isOpened == true ) 
			return 0;
		serialPort = new SerialPort(this.portName);
		try {
			serialPort.openPort();		
			serialPort.setParams(baudRate, 
								SerialPort.DATABITS_8, 
								SerialPort.STOPBITS_1, 
								SerialPort.PARITY_NONE);
			serialPort.setFlowControlMode(SerialPort.FLOWCONTROL_NONE);
			serialPort.addEventListener(this, SerialPort.MASK_RXCHAR);
			isOpened = true ;
			logger.trace("[UART_PHYSICAL] start.");
			return 0;
		} catch (SerialPortException e) {
			logger.error("Exception: " + e.getMessage());	
			if(dataLink != null)
				dataLink.onPhysicalEvent(Event.ErrorException);
			return -1;
		}
	}
	
	@Override
	public int close() {
		if ( isOpened == true ) {
			try {
				serialPort.closePort() ;
				isOpened = false ;
				logger.trace("[UART_PHYSICAL] exit.");
				return 0;
			} catch (Exception ex) { 
				ex.printStackTrace();
				if(dataLink != null)
					dataLink.onPhysicalEvent(Event.ErrorException);
				return -1;
			}
		}
		return 0;
	}

	@Override
	public void serialEvent(SerialPortEvent event) {
		if(event.isRXCHAR() && event.getEventValue() > 0) {			
            try {
                byte buffer[] = serialPort.readBytes(event.getEventValue());
                logger.trace(ByteUtils.byteToString("Received response: ", buffer));
                //receiveCount++;
                if(dataLink != null)
                	dataLink.read(buffer, 0, buffer.length);
                //logger.debug("receiveCount:" + receiveCount);
            }
            catch (SerialPortException ex) {
            	logger.error("Error in receiving string from COM-port: " + ex.getMessage());
            	if(dataLink != null)
    				dataLink.onPhysicalEvent(Event.ErrorException);
            }
        }
	}
	
	@Override
	public void setDataLink(IDataLink dataLink) {
		this.dataLink = dataLink;
	}

	@Override
	public synchronized int write(byte[] buf, int offset, int size) {
		if ( isOpened == true ) {
			try {
				logger.trace(ByteUtils.byteToString("Send data: ", buf));
				if(offset != 0 || size != buf.length)
					buf = Arrays.copyOfRange(buf, offset, offset + size);
				if(serialPort.writeBytes(buf))
					return 0;
				else{
					if(dataLink != null)
						dataLink.onPhysicalEvent(Event.Physical_Send_Failed);
					return -1;
				}
			} catch(Exception ex) {
				if(dataLink != null)
					dataLink.onPhysicalEvent(Event.Physical_Send_Failed);
				return -1;
			}
		}else{
			if(dataLink != null)
				dataLink.onPhysicalEvent(Event.Physical_Not_Opened);
			throw new RuntimeException("Send data exception: Port is not opened");
		}
	}
}