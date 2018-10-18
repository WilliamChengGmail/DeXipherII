package tirc.tool.rdbasst;

import java.util.Collection;

public class MetaData extends ValueObject {
	private String catalogName ;
	private Class<?> columnClass ;
	private int columnDisplaySize ;
	private String columnLabel ;
	private String columnName ;
	private String columnTypeName ;
	private int columnType ;
	private int precision ;
	private int scale ;
	private String schemaName ;
	private String tableName ;
	private boolean pk = false ;

	public boolean isPk() {
		return pk;
	}

	public void setPk(boolean pk) {
		this.pk = pk;
	}

	public String getCatalogName() {
		return catalogName;
	}

	public void setCatalogName(String catalogName) {
		this.catalogName = catalogName;
	}

	public Class<?> getColumnClass() {
		return columnClass;
	}

	public void setColumnClass(Class<?> columnClass) {
		this.columnClass = columnClass;
	}

	public int getColumnDisplaySize() {
		return columnDisplaySize;
	}

	public void setColumnDisplaySize(int columnDisplaySize) {
		this.columnDisplaySize = columnDisplaySize;
	}

	public String getColumnLabel() {
		return columnLabel;
	}

	public void setColumnLabel(String columnLabel) {
		this.columnLabel = columnLabel;
	}

	public String getColumnName() {
		return columnName;
	}

	public void setColumnName(String columnName) {
		this.columnName = columnName;
	}

	public String getColumnTypeName() {
		return columnTypeName;
	}

	public void setColumnTypeName(String columnTypeName) {
		this.columnTypeName = columnTypeName;
	}

	public int getColumnType() {
		return columnType;
	}

	public void setColumnType(int columnType) {
		this.columnType = columnType;
	}

	public int getPrecision() {
		return precision;
	}

	public void setPrecision(int precision) {
		this.precision = precision;
	}

	public int getScale() {
		return scale;
	}

	public void setScale(int scale) {
		this.scale = scale;
	}

	public String getSchemaName() {
		return schemaName;
	}

	public void setSchemaName(String schemaName) {
		this.schemaName = schemaName;
	}

	public String getTableName() {
		return tableName;
	}

	public void setTableName(String tableName) {
		this.tableName = tableName;
	}

	public String toString() {
		return
				"catalogName:" + catalogName
				+ ", columnClass:" + columnClass
				+ ", columnDisplaySize:" + columnDisplaySize
				+ ", columnLabel:" + columnLabel
				+ ", columnName:" + columnName
				+ ", columnTypeName:" + columnTypeName
				+ ", columnType:" + columnType
				+ ", precision:" + precision
				+ ", scale:" + scale
				+ ", schemaName:" + schemaName
				+ ", tableName:" + tableName ;
	}
}
