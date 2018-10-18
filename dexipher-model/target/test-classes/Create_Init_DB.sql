DROP TABLE IF EXISTS assay;
DROP TABLE IF EXISTS assay_sample;
DROP TABLE IF EXISTS assay_well;
DROP TABLE IF EXISTS bead;
DROP TABLE IF EXISTS calibration;
DROP TABLE IF EXISTS calibration_enc;
DROP TABLE IF EXISTS data_object;
DROP TABLE IF EXISTS installed_app;
DROP TABLE IF EXISTS kit_enc;
DROP TABLE IF EXISTS linker_link;
DROP TABLE IF EXISTS linker_node;
DROP TABLE IF EXISTS logger;
DROP TABLE IF EXISTS nickname;
DROP TABLE IF EXISTS panel;
DROP TABLE IF EXISTS panel_bead;
DROP TABLE IF EXISTS pi_mask;
DROP TABLE IF EXISTS protocol;
DROP TABLE IF EXISTS protocol_bead_def;
DROP TABLE IF EXISTS raw_assay;
DROP TABLE IF EXISTS raw_assay_well;

CREATE TABLE assay ( 
    id              CHAR(36)    NOT NULL,
    raw_assay_id    CHAR(36)    NOT NULL,
    sn              SMALLINT    NOT NULL,
    analyzer_type   TINYINT,
    analyzer_id     CHAR(36),
    status          TINYINT,
    creator_id      CHAR(36),
    creator_name    VARCHAR(64),
    created_ts      DATETIME,
    PRIMARY KEY(id)
) ;

CREATE TABLE assay_sample (
    id          CHAR(36)        NOT NULL,
    assay_id    CHAR(36)        NOT NULL,
    well_type   SMALLINT        NOT NULL,
    well_sn     SMALLINT        NOT NULL,
    sample_desc VARCHAR(256),
    patient_name VARCHAR(64),
    patient_DOB DATE,
    cancer_type VARCHAR(64),
    specimen_id VARCHAR(64),
    PRIMARY KEY(id),
    CONSTRAINT assay_sample_unique UNIQUE(assay_id, well_type, well_sn) 
) ;

CREATE TABLE assay_well (
    id              CHAR(36)        NOT NULL,
    assay_id        CHAR(36)        NOT NULL,
    assay_sample_id CHAR(36)        NOT NULL,
    well_idx        SMALLINT        NOT NULL,
    PRIMARY KEY(id),
    CONSTRAINT assay_well_unique UNIQUE(assay_id, well_idx) 
) ;

CREATE TABLE bead ( 
    raw_assay_id    CHAR(36)    NOT NULL,
    well_idx        SMALLINT    NOT NULL,
    frame_idx       SMALLINT    NOT NULL,
    bead_idx        INT         NOT NULL,
    bead_code       VARCHAR(16) NOT NULL,
    x               INT,
    y               INT,
    fl1             INT,
    fl2             INT,
    front           SMALLINT,
    distance 		SMALLINT,
    PRIMARY KEY(raw_assay_id, well_idx, frame_idx, bead_idx)
) ;

CREATE TABLE calibration (
    id          CHAR(36)        NOT NULL,
    kit_id      CHAR(36),
    instrument_model    VARCHAR(128)    NOT NULL,
    instrument_sn       VARCHAR(128)    NOT NULL,
    calibration_factor  FLOAT,
    calibration_blank   INT,
    creator_id          CHAR(36)        ,
    creator_name        VARCHAR(128)    ,
    lot_id				VARCHAR(64)	NULL,
    created_ts          DATETIME,
    PRIMARY KEY(id)
) ;

CREATE TABLE calibration_enc (
    id          CHAR(36)            NOT NULL,
    kit_id      VARCHAR(128),
    lot_number  VARCHAR(128)        NOT NULL,
    instrument_model    VARCHAR(128) NOT NULL,
    lot_id1     SMALLINT            NOT NULL,
    lot_id2     SMALLINT            NOT NULL,
    signal_value    VARCHAR(256)    NOT NULL,
    upper_limit    VARCHAR(256)    NOT NULL,
    lower_limit    VARCHAR(256)    NOT NULL,
    expiration_date DATE            NOT NULL,
    created_ts  DATETIME,
    PRIMARY KEY(id),
    CONSTRAINT calibration_enc_version UNIQUE(instrument_model,lot_id1,lot_id2) 
) ;

