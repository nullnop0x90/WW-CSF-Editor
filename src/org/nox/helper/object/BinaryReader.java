package org.nox.helper.object;

/**
 * BinaryReader.java
 *
 * Simple binary reader for Little Endian formats.
 *
 * Target:
 * Java 21
 *
 * Used by:
 * CSF Reader
 * CSF Writer
 * Future NOX resource parsers
 */
public final class BinaryReader
{

	private final byte[] data;

	private int position;

	public BinaryReader( byte[] data )
	{

		if ( data == null )
		{
			throw new NullPointerException("data");
		}

		this.data = data;
		this.position = 0;
	}

	// ------------------------------------------------------------------------
	// Position
	// ------------------------------------------------------------------------

	public int position()
	{
		return position;
	}

	public void seek( int newPosition )
	{

		if ( newPosition < 0 || newPosition > data.length )
		{
			throw new IndexOutOfBoundsException("Invalid position: " + newPosition);
		}

		this.position = newPosition;
	}

	public void skip( int bytes )
	{
		seek(position + bytes);
	}

	public int remaining()
	{
		return data.length - position;
	}

	public int length()
	{
		return data.length;
	}

	public boolean hasRemaining()
	{
		return position < data.length;
	}

	// ------------------------------------------------------------------------
	// Primitive Read
	// ------------------------------------------------------------------------

	public byte readByte()
	{

		ensureAvailable(1);

		return data[position++];
	}

	public int readUnsignedByte()
	{

		return Byte.toUnsignedInt(readByte());
	}

	public short readShortLE()
	{

		ensureAvailable(2);

		int b0 = data[position++] & 0xFF;
		int b1 = data[position++] & 0xFF;

		return (short) ((b1 << 8) | b0);
	}

	public int readUnsignedShortLE()
	{

		return Short.toUnsignedInt(readShortLE());
	}

	public int readIntLE()
	{

		ensureAvailable(4);

		int b0 = data[position++] & 0xFF;
		int b1 = data[position++] & 0xFF;
		int b2 = data[position++] & 0xFF;
		int b3 = data[position++] & 0xFF;

		return (b3 << 24) | (b2 << 16) | (b1 << 8) | b0;
	}

	public long readUnsignedIntLE()
	{

		return Integer.toUnsignedLong(readIntLE());
	}

	public long readLongLE()
	{

		ensureAvailable(8);

		long b0 = data[position++] & 0xFFL;
		long b1 = data[position++] & 0xFFL;
		long b2 = data[position++] & 0xFFL;
		long b3 = data[position++] & 0xFFL;
		long b4 = data[position++] & 0xFFL;
		long b5 = data[position++] & 0xFFL;
		long b6 = data[position++] & 0xFFL;
		long b7 = data[position++] & 0xFFL;

		return (b7 << 56) | (b6 << 48) | (b5 << 40) | (b4 << 32) | (b3 << 24) | (b2 << 16) | (b1 << 8) | b0;
	}

	// ------------------------------------------------------------------------
	// String
	// ------------------------------------------------------------------------

	public String readAscii( int length )
	{

		if ( length < 0 )
		{
			throw new IllegalArgumentException();
		}

		ensureAvailable(length);

		String value = new String(data, position, length, java.nio.charset.StandardCharsets.US_ASCII);

		position += length;

		return value;
	}

	/**
	 * Reads UTF-16 Little Endian string.
	 *
	 * charCount = number of UTF16 characters.
	 */
	public String readUtf16LE( int charCount )
	{

		if ( charCount < 0 )
		{
			throw new IllegalArgumentException();
		}

		int bytes = charCount * 2;

		ensureAvailable(bytes);

		String value = new String(data, position, bytes, java.nio.charset.StandardCharsets.UTF_16LE);

		position += bytes;

		return value;
	}

	// ------------------------------------------------------------------------
	// Arrays
	// ------------------------------------------------------------------------

	public byte[] readBytes( int length )
	{

		if ( length < 0 )
		{
			throw new IllegalArgumentException();
		}

		ensureAvailable(length);

		byte[] out = new byte[length];

		System.arraycopy(data, position, out, 0, length);

		position += length;

		return out;
	}

	// ------------------------------------------------------------------------
	// Peek
	// ------------------------------------------------------------------------

	public byte peekByte()
	{

		ensureAvailable(1);

		return data[position];
	}

	public int peekUnsignedByte()
	{

		return Byte.toUnsignedInt(peekByte());
	}

	public int peekIntLE()
	{

		ensureAvailable(4);

		int p = position;

		int b0 = data[p] & 0xFF;
		int b1 = data[p + 1] & 0xFF;
		int b2 = data[p + 2] & 0xFF;
		int b3 = data[p + 3] & 0xFF;

		return (b3 << 24) | (b2 << 16) | (b1 << 8) | b0;
	}

	// ------------------------------------------------------------------------
	// Slice
	// ------------------------------------------------------------------------

	public byte[] slice( int offset, int length )
	{

		if ( offset < 0 )
		{
			throw new IllegalArgumentException();
		}

		if ( length < 0 )
		{
			throw new IllegalArgumentException();
		}

		if ( offset + length > data.length )
		{
			throw new IndexOutOfBoundsException();
		}

		byte[] out = new byte[length];

		System.arraycopy(data, offset, out, 0, length);

		return out;
	}

	// ------------------------------------------------------------------------
	// Utility
	// ------------------------------------------------------------------------

	public boolean isEOF()
	{
		return position >= data.length;
	}

	private void ensureAvailable( int bytes )
	{

		if ( position + bytes > data.length )
		{

			throw new IndexOutOfBoundsException("Unexpected EOF. Position=" + position + ", Need=" + bytes + ", Length=" + data.length);
		}
	}

	/*
	public String dump( int length )
	{
		int old = position;

		StringBuilder sb = new StringBuilder();

		for ( int i = 0; i < length && old + i < data.length; i++ )
		{
			sb.append(String.format("%02X ", data[old + i]));
		}

		return sb.toString();
	}

	public void dumpHex( int length )
	{

		for ( int i = 0; i < length && position + i < data.length; i++ )
		{
			System.out.printf("%02X ", data[position + i]);
		}

		System.out.println();
	}
	*/

}