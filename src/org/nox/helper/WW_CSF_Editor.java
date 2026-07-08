package org.nox.helper;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.Toolkit;
import java.awt.event.KeyAdapter;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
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
import javax.swing.event.TableModelEvent;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.TableRowSorter;

import org.nox.helper.model.CsfTableModel;
import org.nox.helper.model.CsfTableRow;
import org.nox.helper.model.CsfWriter;
import org.nox.helper.model.JsonExporter;
import org.nox.helper.model.JsonImporter;
import org.nox.helper.model.StatusCellRenderer;
import org.nox.helper.object.CsfFile;
import org.nox.helper.object.CsfLabel;
import org.nox.helper.object.CsfReader;
import org.nox.helper.object.CsfValue;

import com.formdev.flatlaf.themes.FlatMacLightLaf;

public class WW_CSF_Editor
{

	private static final String APP_TITLE = "WestWood CSF Editor";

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
		frame.setTitle(APP_TITLE);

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

		// Ask to save before closing if there are unsaved changes.
		frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
		frame.addWindowListener(new WindowAdapter()
		{
			@Override
			public void windowClosing( WindowEvent e )
			{
				if ( confirmDiscardIfDirty() )
				{
					System.exit(0);
				}
			}
		});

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
		itemExit.addActionListener(e ->
		{
			if ( confirmDiscardIfDirty() )
			{
				System.exit(0);
			}
		});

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

		// Mark as dirty + refresh stats when the user edits a Translation cell.
		// (setValueAt also fires a COL_STATUS event for repaint; clear()/import
		// fire ALL_COLUMNS and addRow fires INSERT -- all ignored here.)
		table.getModel().addTableModelListener(e ->
		{
			if ( e.getType() == TableModelEvent.UPDATE && e.getColumn() == CsfTableModel.COL_TRANSLATION )
			{
				setDirty(true);
				updateStatus();
			}
		});

		table.getColumnModel().getColumn(CsfTableModel.COL_ROW).setPreferredWidth(50);
		table.getColumnModel().getColumn(CsfTableModel.COL_ID).setPreferredWidth(280);
		table.getColumnModel().getColumn(CsfTableModel.COL_INDEX).setPreferredWidth(20);
		table.getColumnModel().getColumn(CsfTableModel.COL_ORIGINAL).setPreferredWidth(450);
		table.getColumnModel().getColumn(CsfTableModel.COL_TRANSLATION).setPreferredWidth(450);

		// Status column: a small green (translated) / red (not translated) circle.
		table.getColumnModel().getColumn(CsfTableModel.COL_STATUS).setPreferredWidth(60);
		table.getColumnModel().getColumn(CsfTableModel.COL_STATUS).setMinWidth(48);
		table.getColumnModel().getColumn(CsfTableModel.COL_STATUS).setMaxWidth(90);
		table.getColumnModel().getColumn(CsfTableModel.COL_STATUS).setCellRenderer(new StatusCellRenderer());
		table.getColumnModel().getColumn(CsfTableModel.COL_EXTRA).setPreferredWidth(80);

		scrollPane.setViewportView(table);

		frame.getContentPane().add(scrollPane, BorderLayout.CENTER);

