package com.code.controller;

import static com.code.utils.common.LoggerUtils.log;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.code.controller.service.ZerodhaService;
import com.code.controller.utils.zerodha.StockNames;
import com.code.controller.utils.zerodha.TimeFrame;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;

@RestController
public class ZerodhaController {
	
	@Autowired
	private ZerodhaService zerodhaService;

	@Operation(operationId = "multiple OHLC Data Download in Excel Format", tags = "Zerodha api's")
	@GetMapping(value="/crm/download/historical/{stockName}/{startDate}/{endDate}/{timeFrame}")
	public ResponseEntity<String> fetchOHLCData(
			@PathVariable(required = true) StockNames stockName,
			@PathVariable(required = true) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) 
			@Schema(description = "YYYY-MM-DD", type = "string", format = "date") LocalDate startDate,
			@PathVariable(required = true) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) 
			@Schema(description = "YYYY-MM-DD", type = "string", format = "date") LocalDate endDate,
			@PathVariable(required = true) TimeFrame timeFrame,
			@RequestParam(required = true) String enctoken
			) throws Exception {
		
		log(" Entered into the fetchOHLCData in ZerodhaController Controller ");
		return zerodhaService.fetchHistoricalData(stockName.toString(), startDate, endDate, timeFrame.toString().replace("_"," "), "enctoken "+enctoken);
	}
}
