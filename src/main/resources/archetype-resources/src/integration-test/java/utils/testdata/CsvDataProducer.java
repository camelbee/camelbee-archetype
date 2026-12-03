#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.utils.testdata;

import static ${package}.utils.testdata.BaseDomainTestDataProducer.*;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Set;

public class CsvDataProducer {

  private static final String CSV_HEADER = "eventType,status,error,testScenarioFile,base64EncodedData\n";
  private static final Set<String> FORMATS = Set.of("json", "xml", "proto", "avro");
  private static final Set<String> OPERATIONS = Set.of("createorder", "createordersbatch", "replaceorder", "updateorder", "deleteorder");
  private static final String BASE_PATH = "src/integration-test/resources/data/inttest/api";

  public static void processDirectories() throws IOException {

    Files.createDirectories(Paths.get(BASE_PATH + "/csv"));

    for (String operation : OPERATIONS) {

      Files.createDirectories(Paths.get(BASE_PATH + "/csv/" + operation));

      List<EventData> eventDataList = new ArrayList<>();

      // Process each format directory
      for (String format : FORMATS) {

        Files.createDirectories(Paths.get(BASE_PATH + "/csv/" + operation + "/" + format));

        String formatDir = Paths.get(BASE_PATH, format, operation).toString();
        if (!Files.exists(Paths.get(formatDir))) {
          System.out.println("Directory not found: " + formatDir);
          continue;
        }

        // Process each event type directory within the format directory
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(Paths.get(formatDir))) {
          for (Path eventTypePath : stream) {
            if (Files.isRegularFile(eventTypePath)) {
              String base64Content = encodeFileToBase64(eventTypePath.toFile());
              EventData eventData = new EventData(operation, eventTypePath.getFileName().toString(),
                  format, getTransactionIdBasedOnScenario(eventTypePath.getFileName().toString()), base64Content);

              eventDataList.add(eventData);

              writeSingleEventDataToCsv(operation, format, eventData);
            }
          }

        }
      }

      // Write to format-specific CSV file
      String outputPath = Paths.get(BASE_PATH, "/csv/" + operation + "/order-" + operation + "-events-request.csv").toString();
      writeEvenDataListToCsv(eventDataList, outputPath);
      System.out.println("Generated CSV for " + operation + " at: " + outputPath);
    }
  }

  private static String encodeFileToBase64(File file) throws IOException {
    byte[] fileBytes = Files.readAllBytes(file.toPath());
    return Base64.getEncoder().encodeToString(fileBytes);
  }

  private static String getTransactionIdBasedOnScenario(String scenarioName) {

    if (scenarioName.contains("backend-error-rest-400-request"))
      return TXID_FOR_REST_400_ERROR;
    else if (scenarioName.contains("backend-error-rest-404-request"))
      return TXID_FOR_REST_404_ERROR;
    else if (scenarioName.contains("backend-error-rest-500-request"))
      return TXID_FOR_REST_500_ERROR;
    else if (scenarioName.contains("backend-error-soap-clienterror-500-request"))
      return TXID_FOR_SOAP_CLIENT_ERROR;
    else if (scenarioName.contains("backend-error-soap-servererror-500-request"))
      return TXID_FOR_SOAP_SERVER_ERROR;
    else if (scenarioName.contains("backend-error-grpc-invalidargument-request"))
      return TXID_FOR_GRPC_INVALIDARGUMENT_ERROR;
    else if (scenarioName.contains("backend-error-grpc-notfound-request"))
      return TXID_FOR_GRPC_NOTFOUND_ERROR;
    else if (scenarioName.contains("backend-error-grpc-internal-request"))
      return TXID_FOR_GRPC_INTERNAL_ERROR;
    else
      return TXID_FOR_SUCCESS;

  }

  private static void writeEvenDataListToCsv(List<EventData> eventDataList, String outputPath) throws IOException {
    try (BufferedWriter writer = new BufferedWriter(new FileWriter(outputPath))) {
      writer.write(CSV_HEADER);

      for (EventData data : eventDataList) {
        // Write CSV row with empty status and error columns
        writer.write(String.format("%s,,,\"%s\",\"%s\",\"%s\",\"%s\"\n",
            escapeCsvField(data.eventType),
            escapeCsvField(data.fileName),
            escapeCsvField(data.contentType),
            escapeCsvField(data.transactionId),
            escapeCsvField(data.base64Content)));
      }
    }
  }

  private static void writeSingleEventDataToCsv(String operation, String format, EventData eventData) throws IOException {

    String outputPath = replaceExtensionWithCsv(Paths.get(BASE_PATH, "/csv/" + operation + "/" + format + "/" + eventData.fileName).toString());

    try (BufferedWriter writer = new BufferedWriter(new FileWriter(outputPath))) {
      writer.write(CSV_HEADER);
      // Write CSV row with empty status and error columns
      writer.write(String.format("%s,,,\"%s\",\"%s\",\"%s\",\"%s\"\n",
          escapeCsvField(eventData.eventType),
          escapeCsvField(eventData.fileName),
          escapeCsvField(eventData.contentType),
          escapeCsvField(eventData.transactionId),
          escapeCsvField(eventData.base64Content)));

    }
  }

  private static String escapeCsvField(String field) {
    if (field == null)
      return "";
    if (field.contains(",") || field.contains("\"") || field.contains("\n")) {
      return "\"" + field.replace("\"", "\"\"") + "\"";
    }
    return field;
  }


  private static class EventData {

    String eventType;
    String fileName;
    String contentType;
    String transactionId;
    String base64Content;

    EventData(String eventType, String fileName, String contentType, String transactionId, String base64Content) {
      this.eventType = eventType;
      this.fileName = fileName;
      this.contentType = contentType;
      this.transactionId = transactionId;
      this.base64Content = base64Content;
    }
  }

  // Example usage
  public static void main(String[] args) {
    try {
      processDirectories();
    } catch (IOException e) {
      e.printStackTrace();
    }
  }

  public static String replaceExtensionWithCsv(String filename) {
    // Find the last occurrence of "." in the filename
    int lastDotIndex = filename.lastIndexOf(".");

    if (lastDotIndex != -1) {
      // Take the substring up to the last dot and append ".csv"
      return filename.substring(0, lastDotIndex) + ".csv";
    }

    // If no extension is found, just append ".csv"
    return filename + ".csv";
  }

}
