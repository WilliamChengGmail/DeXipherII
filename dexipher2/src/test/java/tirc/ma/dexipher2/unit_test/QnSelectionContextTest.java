package tirc.ma.dexipher2.unit_test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import com.sun.javafx.application.PlatformImpl;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;

import tirc.ma.dexipher2.components.plate.SelectedItem;
import tirc.ma.dexipher2.components.plate.WellTypeDesc;
import tirc.ma.dexipher2.views.assay.QnSelectionContext;

@RunWith(SpringRunner.class)
@SpringBootTest
public class QnSelectionContextTest {
	
	private static final Logger logger = LoggerFactory.getLogger(QnSelectionContextTest.class);

	QnSelectionContext ctx;
	BooleanProperty sampleDisableProperty;
	BooleanProperty standardDisableProperty;
	BooleanProperty controlDisableProperty ;
	BooleanProperty removeDisableProperty;
	BooleanProperty repNumDisableProperty;
	ObjectProperty<Integer> repNumValueProperty;

	@Before
	public void prepare() {

		// enable javafx thread
		PlatformImpl.startup(() -> {});
		
		ctx = new QnSelectionContext();
		
		 sampleDisableProperty = new SimpleBooleanProperty(false);
		 standardDisableProperty = new SimpleBooleanProperty(false);
		 controlDisableProperty = new SimpleBooleanProperty(false);
		 removeDisableProperty =  new SimpleBooleanProperty(false);
		 repNumDisableProperty =  new SimpleBooleanProperty(false);
		repNumValueProperty = new SimpleObjectProperty<Integer>(1);
		
		ctx.sampleDisableProperty = sampleDisableProperty;
		ctx.standardDisableProperty = standardDisableProperty;
		ctx.controlDisableProperty = controlDisableProperty;
		ctx.removeDisableProperty =  removeDisableProperty;
		ctx.repNumDisableProperty =  repNumDisableProperty;
		ctx.repNumValueProperty = repNumValueProperty;
		
		ctx.init();
	}
	
	@After
	public void clear()  {	
	}

	
	@Test
	public void insertSampleItemsTest() {
		repNumValueProperty.set(3);
		SelectedItem item1 = new SelectedItem(WellTypeDesc.SAMPLE_WELL.type(), 0, 2);
		SelectedItem item2 = new SelectedItem(WellTypeDesc.SAMPLE_WELL.type(), 1, 2);
		SelectedItem item3 = new SelectedItem(WellTypeDesc.SAMPLE_WELL.type(), 2, 2);
		
		ctx.setType(WellTypeDesc.SAMPLE_WELL);
		
		//insert insufficient items
		List<SelectedItem> items = new ArrayList<>();
		items.add(item1);
		items.add(item2);
		ctx.insert(items);
		
		Assert.assertSame(QnSelectionContext.lockState, ctx.getCurState());
		Assert.assertTrue(repNumDisableProperty.get());
		Assert.assertFalse(sampleDisableProperty.get());
		Assert.assertTrue(standardDisableProperty.get());
		Assert.assertTrue(controlDisableProperty.get());
		Assert.assertTrue(removeDisableProperty.get());
		
		//insert sufficient item
		items = new ArrayList<>();
		items.add(item3);
		ctx.insert(items);
		
		Assert.assertSame(QnSelectionContext.normalState, ctx.getCurState());
		Assert.assertFalse(repNumDisableProperty.get());
		Assert.assertFalse(sampleDisableProperty.get());
		Assert.assertFalse(standardDisableProperty.get());
		Assert.assertFalse(controlDisableProperty.get());
		Assert.assertFalse(removeDisableProperty.get());
		
	}
	
