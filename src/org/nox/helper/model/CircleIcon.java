package org.nox.helper.model;

import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.Icon;

/**
 * A small filled circle icon, used to mark the translation status of a row.
 */
public final class CircleIcon implements Icon
{
	private final int diameter;

	private final Color color;

	public CircleIcon( int diameter, Color color )
	{
		this.diameter = diameter;
		this.color = color;
	}

	@Override
	public int getIconWidth()
	{
		return diameter;
	}

	@Override
	public int getIconHeight()
	{
		return diameter;
	}

	@Override
	public void paintIcon( Component c, Graphics g, int x, int y )
	{
		Graphics2D g2 = (Graphics2D) g.create();
		try
		{
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setColor(color);
			g2.fillOval(x, y, diameter, diameter);
		}
		finally
		{
			g2.dispose();
		}
	}
}
