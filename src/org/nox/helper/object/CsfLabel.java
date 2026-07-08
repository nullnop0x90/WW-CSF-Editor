package org.nox.helper.object;

import java.util.ArrayList;
import java.util.List;

/**
 * One CSF label entry.
 *
 * Structure:
 *
 * LBL
 * int stringCount
 * int labelLength
 * char[labelLength]
 * RTS...
 * RTS...
 */
public final class CsfLabel
{

	private String id;

	private final List<CsfValue> values = new ArrayList<>();

	public CsfLabel()
	{
	}

	public void write( BinaryWriter writer )
	{

		writer.writeAscii(CsfConstants.LABEL_MAGIC_TEXT);

		writer.writeIntLE(values.size());

		writer.writeIntLE(id.length());

		writer.writeAscii(id);

		for ( CsfValue value : values )
		{
			value.write(writer);
		}
	}

	// ----------------------------------------------------

	public String getId()
	{
		return id;
	}

	public void setId( String id )
	{
		this.id = id;
	}

	public List<CsfValue> getValues()
	{
		return values;
	}

	public CsfValue getFirstValue()
	{

		if ( values.isEmpty() )
		{
			return null;
		}

		return values.getFirst();
	}

	@Override
	public String toString()
	{

		return id + " = " + (values.isEmpty() ? "" : values.getFirst().getText());
	}

}
