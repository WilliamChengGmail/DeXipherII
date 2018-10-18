DROP TABLE test_linker_node ;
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
DROP TABLE test_linker_link ;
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
CREATE UNIQUE NONCLUSTERED INDEX test_linker_node_type_name ON test_linker_node(type, name) WHERE name IS NOT NULL;
CREATE UNIQUE NONCLUSTERED INDEX test_linker_node_type_key1 ON test_linker_node(type, key1) WHERE key1 IS NOT NULL;
CREATE UNIQUE NONCLUSTERED INDEX test_linker_node_type_key2 ON test_linker_node(type, key2) WHERE key2 IS NOT NULL;
CREATE UNIQUE NONCLUSTERED INDEX test_linker_node_type_key3 ON test_linker_node(type, key3) WHERE key3 IS NOT NULL;

CREATE UNIQUE NONCLUSTERED INDEX test_linker_link_type_key1 ON test_linker_link(type, key1) WHERE key1 IS NOT NULL;
CREATE UNIQUE NONCLUSTERED INDEX test_linker_link_type_key2 ON test_linker_link(type, key2) WHERE key2 IS NOT NULL;
CREATE UNIQUE NONCLUSTERED INDEX test_linker_link_type_key3 ON test_linker_link(type, key3) WHERE key3 IS NOT NULL;
CREATE UNIQUE NONCLUSTERED INDEX test_linker_link_type_parent_child ON test_linker_link(type, parent_id, child_id) ;

ALTER TABLE test_linker_node ADD UNIQUE (type, name);
ALTER TABLE test_linker_node ADD UNIQUE (type, key1);
ALTER TABLE test_linker_node ADD UNIQUE (type, key2);
ALTER TABLE test_linker_node ADD UNIQUE (type, key3);

ALTER TABLE test_linker_link ADD UNIQUE (type, parent_id, child_id);
ALTER TABLE test_linker_link ADD UNIQUE (type, key1);
ALTER TABLE test_linker_link ADD UNIQUE (type, key2);
ALTER TABLE test_linker_link ADD UNIQUE (type, key3);