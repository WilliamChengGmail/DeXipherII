

DROP TABLE auth_test_data_object ;
CREATE TABLE auth_test_data_object (
	id char(36) NOT NULL,
	type varchar(64) NOT NULL,
	account char(36) NOT NULL,
	group_name varchar(64) NOT NULL,
	u_0 TINYINT NOT NULL,
	g_0 TINYINT NOT NULL,
	o_0 TINYINT NOT NULL,
	u_1 TINYINT NOT NULL,
	g_1 TINYINT NOT NULL,
	o_1 TINYINT NOT NULL,
	u_2 TINYINT NOT NULL,
	g_2 TINYINT NOT NULL,
	o_2 TINYINT NOT NULL,
	u_3 TINYINT NOT NULL,
	g_3 TINYINT NOT NULL,
	o_3 TINYINT NOT NULL,
	u_4 TINYINT NOT NULL,
	g_4 TINYINT NOT NULL,
	o_4 TINYINT NOT NULL,
	u_5 TINYINT NOT NULL,
	g_5 TINYINT NOT NULL,
	o_5 TINYINT NOT NULL,
	u_6 TINYINT NOT NULL,
	g_6 TINYINT NOT NULL,
	o_6 TINYINT NOT NULL,
	u_7 TINYINT NOT NULL,
	g_7 TINYINT NOT NULL,
	o_7 TINYINT NOT NULL,
	u_8 TINYINT NOT NULL,
	g_8 TINYINT NOT NULL,
	o_8 TINYINT NOT NULL,
	u_9 TINYINT NOT NULL,
	g_9 TINYINT NOT NULL,
	o_9 TINYINT NOT NULL,
    PRIMARY KEY (id)
) ;

