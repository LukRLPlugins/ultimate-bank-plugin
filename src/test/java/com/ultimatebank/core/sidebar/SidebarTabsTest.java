package com.ultimatebank.core.sidebar;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.List;
import org.junit.Test;

public class SidebarTabsTest
{
	private final SidebarTab savings = tab("Savings", 0);
	private final SidebarTab items = tab("Items", 1);
	private final SidebarTab history = tab("History", 2);
	private final SidebarTabs tabs = new SidebarTabs();

	private static SidebarTab tab(String name, int order)
	{
		return new SidebarTab(name, order, null, () -> { });
	}

	@Test
	public void keepsTabsInOrderWhateverOrderTheyreAddedIn()
	{
		tabs.add(history);
		tabs.add(savings);
		tabs.add(items);
		assertEquals(List.of(savings, items, history), tabs.all());
	}

	@Test
	public void opensTheFirstTabAddedAndKeepsItOpen()
	{
		assertNull(tabs.selected());
		tabs.add(items);
		tabs.add(savings);
		assertEquals(items, tabs.selected());
	}

	@Test
	public void addingOrRemovingTwiceDoesNothing()
	{
		assertTrue(tabs.add(savings));
		assertFalse(tabs.add(savings));
		assertEquals(1, tabs.all().size());
		assertTrue(tabs.remove(savings));
		assertFalse(tabs.remove(savings));
	}

	@Test
	public void removingTheOpenTabOpensTheFirstOneLeft()
	{
		tabs.add(savings);
		tabs.add(items);
		tabs.add(history);
		tabs.select(history);
		tabs.remove(history);
		assertEquals(savings, tabs.selected());
	}

	@Test
	public void removingAnotherTabKeepsTheOpenOne()
	{
		tabs.add(savings);
		tabs.add(items);
		tabs.select(items);
		tabs.remove(savings);
		assertEquals(items, tabs.selected());
	}

	@Test
	public void nothingIsOpenOnceEveryTabIsGone()
	{
		tabs.add(savings);
		tabs.remove(savings);
		assertNull(tabs.selected());
		assertTrue(tabs.all().isEmpty());
	}

	@Test
	public void cantOpenATabThatIsntThere()
	{
		tabs.add(savings);
		tabs.select(items);
		assertEquals(savings, tabs.selected());
	}
}
