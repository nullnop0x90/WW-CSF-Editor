package org.nox.helper.object;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Represents one CSF file.
 *
 * A CSF file contains:
 *
 * - Header
 * - Ordered labels
 * - Fast lookup table
 */
public final class CsfFile
{

	private CsfHeader header;

	/**
	 * Keep original order.
	 */
	private final List<CsfLabel> labels = new ArrayList<>();

	/**
	 * Fast lookup.
	 */
	private final Map<String, CsfLabel> lookup = new LinkedHashMap<>();

	public CsfFile()
	{
	}

	// ----------------------------------------------------------------------
	// Header
	// ----------------------------------------------------------------------

	public CsfHeader getHeader()
	{
		return header;
	}

	public void setHeader( CsfHeader header )
	{
		this.header = header;
	}

	// ----------------------------------------------------------------------
	// Labels
	// ----------------------------------------------------------------------

	public void add( CsfLabel label )
	{

		if ( label == null )
		{
			throw new NullPointerException();
		}

		labels.add(label);

		lookup.put(label.getId(), label);
	}

	public boolean contains( String id )
	{

		return lookup.containsKey(id);
	}

	public CsfLabel get( String id )
	{

		return lookup.get(id);
	}

	public boolean remove( String id )
	{

		CsfLabel label = lookup.remove(id);

		if ( label == null )
		{
			return false;
		}

		labels.remove(label);

		return true;
	}

	public void clear()
	{

		labels.clear();

		lookup.clear();
	}

	public int size()
	{

		return labels.size();
	}

	public boolean isEmpty()
	{

		return labels.isEmpty();
	}

	public List<CsfLabel> getLabels()
	{

		return labels;
	}

	// ----------------------------------------------------------------------
	// Statistics
	// ----------------------------------------------------------------------

	public int getLabelCount()
	{

		return labels.size();
	}

	public int getStringCount()
	{

		int count = 0;

		for ( CsfLabel label : labels )
		{

			count += label.getValues().size();
		}

		return count;
	}

	/**
	 * Synchronize header before saving.
	 */
	public void updateHeader()
	{

		if ( header == null )
		{
			return;
		}

		header.setLabelCount(getLabelCount());

		header.setStringCount(getStringCount());
	}

	public String getText( String id )
	{

		CsfLabel label = lookup.get(id);

		if ( label == null )
		{
			return null;
		}

		if ( label.getValues().isEmpty() )
		{
			return null;
		}

		return label.getValues().getFirst().getText();
	}

	public boolean setText( String id, String text )
	{

		CsfLabel label = lookup.get(id);

		if ( label == null )
		{
			return false;
		}

		if ( label.getValues().isEmpty() )
		{
			return false;
		}

		label.getValues().getFirst().setText(text);

		return true;
	}

	public CsfLabel getLabel( String id )
	{
		return lookup.get(id);
	}

	@Override
	public String toString()
	{

		return "CSF Labels = " + labels.size();
	}

}