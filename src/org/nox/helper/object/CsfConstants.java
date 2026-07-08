package org.nox.helper.object;

/**
 * Constants used by the Westwood CSF format.
 *
 * The 4-byte block markers are stored on disk in reversed byte order (the
 * logical FourCC 'CSF ' appears as " FSC", etc). NOX (v2) uses the mixed/lower
 * case value markers " rtS"/"WrtS"; Command & Conquer (v3) uses the upper case
 * " RTS"/"WRTS". {@link CsfReader} compares the value markers
 * case-insensitively, so both are accepted.
 */
public final class CsfConstants
{

	private CsfConstants()
	{
	}

	/** Header magic. On disk: 20 46 53 43. */
	public static final String FILE_MAGIC_TEXT = " FSC";

	/** Label block magic. On disk: 20 4C 42 4C. */
	public static final String LABEL_MAGIC_TEXT = " LBL";

	/** String value marker (canonical NOX form). On disk: 20 72 74 53. */
	public static final String STRING_MAGIC_TEXT = " rtS";

	/** String-with-extra value marker (canonical NOX form). On disk: 57 72 74 53. */
	public static final String STRING_EXTRA_MAGIC_TEXT = "WrtS";

	// ------------------------------------------------------------------------
	// Version
	// ------------------------------------------------------------------------

	/**
	 * Default CSF version used when writing a file created from scratch.
	 */
	public static final int VERSION = 2;

	/** NOX. */
	public static final int VERSION_2 = 2;

	/** Command & Conquer (Tiberian Sun, RA2/YR, Generals/ZH, BFME). */
	public static final int VERSION_3 = 3;

	/**
	 * v2 (NOX) and v3 (C&C) have an identical binary layout; only the header
	 * version value and the case of the value markers differ.
	 */
	public static boolean isSupportedVersion( int version )
	{
		return version == VERSION_2 || version == VERSION_3;
	}

}
