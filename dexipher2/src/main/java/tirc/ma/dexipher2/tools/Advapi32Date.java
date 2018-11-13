package tirc.ma.dexipher2.tools;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.sun.jna.platform.win32.WinDef;
import com.sun.jna.platform.win32.WinNT;
import com.sun.jna.platform.win32.Advapi32Util.EventLogIterator;
import com.sun.jna.platform.win32.Advapi32Util.EventLogRecord;

public class Advapi32Date {

	private long maxDateTime;
	private long ChgDateTime;
	private long newDateTime;
	private long local_pretime;
	private long diff_time = 0;
	
	private LocalDateTime preLicenseBuildTime;
	private LocalDateTime preLicenseValidLimitTime;
	private int valid_Day;
	
	private List<Long> timeLogBackward = new ArrayList<Long>();
	
	private int searchRange = 1000;
	
	public Advapi32Date(LocalDateTime buildTime, int validDay) {
		preLicenseBuildTime = buildTime;
		preLicenseValidLimitTime = buildTime.plusDays(validDay);
		valid_Day = validDay;
	}
	
	public Boolean vaildDetectCheck() {
		Boolean result = false;
		VarTimeRecord afterTimeLog = null;
		
		if(LocalDateTime.now().isBefore(preLicenseValidLimitTime)) {
			if(illegalDateCheck()) {
				
				//
				checkEventLogBackwardsTimeLog();
				
				//
				for(int i=0;i<timeLogBackward.size();i++) {
					long nowCheckTime = timeLogBackward.get(i);

					//
					if(UnixTimetoLocalDateTime(nowCheckTime).isAfter(preLicenseValidLimitTime)) {
						if(afterTimeLog==null) {
							if(i!=0)
								afterTimeLog = new VarTimeRecord(nowCheckTime,timeLogBackward.get(i-1));
							else
								afterTimeLog = new VarTimeRecord(nowCheckTime,nowCheckTime);
						}
						else {
							if(nowCheckTime>afterTimeLog.getTimeBefore()) {
								long aftertime = afterTimeLog.getTimeAfter();
								afterTimeLog = new VarTimeRecord(nowCheckTime,aftertime);
							}
						}
					}
					else {
						if(afterTimeLog!=null) {
							if(nowCheckTime<afterTimeLog.getTimeAfter()) {
								if((timeLogBackward.get(i-1)-nowCheckTime)>(afterTimeLog.getvarTime()*0.3)) {
									afterTimeLog = null;
								}
							}
						}
					}
				}
				
				//
				if(afterTimeLog==null)
					result = true;
				else
					result = false; 
			}
			else
				result = false;
		}
		else
			result = false;
		
		// display the Date for log
		//timeLogBackward.forEach(temp->System.out.println(temp));
		
		return result;
	}

	public LocalDateTime DateNowCalculate() {
		if(CheckEventLogIteratorBackwards()) {
			//return UnixTimetoLocalDateTime(maxDateTime + (newDateTime-ChgDateTime));
			return UnixTimetoLocalDateTime(maxDateTime + diff_time);
		}
		else {
			return LocalDateTime.now();
		}
	}
	
	// check the date to generate local license is after than the pre_license be generated. 
	private Boolean illegalDateCheck() {
		LocalDateTime startRangeTime = preLicenseBuildTime.minusDays(1);
		if(LocalDateTime.now().isAfter(startRangeTime))
			return true;
		else
			return false;
	}
	
	// 
	private void checkEventLogBackwardsTimeLog() {
		EventLogIterator iter = new EventLogIterator(null,"System", WinNT.EVENTLOG_BACKWARDS_READ);
		
		try {
			int max = searchRange;
			LocalDateTime recordStartLimit = LocalDateTime.now().minusDays(valid_Day);
			while(iter.hasNext()) {
			
				EventLogRecord record = iter.next();
	            
	            WinDef.DWORD time = record.getRecord().TimeWritten;  
	            long type_time = time.longValue();
	            timeLogBackward.add(type_time);
	            
	            //
	            String date = new java.text.SimpleDateFormat("yyyy/MM/dd HH:mm:ss").format(new java.util.Date(type_time * 1000));
	            //System.out.println("Time:" + date);
	            
	            if((max-- <= 0) || (UnixTimetoLocalDateTime(type_time).isBefore(recordStartLimit))) {
	                break; // shorten test
	            }
	        }
		} finally {
            iter.close();
        }
	}
	
	//
	private LocalDateTime UnixTimetoLocalDateTime(long time) {
		Date date_record = new java.util.Date(time * 1000);
        LocalDateTime Type_Date = LocalDateTime.ofInstant(date_record.toInstant(), ZoneId.systemDefault());
        
        return Type_Date;
	}

	//
	private boolean CheckEventLogIteratorBackwards() {
        
		Boolean Flag = false;
		EventLogIterator iter = new EventLogIterator(null,"System", WinNT.EVENTLOG_BACKWARDS_READ);
		
		// initial the maxDateTime
		maxDateTime = 0;
		local_pretime = 0;
                                                     
        try {
            int max = 1000;
            int lastId = -1;
            while(iter.hasNext()) {

                EventLogRecord record = iter.next();
              
                WinDef.DWORD time = record.getRecord().TimeWritten;  
                long type_time = time.longValue();
                
                //
                String date = new java.text.SimpleDateFormat("yyyy/MM/dd HH:mm:ss").format(new java.util.Date(type_time * 1000));
                System.out.println("Time:" + date);
                
                //
                if(maxDateTime==0) {
                	maxDateTime = type_time;		// initial 
                	newDateTime = type_time;
                	local_pretime = type_time;
                }
                else {
                	if(type_time>maxDateTime) {
                		Flag = true;
                		maxDateTime = type_time;
                		ChgDateTime = local_pretime;
                		
                		diff_time += newDateTime - ChgDateTime;
                		newDateTime = type_time;
                	}
                	local_pretime = type_time;
                }

                lastId = record.getRecordNumber();
                if (max-- <= 0) {
                    break; // shorten test
                }
            }
        } finally {
            iter.close();
        }
        
        return Flag;
	}

	//
	private class VarTimeRecord {
		
		private long varTimeBefore;
		private long varTimeAfter;
		private long varTime;
		private Boolean jumpDir;
		
		public VarTimeRecord(long before, long after) {
			
			//
			varTimeBefore 	= before;
			varTimeAfter	= after;
			
			//
			if(before>=after) {
				jumpDir = false;		// turn down the time setting
				varTime = before - after;
			}
			else {
				jumpDir = true;			// turn up the time setting
				varTime = after - before;
			}
		}
		
		public long getTimeBefore() {
			return varTimeBefore;
		}
		
		public long getTimeAfter() {
			return varTimeAfter;
		}
		
		public Boolean getJumpDir() {
			return jumpDir;
		}
		
		public long getvarTime() {
			return varTime;
		}
	}
	
	public static void main(String[] args) {
		Advapi32Date obj = new Advapi32Date(LocalDateTime.now(), 7);
		obj.vaildDetectCheck();
		
		System.out.println("result:" + obj.vaildDetectCheck());
	}
}
