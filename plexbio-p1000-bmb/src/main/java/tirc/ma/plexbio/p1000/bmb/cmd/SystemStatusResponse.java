package tirc.ma.plexbio.p1000.bmb.cmd;

import tirc.lib.comm.codec.ByteArrayConverter;
import tirc.lib.comm.codec.ResponseCommand;
import tirc.lib.comm.codec.Command;

@ResponseCommand( cmdID="03" )
public class SystemStatusResponse extends Command {

	private int pcbVersion ;
	private int fluorescenceLedTemperature ;
	private long operationHour ;

	public int getPcbVersion() {
		return pcbVersion;
	}

	public void setPcbVersion(int pcbVersion) {
		this.pcbVersion = pcbVersion;
	}

	public int getFluorescenceLedTemperature() {
		return fluorescenceLedTemperature;
	}

	public void setFluorescenceLedTemperature(int fluorescenceLedTemperature) {
		this.fluorescenceLedTemperature = fluorescenceLedTemperature;
	}

	public long getOperationHour() {
		return operationHour;
	}

	public void setOperationHour(long operationHour) {
		this.operationHour = operationHour;
	}

	@Override
	public byte[] encode() {
		byte[] buf = new byte[16];
		ByteArrayConverter payload = new ByteArrayConverter( buf, 0, buf.length ) ;
		payload.set1Byte(0, getPcbVersion() );
		payload.set1Byte(1, getFluorescenceLedTemperature() ) ;
		payload.set3Byte(2, getOperationHour() );
		return buf;
	}

	@Override
	public void decode(byte[] buf, int offset, int size) {
		ByteArrayConverter payload = new ByteArrayConverter( buf, offset, size ) ;
		setPcbVersion(payload.get1ByteUnsigned(0)) ;
		setFluorescenceLedTemperature(payload.get1ByteUnsigned(1)) ;
		setOperationHour(payload.get3ByteUnsigned(2)) ;
	}

	@Override
	public String attributeDump() {
		StringBuilder sb = new StringBuilder(256) ;
		sb.append( "pcbVersion=" + pcbVersion );
		sb.append( ",fluorescenceLedTemperature=" + fluorescenceLedTemperature );
		sb.append( ",operationHour=" + operationHour );
		return sb.toString();
	}

}
