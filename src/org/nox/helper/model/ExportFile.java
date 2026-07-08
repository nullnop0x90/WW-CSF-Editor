package org.nox.helper.model;

import java.util.ArrayList;
import java.util.List;

public class ExportFile
{
	/**
	 * Game name.
	 */
	private String game = "Nox";

	/**
	 * Export format version.
	 */
	private int version = 1;

	/**
	 * Language of original CSF.
	 */
	private String language = "English";

	/**
	 * Export time.
	 */
	private long timestamp = System.currentTimeMillis();

	/**
	 * Total exported strings.
	 */
	private int totalStrings;

	/**
	 * All exported entries.
	 */
	private List<ExportItem> items = new ArrayList<>();

	public ExportFile()
	{

	}

	public String getGame()
	{
		return game;
	}

	public void setGame( String game )
	{
		this.game = game;
	}

	public int getVersion()
	{
		return version;
	}

	public void setVersion( int version )
	{
		this.version = version;
	}

	public String getLanguage()
	{
		return language;
	}

	public void setLanguage( String language )
	{
		this.language = language;
	}

	public long getTimestamp()
	{
		return timestamp;
	}

	public void setTimestamp( long timestamp )
	{
		this.timestamp = timestamp;
	}

	public int getTotalStrings()
	{
		return totalStrings;
	}

	public void setTotalStrings( int totalStrings )
	{
		this.totalStrings = totalStrings;
	}

	public List<ExportItem> getItems()
	{
		return items;
	}

	public void setItems( List<ExportItem> items )
	{
		this.items = items;
	}

	@Override
	public String toString()
	{
		return "ExportFile{" + "game='" + game + '\'' + ", version=" + version + ", language='" + language + '\'' + ", timestamp=" + timestamp
				+ ", totalStrings=" + totalStrings + ", items=" + items.size() + '}';
	}
}
