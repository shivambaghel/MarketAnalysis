package com.code.controller;

import static com.code.utils.common.LoggerUtils.*;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import io.swagger.v3.oas.annotations.Operation;

@RestController
public class AnalysisController {

	@Operation(operationId = "multiple excel file Upload for analysis", tags = "Analysis api's")
	@PostMapping(value="/crm/upload/historical/files", consumes = {MediaType.MULTIPART_FORM_DATA_VALUE})
	public HttpEntity<String> processOHLCData(@RequestPart("files") List<MultipartFile> files) {
		log(" Entered into the processOHLCData in Analysis Controller ");
		for (MultipartFile file : files) {
			if (file.isEmpty() || !StringUtils.endsWithIgnoreCase(file.getOriginalFilename(), ".xlsx")) {
				return new ResponseEntity<> ("{\"errorMessage\":\"Provide Valid Excel File -> xlsx Format\"}",HttpStatus.BAD_REQUEST);
			}
		}
		return null;
	}
}
