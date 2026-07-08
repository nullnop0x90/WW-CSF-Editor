package org.nox.helper;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.Toolkit;
import java.awt.event.KeyAdapter;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import javax.swing.ImageIcon;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.UIManager;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.TableRowSorter;

import org.nox.helper.model.CsfTableModel;
import org.nox.helper.model.CsfTableRow;
import org.nox.helper.model.CsfWriter;
import org.nox.helper.model.JsonExporter;
import org.nox.helper.model.JsonImporter;
import org.nox.helper.object.CsfFile;
import org.nox.helper.object.CsfLabel;
import org.nox.helper.object.CsfReader;
import org.nox.helper.object.CsfValue;

import com.formdev.flatlaf.themes.FlatMacLightLaf;

public class WW_CSF_Editor
{

	private JFrame frame;

	/**
	 * Launch the application.
	 */
	public static void main( String[] args )
	{
		EventQueue.invokeLater(new Runnable()
		{
			public void run()
			{
				try
				{
					WW_CSF_Editor window = new WW_CSF_Editor();
					window.frame.setVisible(true);
				}
				catch ( Exception e )
				{
					e.printStackTrace();
				}
			}
		});
	}

	/**
	 * Create the application.
	 */
	public WW_CSF_Editor()
	{
		initialize();
	}

	/**
	 * Initialize the contents of the frame.
	 */
	private void initialize()
	{
		try
		{
			// UIManager.setLookAndFeel(new FlatLightLaf()); // Light
			// UIManager.setLookAndFeel(new FlatDarkLaf()); // Dark
			// UIManager.setLookAndFeel(new FlatIntelliJLaf()); // IntelliJ IDEA
			UIManager.setLookAndFeel(new FlatMacLightLaf()); // MacOS Light
			// UIManager.setLookAndFeel(new FlatMacDarkLaf()); // MacOS Dark
		}
		catch ( Exception ex )
		{
			ex.printStackTrace();
		}

		frame = new JFrame();
		frame.setTitle("WestWood CSF Editor");

		ImageIcon icon = new ImageIcon(getClass().getResource("/icons/logo32.png"));
		frame.setIconImage(icon.getImage());

		Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();

		int appScale = 70;

		int screenWidth = screenSize.width;
		int screenHeight = screenSize.height;

		int width = screenWidth * appScale / 100;
		int height = screenHeight * appScale / 100;
		int xPosition = (screenWidth - width) / 2;
		int yPosition = (screenHeight - height) / 2;

		frame.setBounds(xPosition, yPosition, width, height);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

		// menu bar
		JMenuBar menuBar = new JMenuBar();
		JMenu menuFile = new JMenu("File");
		JMenuItem itemOpen = new JMenuItem("Open");
		JMenuItem itemImport = new JMenuItem("Import");
		JMenuItem itemExport = new JMenuItem("Export");
		JMenuItem itemSave = new JMenuItem("Save");
		JMenuItem itemSaveAs = new JMenuItem("Save As...");
		JMenuItem itemExit = new JMenuItem("Exit");

		itemOpen.setIcon(new ImageIcon(getClass().getResource("/icons/open.png")));
		itemImport.setIcon(new ImageIcon(getClass().getResource("/icons/import.png")));
		itemExport.setIcon(new ImageIcon(getClass().getResource("/icons/export.png")));
		itemSave.setIcon(new ImageIcon(getClass().getResource("/icons/save.png")));
		itemSaveAs.setIcon(new ImageIcon(getClass().getResource("/icons/saveas.png")));
		itemExit.setIcon(new ImageIcon(getClass().getResource("/icons/exit.png")));

		itemOpen.addActionListener(e -> openFile());
		itemExport.addActionListener(e -> exportJson());
		itemImport.addActionListener(e -> importJson());
		itemSave.addActionListener(e -> saveFile());
		itemSaveAs.addActionListener(e -> saveAsFile());
		itemExit.addActionListener(e -> System.exit(0));

		menuFile.add(itemOpen);
		menuFile.addSeparator();
		menuFile.add(itemImport);
		menuFile.addSeparator();
		menuFile.add(itemExport);
		menuFile.addSeparator();
		menuFile.add(itemSave);
		menuFile.addSeparator();
		menuFile.add(itemSaveAs);
		menuFile.addSeparator();
		menuFile.add(itemExit);

		JMenu menuHelp = new JMenu("Help");
		JMenuItem aboutItem = new JMenuItem("About");
		aboutItem.setIcon(new ImageIcon(getClass().getResource("/icons/logo16.png")));
		aboutItem.addActionListener(e -> JOptionPane.showMessageDialog(frame, "WestWood Compressed String File Helper\nVersion 1.0"));
		menuHelp.add(aboutItem);

		menuBar.add(menuFile);
		menuBar.add(menuHelp);

		frame.setJMenuBar(menuBar);
		frame.getContentPane().setLayout(new BorderLayout());

		// === SEARCH PANEL ===
		JPanel topPanel = new JPanel(new BorderLayout(5, 0));
		searchField = new JTextField();
		searchField.setPreferredSize(new Dimension(300, 30));
		searchField.addKeyListener(new KeyAdapter()
		{
			public void keyReleased( java.awt.event.KeyEvent e )
			{
				filterTable(searchField.getText().trim());
			}
		});

		JLabel searchLabel = new JLabel(" Find: ");
		topPanel.add(searchLabel, BorderLayout.WEST);
		topPanel.add(searchField, BorderLayout.CENTER);

		frame.getContentPane().add(topPanel, BorderLayout.NORTH);

		// === SCROLL PANE + TABLE ===
		JScrollPane scrollPane = new JScrollPane();

		table = new JTable();
		table.setModel(new CsfTableModel());
		table.setRowHeight(24);
		table.setAutoCreateRowSorter(true);
		table.setFillsViewportHeight(true);
		table.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN);

