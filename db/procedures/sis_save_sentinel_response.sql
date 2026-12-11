CREATE DEFINER=`portaluser`@`localhost` PROCEDURE`sis_save_sentinel_response`(p_uuid VARCHAR(36),
p_cfdi BLOB
)
SQL SECURITY DEFINER
BEGIN
	DECLARE V_DOWNLOADED VARCHAR(10) DEFAULT 'DOWNLOADED';
	
	UPDATE 
		uuidsentreq
	SET
		processing_status = V_DOWNLOADED,
		processing_code = 2,
		cfdi = p_cfdi
	WHERE
		cfdiuuid = p_uuid;
END
