package org.nox.helper.object;

/**
 * Constants used by the Westwood CSF format.
 *
 * Magic values are stored as 32-bit Little Endian integers.
 *
 * Example:
 *
 * File bytes:
 * 20 46 53 43
 *
 * BinaryReader.readIntLE() returns:
 * 0x43534620
 *
 * Therefore all constants below use the value returned by
 * readIntLE(), NOT the human-readable ASCII order.
 */
public final class CsfConstants
{

	private CsfConstants()
	{
	}

	public static final String FILE_MAGIC_TEXT = " FSC";
	public static final String LABEL_MAGIC_TEXT = " LBL";
	public static final String STRING_MAGIC_TEXT = " rtS";
	public static final String STRING_EXTRA_MAGIC_TEXT = "WrtS";

	// ------------------------------------------------------------------------
	// Version
	// ------------------------------------------------------------------------
	/**
	 * Supported CSF version.
	 */
	public static final int VERSION = 2;
	// ------------------------------------------------------------------------
	// Header
	// ------------------------------------------------------------------------

	/**
	 * " FSC"
	 *
	 * Bytes:
	 * 20 46 53 43
	 */
	public static final int FILE_MAGIC = 0x43534620;

	// ------------------------------------------------------------------------
	// Blocks
	// ------------------------------------------------------------------------
	/**
	 * " LBL"
	 *
	 * Bytes:
	 * 20 4C 42 4C
	 */
	public static final int LABEL_MAGIC = 0x4C424C20;

	/**
	 * " RTS"
	 *
	 * Bytes:
	 * 20 52 54 53
	 */
	public static final int STRING_MAGIC = 0x53545220;

	/**
	 * "WRTS"
	 *
	 * Bytes:
	 * 57 52 54 53
	 */
	public static final int STRING_EXTRA_MAGIC = 0x53545257;

	// ------------------------------------------------------------------------
	// Sizes
	// ------------------------------------------------------------------------

	/**
	 * Header size in bytes.
	 */
	public static final int HEADER_SIZE = 24;

	/**
	 * Magic field size.
	 */
	public static final int MAGIC_SIZE = 4;

	/**
	 * Integer size.
	 */
	public static final int INT_SIZE = 4;

}
