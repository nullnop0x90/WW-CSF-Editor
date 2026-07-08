package org.nox.helper.model;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.filechooser.FileNameExtensionFilter;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

public final class JsonImporter
{

	private JsonImporter()
	{

	}

	/**
	 * Imports translations from a JSON file into the table model.
	 *
	 * @return the number of entries actually updated (0 if cancelled or on error).
	 */
	public static int importFile( JFrame parent, JTable table )
	{
		JFileChooser chooser = new JFileChooser();

		chooser.setDialogTitle("Import JSON");

		chooser.setFileFilter(new FileNameExtensionFilter("JSON (*.json)", "json"));

		if ( chooser.showOpenDialog(parent) != JFileChooser.APPROVE_OPTION )
		{
			return 0;
		}

		File file = chooser.getSelectedFile();

		try
		{
			ObjectMapper mapper = new ObjectMapper();

			// Ignore unknown JSON fields (tolerant of schema changes) instead of failing.
			mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

			ExportFile exportFile = mapper.readValue(file, ExportFile.class);

			Map<String, ExportItem> map = new HashMap<>();

			for ( ExportItem item : exportFile.getItems() )
			{
				map.put(item.getId() + "#" + item.getVariant(), item);
			}

			CsfTableModel model = (CsfTableModel) table.getModel();

			int updated = 0;

			for ( CsfTableRow row : model.getRows() )
			{
				String key = row.getLabel().getId() + "#" + row.getIndex();

				ExportItem item = map.get(key);

				if ( item == null )
				{
					continue;
				}

				boolean changed = false;

				// --- Translation ---
				// An empty (or whitespace-only) translation means "not translated"
				// -> keep the original, do NOT overwrite. A non-empty translation is
				// applied verbatim (no trim) to preserve meaningful leading/trailing
				// spaces.
				String text = item.getTranslation();

				if ( text != null && !text.trim().isEmpty() )
				{
					row.getValue().setText(text);
					changed = true;
				}

				// --- Extra (audio/speech cue of a WRTS block) ---
				// Only applied when pure ASCII: writeAscii() would turn a non-ASCII
				// char into '?' and corrupt the cue name, so an invalid value is
				// skipped rather than written wrong. Only applied when it actually
				// differs from the current value.
				String extra = item.getExtra();

				if ( extra != null && isAscii(extra) && !extra.equals(row.getValue().getExtra()) )
				{
					row.getValue().setExtra(extra);
					changed = true;
				}

				if ( changed )
				{
					updated++;
				}
			}

			model.fireTableDataChanged();

			JOptionPane.showMessageDialog(parent, "Imported " + updated + " updated entries.");

			return updated;

		}
		catch ( IOException ex )
		{
			ex.printStackTrace();

			JOptionPane.showMessageDialog(parent, ex.getMessage(), "Import failed", JOptionPane.ERROR_MESSAGE);

			return 0;
		}
	}

	/**
	 * @return true if the string contains only ASCII characters (0x00-0x7F).
	 */
	private static boolean isAscii( String s )
	{
		for ( int i = 0; i < s.length(); i++ )
		{
			if ( s.charAt(i) > 0x7F )
			{
				return false;
			}
		}
		return true;
	}
}
