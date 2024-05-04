package com.code.utils.common;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class LoggerUtils {
	static Logger logger = LoggerFactory.getLogger(LoggerUtils.class);

	private LoggerUtils() {	
	}

	public static void log(String messageString) {
		logger.info(":::::: [{}] ::::::", messageString);
	}

	public static void log(String messageString, Object fieldvalue) {
		logger.info(":::::: [{} -> {}] ::::::", messageString, fieldvalue);
	}

	public static void log(String messageString, Object fieldName, Object fieldvalue) {
		logger.info(":::::: [{} -> {} : {}] ::::::", messageString, fieldName, fieldvalue);
	}

	public static void errorLog(Exception exceptionMessage) {
		logger.error(":::::: [Exception Occured Due to -> {}] ::::::", ExceptionUtils.getRootCauseMessage(exceptionMessage));
	}

	public static void errorLog(Object exceptionMessage, Exception exceptionCause) {
		logger.error(":::::: [{} -> {}] ::::::", exceptionMessage, ExceptionUtils.getRootCauseMessage(exceptionCause));
	}
}