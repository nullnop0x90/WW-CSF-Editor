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

			// Bỏ qua các field lạ trong JSON (linh hoạt khi schema đổi) thay vì ném lỗi.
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

				// --- Bản dịch ---
				// "" (rỗng / chỉ khoảng trắng) = chưa dịch -> giữ nguyên bản gốc,
				// KHÔNG ghi đè. Bản dịch có nội dung được áp dụng NGUYÊN VĂN (không
				// trim) để giữ khoảng trắng đầu/cuối có ý nghĩa.
				String text = item.getTranslation();

				if ( text != null && !text.trim().isEmpty() )
				{
					row.getValue().setText(text);
					changed = true;
				}

				// --- Extra (audio/speech cue của khối WRTS) ---
				// Chỉ áp dụng nếu là ASCII thuần: writeAscii() sẽ biến ký tự
				// non-ASCII thành '?' làm hỏng tên cue, nên bỏ qua giá trị không
				// hợp lệ thay vì ghi sai. Chỉ áp dụng khi thực sự khác giá trị cũ.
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
	 * @return true nếu chuỗi chỉ gồm ký tự ASCII (0x00-0x7F).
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
