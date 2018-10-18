CREATE TABLE rdbasst_test (
	id			CHAR(36) NOT NULL,
	type_varchar	VARCHAR(50),
	type_text		VARCHAR(4000), -- TEXT may mapping to Clob
	type_int		INT,
	type_begint		BIGINT,
	type_decimal	DECIMAL(10,2),
	type_date		DATE,
	type_time		TIME,
	type_datetime	DATETIME,
	type_datetime2	DATETIME2,
	updated_ts	DATETIME,
	created_ts	DATETIME,
	PRIMARY KEY (id)
);