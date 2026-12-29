package com.ultimatebank.core.sidebar;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Which tabs the sidebar has and which one is open. No Swing, so it can be unit tested.
 */
class SidebarTabs
{
	private final List<SidebarTab> tabs = new ArrayList<>();
	private SidebarTab selected;

	/**
	 * Adding a tab never changes which one is open, unless it's the first.
	 *
	 * @return false if it was already there
	 */
	boolean add(SidebarTab tab)
	{
		if (tabs.contains(tab))
		{
			return false;
		}
		tabs.add(tab);
		tabs.sort(Comparator.comparingInt(SidebarTab::getOrder));
		if (selected == null)
		{
			selected = tab;
		}
		return true;
	}

	/**
	 * Removing the open tab opens the first one left.
	 *
	 * @return false if it wasn't there
	 */
	boolean remove(SidebarTab tab)
	{
		if (!tabs.remove(tab))
		{
			return false;
		}
		if (tab.equals(selected))
		{
			selected = tabs.isEmpty() ? null : tabs.get(0);
		}
		return true;
	}

	void select(SidebarTab tab)
	{
		if (tabs.contains(tab))
		{
			selected = tab;
		}
	}

	/**
	 * @return the open tab, or null if there are none
	 */
	SidebarTab selected()
	{
		return selected;
	}

	List<SidebarTab> all()
	{
		return Collections.unmodifiableList(tabs);
	}
}
