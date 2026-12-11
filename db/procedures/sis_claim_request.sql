CREATE DEFINER=`portalcfdi`@`localhost` PROCEDURE `sis_claim_request`(
	p_uuid VARCHAR(36),
	OUT o_claimed BIT
)
SQL SECURITY DEFINER
BEGIN
	DECLARE V_PROCESSING VARCHAR(10) DEFAULT 'PROCESS';
	DECLARE V_PENDING VARCHAR(10) DEFAULT 'PENDING';
	
	UPDATE 
		uuidsentreq
	SET
		processing_status = V_PROCESSING,
		processing_started_at = CURRENT_TIMESTAMP()
	WHERE cfdiuuid = p_uuid
		AND processing_status = V_PENDING
		AND processing_code = 0;
	
	SET o_claimed = IFNULL(ROW_COUNT(), 0);
END
