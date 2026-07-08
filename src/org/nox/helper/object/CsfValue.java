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

	/**
	 * The exact 4-char block marker as read from the file: " rtS"/"WrtS" for
	 * NOX (v2, lower case), " RTS"/"WRTS" for Command & Conquer (v3, upper
	 * case). Preserved so the file can be written back byte-for-byte regardless
	 * of version. Null for values created from scratch.
	 */
	private String rawMarker;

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
	 * Write one RTS/WRTS block.
	 *
	 * The original marker case is preserved so both CSF v2 (NOX) and v3 (C&C)
	 * round-trip byte-identically; values created from scratch use the
	 * canonical marker.
	 */
	public void write( BinaryWriter writer )
	{
		boolean hasExtra = extra != null;

		String marker = rawMarker != null
				? rawMarker
				: (hasExtra ? CsfConstants.STRING_EXTRA_MAGIC_TEXT : CsfConstants.STRING_MAGIC_TEXT);

		writer.writeAscii(marker);
		writer.writeIntLE(text.length());
		writer.writeBytes(encodeXorUtf16(text));

		if ( hasExtra )
		{
			writer.writeIntLE(extra.length());
			writer.writeAscii(extra);
		}
	}

	/**
	 * Westwood CSF UTF-16 encoding: every byte XOR 0xFF.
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

	public String getRawMarker()
	{
		return rawMarker;
	}

	public void setRawMarker( String rawMarker )
	{
		this.rawMarker = rawMarker;
	}

}
