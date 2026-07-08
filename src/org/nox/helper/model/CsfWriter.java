package org.nox.helper.model;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.nox.helper.object.BinaryWriter;
import org.nox.helper.object.CsfConstants;
import org.nox.helper.object.CsfFile;
import org.nox.helper.object.CsfHeader;
import org.nox.helper.object.CsfLabel;

/**
 * Writes a CsfFile back to binary CSF format.
 */
public final class CsfWriter
{
	private CsfWriter()
	{
	}

	/**
	 * Writes the CSF file to the given path.
	 */
	public static void write( CsfFile csf, Path outputPath ) throws IOException
	{
		if ( csf == null )
		{
			throw new IllegalArgumentException("csf cannot be null");
		}

		// Update header counts
		csf.updateHeader();

		BinaryWriter writer = new BinaryWriter();

		// Write header
		CsfHeader header = csf.getHeader();
		if ( header == null )
		{
			header = createDefaultHeader();
			csf.setHeader(header);
		}
		header.write(writer);

		// Write all labels
		for ( CsfLabel label : csf.getLabels() )
		{
			label.write(writer);
		}

		byte[] data = writer.toByteArray();

		Files.write(outputPath, data);
	}

	private static CsfHeader createDefaultHeader()
	{
		CsfHeader header = new CsfHeader();
		header.setMagic(CsfConstants.FILE_MAGIC_TEXT);
		header.setVersion(CsfConstants.VERSION);
		header.setLabelCount(0);
		header.setStringCount(0);
		header.setReserved1(0);
		header.setReserved2(0); // Language or reserved
		return header;
	}
}