	@Test
	public void insertStandardItemsTest() {

		repNumValueProperty.set(3);
		SelectedItem item1 = new SelectedItem(WellTypeDesc.STANDARD_WELL.type(), 0, 2);
		SelectedItem item2 = new SelectedItem(WellTypeDesc.STANDARD_WELL.type(), 1, 2);
		SelectedItem item3 = new SelectedItem(WellTypeDesc.STANDARD_WELL.type(), 2, 2);
		
		ctx.setType(WellTypeDesc.STANDARD_WELL);
		
		//insert insufficient items
		List<SelectedItem> items = new ArrayList<>();
		items.add(item1);
		items.add(item2);
		ctx.insert(items);
		
		Assert.assertSame(QnSelectionContext.lockState, ctx.getCurState());
		Assert.assertTrue(repNumDisableProperty.get());
		Assert.assertTrue(sampleDisableProperty.get());
		Assert.assertFalse(standardDisableProperty.get());
		Assert.assertTrue(controlDisableProperty.get());
		Assert.assertTrue(removeDisableProperty.get());
		Assert.assertSame(3, ctx.standardLockRepNum);
		
		//insert sufficient item
		items = new ArrayList<>();
		items.add(item3);
		ctx.insert(items);
		
		Assert.assertSame(QnSelectionContext.normalState, ctx.getCurState());
		Assert.assertFalse(sampleDisableProperty.get());
		Assert.assertFalse(standardDisableProperty.get());
		Assert.assertFalse(controlDisableProperty.get());
		Assert.assertFalse(removeDisableProperty.get());
		Assert.assertTrue(repNumDisableProperty.get());
		Assert.assertSame(3, ctx.standardLockRepNum);
		
	}
	
	@Test
	public void insertControlItemsTest() {

		repNumValueProperty.set(3);
		SelectedItem item1 = new SelectedItem(WellTypeDesc.CONTROL_WELL.type(), 0, 2);
		SelectedItem item2 = new SelectedItem(WellTypeDesc.CONTROL_WELL.type(), 1, 2);
		SelectedItem item3 = new SelectedItem(WellTypeDesc.CONTROL_WELL.type(), 2, 2);
		
		ctx.setType(WellTypeDesc.CONTROL_WELL);
		
		//insert insufficient items
		List<SelectedItem> items = new ArrayList<>();
		items.add(item1);
		items.add(item2);
		ctx.insert(items);
		
		Assert.assertSame(QnSelectionContext.lockState, ctx.getCurState());
		Assert.assertTrue(repNumDisableProperty.get());
		Assert.assertTrue(sampleDisableProperty.get());
		Assert.assertTrue(standardDisableProperty.get());
		Assert.assertFalse(controlDisableProperty.get());
		Assert.assertTrue(removeDisableProperty.get());
		Assert.assertSame(3, ctx.controlLockRepNum);
		
		//insert sufficient item
		items = new ArrayList<>();
		items.add(item3);
		ctx.insert(items);
		
		Assert.assertSame(QnSelectionContext.normalState, ctx.getCurState());
		Assert.assertFalse(sampleDisableProperty.get());
		Assert.assertFalse(standardDisableProperty.get());
		Assert.assertFalse(controlDisableProperty.get());
		Assert.assertFalse(removeDisableProperty.get());
		Assert.assertTrue(repNumDisableProperty.get());
		Assert.assertSame(3, ctx.controlLockRepNum);
		
	}

