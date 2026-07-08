package org.nox.helper.object;

/**
 * Represents one translated string.
 *
 * A label may contain one or more values.
 */
public final class CsfValue
{

	private String text;

	/**
	 * Optional extra value.
	 *
	 * Only used by WRTS blocks.
	 */
	private String extra;

	public CsfValue()
	{
	}

	public CsfValue( String text )
	{
		this.text = text;
	}

	public CsfValue( String text, String extra )
	{
		this.text = text;
		this.extra = extra;
	}

	/**
	 * Read one RTS block.
	 */
	public static CsfValue read( BinaryReader reader )
	{

		String magic = reader.readAscii(4);

		if ( !magic.equals(CsfConstants.STRING_MAGIC_TEXT) && !magic.equals(CsfConstants.STRING_EXTRA_MAGIC_TEXT) )
		{
			throw new IllegalArgumentException("Invalid string block : " + magic);
		}

		int length = reader.readIntLE();

		String text = decodeXorUtf16(reader.readBytes(length * 2));

		CsfValue value = new CsfValue();

		value.text = text;

		if ( magic.equals("WRTS") )
		{
			// int extraLength = reader.readIntLE();
			// value.extra = decodeXorUtf16(reader.readBytes(extraLength * 2));
			
			int extraLength = reader.readIntLE();
			value.extra = reader.readAscii(extraLength);
		}

		return value;
	}

	/**
	 * Write one RTS block.
	 */
	public void write( BinaryWriter writer )
	{
		if ( extra == null )
		{
			writer.writeAscii(CsfConstants.STRING_MAGIC_TEXT);
			writer.writeIntLE(text.length());
			writer.writeBytes(encodeXorUtf16(text));
		}
		else
		{
			// writer.writeAscii("WRTS");
			writer.writeAscii(CsfConstants.STRING_EXTRA_MAGIC_TEXT);
			writer.writeIntLE(text.length());
			writer.writeBytes(encodeXorUtf16(text));
			// writer.writeIntLE(extra.length());
			// writer.writeBytes(encodeXorUtf16(extra));
			writer.writeIntLE(extra.length());
			writer.writeAscii(extra);
		}
	}

	/**
	 * Westwood CSF UTF16 decoding.
	 *
	 * Every byte is XOR 0xFF.
	 */
	private static String decodeXorUtf16( byte[] bytes )
	{

		byte[] copy = bytes.clone();

		for ( int i = 0; i < copy.length; i++ )
		{
			copy[i] ^= (byte) 0xFF;
		}

		return new String(copy, java.nio.charset.StandardCharsets.UTF_16LE);
	}

	/**
	 * Westwood CSF UTF16 encoding.
	 */
	private static byte[] encodeXorUtf16( String text )
	{

		byte[] bytes = text.getBytes(java.nio.charset.StandardCharsets.UTF_16LE);

		for ( int i = 0; i < bytes.length; i++ )
		{
			bytes[i] ^= (byte) 0xFF;
		}

		return bytes;
	}

	// --------------------------------------------------------------------
	// Getter / Setter
	// --------------------------------------------------------------------

	public String getText()
	{
		return text;
	}

	public void setText( String text )
	{
		this.text = text;
	}

	public String getExtra()
	{
		return extra;
	}

	public void setExtra( String extra )
	{
		this.extra = extra;
	}

}