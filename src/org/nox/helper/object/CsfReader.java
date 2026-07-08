package org.nox.helper.object;

import java.nio.charset.StandardCharsets;

/**
 * Reads a Westwood CSF file.
 */
public final class CsfReader
{

	private final BinaryReader reader;

	public CsfReader( byte[] data )
	{
		this.reader = new BinaryReader(data);
	}

	/**
	 * Read complete CSF.
	 */
	public CsfFile read()
	{

		CsfFile file = new CsfFile();

		CsfHeader header = readHeader();

		
		file.setHeader(header);

		for ( int i = 0; i < header.getLabelCount(); i++ )
		{
			try
			{
				file.add(readLabel());
			}
			catch ( Exception e )
			{
				System.out.println("ERROR AT LABEL = " + i);
				throw e;
			}
		}
		
		return file;
	}

	// ==========================================================
	// Header
	// ==========================================================

	private CsfHeader readHeader()
	{

		CsfHeader header = new CsfHeader();

		String magic = reader.readAscii(4);

		if ( !magic.equals(CsfConstants.FILE_MAGIC_TEXT) )
		{

			throw new IllegalArgumentException("Invalid CSF header.");
		}

		header.setMagic(magic);

		header.setVersion(reader.readIntLE());

		header.setLabelCount(reader.readIntLE());

		header.setStringCount(reader.readIntLE());

		header.setReserved1(reader.readIntLE());

		header.setReserved2(reader.readIntLE());

		return header;
	}

	// ==========================================================
	// Label
	// ==========================================================

	private CsfLabel readLabel()
	{
		byte[] magicBytes = reader.readBytes(4);

		String magic = new String(magicBytes, java.nio.charset.StandardCharsets.US_ASCII);

		if ( !magic.equals(CsfConstants.LABEL_MAGIC_TEXT) )
		{
			throw new IllegalArgumentException("Expected LBL block.");
		}

		int stringCount = reader.readIntLE();
		int labelLength = reader.readIntLE();
		
		String id = reader.readAscii(labelLength);		

		CsfLabel label = new CsfLabel();

		label.setId(id);

		for ( int i = 0; i < stringCount; i++ )
		{

			label.getValues().add(readValue());

		}

		return label;
	}

	// ==========================================================
	// RTS / WRTS
	// ==========================================================

	private CsfValue readValue()
	{
		String magic = reader.readAscii(4);
		
		boolean hasExtra;

		if ( magic.equalsIgnoreCase(CsfConstants.STRING_MAGIC_TEXT) )
		{

			hasExtra = false;

		}
		else if ( magic.equalsIgnoreCase(CsfConstants.STRING_EXTRA_MAGIC_TEXT) )
		{

			hasExtra = true;

		}
		else
		{

			throw new IllegalArgumentException("Unknown string block : " + magic);
		}

		int length = reader.readIntLE();

		CsfValue value = new CsfValue();

		// Giữ nguyên 4 byte marker gốc (thường cho v2 NOX, HOA cho v3 C&C) để
		// ghi lại byte-identical.
		value.setRawMarker(magic);

		String text = readEncodedUnicode(length);

		value.setText(text);

		if ( hasExtra )
		{
			int extraLength = reader.readIntLE();

			byte[] extra = reader.readBytes(extraLength);

			/*
			 * for ( byte b : extra )
			 * {
			 * System.out.printf("%02X ", b);
			 * }
			 */

			value.setExtra(new String(extra, StandardCharsets.US_ASCII));
		}

		return value;
	}

	// ==========================================================
	// Westwood Unicode
	// ==========================================================

	/**
	 * Westwood stores UTF-16LE with every byte XOR 0xFF.
	 */
	private String readEncodedUnicode( int charCount )
	{

		byte[] bytes = reader.readBytes(charCount * 2);

		for ( int i = 0; i < bytes.length; i++ )
		{

			bytes[i] ^= (byte) 0xFF;

		}

		return new String(bytes, StandardCharsets.UTF_16LE);
	}

}