	@Test
	public void setTypeTest() {
		repNumValueProperty.set(2);
		SelectedItem item1 = new SelectedItem(WellTypeDesc.SAMPLE_WELL.type(), 0, 2);
		SelectedItem item2 = new SelectedItem(WellTypeDesc.SAMPLE_WELL.type(), 1, 2);		
		ctx.setType(WellTypeDesc.SAMPLE_WELL);
		List<SelectedItem> items = Arrays.asList(new SelectedItem[]{item1,item2});
		ctx.insert(items);
		
		repNumValueProperty.set(3);
		SelectedItem sitem1 = new SelectedItem(WellTypeDesc.STANDARD_WELL.type(), 10, 2);
		SelectedItem sitem2 = new SelectedItem(WellTypeDesc.STANDARD_WELL.type(), 11, 2);		
		SelectedItem sitem3 = new SelectedItem(WellTypeDesc.STANDARD_WELL.type(), 12, 2);		
		ctx.setType(WellTypeDesc.STANDARD_WELL);
		List<SelectedItem> sitems = Arrays.asList(new SelectedItem[]{sitem1,sitem2,sitem3});
		ctx.insert(sitems);
		
		repNumValueProperty.set(4);
		SelectedItem citem1 = new SelectedItem(WellTypeDesc.CONTROL_WELL.type(), 20, 2);
		SelectedItem citem2 = new SelectedItem(WellTypeDesc.CONTROL_WELL.type(), 21, 2);		
		SelectedItem citem3 = new SelectedItem(WellTypeDesc.CONTROL_WELL.type(), 22, 2);	
		SelectedItem citem4 = new SelectedItem(WellTypeDesc.CONTROL_WELL.type(), 23, 2);
		ctx.setType(WellTypeDesc.CONTROL_WELL);
		List<SelectedItem> citems = Arrays.asList(new SelectedItem[]{citem1,citem2,citem3,citem4});
		ctx.insert(citems);
		
		ctx.setType(WellTypeDesc.SAMPLE_WELL);
		Assert.assertFalse(repNumDisableProperty.get());
		Assert.assertFalse(sampleDisableProperty.get());
		Assert.assertFalse(standardDisableProperty.get());
		Assert.assertFalse(controlDisableProperty.get());
		Assert.assertFalse(removeDisableProperty.get());
		
		ctx.setType(WellTypeDesc.STANDARD_WELL);
		Assert.assertTrue(repNumDisableProperty.get());
		Assert.assertSame(3, repNumValueProperty.get());
		Assert.assertSame(3, ctx.standardLockRepNum);
		Assert.assertFalse(sampleDisableProperty.get());
		Assert.assertFalse(standardDisableProperty.get());
		Assert.assertFalse(controlDisableProperty.get());
		Assert.assertFalse(removeDisableProperty.get());
		
		ctx.setType(WellTypeDesc.CONTROL_WELL);
		Assert.assertTrue(repNumDisableProperty.get());
		Assert.assertSame(4, repNumValueProperty.get());
		Assert.assertSame(4, ctx.controlLockRepNum);
		Assert.assertFalse(sampleDisableProperty.get());
		Assert.assertFalse(standardDisableProperty.get());
		Assert.assertFalse(controlDisableProperty.get());
		Assert.assertFalse(removeDisableProperty.get());		
	}
	
	
	@Test
	public void deleteItemsTest() {
		
		repNumValueProperty.set(3);
		SelectedItem sitem1 = new SelectedItem(WellTypeDesc.STANDARD_WELL.type(), 10, 2);
		SelectedItem sitem2 = new SelectedItem(WellTypeDesc.STANDARD_WELL.type(), 11, 2);		
		SelectedItem sitem3 = new SelectedItem(WellTypeDesc.STANDARD_WELL.type(), 12, 2);		
		ctx.setType(WellTypeDesc.STANDARD_WELL);
		List<SelectedItem> sitems = Arrays.asList(new SelectedItem[]{sitem1,sitem2,sitem3});
		ctx.insert(sitems);
		
		repNumValueProperty.set(4);
		SelectedItem citem1 = new SelectedItem(WellTypeDesc.CONTROL_WELL.type(), 20, 2);
		SelectedItem citem2 = new SelectedItem(WellTypeDesc.CONTROL_WELL.type(), 21, 2);		
		SelectedItem citem3 = new SelectedItem(WellTypeDesc.CONTROL_WELL.type(), 22, 2);	
		SelectedItem citem4 = new SelectedItem(WellTypeDesc.CONTROL_WELL.type(), 23, 2);
		ctx.setType(WellTypeDesc.CONTROL_WELL);
		List<SelectedItem> citems = Arrays.asList(new SelectedItem[]{citem1,citem2,citem3,citem4});
		ctx.insert(citems);
		
		ctx.setType(WellTypeDesc.STANDARD_WELL);
		Assert.assertTrue(repNumDisableProperty.get());
		Assert.assertSame(3, repNumValueProperty.get());
		
		ctx.delete(sitems, citems);	
		Assert.assertFalse(repNumDisableProperty.get());
		Assert.assertSame(0, ctx.standardLockRepNum);
		Assert.assertFalse(sampleDisableProperty.get());
		Assert.assertFalse(standardDisableProperty.get());
		Assert.assertFalse(controlDisableProperty.get());
		Assert.assertFalse(removeDisableProperty.get());
		
		ctx.setType(WellTypeDesc.CONTROL_WELL);
		Assert.assertTrue(repNumDisableProperty.get());
		Assert.assertSame(4, repNumValueProperty.get());
		
		ctx.delete(citems, new ArrayList<SelectedItem>());
		Assert.assertFalse(repNumDisableProperty.get());
		Assert.assertSame(0, ctx.controlLockRepNum);
		Assert.assertFalse(sampleDisableProperty.get());
		Assert.assertFalse(standardDisableProperty.get());
		Assert.assertFalse(controlDisableProperty.get());
		Assert.assertFalse(removeDisableProperty.get());		
	}
}
