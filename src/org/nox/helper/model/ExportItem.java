package org.nox.helper.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class ExportItem
{
	@JsonProperty("id")
	private String id;

	@JsonProperty("variant")
	private int variant;

	@JsonProperty("original")
	private String original;

	@JsonProperty("translation")
	private String translation;

	@JsonProperty("extra")
	private String extra;

	public ExportItem()
	{
	}

	public ExportItem( String id, int variant, String original, String translation, String extra )
	{
		this.id = id;
		this.variant = variant;
		this.original = original;
		this.translation = translation;
		this.extra = extra;
	}

	public String getId()
	{
		return id;
	}

	public void setId( String id )
	{
		this.id = id;
	}

	public int getVariant()
	{
		return variant;
	}

	public void setVariant( int variant )
	{
		this.variant = variant;
	}

	public String getOriginal()
	{
		return original;
	}

	public void setOriginal( String original )
	{
		this.original = original;
	}

	public String getTranslation()
	{
		return translation;
	}

	public void setTranslation( String translation )
	{
		this.translation = translation;
	}

	public String getExtra()
	{
		return extra;
	}

	public void setExtra( String extra )
	{
		this.extra = extra;
	}

	@Override
	public String toString()
	{
		return "ExportItem{" + "id='" + id + '\'' + ", variant=" + variant + ", original='" + original + '\'' + ", translation='" + translation + '\''
				+ ", extra='" + extra + '\'' + '}';
	}
}