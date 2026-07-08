package org.nox.helper.model;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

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

		writeAtomically(outputPath, data);
	}

	/**
	 * Writes safely: emit to a temp file in the same directory, then replace
	 * the target with an atomic move. If the write is interrupted (power loss,
	 * I/O error) the original file is not truncated/corrupted, because it is
	 * only replaced once the temp file has been fully written.
	 */
	private static void writeAtomically( Path outputPath, byte[] data ) throws IOException
	{
		Path target = outputPath.toAbsolutePath();
		Path dir = target.getParent();

		Path tmp = Files.createTempFile(dir, target.getFileName().toString() + ".", ".tmp");

		try
		{
			Files.write(tmp, data);

			try
			{
				Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
			}
			catch ( java.nio.file.AtomicMoveNotSupportedException ex )
			{
				// Some file systems do not support atomic move -> fall back to a plain move.
				Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
			}
		}
		finally
		{
			Files.deleteIfExists(tmp);
		}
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
