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

	public static CsfLabel read( BinaryReader reader )
	{

		String magic = reader.readAscii(4);

		if ( !CsfConstants.LABEL_MAGIC_TEXT.equals(magic) )
		{
			throw new IllegalArgumentException("Expected LBL block, got: " + magic);
		}

		int valueCount = reader.readIntLE();

		int labelLength = reader.readIntLE();

		String id = reader.readAscii(labelLength);

		CsfLabel label = new CsfLabel();

		label.id = id;

		for ( int i = 0; i < valueCount; i++ )
		{
			label.values.add(CsfValue.read(reader));
		}

		return label;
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