package tirc.lib.copy;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.util.Arrays;

import org.junit.Before;
import org.junit.Test;

import tirc.lib.json.Config;

public class TestCopy {

	@Test
	public void testCopy1Level() {
		ClassA instanceA1 = new ClassA();
		instanceA1.a = 5;
		instanceA1.setVer(2);
		ClassA instanceA2 = new ClassA();
		instanceA2.a = 10;
		instanceA2.setVer(7);
		instanceA1.copy(instanceA2);
		assertEquals(instanceA1.a, instanceA2.a);
		assertEquals(instanceA1.getVer(), instanceA2.getVer());
	}
	
	@Test
	public void testCopy2Level() {
		ClassB instanceB1 = new ClassB();
		instanceB1.a = 4;
		instanceB1.b = 5;
		instanceB1.setVer(2);
		ClassB instanceB2 = new ClassB();
		instanceB2.a = 8;
		instanceB2.b = 10;
		instanceB2.setVer(7);
		instanceB1.copy(instanceB2);
		assertEquals(instanceB1.a, instanceB2.a);
		assertEquals(instanceB1.b, instanceB2.b);
		assertEquals(instanceB1.getVer(), instanceB2.getVer());
	}
}
