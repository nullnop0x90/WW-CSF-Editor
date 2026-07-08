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
	 * Ghi an toàn: xuất ra file tạm cùng thư mục rồi thay thế nguyên tử (atomic move).
	 * Nếu quá trình ghi bị gián đoạn (mất điện, lỗi I/O), file gốc không bị cắt cụt /
	 * hỏng vì nó chỉ bị thay thế khi file tạm đã được ghi xong hoàn toàn.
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
				// Một số hệ thống file không hỗ trợ atomic move -> fallback move thường.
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