DROP TABLE auth_test_linker_node ;
CREATE TABLE auth_test_linker_node ( 	
	id			CHAR(36) NOT NULL
	,type		VARCHAR(256) NOT NULL
	,name		VARCHAR(256) NULL
	,key1		VARCHAR(256) NULL
	,key2		VARCHAR(256) NULL
	,key3		VARCHAR(256) NULL
	,attributes	VARCHAR(2048) NULL
	,PRIMARY KEY ( id )
);
DROP TABLE auth_test_linker_link ;
CREATE TABLE auth_test_linker_link ( 	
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
CREATE UNIQUE NONCLUSTERED INDEX auth_test_linker_node_type_name ON auth_test_linker_node(type, name) WHERE name IS NOT NULL;
CREATE UNIQUE NONCLUSTERED INDEX auth_test_linker_node_type_key1 ON auth_test_linker_node(type, key1) WHERE key1 IS NOT NULL;
CREATE UNIQUE NONCLUSTERED INDEX auth_test_linker_node_type_key2 ON auth_test_linker_node(type, key2) WHERE key2 IS NOT NULL;
CREATE UNIQUE NONCLUSTERED INDEX auth_test_linker_node_type_key3 ON auth_test_linker_node(type, key3) WHERE key3 IS NOT NULL;

CREATE UNIQUE NONCLUSTERED INDEX auth_test_linker_link_type_key1 ON auth_test_linker_link(type, key1) WHERE key1 IS NOT NULL;
CREATE UNIQUE NONCLUSTERED INDEX auth_test_linker_link_type_key2 ON auth_test_linker_link(type, key2) WHERE key2 IS NOT NULL;
CREATE UNIQUE NONCLUSTERED INDEX auth_test_linker_link_type_key3 ON auth_test_linker_link(type, key3) WHERE key3 IS NOT NULL;
CREATE UNIQUE NONCLUSTERED INDEX auth_test_linker_link_type_parent_child ON auth_test_linker_link(type, parent_id, child_id) ;

ALTER TABLE auth_test_linker_node ADD UNIQUE (type, name);
ALTER TABLE auth_test_linker_node ADD UNIQUE (type, key1);
ALTER TABLE auth_test_linker_node ADD UNIQUE (type, key2);
ALTER TABLE auth_test_linker_node ADD UNIQUE (type, key3);

ALTER TABLE auth_test_linker_link ADD UNIQUE (type, parent_id, child_id);
ALTER TABLE auth_test_linker_link ADD UNIQUE (type, key1);
ALTER TABLE auth_test_linker_link ADD UNIQUE (type, key2);
ALTER TABLE auth_test_linker_link ADD UNIQUE (type, key3);



CREATE TABLE authority_access (
	id				VARCHAR(128) NOT NULL UNIQUE, 
	passwd			VARCHAR(256) NULL,
	access_id		CHAR(36) NULL,
	create_ts		TIMESTAMP NULL,
	update_ts   	TIMESTAMP NULL,
	last_access_ts  TIMESTAMP NULL,
	PRIMARY KEY(id)
) ;

INSERT INTO authority_access (id,access_id) values('b95502046@gmail.com','06360dc7-4765-4b52-b903-d81d1642c306');                                    
INSERT INTO authority_access (id,access_id) values('fukuan.hsu@gmail.com','105f0a8c-b4e5-4d70-a637-4e9f4d37277a');                                    
INSERT INTO authority_access (id,access_id) values('befoo.lin@gmail.com','10cd0eda-8832-4bee-a3c2-5ee5c58c4bb4');                                    
INSERT INTO authority_access (id,access_id) values('alie2867@gmail.com','122fe693-d471-41ac-b03c-c4564be79afc');                                    
INSERT INTO authority_access (id,access_id) values('anderson.yeh@gmail.com','173d47a9-6fd9-4594-9f90-134068de1ad9');                                    
INSERT INTO authority_access (id,access_id) values('poshousu@gmail.com','2b4439ac-3359-4688-bff4-a355648c6e3f');                                    
INSERT INTO authority_access (id,access_id) values('chaohw@gmail.com','2fa7e198-b024-4e39-90a0-cbffafd1b5c8');                                    
INSERT INTO authority_access (id,access_id) values('skylin.c900712@msa.hinet.net','3ac978f5-53ab-4340-bbe7-d320a0cce30a');                                    
INSERT INTO authority_access (id,access_id) values('mollytsaime@gmail.com','68395b13-c63c-4b52-a0dd-ba1102e8192e');                                    
INSERT INTO authority_access (id,access_id) values('hshihyingm@gmail.com','4314e7e3-f8e5-4643-aa2f-28cf4ea80d86');                                    
INSERT INTO authority_access (id,access_id) values('bluecloud921@hotmail.com','5d01b7a5-4fc2-4108-a9ae-b7ccf20312c7');                                    
INSERT INTO authority_access (id,access_id) values('jc_liu_tw@hotmail.com','61359d85-ee4d-41f1-b10d-7a8852c3666b');                                    
INSERT INTO authority_access (id,access_id) values('huang.chen.ko@gmail.com','6d679e95-b378-47a9-b3ff-1c9889eba1a6');                                    
INSERT INTO authority_access (id,access_id) values('inhome.lai@gmail.com','77944987-c2d1-4152-99ab-19a6bd01df1f');                                    
INSERT INTO authority_access (id,access_id) values('phl.tsai@gmail.com','84fec003-867d-4a83-bd71-f765ec8c0d74');                                    
INSERT INTO authority_access (id,access_id) values('juyin.ma@gmail.com','9f9c37bb-70b4-4728-bf8b-1891cfee0fb2');                                    
INSERT INTO authority_access (id,access_id) values('alice_liu@tirc.com.tw','ab300c0d-e221-4208-bb46-22b5a862ce74');                                    
INSERT INTO authority_access (id,access_id) values('h19840308@gmail.com','acf0a6b9-283f-484e-ba87-7afb2bbf7dec');                                    
INSERT INTO authority_access (id,access_id) values('shuyi.lin@gmail.com','b121c3b8-c234-41cf-8571-a471475b1f81');                                    
INSERT INTO authority_access (id,access_id) values('koshinbin@gmail.com','b1cda678-360e-4837-be57-e587ef798975');                                    
INSERT INTO authority_access (id,access_id) values('ekin1007@gmail.com','b4fb59f4-e5a8-41a9-8a80-48e8ab3c7220');                                    
INSERT INTO authority_access (id,access_id) values('gundamseedrx78@gmail.com','b9eba46a-b294-4179-906f-b10ca18baaf3');                                    
INSERT INTO authority_access (id,access_id) values('kthuang.taiwan@gmail.com','ca72462b-cf23-493c-b47f-5f596f00ee3c');                                    
INSERT INTO authority_access (id,access_id) values('hsiehYF@gmail.com','e468f8be-d882-488b-9ac9-ddeb09b4d9ff');                                    
INSERT INTO authority_access (id,access_id) values('pierce730527@gmail.com','e5835b80-a713-4bcc-b934-4b8b81fa4091');                                    
INSERT INTO authority_access (id,access_id) values('ashulato@gmail.com','f22942d3-98bf-4bc6-9ff9-60dde78d8580');                                    
INSERT INTO authority_access (id,access_id) values('t76630@gmail.com','f9d2117b-a707-469c-9fc5-d89acd684645');                                    
INSERT INTO authority_access (id,access_id) values('superonizuka@gmail.com','ff1b4fe1-5b67-4d31-90be-c0e77d7c0ce2');                                    
