package com.code.controller.utils.zerodha;

import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Component;

@Component
public class ZerodhaUtils {

	private static final HashMap<String, Integer> stocks;
	// Constructor to initialize the HashMap with stock details
	static {
		stocks = new HashMap<>();
		stocks.put("INFOSYS", 408065);
		stocks.put("TATA", 405);
	}

	// Method to get the id of a stock based on its name
	public Integer getID(String stockName) {
		if (stocks.containsKey(stockName)) {
			return stocks.get(stockName);
		} else {
			System.out.println("Stock not found!");
			return -1;
		}
	}

	// Method to get the name of a stock based on its id
	public String getStock(Integer id) {
		for (Map.Entry<String, Integer> entry : stocks.entrySet()) {
            if (entry.getValue().equals(id)) {
                return entry.getKey();
            }
        }
		System.out.println("ID not found!");
		return null;
	}

	public Map<String, Integer> getStockPrices() {
		return stocks;
	}
}