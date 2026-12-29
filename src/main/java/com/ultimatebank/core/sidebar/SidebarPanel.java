package com.ultimatebank.core.sidebar;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import net.runelite.client.ui.PluginPanel;
import net.runelite.client.ui.components.materialtabs.MaterialTab;
import net.runelite.client.ui.components.materialtabs.MaterialTabGroup;

/**
 * A row of tabs over the open tab's content. The row is hidden when there's only one tab.
 * Must only be touched on the Swing thread.
 */
class SidebarPanel extends PluginPanel
{
	private final SidebarTabs tabs;
	private final JPanel content = new JPanel(new BorderLayout());

	SidebarPanel(SidebarTabs tabs)
	{
		// Each tab scrolls its own content, so the tabs stay in view
		super(false);
		this.tabs = tabs;
		setLayout(new BorderLayout(0, 8));
		setBorder(new EmptyBorder(10, 10, 10, 10));
	}

	/**
	 * Redraws the tab row after a tab was added or removed.
	 */
	void rebuild()
	{
		removeAll();
		add(content, BorderLayout.CENTER);
		if (tabs.all().size() > 1)
		{
			add(tabRow(), BorderLayout.NORTH);
		}
		showSelected();
		revalidate();
		repaint();
	}

	private MaterialTabGroup tabRow()
	{
		MaterialTabGroup row = new MaterialTabGroup();
		row.setLayout(new GridLayout(1, tabs.all().size()));
		for (SidebarTab tab : tabs.all())
		{
			MaterialTab button = new MaterialTab(tab.getName(), row, null);
			button.setHorizontalAlignment(SwingConstants.CENTER);
			row.addTab(button);
			if (tab.equals(tabs.selected()))
			{
				row.select(button);
			}
			// Set after the first select, which only highlights the tab that's already open
			button.setOnSelectEvent(() ->
			{
				tabs.select(tab);
				showSelected();
				return true;
			});
		}
		return row;
	}

	private void showSelected()
	{
		content.removeAll();
		SidebarTab tab = tabs.selected();
		if (tab != null)
		{
			tab.getOnShow().run();
			content.add(tab.getContent(), BorderLayout.CENTER);
		}
		content.revalidate();
		content.repaint();
	}
}
