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

import com.fasterxml.jackson.databind.ObjectMapper;

public final class JsonImporter
{

	private JsonImporter()
	{

	}

	public static void importFile( JFrame parent, JTable table )
	{
		JFileChooser chooser = new JFileChooser();

		chooser.setDialogTitle("Import JSON");

		chooser.setFileFilter(new FileNameExtensionFilter("JSON (*.json)", "json"));

		if ( chooser.showOpenDialog(parent) != JFileChooser.APPROVE_OPTION )
		{
			return;
		}

		File file = chooser.getSelectedFile();

		try
		{
			ObjectMapper mapper = new ObjectMapper();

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

				String text = item.getTranslation();

				if ( text == null )
				{
					continue;
				}

				text = text.trim();

				if ( text.isEmpty() )
				{
					continue;
				}

				row.getValue().setText(text);

				updated++;
			}

			model.fireTableDataChanged();

			JOptionPane.showMessageDialog(parent, "Imported " + updated + " translated strings.");

		}
		catch ( IOException ex )
		{
			ex.printStackTrace();

			JOptionPane.showMessageDialog(parent, ex.getMessage(), "Import failed", JOptionPane.ERROR_MESSAGE);
		}
	}
}