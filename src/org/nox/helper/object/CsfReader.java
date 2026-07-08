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

		int labelCount = reader.readIntLE();

		if ( labelCount < 0 )
		{
			throw new IllegalArgumentException("Corrupt CSF: negative label count (" + labelCount + ")");
		}

		header.setLabelCount(labelCount);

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

		if ( stringCount < 0 )
		{
			throw new IllegalArgumentException("Corrupt CSF: negative value count (" + stringCount + ")");
		}

		int labelLength = reader.readIntLE();

		requireAvailable(labelLength, 1, "label name length");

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

		// Preserve the exact 4-byte marker (lower case for NOX v2, upper case
		// for C&C v3) so it can be written back byte-identically.
		value.setRawMarker(magic);

		String text = readEncodedUnicode(length);

		value.setText(text);

		if ( hasExtra )
		{
			int extraLength = reader.readIntLE();

			requireAvailable(extraLength, 1, "extra value length");

			byte[] extra = reader.readBytes(extraLength);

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

		requireAvailable(charCount, 2, "string length");

		byte[] bytes = reader.readBytes(charCount * 2);

		for ( int i = 0; i < bytes.length; i++ )
		{

			bytes[i] ^= (byte) 0xFF;

		}

		return new String(bytes, StandardCharsets.UTF_16LE);
	}

	// ==========================================================
	// Validation
	// ==========================================================

	/**
	 * Validates a length/count field read from the file so a corrupt or
	 * malformed file fails with a clear message instead of overflowing an int
	 * (charCount*2) or desyncing the stream. A negative {@code count}, or one
	 * that exceeds the remaining bytes, is rejected. The check is done in
	 * {@code long} so the multiply by elementSize cannot overflow.
	 */
	private void requireAvailable( int count, int elementSize, String what )
	{
		if ( count < 0 )
		{
			throw new IllegalArgumentException("Corrupt CSF: negative " + what + " (" + count + ")");
		}

		long needed = (long) count * elementSize;

		if ( needed > reader.remaining() )
		{
			throw new IllegalArgumentException(
					"Corrupt CSF: " + what + " (" + count + ") exceeds remaining bytes (" + reader.remaining() + ")");
		}
	}

}
