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

	/**
	 * Imports translations from a JSON file into the table model.
	 *
	 * @return the number of strings actually updated (0 if cancelled or on error).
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

				// "" (rỗng / chỉ khoảng trắng) = chưa dịch -> giữ nguyên bản gốc,
				// KHÔNG ghi đè. Chỉ áp dụng bản dịch có nội dung.
				if ( text == null || text.trim().isEmpty() )
				{
					continue;
				}

				// Áp dụng NGUYÊN VĂN (không trim) để giữ khoảng trắng đầu/cuối
				// có ý nghĩa trong nhiều chuỗi HUD của game.
				row.getValue().setText(text);

				updated++;
			}

			model.fireTableDataChanged();

			JOptionPane.showMessageDialog(parent, "Imported " + updated + " translated strings.");

			return updated;

		}
		catch ( IOException ex )
		{
			ex.printStackTrace();

			JOptionPane.showMessageDialog(parent, ex.getMessage(), "Import failed", JOptionPane.ERROR_MESSAGE);

			return 0;
		}
	}
}
