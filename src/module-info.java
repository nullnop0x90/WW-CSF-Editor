/**
 * 
 */
/**
 * 
 */
module NOX_translate_helper
{
	requires java.desktop;

	requires com.fasterxml.jackson.core;
	requires com.fasterxml.jackson.databind;

	exports org.nox.helper.model;

	opens org.nox.helper.model to com.fasterxml.jackson.databind;
}