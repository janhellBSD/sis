CREATE DEFINER=`portaluser`@`localhost` PROCEDURE `sis_claim_pending_request`(p_number_of_records INTEGER)
SQL SECURITY DEFINER
BEGIN
	SELECT usq.cfdiuuid AS uuid FROM uuidsentreq usq
	WHERE usq.processing_status = 'PENDING'
	AND usq.processing_code = 0
	LIMIT p_number_of_records;

END
