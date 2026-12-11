CREATE DEFINER=`portaluser`@`localhost` PROCEDURE `sis_save_complete_request`(
	p_uuid VARCHAR(36),
	p_processing_code TINYINT
)
SQL SECURITY DEFINER
BEGIN
	DECLARE V_PENDING VARCHAR(10) DEFAULT 'PENDING';

	UPDATE 
		uuidsentreq
	SET
		processing_status = V_PENDING,
		processing_code = p_processing_code,
		processing_started_at = NULL
	WHERE
		cfdiuuid = p_uuid;
END
