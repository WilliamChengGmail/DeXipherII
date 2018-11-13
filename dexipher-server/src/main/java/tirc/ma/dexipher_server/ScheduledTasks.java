package tirc.ma.dexipher_server;

import java.text.SimpleDateFormat;
import java.time.LocalDateTime;

import javax.annotation.Resource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import tirc.ma.dexipher_model.RawAssayModel;
import tirc.tool.rdbasst.ObjectConverter;

//@Component
//public class ScheduledTasks {
//
//    private static final Logger log = LoggerFactory.getLogger(ScheduledTasks.class);
//
//    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("HH:mm:ss");
//    @Resource RawAssayModel rawAssayModel;
//    
//    @Scheduled(fixedRate = 3600000) //check expired assay per hour
//    public void checkAssayExpired() {
//    	rawAssayModel.checkAssayExpired(null);
//        log.info("Check Assay Expired !  {}", ObjectConverter.convert(LocalDateTime.now(), String.class));
//    }
//    
//}