		// === STATUS BAR ===
		JPanel statusPanel = new JPanel(new BorderLayout());
		statusLabel = new JLabel(" Ready");
		statusPanel.add(statusLabel, BorderLayout.WEST);
		frame.getContentPane().add(statusPanel, BorderLayout.SOUTH);
	}

	@SuppressWarnings("unchecked")
	private void filterTable( String text )
	{
		// Reuse the existing sorter (keeps the user's sort state); only change the filter.
		TableRowSorter<CsfTableModel> sorter = (TableRowSorter<CsfTableModel>) table.getRowSorter();

		if ( sorter == null )
		{
			sorter = new TableRowSorter<>((CsfTableModel) table.getModel());
			table.setRowSorter(sorter);
		}

		if ( text.isEmpty() )
		{
			sorter.setRowFilter(null);
		}
		else
		{
			// Literal, case-insensitive search. Pattern.quote so regex metacharacters
			// like ( [ \ * + ? do not throw a PatternSyntaxException.
			// Search the text columns only; the Status column is a boolean and would
			// otherwise let "true"/"false" match arbitrary queries.
			sorter.setRowFilter(RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(text),
					CsfTableModel.COL_ROW, CsfTableModel.COL_ID, CsfTableModel.COL_INDEX,
					CsfTableModel.COL_ORIGINAL, CsfTableModel.COL_TRANSLATION, CsfTableModel.COL_EXTRA));
		}
	}

	private File selectedFile = null;
	private File lastFolder = new File(System.getProperty("user.home"));
	private JTable table;
	private javax.swing.JTextField searchField;
	private javax.swing.JLabel statusLabel;

	private CsfFile csf;

	/** Whether there are unsaved changes. */
	private boolean dirty = false;

	private void exportJson()
	{
		JsonExporter.export(frame, table);
	}

	private void importJson()
	{
		int updated = JsonImporter.importFile(frame, table);

		if ( updated > 0 )
		{
			setDirty(true);
		}

		updateStatus();
	}

	public void openFile()
	{
		if ( !confirmDiscardIfDirty() )
		{
			return;
		}

		JFileChooser chooser = new JFileChooser(lastFolder);
		chooser.setDialogTitle("Open File");
		chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
		chooser.setMultiSelectionEnabled(false);
		chooser.addChoosableFileFilter(new FileNameExtensionFilter("Compressed String File (*.csf)", "csf"));
		chooser.setAcceptAllFileFilterUsed(true);

		int result = chooser.showOpenDialog(frame);

		if ( result != JFileChooser.APPROVE_OPTION )
		{
			return;
		}

		File chosen = chooser.getSelectedFile();

		try
		{
			byte[] bytes = Files.readAllBytes(chosen.toPath());

			CsfReader reader = new CsfReader(bytes);
			CsfFile loaded = reader.read(); // throws BEFORE we clear the current table

			CsfTableModel model = (CsfTableModel) table.getModel();
			model.clear();

			int rowNumber = 1;
			for ( CsfLabel label : loaded.getLabels() )
			{
				int index = 0;
				for ( CsfValue value : label.getValues() )
				{
					model.addRow(new CsfTableRow(rowNumber++, label, value, index));
					index++;
				}
			}

			csf = loaded;
			selectedFile = chosen;
			lastFolder = chosen.getParentFile();

			setDirty(false);
			updateStatus();
		}
		catch ( Exception e )
		{
			// CsfReader throws RuntimeExceptions (bad magic, EOF...), not IOException,
			// so catch broadly and inform the user instead of failing silently.
			e.printStackTrace();
			JOptionPane.showMessageDialog(	frame,
											"Cannot open file (not a valid CSF or the file is corrupt):\n" + e.getMessage(),
											"Open failed",
											JOptionPane.ERROR_MESSAGE);
		}
	}

	private void saveFile()
	{
		if ( csf == null || selectedFile == null )
		{
			JOptionPane.showMessageDialog(frame, "No file is open!", "Save", JOptionPane.WARNING_MESSAGE);
			return;
		}

		if ( JOptionPane.showConfirmDialog(	frame,
											"Are you sure you want to save and overwrite this file?\n" + selectedFile.getName(),
											"Confirm save",
											JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION )
		{
			return;
		}

		try
		{
			CsfWriter.write(csf, selectedFile.toPath());
			setDirty(false);
			updateStatus();
			JOptionPane.showMessageDialog(frame, "File saved successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
		}
		catch ( Exception ex )
		{
			ex.printStackTrace();
			JOptionPane.showMessageDialog(frame, "Save failed:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void saveAsFile()
	{
		if ( csf == null )
		{
			JOptionPane.showMessageDialog(frame, "No data to save!", "Save As", JOptionPane.WARNING_MESSAGE);
			return;
		}

		JFileChooser chooser = new JFileChooser(lastFolder);
		chooser.setDialogTitle("Save As");
		chooser.setFileFilter(new FileNameExtensionFilter("Compressed String File (*.csf)", "csf"));

		if ( chooser.showSaveDialog(frame) != JFileChooser.APPROVE_OPTION )
			return;

		File file = chooser.getSelectedFile();
		if ( !file.getName().toLowerCase().endsWith(".csf") )
			file = new File(file.getAbsolutePath() + ".csf");

		try
		{
			CsfWriter.write(csf, file.toPath());
			selectedFile = file;
			lastFolder = file.getParentFile();
			setDirty(false);
			updateStatus();
			JOptionPane.showMessageDialog(frame, "File saved successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
		}
		catch ( Exception ex )
		{
			ex.printStackTrace();
			JOptionPane.showMessageDialog(frame, "Save failed:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void updateStatus()
	{
		if ( csf == null )
		{
			statusLabel.setText(" Ready");
			return;
		}

		CsfTableModel model = (CsfTableModel) table.getModel();

		int total = model.getRows().size();
		int translated = 0;

		// Count rows whose translation differs from the source -- the same rule
		// the Status column uses (CsfTableModel.isTranslated).
		for ( CsfTableRow r : model.getRows() )
		{
			if ( CsfTableModel.isTranslated(r) )
			{
				translated++;
			}
		}

		statusLabel.setText(String.format(" CSF v%d  |  Total: %d strings  |  Translated: %d", (csf.getHeader() != null ? csf.getHeader().getVersion() : 0), total, translated));
	}

	// ------------------------------------------------------------------------
	// Dirty state / window title
	// ------------------------------------------------------------------------

	private void setDirty( boolean value )
	{
		if ( dirty == value )
		{
			return;
		}
		dirty = value;
		updateTitle();
	}

	private void updateTitle()
	{
		String base = APP_TITLE;
		if ( selectedFile != null )
		{
			base += " - " + selectedFile.getName();
		}
		frame.setTitle((dirty ? "*" : "") + base);
	}

	/**
	 * @return true if it is OK to proceed (no changes, or the user agreed to discard).
	 */
	private boolean confirmDiscardIfDirty()
	{
		if ( !dirty )
		{
			return true;
		}

		int r = JOptionPane.showConfirmDialog(	frame,
												"Unsaved changes will be lost.\nDo you want to continue?",
												"Unsaved changes",
												JOptionPane.OK_CANCEL_OPTION,
												JOptionPane.WARNING_MESSAGE);

		return r == JOptionPane.OK_OPTION;
	}
}
