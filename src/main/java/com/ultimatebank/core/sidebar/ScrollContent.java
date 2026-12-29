package com.ultimatebank.core.sidebar;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Rectangle;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.Scrollable;
import javax.swing.ScrollPaneConstants;

/**
 * Scroll content that's always exactly as wide as the sidebar, so nothing is ever cut off on the right.
 */
public class ScrollContent extends JPanel implements Scrollable
{
	private final int unit;

	private ScrollContent(int unit)
	{
		super(new BorderLayout());
		this.unit = unit;
	}

	/**
	 * @param unit pixels to scroll per step, about one row
	 * @return a borderless vertical scroll pane around the component
	 */
	public static JScrollPane scroll(JComponent component, int unit)
	{
		ScrollContent holder = new ScrollContent(unit);
		holder.add(component, BorderLayout.NORTH);
		JScrollPane scroll = new JScrollPane(holder);
		scroll.setBorder(BorderFactory.createEmptyBorder());
		scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
		scroll.getVerticalScrollBar().setUnitIncrement(unit);
		return scroll;
	}

	@Override
	public Dimension getPreferredScrollableViewportSize()
	{
		return getPreferredSize();
	}

	@Override
	public int getScrollableUnitIncrement(Rectangle visible, int orientation, int direction)
	{
		return unit;
	}

	@Override
	public int getScrollableBlockIncrement(Rectangle visible, int orientation, int direction)
	{
		return visible.height;
	}

	@Override
	public boolean getScrollableTracksViewportWidth()
	{
		return true;
	}

	@Override
	public boolean getScrollableTracksViewportHeight()
	{
		return false;
	}
}
