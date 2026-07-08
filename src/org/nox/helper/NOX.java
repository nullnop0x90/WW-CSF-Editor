package org.nox.helper;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.Toolkit;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import javax.swing.ImageIcon;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.filechooser.FileNameExtensionFilter;

import org.nox.helper.model.CsfTableModel;
import org.nox.helper.model.CsfTableRow;
import org.nox.helper.model.JsonExporter;
import org.nox.helper.model.JsonImporter;
import org.nox.helper.object.CsfFile;
import org.nox.helper.object.CsfLabel;
import org.nox.helper.object.CsfReader;
import org.nox.helper.object.CsfValue;

public class NOX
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
					NOX window = new NOX();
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
	public NOX()
	{
		initialize();
	}

	/**
	 * Initialize the contents of the frame.
	 */
	private void initialize()
	{
		frame = new JFrame();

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
		JMenuItem itemExit = new JMenuItem("Exit");
		
		itemOpen.setIcon(new ImageIcon(getClass().getResource("/icons/open.png")));
		itemImport.setIcon(new ImageIcon(getClass().getResource("/icons/import.png")));
		itemExport.setIcon(new ImageIcon(getClass().getResource("/icons/export.png")));
		itemSave.setIcon(new ImageIcon(getClass().getResource("/icons/save.png")));
		itemExit.setIcon(new ImageIcon(getClass().getResource("/icons/exit.png")));

		itemOpen.addActionListener(e -> openFile());
		itemExport.addActionListener(e -> exportJson());
		itemImport.addActionListener(e -> importJson());
		itemSave.addActionListener(e -> JOptionPane.showMessageDialog(frame, "Save"));
		itemExit.addActionListener(e -> System.exit(0));

		menuFile.add(itemOpen);
		menuFile.addSeparator();
		menuFile.add(itemImport);
		menuFile.addSeparator();
		menuFile.add(itemExport);
		menuFile.addSeparator();
		menuFile.add(itemSave);
		menuFile.addSeparator();
		menuFile.add(itemExit);

		JMenu menuHelp = new JMenu("Help");
		JMenuItem aboutItem = new JMenuItem("About");
		aboutItem.addActionListener(e -> JOptionPane.showMessageDialog(frame, "NOX Translate Helper\nVersion 1.0"));
		menuHelp.add(aboutItem);
		
		menuBar.add(menuFile);
		menuBar.add(menuHelp);

		frame.setJMenuBar(menuBar);
		frame.getContentPane().setLayout(new BorderLayout());

		JScrollPane scrollPane = new JScrollPane();

		frame.getContentPane().add(scrollPane, BorderLayout.CENTER);

		scrollPane.setBounds(0, 0, frame.getWidth(), frame.getHeight());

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
	}

	private File selectedFile = null;
	private File lastFolder = new File(System.getProperty("user.home"));
	private JTable table;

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
			// JOptionPane.showMessageDialog(frame, "Selected:\n" + selectedFile.getAbsolutePath());
			System.out.println(selectedFile.getAbsolutePath());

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

			}
			catch ( IOException e )
			{
				e.printStackTrace();
			}
		}
	}
}
