package org.nox.helper.object;

/**
 * BinaryWriter.java
 *
 * Simple Little Endian binary writer.
 *
 * Java 21
 */
public final class BinaryWriter
{

	private static final int DEFAULT_CAPACITY = 1024;

	private byte[] buffer;

	private int position;

	public BinaryWriter()
	{
		this(DEFAULT_CAPACITY);
	}

	public BinaryWriter( int initialCapacity )
	{

		if ( initialCapacity <= 0 )
		{
			throw new IllegalArgumentException("Capacity must be > 0");
		}

		buffer = new byte[initialCapacity];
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

		if ( newPosition < 0 )
		{
			throw new IndexOutOfBoundsException();
		}

		ensureCapacity(newPosition);

		position = newPosition;
	}

	public void skip( int bytes )
	{

		if ( bytes < 0 )
		{
			throw new IllegalArgumentException();
		}

		seek(position + bytes);
	}

	// ------------------------------------------------------------------------
	// Primitive Write
	// ------------------------------------------------------------------------

	public void writeByte( int value )
	{

		ensureCapacity(position + 1);

		buffer[position++] = (byte) value;
	}

	public void writeShortLE( int value )
	{

		ensureCapacity(position + 2);

		buffer[position++] = (byte) value;
		buffer[position++] = (byte) (value >>> 8);
	}

	public void writeIntLE( int value )
	{

		ensureCapacity(position + 4);

		buffer[position++] = (byte) value;
		buffer[position++] = (byte) (value >>> 8);
		buffer[position++] = (byte) (value >>> 16);
		buffer[position++] = (byte) (value >>> 24);
	}

	public void writeLongLE( long value )
	{

		ensureCapacity(position + 8);

		buffer[position++] = (byte) value;
		buffer[position++] = (byte) (value >>> 8);
		buffer[position++] = (byte) (value >>> 16);
		buffer[position++] = (byte) (value >>> 24);
		buffer[position++] = (byte) (value >>> 32);
		buffer[position++] = (byte) (value >>> 40);
		buffer[position++] = (byte) (value >>> 48);
		buffer[position++] = (byte) (value >>> 56);
	}

	// ------------------------------------------------------------------------
	// String
	// ------------------------------------------------------------------------

	public void writeAscii( String value )
	{

		if ( value == null )
		{
			throw new NullPointerException();
		}

		byte[] bytes = value.getBytes(java.nio.charset.StandardCharsets.US_ASCII);

		writeBytes(bytes);
	}

	public void writeUtf16LE( String value )
	{

		if ( value == null )
		{
			throw new NullPointerException();
		}

		byte[] bytes = value.getBytes(java.nio.charset.StandardCharsets.UTF_16LE);

		writeBytes(bytes);
	}

	// ------------------------------------------------------------------------
	// Arrays
	// ------------------------------------------------------------------------

	public void writeBytes( byte[] bytes )
	{

		if ( bytes == null )
		{
			throw new NullPointerException();
		}

		ensureCapacity(position + bytes.length);

		System.arraycopy(bytes, 0, buffer, position, bytes.length);

		position += bytes.length;
	}

	// ------------------------------------------------------------------------
	// Patch
	// ------------------------------------------------------------------------

	public void patchIntLE( int offset, int value )
	{

		checkOffset(offset, 4);

		buffer[offset] = (byte) value;
		buffer[offset + 1] = (byte) (value >>> 8);
		buffer[offset + 2] = (byte) (value >>> 16);
		buffer[offset + 3] = (byte) (value >>> 24);
	}

	public void patchShortLE( int offset, int value )
	{

		checkOffset(offset, 2);

		buffer[offset] = (byte) value;
		buffer[offset + 1] = (byte) (value >>> 8);
	}

	public void patchByte( int offset, int value )
	{

		checkOffset(offset, 1);

		buffer[offset] = (byte) value;
	}

	// ------------------------------------------------------------------------
	// Alignment
	// ------------------------------------------------------------------------

	public void align( int boundary )
	{

		if ( boundary <= 0 )
		{
			throw new IllegalArgumentException();
		}

		while ( (position % boundary) != 0 )
		{
			writeByte(0);
		}
	}

	// ------------------------------------------------------------------------
	// Output
	// ------------------------------------------------------------------------

	public byte[] toByteArray()
	{

		byte[] out = new byte[position];

		System.arraycopy(buffer, 0, out, 0, position);

		return out;
	}

	public int size()
	{
		return position;
	}

	// ------------------------------------------------------------------------
	// Internal
	// ------------------------------------------------------------------------

	private void ensureCapacity( int required )
	{

		if ( required <= buffer.length )
		{
			return;
		}

		int newCapacity = buffer.length;

		while ( newCapacity < required )
		{
			newCapacity *= 2;
		}

		byte[] newBuffer = new byte[newCapacity];

		System.arraycopy(buffer, 0, newBuffer, 0, position);

		buffer = newBuffer;
	}

	private void checkOffset( int offset, int size )
	{

		if ( offset < 0 || offset + size > position )
		{
			throw new IndexOutOfBoundsException();
		}
	}

}
