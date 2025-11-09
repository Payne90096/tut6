package nz.ac.vuw.swen301.tuts.log4j;

import org.apache.log4j.Logger;
import org.apache.log4j.PropertyConfigurator;
import java.io.*;
import java.util.*;

public class MergeTransactions {
    // Define two separate loggers as required
    private static final Logger FILE_LOGGER = Logger.getLogger("FILE");
    private static final Logger TRANS_LOGGER = Logger.getLogger("TRANSACTIONS");

    static {
        // Configure log4j
        PropertyConfigurator.configure("src/main/resources/log4j.properties");
    }

    public static void main(String[] args) {
        FILE_LOGGER.info("Starting transaction processing"); // print some info for the user

        // Update file list to use .csv files
        List<String> transactionFiles = Arrays.asList(
                "transactions1.csv",
                "transactions2.csv",
                "transactions3.csv",
                "transactions4.csv"  // This file doesn't exist - for testing file not found
        );

        List<Double> allTransactions = new ArrayList<>();

        for (String filename : transactionFiles) {
            try {
                FILE_LOGGER.debug("Attempting to read file: " + filename); // this is for debugging only

                File file = new File(filename);
                if (!file.exists()) {
                    FILE_LOGGER.warn("File not found: " + filename + ", skipping..."); // print warning
                    continue;
                }

                BufferedReader reader = new BufferedReader(new FileReader(file));
                String line;
                int lineNumber = 0;

                while ((line = reader.readLine()) != null) {
                    lineNumber++;
                    try {
                        // Parse CSV format: retailer,amount,date
                        String[] parts = line.split(",");
                        if (parts.length >= 2) {
                            double amount = Double.parseDouble(parts[1].trim());
                            allTransactions.add(amount);
                            TRANS_LOGGER.debug("Added transaction from " + parts[0] + ": $" + amount); // this is for debugging only
                        } else {
                            FILE_LOGGER.warn("Invalid CSV format in file " + filename + " line " + lineNumber + ": " + line); // print warning
                        }
                    } catch (NumberFormatException e) {
                        FILE_LOGGER.error("Invalid number format in file " + filename + " line " + lineNumber + ": " + line, e); // print error message and details
                    } catch (Exception e) {
                        FILE_LOGGER.error("Error parsing line in file " + filename + " line " + lineNumber + ": " + line, e); // print error message and details
                    }
                }
                reader.close();

                FILE_LOGGER.info("Successfully processed file: " + filename); // print some info for the user

            } catch (FileNotFoundException e) {
                FILE_LOGGER.error("File not found: " + filename, e); // print error message and details
            } catch (IOException e) {
                FILE_LOGGER.error("Error reading file: " + filename, e); // print error message and details
            } catch (Exception e) {
                FILE_LOGGER.error("Unexpected error processing file: " + filename, e); // print error message and details
            }
        }

        // Calculate and display results
        if (!allTransactions.isEmpty()) {
            TRANS_LOGGER.info("Processing transaction results..."); // print some info for the user

            int transactionCount = allTransactions.size();
            double totalValue = 0;
            double maxValue = Double.MIN_VALUE;

            for (double transaction : allTransactions) {
                totalValue += transaction;
                if (transaction > maxValue) {
                    maxValue = transaction;
                }
            }

            double averageValue = totalValue / transactionCount;

            // Display results using TRANSACTIONS logger
            TRANS_LOGGER.info("=== TRANSACTION SUMMARY ==="); // print some info for the user
            TRANS_LOGGER.info("Total transactions processed: " + transactionCount); // print some info for the user
            TRANS_LOGGER.info("Combined value: $" + String.format("%.2f", totalValue)); // print some info for the user
            TRANS_LOGGER.info("Average transaction: $" + String.format("%.2f", averageValue)); // print some info for the user
            TRANS_LOGGER.info("Maximum transaction: $" + String.format("%.2f", maxValue)); // print some info for the user

            // Debug information about individual transactions
            TRANS_LOGGER.debug("All transactions: " + allTransactions); // this is for debugging only

        } else {
            TRANS_LOGGER.warn("No transactions were processed. Check if input files exist and contain valid data."); // print warning
        }

        FILE_LOGGER.info("Transaction processing completed"); // print some info for the user
    }
}