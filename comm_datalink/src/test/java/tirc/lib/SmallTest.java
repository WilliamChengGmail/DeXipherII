package tirc.lib;

import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import tirc.lib.comm.datalink.ByteUtils;

@RunWith(SpringRunner.class)
@SpringBootTest
public class SmallTest {

	
	public void bitTest() {
		
		byte a = 0;
		//a = (byte) (a  | (1 << 0)) ;
		//a = (byte) (a  | (1 << 1)) ;
		
		a = 7 & 0b00000111;
		System.out.println(Integer.toBinaryString(7));
		System.out.println(a);
		int ret = ByteUtils.getBitsToInt(a, 0, 3);
		System.out.println(ret);
		assertTrue(true);
	}	
	
	@Test
	public void bitTest2(){
		
		byte a = 0;
		a = 3 << 3 & 0b00011000;
		System.out.println(Integer.toBinaryString(3 << 3));
		System.out.println(a);
		int ret = ByteUtils.getBitsToInt(a, 0, 3);
		System.out.println(ret);
		assertTrue(true);
	}
}
