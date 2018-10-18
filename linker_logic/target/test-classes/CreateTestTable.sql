CREATE TABLE test_linker_node ( 	
	id			CHAR(36) NOT NULL
	,type		VARCHAR(256) NOT NULL
	,name		VARCHAR(256) NULL
	,key1		VARCHAR(256) NULL
	,key2		VARCHAR(256) NULL
	,key3		VARCHAR(256) NULL
	,attributes	VARCHAR(2048) NULL
	,PRIMARY KEY ( id )
);
CREATE TABLE test_linker_link ( 	
	id			CHAR(36) NOT NULL
	,type		VARCHAR(256) NOT NULL
	,parent_id	VARCHAR(36) NOT NULL
	,child_id	VARCHAR(36) NOT NULL
	,key1		VARCHAR(256) NULL
	,key2		VARCHAR(256) NULL
	,key3		VARCHAR(256) NULL
	,attributes	VARCHAR(2048) NULL
	,PRIMARY KEY ( id )
);

ALTER TABLE test_linker_node ADD UNIQUE (type, name);
ALTER TABLE test_linker_node ADD UNIQUE (type, key1);
ALTER TABLE test_linker_node ADD UNIQUE (type, key2);
ALTER TABLE test_linker_node ADD UNIQUE (type, key3);

ALTER TABLE test_linker_link ADD UNIQUE (type, parent_id, child_id);
ALTER TABLE test_linker_link ADD UNIQUE (type, key1);
ALTER TABLE test_linker_link ADD UNIQUE (type, key2);
ALTER TABLE test_linker_link ADD UNIQUE (type, key3);