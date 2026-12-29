package com.ultimatebank.core.sidebar;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import javax.inject.Inject;
import javax.inject.Singleton;
import javax.swing.SwingUtilities;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;

/**
 * The plugin's one sidebar button. Features add their tabs to it; the button is only there while it has a tab.
 * Safe to call from any thread.
 */
@Singleton
public class Sidebar
{
	private final ClientToolbar clientToolbar;
	/** The rest is only touched on the Swing thread */
	private final SidebarTabs tabs = new SidebarTabs();
	private SidebarPanel panel;
	private NavigationButton button;

	@Inject
	Sidebar(ClientToolbar clientToolbar)
	{
		this.clientToolbar = clientToolbar;
	}

	/**
	 * Adds a tab. Does nothing if it's already there.
	 */
	public void add(SidebarTab tab)
	{
		SwingUtilities.invokeLater(() ->
		{
			if (tabs.add(tab))
			{
				sync();
			}
		});
	}

	/**
	 * Removes a tab, and the sidebar button with the last one. Does nothing if it isn't there.
	 */
	public void remove(SidebarTab tab)
	{
		SwingUtilities.invokeLater(() ->
		{
			if (tabs.remove(tab))
			{
				sync();
			}
		});
	}

	private void sync()
	{
		if (tabs.all().isEmpty())
		{
			clientToolbar.removeNavigation(button);
			button = null;
			panel = null;
			return;
		}
		boolean opening = panel == null;
		if (opening)
		{
			panel = new SidebarPanel(tabs);
			button = NavigationButton.builder()
				.tooltip("Luk's Odd Bank Space Saver")
				.icon(createIcon())
				.priority(8)
				.panel(panel)
				.build();
		}
		panel.rebuild();
		if (opening)
		{
			clientToolbar.addNavigation(button);
		}
	}

	/**
	 * A small chest icon, drawn rather than shipped as a PNG.
	 */
	private static BufferedImage createIcon()
	{
		BufferedImage icon = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = icon.createGraphics();
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g.setColor(new Color(120, 72, 32));
		g.fillRoundRect(1, 4, 14, 11, 3, 3);
		g.setColor(new Color(160, 100, 48));
		g.fillRoundRect(1, 2, 14, 5, 3, 3);
		g.setColor(new Color(255, 200, 0));
		g.fillRect(7, 6, 2, 4);
		g.dispose();
		return icon;
	}
}
