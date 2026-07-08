package org.nox.helper.object;

/**
 * Represents the 24-byte CSF file header.
 *
 * Layout (Little Endian):
 *
 * Offset Size Description
 * ------ ---- ----------------------------
 * 0x00 4 Magic (" FSC")
 * 0x04 4 Version
 * 0x08 4 Label Count
 * 0x0C 4 String Count
 * 0x10 4 Reserved
 * 0x14 4 Language / Reserved
 *
 * Total = 24 bytes
 */
public final class CsfHeader
{

	public static final int HEADER_SIZE = 24;

	private String magic;

	private int version;

	private int labelCount;

	private int stringCount;

	private int reserved1;

	private int reserved2;

	public CsfHeader()
	{
	}

	/**
	 * Reads header from binary stream.
	 */
	public static CsfHeader read( BinaryReader reader )
	{

		CsfHeader header = new CsfHeader();

		header.magic = reader.readAscii(4);

		if ( !CsfConstants.FILE_MAGIC_TEXT.equals(header.magic) )
		{
			throw new IllegalArgumentException("Invalid CSF magic : " + header.magic);
		}

		header.version = reader.readIntLE();

		header.labelCount = reader.readIntLE();

		header.stringCount = reader.readIntLE();

		header.reserved1 = reader.readIntLE();

		header.reserved2 = reader.readIntLE();

		return header;
	}

	/**
	 * Writes header back to binary stream.
	 */
	public void write( BinaryWriter writer )
	{

		writer.writeAscii(magic);

		writer.writeIntLE(version);

		writer.writeIntLE(labelCount);

		writer.writeIntLE(stringCount);

		writer.writeIntLE(reserved1);

		writer.writeIntLE(reserved2);
	}

	public boolean isSupportedVersion()
	{

		return version == CsfConstants.VERSION;
	}

	// ------------------------------------------------------------------------
	// Getter / Setter
	// ------------------------------------------------------------------------

	public String getMagic()
	{
		return magic;
	}

	public void setMagic( String magic )
	{
		this.magic = magic;
	}

	public int getVersion()
	{
		return version;
	}

	public void setVersion( int version )
	{
		this.version = version;
	}

	public int getLabelCount()
	{
		return labelCount;
	}

	public void setLabelCount( int labelCount )
	{
		this.labelCount = labelCount;
	}

	public int getStringCount()
	{
		return stringCount;
	}

	public void setStringCount( int stringCount )
	{
		this.stringCount = stringCount;
	}

	public int getReserved1()
	{
		return reserved1;
	}

	public void setReserved1( int reserved1 )
	{
		this.reserved1 = reserved1;
	}

	public int getReserved2()
	{
		return reserved2;
	}

	public void setReserved2( int reserved2 )
	{
		this.reserved2 = reserved2;
	}

	@Override
	public String toString()
	{

		return "CsfHeader{" + "magic='" + magic + '\'' + ", version=" + version + ", labelCount=" + labelCount + ", stringCount=" + stringCount
				+ ", reserved1=" + reserved1 + ", reserved2=" + reserved2 + '}';
	}

}