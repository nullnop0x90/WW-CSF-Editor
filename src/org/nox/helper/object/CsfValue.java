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
	 * Marker gốc 4 ký tự đọc từ file: " rtS"/"WrtS" cho NOX (v2, chữ thường),
	 * " RTS"/"WRTS" cho Command &amp; Conquer (v3, chữ HOA). Được giữ lại để ghi
	 * ra byte-identical bất kể phiên bản. Null nếu value được tạo mới.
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
	 * Read one RTS block.
	 */
	public static CsfValue read( BinaryReader reader )
	{

		String magic = reader.readAscii(4);

		if ( !magic.equalsIgnoreCase(CsfConstants.STRING_MAGIC_TEXT) && !magic.equalsIgnoreCase(CsfConstants.STRING_EXTRA_MAGIC_TEXT) )
		{
			throw new IllegalArgumentException("Invalid string block : " + magic);
		}

		int length = reader.readIntLE();

		String text = decodeXorUtf16(reader.readBytes(length * 2));

		CsfValue value = new CsfValue();

		value.text = text;

		value.rawMarker = magic;

		if ( magic.equalsIgnoreCase(CsfConstants.STRING_EXTRA_MAGIC_TEXT) )
		{
			int extraLength = reader.readIntLE();
			value.extra = reader.readAscii(extraLength);
		}

		return value;
	}

	/**
	 * Write one RTS/WRTS block.
	 *
	 * Marker gốc (hoa/thường) được giữ nguyên để round-trip byte-identical cho
	 * cả CSF v2 (NOX) lẫn v3 (C&amp;C). Value tạo mới thì dùng marker chuẩn.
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

	public String getRawMarker()
	{
		return rawMarker;
	}

	public void setRawMarker( String rawMarker )
	{
		this.rawMarker = rawMarker;
	}

}