CREATE TABLE data_object (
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

CREATE TABLE installed_app (
	id			CHAR(36)		NOT NULL,
	dexipher_sn	VARCHAR(128)	NOT NULL,
    app_name    VARCHAR(128)    NOT NULL,
    app_major1  SMALLINT        NOT NULL,
    app_minor1  SMALLINT        NOT NULL,
    app_minor2  SMALLINT        NOT NULL,
    app_branch  SMALLINT        NOT NULL,
	path		VARCHAR(256)	NOT NULL,
	exe_name	VARCHAR(128)	NOT NULL,
    PRIMARY KEY(id),
    CONSTRAINT installed_app_unique UNIQUE(dexipher_sn, app_name, app_major1, app_minor1, app_minor2, app_branch ) 	
);

CREATE TABLE kit_enc (
    id          CHAR(36)        NOT NULL,
    kit_id      VARCHAR(128),   
    lot_number  VARCHAR(128)    NOT NULL,
    kit_name    VARCHAR(256)    NOT NULL,
    app_name    VARCHAR(128)    NOT NULL,
    app_major1  SMALLINT        NOT NULL,
    app_minor1  SMALLINT        NOT NULL,
    app_minor2  SMALLINT        NOT NULL,
    app_branch  SMALLINT        NOT NULL,
    lot_id1     SMALLINT            NULL,
    lot_id2     SMALLINT            NULL,
    lot_id_v2   VARCHAR(1024)       NULL,
    expiration_date DATE        NOT NULL,
    created_ts   DATETIME,
    PRIMARY KEY(id),
    CONSTRAINT kit_enc_unique UNIQUE(lot_number, kit_id, lot_id1, lot_id2) 	
);

CREATE TABLE linker_link ( 	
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

CREATE TABLE linker_node ( 	
	id			CHAR(36) NOT NULL
	,type		VARCHAR(256) NOT NULL
	,name		VARCHAR(256) NULL
	,key1		VARCHAR(256) NULL
	,key2		VARCHAR(256) NULL
	,key3		VARCHAR(256) NULL
	,attributes	VARCHAR(2048) NULL
	,PRIMARY KEY ( id )
);

--CREATE UNIQUE NONCLUSTERED INDEX linker_node_type_name ON linker_node(type, name) WHERE name IS NOT NULL;
--CREATE UNIQUE NONCLUSTERED INDEX linker_node_type_key1 ON linker_node(type, key1) WHERE key1 IS NOT NULL;
--CREATE UNIQUE NONCLUSTERED INDEX linker_node_type_key2 ON linker_node(type, key2) WHERE key2 IS NOT NULL;
--CREATE UNIQUE NONCLUSTERED INDEX linker_node_type_key3 ON linker_node(type, key3) WHERE key3 IS NOT NULL;

--CREATE UNIQUE NONCLUSTERED INDEX linker_link_type_key1 ON linker_link(type, key1) WHERE key1 IS NOT NULL;
--CREATE UNIQUE NONCLUSTERED INDEX linker_link_type_key2 ON linker_link(type, key2) WHERE key2 IS NOT NULL;
--CREATE UNIQUE NONCLUSTERED INDEX linker_link_type_key3 ON linker_link(type, key3) WHERE key3 IS NOT NULL;
--CREATE UNIQUE NONCLUSTERED INDEX linker_link_type_parent_child ON linker_link(type, parent_id, child_id) ;

ALTER TABLE linker_node ADD UNIQUE (type, name);
ALTER TABLE linker_node ADD UNIQUE (type, key1);
ALTER TABLE linker_node ADD UNIQUE (type, key2);
ALTER TABLE linker_node ADD UNIQUE (type, key3);

ALTER TABLE linker_link ADD UNIQUE (type, parent_id, child_id);
ALTER TABLE linker_link ADD UNIQUE (type, key1);
ALTER TABLE linker_link ADD UNIQUE (type, key2);
ALTER TABLE linker_link ADD UNIQUE (type, key3);


CREATE TABLE logger (
	id				CHAR(36) NOT NULL,
    instrument_sn	VARCHAR(128),
    dexipher_sn		VARCHAR(128),
	log_type		TINYINT,  --1.operation 2.hardware 
	source_type		VARCHAR(128), --protocol/panel/assay/calibration/account
	source_id		VARCHAR(64),
	action			VARCHAR(128), --insert/update/delete/import/export/run/calibrate/login/logout
	detail			VARCHAR(512),
    account			VARCHAR(36),
	created_ts		datetime,
	PRIMARY KEY (id)
);

CREATE TABLE nickname (
    id				CHAR(36) NOT NULL,
    value     	VARCHAR(64),
    PRIMARY KEY (id) 
) ;

CREATE TABLE panel (
    id char(36) NOT NULL,
    panel_name varchar(256) NULL,
    panel_desc varchar(512) NULL,
    created_ts datetime NULL,
    PRIMARY KEY (id),
    CONSTRAINT panel_name_unique UNIQUE(panel_name) 
);    


CREATE TABLE panel_bead(
    id char(36) NOT NULL,
    panel_id char(36) NULL,
    mask_id varchar(16) NOT NULL,
    bead_type tinyint NULL,
    bead_desc varchar(256) NULL,
    PRIMARY KEY (id)
);


CREATE TABLE pi_mask (
    id          VARCHAR(16)      NOT NULL,
    bead_code     VARCHAR(16)      NOT NULL,
    mask_group  VARCHAR(16),
    PRIMARY KEY (id) 
) ;


CREATE TABLE protocol (
    id char(36) NOT NULL,
    protocol_name varchar(256) NULL,
    protocol_type tinyint NULL,
    panel_id char(36) NULL,
    conditions varchar(2048) NULL,
    protocol_desc varchar(1024) NULL,
    status tinyint NULL,
    creator_id char(36) NULL,
    creator_name varchar(64) NULL,
    curve_fitting tinyint NULL,
    weight tinyint NULL,
    created_ts datetime NULL,
    PRIMARY KEY (id),
    CONSTRAINT protocol_name_unique UNIQUE(protocol_name) 
);


CREATE TABLE protocol_bead_def (
    id char(36) NOT NULL,
    protocol_id char(36) NOT NULL,
    mask_id varchar(16) NOT NULL,
    bead_type tinyint NOT NULL,
    bead_desc varchar(256) NULL,
    standard_unit varchar(32) NULL,
    control_unit varchar(32) NULL,
    standard_concentration varchar(256) NULL,
    control_concentration varchar(256) NULL,
    PRIMARY KEY (id)
);


CREATE TABLE raw_assay (
    id char(36) NOT NULL,
    assay_name varchar(256) NOT NULL,
    category varchar(64) NULL,
    plate_id varchar(64) NULL,
    creator_id char(36) NULL,
    creator_name varchar(64) NULL,
    created_ts datetime NULL,
    calibration_factor float NULL,
    calibration_blank int NULL,
    calibration_ts datetime NULL,
    instrument_model varchar(128) NULL,
    instrument_sn varchar(256) NULL,
    software_version varchar(32) NULL,
    image_lib_version varchar(32) NULL,
    firmware_version varchar(32) NULL,
    pause_count TINYINT NOT NULL DEFAULT(0),
    frame_pattern varchar(45) NULL,
    expired_flag TINYINT NOT NULL DEFAULT(0),
    view_type TINYINT NOT NULL,
    radius SMALLINT NULL,
    create_type TINYINT NULL,
    assay_ts datetime NULL,
    PRIMARY KEY (id),
    CONSTRAINT raw_assay_name_unique UNIQUE(assay_name) 
);

CREATE TABLE raw_assay_well (
    id              CHAR(36)        NOT NULL,
    raw_assay_id    CHAR(36)        NOT NULL,
    well_idx        SMALLINT        NOT NULL,
    status          TINYINT         NOT NULL,
    description VARCHAR(256) NULL,
    version TINYINT NULL,
    updated_ts datetime NULL,
    PRIMARY KEY(id),
    CONSTRAINT raw_assay_well_unique UNIQUE(raw_assay_id, well_idx) 
);

INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZA_1', '0', 'ZA');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZA_10', '64', 'ZA');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZA_11', '72', 'ZA');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZA_12', '89', 'ZA');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZA_13', '95', 'ZA');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZA_14', '100', 'ZA');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZA_15', '111', 'ZA');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZA_16', '127', 'ZA');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZA_17', '165', 'ZA');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZA_18', '188', 'ZA');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZA_19', '189', 'ZA');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZA_2', '1', 'ZA');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZA_20', '261', 'ZA');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZA_21', '278', 'ZA');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZA_22', '279', 'ZA');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZA_23', '287', 'ZA');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZA_24', '295', 'ZA');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZA_25', '307', 'ZA');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZA_26', '313', 'ZA');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZA_27', '330', 'ZA');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZA_28', '343', 'ZA');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZA_29', '347', 'ZA');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZA_3', '7', 'ZA');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZA_30', '376', 'ZA');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZA_31', '392', 'ZA');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZA_32', '422', 'ZA');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZA_33', '437', 'ZA');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZA_34', '440', 'ZA');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZA_35', '449', 'ZA');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZA_36', '1023', 'ZA');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZA_4', '9', 'ZA');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZA_5', '17', 'ZA');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZA_6', '25', 'ZA');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZA_7', '33', 'ZA');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZA_8', '42', 'ZA');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZA_9', '51', 'ZA');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZB_1', '2', 'ZB');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZB_10', '65', 'ZB');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZB_11', '73', 'ZB');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZB_12', '90', 'ZB');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZB_13', '96', 'ZB');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZB_14', '101', 'ZB');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZB_15', '112', 'ZB');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZB_16', '128', 'ZB');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZB_17', '166', 'ZB');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZB_18', '190', 'ZB');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZB_19', '191', 'ZB');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZB_2', '3', 'ZB');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZB_20', '262', 'ZB');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZB_21', '280', 'ZB');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZB_22', '281', 'ZB');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZB_23', '288', 'ZB');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZB_24', '296', 'ZB');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZB_25', '308', 'ZB');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZB_26', '314', 'ZB');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZB_27', '331', 'ZB');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZB_28', '344', 'ZB');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZB_29', '348', 'ZB');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZB_3', '8', 'ZB');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZB_30', '377', 'ZB');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZB_31', '393', 'ZB');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZB_32', '423', 'ZB');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZB_33', '438', 'ZB');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZB_34', '441', 'ZB');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZB_35', '450', 'ZB');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZB_36', '1022', 'ZB');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZB_4', '10', 'ZB');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZB_5', '18', 'ZB');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZB_6', '26', 'ZB');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZB_7', '34', 'ZB');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZB_8', '43', 'ZB');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZB_9', '52', 'ZB');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZC_1', '4', 'ZC');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZC_10', '66', 'ZC');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZC_11', '74', 'ZC');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZC_12', '91', 'ZC');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZC_13', '97', 'ZC');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZC_14', '102', 'ZC');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZC_15', '113', 'ZC');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZC_16', '129', 'ZC');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZC_17', '167', 'ZC');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZC_18', '192', 'ZC');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZC_19', '193', 'ZC');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZC_2', '5', 'ZC');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZC_20', '263', 'ZC');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZC_21', '282', 'ZC');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZC_22', '283', 'ZC');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZC_23', '289', 'ZC');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZC_24', '297', 'ZC');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZC_25', '309', 'ZC');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZC_26', '320', 'ZC');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZC_27', '332', 'ZC');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZC_28', '345', 'ZC');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZC_29', '349', 'ZC');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZC_3', '11', 'ZC');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZC_30', '378', 'ZC');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZC_31', '394', 'ZC');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZC_32', '424', 'ZC');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZC_33', '439', 'ZC');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZC_34', '442', 'ZC');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZC_35', '451', 'ZC');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZC_36', '1021', 'ZC');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZC_4', '12', 'ZC');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZC_5', '19', 'ZC');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZC_6', '27', 'ZC');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZC_7', '35', 'ZC');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZC_8', '44', 'ZC');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZC_9', '53', 'ZC');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZD_1', '766', 'ZD');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZD_10', '902', 'ZD');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZD_11', '185', 'ZD');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZD_12', '652', 'ZD');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZD_13', '149', 'ZD');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZD_14', '993', 'ZD');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZD_15', '691', 'ZD');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZD_16', '505', 'ZD');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZD_17', '790', 'ZD');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZD_18', '329', 'ZD');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZD_19', '125', 'ZD');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZD_2', '155', 'ZD');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZD_20', '518', 'ZD');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZD_21', '911', 'ZD');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZD_22', '354', 'ZD');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZD_23', '464', 'ZD');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZD_24', '839', 'ZD');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZD_25', '967', 'ZD');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZD_26', '259', 'ZD');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZD_27', '792', 'ZD');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZD_28', '683', 'ZD');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZD_29', '1000', 'ZD');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZD_3', '359', 'ZD');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZD_30', '142', 'ZD');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZD_31', '593', 'ZD');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZD_32', '685', 'ZD');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZD_33', '783', 'ZD');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZD_34', '339', 'ZD');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZD_35', '735', 'ZD');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZD_36', '271', 'ZD');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZD_4', '952', 'ZD');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZD_5', '499', 'ZD');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZD_6', '468', 'ZD');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZD_7', '312', 'ZD');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZD_8', '408', 'ZD');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZD_9', '395', 'ZD');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZE_1', '254', 'ZE');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZE_10', '801', 'ZE');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZE_11', '934', 'ZE');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZE_12', '653', 'ZE');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZE_13', '742', 'ZE');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZE_14', '647', 'ZE');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZE_15', '899', 'ZE');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZE_16', '930', 'ZE');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZE_17', '988', 'ZE');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZE_18', '293', 'ZE');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZE_19', '463', 'ZE');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZE_2', '986', 'ZE');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZE_20', '578', 'ZE');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZE_21', '723', 'ZE');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZE_22', '454', 'ZE');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZE_23', '569', 'ZE');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZE_24', '965', 'ZE');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZE_25', '963', 'ZE');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZE_26', '397', 'ZE');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZE_27', '58', 'ZE');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZE_28', '387', 'ZE');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZE_29', '433', 'ZE');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZE_3', '1018', 'ZE');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZE_30', '230', 'ZE');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZE_31', '929', 'ZE');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZE_32', '32', 'ZE');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZE_33', '602', 'ZE');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZE_34', '557', 'ZE');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZE_35', '797', 'ZE');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZE_36', '21', 'ZE');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZE_4', '470', 'ZE');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZE_5', '948', 'ZE');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZE_6', '773', 'ZE');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZE_7', '944', 'ZE');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZE_8', '70', 'ZE');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZE_9', '445', 'ZE');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZF_1', '809', 'ZF');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZF_10', '855', 'ZF');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZF_11', '556', 'ZF');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZF_12', '912', 'ZF');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZF_13', '317', 'ZF');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZF_14', '179', 'ZF');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZF_15', '239', 'ZF');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZF_16', '873', 'ZF');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZF_17', '123', 'ZF');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZF_18', '920', 'ZF');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZF_2', '225', 'ZF');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZF_3', '1017', 'ZF');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZF_4', '411', 'ZF');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZF_5', '962', 'ZF');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZF_6', '311', 'ZF');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZF_7', '1003', 'ZF');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZF_8', '610', 'ZF');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZF_9', '991', 'ZF');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZG_1', '640', 'ZG');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZG_10', '478', 'ZG');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZG_11', '452', 'ZG');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZG_12', '388', 'ZG');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZG_13', '811', 'ZG');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZG_14', '552', 'ZG');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZG_15', '134', 'ZG');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZG_16', '770', 'ZG');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZG_17', '539', 'ZG');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZG_18', '718', 'ZG');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZG_19', '973', 'ZG');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZG_2', '182', 'ZG');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZG_20', '275', 'ZG');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZG_21', '558', 'ZG');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZG_22', '623', 'ZG');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZG_23', '643', 'ZG');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZG_24', '605', 'ZG');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZG_25', '363', 'ZG');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZG_26', '896', 'ZG');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZG_27', '846', 'ZG');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZG_28', '1020', 'ZG');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZG_29', '910', 'ZG');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZG_3', '730', 'ZG');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZG_30', '351', 'ZG');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZG_31', '726', 'ZG');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZG_32', '168', 'ZG');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZG_33', '981', 'ZG');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZG_34', '412', 'ZG');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZG_35', '852', 'ZG');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZG_36', '365', 'ZG');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZG_4', '336', 'ZG');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZG_5', '693', 'ZG');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZG_6', '1015', 'ZG');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZG_7', '504', 'ZG');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZG_8', '204', 'ZG');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZG_9', '617', 'ZG');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZH_1', '534', 'ZH');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZH_10', '815', 'ZH');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZH_11', '68', 'ZH');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZH_12', '642', 'ZH');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZH_13', '240', 'ZH');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZH_14', '951', 'ZH');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZH_15', '740', 'ZH');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZH_16', '222', 'ZH');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZH_17', '669', 'ZH');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZH_18', '446', 'ZH');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZH_19', '515', 'ZH');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZH_2', '430', 'ZH');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZH_20', '196', 'ZH');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZH_21', '654', 'ZH');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZH_22', '666', 'ZH');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZH_23', '379', 'ZH');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZH_24', '431', 'ZH');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZH_25', '601', 'ZH');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZH_26', '582', 'ZH');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZH_27', '361', 'ZH');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZH_28', '608', 'ZH');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZH_29', '353', 'ZH');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZH_3', '161', 'ZH');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZH_30', '114', 'ZH');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZH_31', '267', 'ZH');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZH_32', '664', 'ZH');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZH_33', '734', 'ZH');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZH_34', '481', 'ZH');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZH_35', '80', 'ZH');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZH_36', '889', 'ZH');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZH_4', '14', 'ZH');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZH_5', '457', 'ZH');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZH_6', '983', 'ZH');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZH_7', '933', 'ZH');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZH_8', '48', 'ZH');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZH_9', '906', 'ZH');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZJ_1', '675', 'ZJ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZJ_10', '826', 'ZJ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZJ_11', '554', 'ZJ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZJ_12', '304', 'ZJ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZJ_13', '233', 'ZJ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZJ_14', '620', 'ZJ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZJ_15', '483', 'ZJ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZJ_16', '825', 'ZJ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZJ_17', '615', 'ZJ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZJ_18', '626', 'ZJ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZJ_19', '979', 'ZJ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZJ_2', '670', 'ZJ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZJ_20', '567', 'ZJ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZJ_21', '736', 'ZJ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZJ_22', '338', 'ZJ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZJ_23', '632', 'ZJ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZJ_24', '435', 'ZJ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZJ_25', '888', 'ZJ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZJ_26', '1019', 'ZJ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZJ_27', '655', 'ZJ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZJ_28', '270', 'ZJ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZJ_29', '966', 'ZJ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZJ_3', '1010', 'ZJ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZJ_30', '202', 'ZJ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZJ_31', '884', 'ZJ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZJ_32', '421', 'ZJ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZJ_33', '148', 'ZJ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZJ_34', '299', 'ZJ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZJ_35', '346', 'ZJ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZJ_36', '941', 'ZJ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZJ_4', '969', 'ZJ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZJ_5', '418', 'ZJ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZJ_6', '406', 'ZJ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZJ_7', '492', 'ZJ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZJ_8', '938', 'ZJ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZJ_9', '989', 'ZJ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZK_1', '176', 'ZK');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZK_10', '154', 'ZK');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZK_11', '836', 'ZK');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZK_12', '503', 'ZK');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZK_13', '657', 'ZK');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZK_14', '358', 'ZK');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZK_15', '847', 'ZK');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZK_16', '321', 'ZK');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZK_17', '599', 'ZK');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZK_18', '194', 'ZK');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZK_19', '673', 'ZK');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZK_2', '871', 'ZK');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZK_20', '987', 'ZK');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZK_21', '677', 'ZK');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZK_22', '427', 'ZK');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZK_23', '477', 'ZK');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZK_24', '6', 'ZK');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZK_25', '420', 'ZK');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZK_26', '456', 'ZK');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZK_27', '588', 'ZK');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZK_28', '62', 'ZK');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZK_29', '616', 'ZK');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZK_3', '268', 'ZK');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZK_30', '151', 'ZK');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZK_31', '147', 'ZK');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZK_32', '61', 'ZK');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZK_33', '525', 'ZK');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZK_34', '532', 'ZK');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZK_35', '180', 'ZK');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZK_36', '942', 'ZK');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZK_4', '467', 'ZK');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZK_5', '868', 'ZK');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZK_6', '832', 'ZK');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZK_7', '384', 'ZK');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZK_8', '1014', 'ZK');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZK_9', '768', 'ZK');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZM_1', '710', 'ZM');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZM_10', '57', 'ZM');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZM_11', '136', 'ZM');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZM_12', '757', 'ZM');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZM_13', '380', 'ZM');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZM_14', '595', 'ZM');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZM_15', '231', 'ZM');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZM_16', '169', 'ZM');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZM_17', '132', 'ZM');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZM_18', '461', 'ZM');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZM_19', '799', 'ZM');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZM_2', '475', 'ZM');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZM_20', '772', 'ZM');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZM_21', '721', 'ZM');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZM_22', '651', 'ZM');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZM_23', '985', 'ZM');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZM_24', '223', 'ZM');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZM_25', '816', 'ZM');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZM_26', '1004', 'ZM');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZM_27', '976', 'ZM');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZM_28', '697', 'ZM');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZM_29', '953', 'ZM');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZM_3', '603', 'ZM');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZM_30', '704', 'ZM');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZM_31', '471', 'ZM');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZM_32', '656', 'ZM');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZM_33', '533', 'ZM');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZM_34', '584', 'ZM');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZM_35', '844', 'ZM');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZM_36', '996', 'ZM');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZM_4', '747', 'ZM');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZM_5', '526', 'ZM');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZM_6', '907', 'ZM');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZM_7', '186', 'ZM');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZM_8', '36', 'ZM');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZM_9', '638', 'ZM');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZN_1', '824', 'Z');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZN_10', '76', 'Z');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZN_11', '184', 'Z');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZN_12', '60', 'Z');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZN_13', '234', 'Z');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZN_14', '728', 'Z');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZN_15', '598', 'Z');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZN_16', '55', 'Z');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZN_17', '1002', 'Z');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZN_18', '447', 'Z');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZN_19', '978', 'Z');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZN_2', '244', 'Z');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZN_20', '748', 'Z');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZN_21', '851', 'Z');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZN_22', '41', 'Z');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZN_23', '571', 'Z');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZN_24', '83', 'Z');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZN_25', '434', 'Z');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZN_26', '258', 'Z');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZN_27', '819', 'Z');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZN_28', '729', 'Z');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZN_29', '210', 'Z');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZN_3', '879', 'Z');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZN_30', '767', 'Z');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZN_31', '211', 'Z');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZN_32', '936', 'Z');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZN_33', '372', 'Z');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZN_34', '793', 'Z');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZN_35', '820', 'Z');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZN_36', '232', 'Z');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZN_4', '614', 'Z');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZN_5', '840', 'Z');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZN_6', '409', 'Z');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZN_7', '968', 'Z');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZN_8', '880', 'Z');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZN_9', '706', 'Z');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZP_1', '249', 'ZP');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZP_10', '16', 'ZP');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZP_11', '324', 'ZP');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZP_12', '547', 'ZP');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZP_13', '47', 'ZP');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZP_14', '381', 'ZP');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZP_15', '913', 'ZP');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZP_16', '175', 'ZP');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZP_17', '316', 'ZP');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZP_18', '284', 'ZP');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZP_19', '886', 'ZP');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZP_2', '340', 'ZP');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZP_20', '834', 'ZP');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZP_21', '265', 'ZP');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZP_22', '383', 'ZP');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZP_23', '581', 'ZP');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZP_24', '117', 'ZP');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZP_25', '546', 'ZP');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZP_26', '135', 'ZP');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZP_27', '717', 'ZP');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZP_28', '915', 'ZP');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZP_29', '245', 'ZP');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZP_3', '172', 'ZP');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZP_30', '665', 'ZP');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZP_31', '519', 'ZP');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZP_32', '498', 'ZP');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZP_33', '15', 'ZP');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZP_34', '572', 'ZP');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZP_35', '164', 'ZP');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZP_36', '636', 'ZP');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZP_4', '133', 'ZP');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZP_5', '627', 'ZP');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZP_6', '980', 'ZP');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZP_7', '224', 'ZP');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZP_8', '69', 'ZP');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZP_9', '828', 'ZP');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZQ_1', '860', 'ZQ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZQ_10', '688', 'ZQ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZQ_11', '686', 'ZQ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZQ_12', '921', 'ZQ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZQ_13', '209', 'ZQ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZQ_14', '751', 'ZQ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZQ_15', '520', 'ZQ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZQ_16', '460', 'ZQ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZQ_17', '713', 'ZQ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZQ_18', '916', 'ZQ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZQ_19', '401', 'ZQ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZQ_2', '1009', 'ZQ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZQ_20', '294', 'ZQ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZQ_21', '802', 'ZQ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZQ_22', '682', 'ZQ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZQ_23', '787', 'ZQ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZQ_24', '116', 'ZQ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZQ_25', '130', 'ZQ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZQ_26', '1001', 'ZQ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZQ_27', '367', 'ZQ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZQ_28', '138', 'ZQ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZQ_29', '817', 'ZQ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZQ_3', '118', 'ZQ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZQ_30', '650', 'ZQ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZQ_31', '250', 'ZQ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZQ_32', '984', 'ZQ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZQ_33', '724', 'ZQ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZQ_34', '103', 'ZQ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZQ_35', '956', 'ZQ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZQ_36', '731', 'ZQ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZQ_4', '272', 'ZQ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZQ_5', '563', 'ZQ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZQ_6', '300', 'ZQ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZQ_7', '927', 'ZQ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZQ_8', '631', 'ZQ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZQ_9', '541', 'ZQ');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZT_1', '524', 'ZT');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZT_10', '789', 'ZT');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZT_11', '417', 'ZT');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZT_12', '548', 'ZT');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZT_13', '1013', 'ZT');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZT_14', '583', 'ZT');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZT_15', '972', 'ZT');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZT_16', '121', 'ZT');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZT_17', '350', 'ZT');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZT_18', '733', 'ZT');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZT_19', '835', 'ZT');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZT_2', '107', 'ZT');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZT_20', '508', 'ZT');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZT_21', '690', 'ZT');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZT_22', '560', 'ZT');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZT_23', '538', 'ZT');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZT_24', '922', 'ZT');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZT_25', '77', 'ZT');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZT_26', '611', 'ZT');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZT_27', '924', 'ZT');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZT_28', '213', 'ZT');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZT_29', '141', 'ZT');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZT_3', '743', 'ZT');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZT_30', '40', 'ZT');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZT_31', '859', 'ZT');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZT_32', '124', 'ZT');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZT_33', '596', 'ZT');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZT_34', '326', 'ZT');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZT_35', '600', 'ZT');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZT_36', '618', 'ZT');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZT_4', '325', 'ZT');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZT_5', '739', 'ZT');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZT_6', '612', 'ZT');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZT_7', '745', 'ZT');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZT_8', '795', 'ZT');
INSERT INTO pi_mask (id, bead_code, mask_group) VALUES ('ZT_9', '568', 'ZT');