		table.getColumnModel().getColumn(CsfTableModel.COL_ROW).setPreferredWidth(50);
		table.getColumnModel().getColumn(CsfTableModel.COL_ID).setPreferredWidth(280);
		table.getColumnModel().getColumn(CsfTableModel.COL_INDEX).setPreferredWidth(20);
		table.getColumnModel().getColumn(CsfTableModel.COL_ORIGINAL).setPreferredWidth(450);
		table.getColumnModel().getColumn(CsfTableModel.COL_TRANSLATION).setPreferredWidth(450);
		table.getColumnModel().getColumn(CsfTableModel.COL_EXTRA).setPreferredWidth(80);

		scrollPane.setViewportView(table);

		frame.getContentPane().add(scrollPane, BorderLayout.CENTER);

		// === STATUS BAR ===
		JPanel statusPanel = new JPanel(new BorderLayout());
		statusLabel = new JLabel(" Ready");
		statusPanel.add(statusLabel, BorderLayout.WEST);
		frame.getContentPane().add(statusPanel, BorderLayout.SOUTH);
	}

	private void filterTable( String text )
	{
		CsfTableModel model = (CsfTableModel) table.getModel();
		TableRowSorter<CsfTableModel> sorter = new TableRowSorter<>(model);
		table.setRowSorter(sorter);

		if ( text.isEmpty() )
		{
			sorter.setRowFilter(null);
		}
		else
		{
			sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text)); // không phân biệt hoa thường
		}
	}
	
	private File selectedFile = null;
	private File lastFolder = new File(System.getProperty("user.home"));
	private JTable table;
	private javax.swing.JTextField searchField;
	private javax.swing.JLabel statusLabel;
	
	private CsfFile csf;

	private void exportJson()
	{
		JsonExporter.export(frame, table);
	}

	private void importJson()
	{
		JsonImporter.importFile(frame, table);
	}

	public void openFile()
	{
		JFileChooser chooser = new JFileChooser(lastFolder);
		chooser.setDialogTitle("Open File");
		chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
		chooser.setMultiSelectionEnabled(false);
		chooser.addChoosableFileFilter(new FileNameExtensionFilter("Compressed String File (*.csf)", "csf"));
		chooser.setAcceptAllFileFilterUsed(true);

		int result = chooser.showOpenDialog(frame);

		if ( result == JFileChooser.APPROVE_OPTION )
		{
			selectedFile = chooser.getSelectedFile();
			lastFolder = selectedFile.getParentFile();

			byte[] bytes;
			try
			{
				bytes = Files.readAllBytes(selectedFile.toPath());
				CsfReader reader = new CsfReader(bytes);
				csf = reader.read();

				CsfTableModel model = (CsfTableModel) table.getModel();
				model.clear();
				int rowNumber = 1;
				for ( CsfLabel label : csf.getLabels() )
				{
					int index = 0;
					for ( CsfValue value : label.getValues() )
					{
						model.addRow(new CsfTableRow(rowNumber++, label, value, index));
						index++;
					}
				}
				updateStatus();
			}
			catch ( IOException e )
			{
				e.printStackTrace();
			}
		}
	}

	private void saveFile()
	{
		if ( csf == null || selectedFile == null )
		{
			JOptionPane.showMessageDialog(frame, "Chưa có file nào được mở!", "Lưu file", JOptionPane.WARNING_MESSAGE);
			return;
		}

		if ( JOptionPane.showConfirmDialog(	frame,
											"Bạn có chắc muốn lưu và ghi đè file này?\n" + selectedFile.getName(),
											"Xác nhận lưu",
											JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION )
		{
			return;
		}

		try
		{
			org.nox.helper.model.CsfWriter.write(csf, selectedFile.toPath());
			updateStatus();
			JOptionPane.showMessageDialog(frame, "Lưu file thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
		}
		catch ( Exception ex )
		{
			ex.printStackTrace();
			JOptionPane.showMessageDialog(frame, "Lưu thất bại:\n" + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
		}
	}
	
	private void saveAsFile()
	{
	    if (csf == null) 
	    {
	        JOptionPane.showMessageDialog(frame, "Chưa có dữ liệu để lưu!", "Lưu As", JOptionPane.WARNING_MESSAGE);
	        return;
	    }

	    JFileChooser chooser = new JFileChooser(lastFolder);
	    chooser.setDialogTitle("Save As");
	    chooser.setFileFilter(new FileNameExtensionFilter("Compressed String File (*.csf)", "csf"));

	    if (chooser.showSaveDialog(frame) != JFileChooser.APPROVE_OPTION)
	        return;

	    File file = chooser.getSelectedFile();
	    if (!file.getName().toLowerCase().endsWith(".csf"))
	        file = new File(file.getAbsolutePath() + ".csf");

	    try
	    {
	        org.nox.helper.model.CsfWriter.write(csf, file.toPath());
	        selectedFile = file;
	        lastFolder = file.getParentFile();
	        updateStatus();
	        JOptionPane.showMessageDialog(frame, "Lưu As thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
	    }
	    catch (Exception ex)
	    {
	        ex.printStackTrace();
	        JOptionPane.showMessageDialog(frame, "Lưu thất bại:\n" + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
	    }
	}
	
	private void updateStatus()
	{
		if ( csf == null )
		{
			statusLabel.setText(" Ready");
			return;
		}

		int total = csf.getStringCount();
		int translated = 0;

		for ( CsfLabel label : csf.getLabels() )
		{
			for ( CsfValue value : label.getValues() )
			{
				String txt = value.getText();
				if ( txt != null && !txt.trim().isEmpty() && !txt.equals(value.getText()) ) // so sánh với original nếu cần
					translated++;
			}
		}

		statusLabel.setText(String.format(" Total: %d strings | Translated: %d", total, translated));
	}
}
