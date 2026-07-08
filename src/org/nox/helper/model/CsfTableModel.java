package org.nox.helper.model;

import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

public class CsfTableModel extends AbstractTableModel
{
	private static final long serialVersionUID = 1L;

	private final List<CsfTableRow> rows = new ArrayList<>();

	public static final int COL_ROW = 0;
	public static final int COL_ID = 1;
	public static final int COL_INDEX = 2;
	public static final int COL_ORIGINAL = 3;
	public static final int COL_TRANSLATION = 4;
	public static final int COL_STATUS = 5;
	public static final int COL_EXTRA = 6;

	private static final String[] COLUMN_NAMES = { "#", "ID", "Index", "Original", "Translation", "Status", "Extra" };

	@Override
	public int getRowCount()
	{
		return rows.size();
	}

	@Override
	public int getColumnCount()
	{
		return COLUMN_NAMES.length;
	}

	@Override
	public String getColumnName( int column )
	{
		return COLUMN_NAMES[column];
	}

	@Override
	public Class<?> getColumnClass( int column )
	{
		// Typed classes so the row sorter orders numbers numerically and the
		// Status column groups by real boolean value (not by "true"/"false").
		return switch ( column )
		{
			case COL_ROW, COL_INDEX -> Integer.class;
			case COL_STATUS -> Boolean.class;
			default -> String.class;
		};
	}

	@Override
	public Object getValueAt( int row, int col )
	{
		CsfTableRow r = rows.get(row);

		return switch ( col )
		{
			case COL_ROW -> r.getRowNumber();
			case COL_ID -> r.getLabel().getId();
			case COL_INDEX -> r.getIndex();
			case COL_ORIGINAL -> r.getOriginalText();
			case COL_TRANSLATION -> r.getValue().getText();
			case COL_STATUS -> isTranslated(r);
			case COL_EXTRA -> r.getValue().getExtra();
			default -> null;
		};
	}

	/**
	 * A row counts as translated when its current text differs from the
	 * original source text.
	 */
	public static boolean isTranslated( CsfTableRow r )
	{
		String current = r.getValue().getText();
		return current != null && !current.equals(r.getOriginalText());
	}

	@Override
	public boolean isCellEditable( int row, int column )
	{
		return column == COL_TRANSLATION;
	}

	@Override
	public void setValueAt( Object value, int row, int column )
	{
		if ( column == COL_TRANSLATION )
		{
			rows.get(row).getValue().setText(value == null ? "" : value.toString());

			fireTableCellUpdated(row, COL_TRANSLATION);

			// Refresh the status indicator in the same row.
			fireTableCellUpdated(row, COL_STATUS);
		}
	}

	public void clear()
	{
		rows.clear();

		fireTableDataChanged();
	}

	public void addRow( CsfTableRow row )
	{
		rows.add(row);

		fireTableRowsInserted(rows.size() - 1, rows.size() - 1);
	}

	public List<CsfTableRow> getRows()
	{
		return rows;
	}
}
