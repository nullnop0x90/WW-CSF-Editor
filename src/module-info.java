/**
 * 
 */
/**
 * 
 */
module WW_CSF_Editor
{
	requires java.desktop;

	requires com.fasterxml.jackson.core;
	requires com.fasterxml.jackson.databind;
	requires com.formdev.flatlaf;

	exports org.nox.helper.model;

	opens org.nox.helper.model to com.fasterxml.jackson.databind;
}