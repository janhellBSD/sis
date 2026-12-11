CREATE DEFINER=`portaluser`@`localhost` PROCEDURE `sis_get_data_for_request_processing`(p_uuid VARCHAR(36))
SQL SECURITY DEFINER
BEGIN
	
	SELECT com.tokensentinel FROM uuidsentreq usq
		INNER JOIN crequests cre ON usq.requestp = cre.request 
		INNER JOIN companies com ON cre.cmpnyid = com.cid 
	WHERE usq.cfdiuuid = p_uuid;
END
