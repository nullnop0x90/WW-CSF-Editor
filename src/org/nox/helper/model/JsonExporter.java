package org.nox.helper.model;

import java.io.File;
import java.io.IOException;

import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.filechooser.FileNameExtensionFilter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

public final class JsonExporter
{
	private JsonExporter()
	{
	}

	public static void export( JFrame parent, JTable table )
	{
		JFileChooser chooser = new JFileChooser();

		chooser.setDialogTitle("Export JSON");

		chooser.setFileFilter(new FileNameExtensionFilter("JSON (*.json)", "json"));

		if ( chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION )
		{
			return;
		}

		File file = chooser.getSelectedFile();

		if ( !file.getName().toLowerCase().endsWith(".json") )
		{
			file = new File(file.getAbsolutePath() + ".json");
		}

		try
		{
			CsfTableModel model = (CsfTableModel) table.getModel();

			ExportFile exportFile = new ExportFile();

			for ( CsfTableRow row : model.getRows() )
			{
				ExportItem item = new ExportItem();

				item.setId(row.getLabel().getId());

				item.setVariant(row.getIndex());

				// original = the true source text (not the currently edited value),
				// translation = the current translation if it differs from the
				// original, otherwise "".
				String original = row.getOriginalText();
				String current = row.getValue().getText();

				item.setOriginal(original);

				item.setTranslation(current != null && !current.equals(original) ? current : "");

				item.setExtra(row.getValue().getExtra());

				exportFile.getItems().add(item);
			}

			exportFile.setTotalStrings(exportFile.getItems().size());

			ObjectMapper mapper = new ObjectMapper();

			mapper.enable(SerializationFeature.INDENT_OUTPUT);

			mapper.writeValue(file, exportFile);

			JOptionPane.showMessageDialog(parent, "Export completed.\n\n" + file.getAbsolutePath());

		}
		catch ( IOException ex )
		{
			ex.printStackTrace();

			JOptionPane.showMessageDialog(parent, ex.getMessage(), "Export failed", JOptionPane.ERROR_MESSAGE);
		}
	}
}
