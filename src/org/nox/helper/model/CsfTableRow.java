package org.nox.helper.model;

import org.nox.helper.object.CsfLabel;
import org.nox.helper.object.CsfValue;

public class CsfTableRow
{
	private final int row;

	private final CsfLabel label;

	private final CsfValue value;

	private final int index;

	private final String originalText;

	public CsfTableRow( int row, CsfLabel label, CsfValue value, int index )
	{
		this.row = row;
		this.label = label;
		this.value = value;
		this.index = index;

		// Keep the original text
		this.originalText = value.getText();
	}

	public CsfLabel getLabel()
	{
		return label;
	}

	public CsfValue getValue()
	{
		return value;
	}

	public int getIndex()
	{
		return index;
	}

	public int getRowNumber()
	{
		return row;
	}

	public String getOriginalText()
	{
		return originalText;
	}
}