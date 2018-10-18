package tirc.lib.c.transmissiontest;
import tirc.lib.comm.datalink.ByteUtils;
import tirc.lib.comm.datalink.LosslessDataLink;
import tirc.lib.comm.datalink.LosslessDataLink.CTRL_FLAG;
public class DropDataLink extends NormalDataLink{

	protected int writeToPhysical(byte[] packet, int offset, int size,boolean bAddmorewordfordrop){
		//send msg, reset send timer
		keepAliveTimer.send_reset();
		if(bAddmorewordfordrop)
		{
			byte[] newPacket = new byte[size+4];
			newPacket[0] = (byte)0xFA;
			newPacket[1] = (byte) (CTRL_FLAG.ACK.getData() & 0b00000111) ;
			newPacket[2] = (byte)3;
			newPacket[3] = (byte)0;		
			System.arraycopy(packet, 0, newPacket, 4, size);
			logger.warn("== send data111 : {}", ByteUtils.dumpBytes(newPacket, 0, newPacket.length ) ) ;
			return physical.write(newPacket, 0, newPacket.length);
		}
		else
		{
			logger.warn("== send data111 : {}", ByteUtils.dumpBytes(packet, offset, size ) ) ;
			return physical.write(packet, offset, size);
		}
	}
	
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
			packet[packet.length-1] = getCheckSum(packet, 1, dlData.datas.length + 3); // size + ctrl(1) + sn(1) + size(1)
		}
		if(dlData instanceof ResetData)
		{
			return writeToPhysical(packet, 0, packet.length);
		}
		else
		{
			return writeToPhysical(packet, 0, packet.length,true);
		}
	}	
	
	
	
}
