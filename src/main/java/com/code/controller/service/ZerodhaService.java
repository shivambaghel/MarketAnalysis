package com.code.controller.service;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.code.controller.utils.zerodha.ZerodhaUtils;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class ZerodhaService {

	@Autowired
	private ZerodhaUtils zerodhaUtils;

	public ResponseEntity<String> fetchHistoricalData(String stockName, LocalDate startDate, LocalDate endDateVal, String timeframe, String enctoken) throws Exception {
		LocalDate nextEndDate = null;
		LocalDate endDate = endDateVal;
		try {
			String baseUrl = "https://kite.zerodha.com/oms/instruments/historical/%s/%s?user_id=PCE161&oi=1&from=%s&to=%s";
			List<String> jsonurlList = new ArrayList<>(); 
			int term = 0;
			for (int year = startDate.getYear(); year <= endDate.getYear();) {
				int stockID = zerodhaUtils.getID(stockName);
				if (year!=LocalDate.now().getYear()) {
					endDate = LocalDate.of(year, 12, 31);
				} else {
					endDate = LocalDate.now();
				}
				List<String> yearUrlList = new ArrayList<>();
				while (startDate.isBefore(endDate)) {
					nextEndDate = startDate.plusDays(30);
					if (nextEndDate.isAfter(endDate)) {
						nextEndDate = endDate;
					}
					String url = String.format(baseUrl, stockID, timeframe, startDate.format(DateTimeFormatter.ISO_LOCAL_DATE), nextEndDate.format(DateTimeFormatter.ISO_LOCAL_DATE));
					yearUrlList.add(url);
					jsonurlList.add(url);
					startDate = nextEndDate.plusDays(1);
				}
				writeToExcel(stockName,timeframe,year, yearUrlList,term, enctoken);
				term++;
				year++; 
			}
			writeToJSON(stockName, timeframe, jsonurlList, enctoken);
		} catch (Exception e) {
			return new ResponseEntity<> ("{\"errorMessage\":\"Failed to download OHLC Historical data\"}",HttpStatus.INTERNAL_SERVER_ERROR);
		}
		return new ResponseEntity<> ("{\"errorMessage\":\"Historical OHLC Data Downloaded\"}",HttpStatus.OK);
	}


	public void writeToJSON(String stock, String timeframe, List<String> urlList, String enctoken) throws FileNotFoundException {  
		try {
			String filename = stock+"-"+timeframe+".json";
			String folderpath = "C:\\Users\\samsung\\Desktop\\Stock Excel\\Historical Data\\JSON Format\\"+stock+"\\";

			File folder = new File(folderpath);
			if (!folder.exists()) {
				if (folder.mkdir()) {
					System.out.println(stock+" Folder created successfully.");
				} else {
					System.out.println("Failed to create "+stock+" folder.");
				}
			} else {
				System.out.println(stock+" Folder already exists.");
			}

			String JSONfilePath = folderpath + filename;
			File Jsonfile = new File(JSONfilePath);
			FileWriter writer = new FileWriter(Jsonfile);

			for(String urldata : urlList ) {
				String response =  historicalData(urldata, enctoken)
						.replaceAll("\\{\"status\": \"success\", \"data\": \\{", "\\{")
						.replaceAll("\\{ \"candles\":\\[\\]\\}}", "")
						.replaceAll("\\[\\[", "\\[")
						.replaceAll("]]}}", "]}\r\n")
						.replaceAll("candles", stock);
				writer.write(response);
			}
			writer.close();
			System.out.println(stock +" JSON File Created Successfully");
		} catch (Exception e) {
			System.out.println("An error occurred during JSON Creation: " + e.getMessage());
		}
	}


	@SuppressWarnings("resource")
	public void writeToExcel(String stock, String timeframe, int year, List<String> urlList, int term, String enctoken) {
		try {
			String filename = stock+"-"+year+"-"+timeframe+".xlsx";
			String folderPath = "C:\\Users\\samsung\\Desktop\\Stock Excel\\Historical Data\\Excel Format\\"+stock+"\\";

			if(term==0) {
				File folder = new File(folderPath);
				if (!folder.exists()) {
					if (folder.mkdir()) {
						System.out.println(stock+" Folder created successfully.");
					} else {
						System.out.println("Failed to create "+stock+" folder.");
					}
				} else {
					System.out.println(stock+" Folder already exists.");
				}
			}

			String ExcelfilePath = folderPath + filename;
			FileOutputStream outputStream = new FileOutputStream(ExcelfilePath,false);

			int sheetcount = 1;
			ObjectMapper objectMapper = new ObjectMapper();
			XSSFWorkbook workbook = new XSSFWorkbook();
			Sheet sheet = workbook.createSheet("Stock Data " + sheetcount );
			Row headerRow = sheet.createRow(0);
			headerRow.createCell(0).setCellValue("Date");
			headerRow.createCell(1).setCellValue("Time");
			headerRow.createCell(2).setCellValue("Open");
			headerRow.createCell(3).setCellValue("High");
			headerRow.createCell(4).setCellValue("Low");
			headerRow.createCell(5).setCellValue("Close");
			headerRow.createCell(6).setCellValue("Volume");
			headerRow.createCell(7).setCellValue("IV");

			int rowCounter = 0;

			for(String urldata : urlList ) {
				String response = historicalData(urldata, enctoken);
				if (response == null) {
					continue; // Skip if response is null
				}
				String responseString = response.replaceAll("candles", stock);

				//Excel setup
				JsonNode rootNode = objectMapper.readTree(responseString);
				JsonNode dataArray = rootNode.get("data").get(stock);
				Iterator<JsonNode> iterator = dataArray.iterator();

				while (iterator.hasNext()) {
					JsonNode dataNode = iterator.next();
					String  dateTimeString = dataNode.get(0).asText();
					DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssZ");
					LocalDateTime dateTime = LocalDateTime.parse(dateTimeString, dateTimeFormatter);
					String date = dateTime.format(DateTimeFormatter.ISO_DATE);
					String time = dateTime.format(DateTimeFormatter.ofPattern("h:mm"));
					double open = dataNode.get(1).asDouble();
					double high = dataNode.get(2).asDouble();
					double low = dataNode.get(3).asDouble();
					double close = dataNode.get(4).asDouble();
					int volume = dataNode.get(5).asInt();
					double OI = dataNode.get(6).asDouble();

					// Create the row
					if (open!=volume) {
						Row row = sheet.createRow(sheet.getLastRowNum()+ 1);
						row.createCell(0).setCellValue(date);
						row.createCell(1).setCellValue(time);
						row.createCell(2).setCellValue(open);
						row.createCell(3).setCellValue(high);
						row.createCell(4).setCellValue(low);
						row.createCell(5).setCellValue(close);
						row.createCell(6).setCellValue(volume);
						row.createCell(7).setCellValue(OI);
						rowCounter++;
					}
				}
			}

			if (rowCounter > 0) {
				workbook.write(outputStream);
				outputStream.close();
				System.out.println(year+" EXCEL File Created Successfully");
			} else {
				outputStream.close();
				File excelFile = new File(ExcelfilePath);
				excelFile.delete(); // Delete the empty Excel file
				System.out.println("No data to write to Excel. Excel file creation skipped.");
			}	
		} catch (Exception e) {
			System.out.println("An error occurred during Excel Creation: " + e.getMessage());
		}
	}

	public String historicalData(String url, String enctoken) throws Exception {
		URL urlValue = new URL(url);
		HttpURLConnection connection = (HttpURLConnection) urlValue.openConnection();
		connection.setRequestMethod("GET");
		connection.setRequestProperty("Authorization",enctoken);
		connection.connect();

		// Read the response from the server
		BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
		String line;
		StringBuilder responseBuilder = new StringBuilder();
		while ((line = reader.readLine()) != null) {
			responseBuilder.append(line);
		}
		return responseBuilder.toString();        
	}
}