package org.nox.helper.model;

import java.awt.Color;
import java.awt.Component;

import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

/**
 * Renders the translation-status column as a small coloured circle:
 * green = translated, red = not yet translated.
 *
 * The cell value is a {@link Boolean} (true = translated).
 */
public final class StatusCellRenderer extends DefaultTableCellRenderer
{
	private static final long serialVersionUID = 1L;

	private static final Icon TRANSLATED = new CircleIcon(11, new Color(46, 160, 67));   // green
	private static final Icon UNTRANSLATED = new CircleIcon(11, new Color(211, 47, 47)); // red

	public StatusCellRenderer()
	{
		setHorizontalAlignment(SwingConstants.CENTER);
	}

	@Override
	public Component getTableCellRendererComponent( JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column )
	{
		boolean translated = Boolean.TRUE.equals(value);

		// Pass an empty display value so no text is drawn next to the icon.
		JLabel label = (JLabel) super.getTableCellRendererComponent(table, "", isSelected, hasFocus, row, column);

		label.setIcon(translated ? TRANSLATED : UNTRANSLATED);
		label.setText("");
		label.setToolTipText(translated ? "Translated" : "Not translated");

		return label;
	}
}
