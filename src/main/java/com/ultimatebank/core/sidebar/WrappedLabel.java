package com.ultimatebank.core.sidebar;

import java.awt.Dimension;
import javax.swing.JLabel;
import javax.swing.plaf.basic.BasicHTML;
import javax.swing.text.View;
import net.runelite.client.ui.PluginPanel;

/**
 * An HTML label that asks for the height its wrapped text needs. A plain JLabel asks for the height of unwrapped text
 * until it has been drawn once, which cuts off the last lines.
 */
public class WrappedLabel extends JLabel
{
	/** The narrowest the text gets: inside the panel's border, with a scroll bar */
	private static final int TEXT_WIDTH = PluginPanel.PANEL_WIDTH - 20;

	@Override
	public Dimension getPreferredSize()
	{
		View html = (View) getClientProperty(BasicHTML.propertyKey);
		if (html == null)
		{
			return super.getPreferredSize();
		}
		html.setSize(TEXT_WIDTH, 0);
		int height = (int) Math.ceil(html.getPreferredSpan(View.Y_AXIS));
		return new Dimension(TEXT_WIDTH, height + getInsets().top + getInsets().bottom);
	}
}
