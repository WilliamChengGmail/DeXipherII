package tirc.lib.java.transmissiontest;
import tirc.lib.comm.datalink.LosslessDataLink;
import tirc.lib.comm.datalink.LosslessDataLink.CTRL_FLAG;
public class ChecksumwrongDataLink extends NormalDataLink{

	protected byte getCheckSum(byte[] buf, int offset, int size, boolean bTestCheckSumWrong){
		int checksum = 0;
		for( int i=offset; i<(offset+size) ; i++) {
			checksum ^= buf[i] ;
		}
		if(bTestCheckSumWrong)
		{
			checksum = checksum+1;//test NAK package response	
		}
		return (byte)(checksum & 0xFF) ;
	}

	@Override
	protected int send(DataLinkQueueData dlData){
		byte[] packet;
		if(dlData instanceof ResetData){
			logger.debug("==>  RESET sn:" + current_sn) ;
			packet = quickBuild(CTRL_FLAG.RESET.getData(), current_sn);
		}else{
			logger.debug("==>  TRANSMISSION sn:" + current_sn) ;
			packet = new byte[ dlData.datas.length + 5 ] ;
			packet[0] = HEADER ;
			packet[1] = 0 ;
			if(dlData.allowPacketLoss)
				packet[1] = (byte) (packet[1] | (0 << 5)) ; //set ack flag is false
			else
				packet[1] = (byte) (packet[1] | (1 << 5)) ; //set ack flag is true
			packet[1] = (byte) (packet[1] | (dlData.combine << 6)) ; //set combine flag
			packet[1] = (byte) (packet[1] | (dlData.priority << 3 & 0b00011000));
			
			packet[2] = (byte) (current_sn & 0xFF) ;
			packet[3] = (byte) (dlData.datas.length & 0xFF) ;
			System.arraycopy( dlData.datas, 0, packet, 4, dlData.datas.length);
			packet[packet.length-1] = getCheckSum(packet, 1, dlData.datas.length + 3,true); // size + ctrl(1) + sn(1) + size(1)
		}
		return writeToPhysical(packet, 0, packet.length);
	}
	
}
