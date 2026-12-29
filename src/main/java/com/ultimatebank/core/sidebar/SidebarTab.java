package com.ultimatebank.core.sidebar;

import javax.swing.JComponent;
import lombok.Value;

/**
 * One tab of the plugin's {@link Sidebar} panel.
 */
@Value
public class SidebarTab
{
	/** Text on the tab; unique in the sidebar */
	String name;
	/** Tabs go left to right by this, lowest first */
	int order;
	/** What the tab shows. Several tabs may share one component. */
	JComponent content;
	/** Runs on the Swing thread each time the tab is opened, e.g. to switch what a shared component shows */
	Runnable onShow;
}
