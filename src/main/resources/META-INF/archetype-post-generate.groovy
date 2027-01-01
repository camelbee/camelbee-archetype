import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths

// the path where the project got generated
Path projectPath = Paths.get(request.outputDirectory, request.artifactId)

// the properties available to the archetype
Properties properties = request.properties

// all the backendsTech
String backendsTech = properties.get("backends")

// backends details of the microservice like json,xml,vendor...
String backendsTechDetails = properties.get("backendsDetails")

// interface details of the microservice like json,xml,vendor...
String backendsOperations = properties.get("backendsOperations")

// interface of the microservice
String interfacesTech = properties.get("interfaces")

// interface details of the microservice like json,xml,vendor...
String interfacesTechDetails = properties.get("interfacesDetails")

// interface details of the microservice like json,xml,vendor...
String interfacesOperations = properties.get("interfacesOperations")

// interface of the microservice
String operations = properties.get("operations")

// the Java package of the generated project, e.g. com.acme
String packageName = properties.get("package")

// framework of the microservice
String framework = properties.get("framework")

// serviceName
String serviceName = properties.get("serviceName")

// Extract cache vendor from backendsDetails (same pattern as SQL/JPA vendor selection)
// For CACHE, backendsDetails holds the vendor name: REDIS | VALKEY | CAFFEINE | INFINISPAN
String cacheVendor = null
if (backendsTech != null && backendsTech.contains("CACHE")) {
  def cacheIdx = backendsTech.split(",").findIndexOf { it == "CACHE" }
  if (cacheIdx >= 0) {
    def cacheDetails = backendsTechDetails.split(",")[cacheIdx]
    if (cacheDetails.contains("REDIS")) cacheVendor = "REDIS"
    else if (cacheDetails.contains("VALKEY")) cacheVendor = "VALKEY"
    else if (cacheDetails.contains("CAFFEINE")) cacheVendor = "CAFFEINE"
    else if (cacheDetails.contains("INFINISPAN")) cacheVendor = "INFINISPAN"
  }
}

// Extract LANGCHAIN4JAGENT details (provider + optional additive MCP flag, e.g. "OPENAI-MCP")
// and the LANGCHAIN4JEMBEDDING vendor — same positional backendsDetails pattern as CACHE.
String langchain4jAgentDetails = null
if (backendsTech != null) {
  def lc4jAgentIdx = backendsTech.split(",").findIndexOf { it == "LANGCHAIN4JAGENT" }
  if (lc4jAgentIdx >= 0) {
    langchain4jAgentDetails = backendsTechDetails.split(",")[lc4jAgentIdx]
  }
}
String langchain4jEmbeddingVendor = null
if (backendsTech != null) {
  def lc4jEmbIdx = backendsTech.split(",").findIndexOf { it == "LANGCHAIN4JEMBEDDING" }
  if (lc4jEmbIdx >= 0) {
    def lc4jEmbDetails = backendsTechDetails.split(",")[lc4jEmbIdx]
    for (vendor in ["QDRANT", "WEAVIATE", "PGVECTOR", "INMEMORY"]) {
      if (lc4jEmbDetails.contains(vendor)) {
        langchain4jEmbeddingVendor = vendor
        break
      }
    }
  }
}

// convert it into a path, e.g. com/acme
String packagePath = packageName.replace(".", "/")

println "Adjusting backendsTech and interface artifacts"
println ".............."
println ".............."


// Check if any service is needed in docker-compose
def hasAnyService =
        interfacesTechDetails.contains("OAUTH") || backendsTechDetails.contains("OAUTH") ||
                backendsTech.contains("REST") || backendsTech.contains("SOAP") || backendsTech.contains("GRPC") ||
                interfacesTech.contains("SQL") || backendsTech.contains("SQL") ||
                interfacesTech.contains("JPA") || backendsTech.contains("JPA") ||
                interfacesTech.contains("MONGODB") || backendsTech.contains("MONGODB") ||
                interfacesTech.contains("CASSANDRA") || backendsTech.contains("CASSANDRA") ||
                interfacesTech.contains("AWSDYNAMODB") || backendsTech.contains("AWSDYNAMODB") ||
                interfacesTech.contains("MQTT") || backendsTech.contains("MQTT") ||
                interfacesTech.contains("JMS") || backendsTech.contains("JMS") ||
                interfacesTech.contains("AMQP") || backendsTech.contains("AMQP") ||
                interfacesTech.contains("AWSS3") || backendsTech.contains("AWSS3") ||
                interfacesTech.contains("AWSSQS") || backendsTech.contains("AWSSQS") ||
                interfacesTech.contains("AWSSNS") || backendsTech.contains("AWSSNS") ||
                interfacesTech.contains("RABBITMQ") || backendsTech.contains("RABBITMQ") ||
                interfacesTech.contains("EMAIL") || backendsTech.contains("EMAIL") ||
                interfacesTech.contains("SSE") || backendsTech.contains("SSE") ||
                interfacesTech.contains("FTP") || backendsTech.contains("FTP") ||
                interfacesTech.contains("SFTP") || backendsTech.contains("SFTP") ||
                interfacesTech.contains("KAFKA") || backendsTech.contains("KAFKA") ||
                (backendsTech.contains("CACHE") && cacheVendor != null && !cacheVendor.equals("CAFFEINE")) ||
                backendsTech.contains("LANGCHAIN4JAGENT") ||
                (backendsTech.contains("LANGCHAIN4JEMBEDDING") && langchain4jEmbeddingVendor in ["QDRANT", "WEAVIATE", "PGVECTOR"])



def interfacesList = interfacesTech.split(",")
def interfacesDetailsList = interfacesTechDetails.split(",")

def backendsList = backendsTech.split(",")
def backendsDetailsList = backendsTechDetails.split(",")

def interfacesOperationsList = interfacesOperations.split(",")

// Create a map to associate each interface with its operations
def interfaceOperationsMap = [:]
for (int i = 0; i < interfacesList.size() && i < interfacesOperationsList.size(); i++) {
  def techName = interfacesList[i]
  def operationCodes = interfacesOperationsList[i].split("-")
  interfaceOperationsMap[techName] = operationCodes
}



// HANDLE ROUTE PACKAGES  - START

String formatFullOperation(String op) {
  def map = [
          'LISTORDERS': 'ListOrders',
          'CREATEORDER': 'CreateOrder',
          'CREATEORDERSBATCH': 'CreateOrdersBatch',
          'GETORDER': 'GetOrder',
          'REPLACEORDER': 'ReplaceOrder',
          'UPDATEORDER': 'UpdateOrder',
          'DELETEORDER': 'DeleteOrder',
          'SENDPLAINTEXT': 'SendPlainText',
          'SENDBINARYDATA': 'SendBinaryData',
          'SENDMULTIPARTFORMDATA': 'SendMultipartFormData'
  ]
  return map[op] ?: op
}

// Define a list of operations with their abbreviations
def operationsMap = [
        'LSO': 'LISTORDERS',
        'CRO': 'CREATEORDER',
        'CRB': 'CREATEORDERSBATCH',
        'GEO': 'GETORDER',
        'REO': 'REPLACEORDER',
        'UPO': 'UPDATEORDER',
        'DEO': 'DELETEORDER',
        'SPT': 'SENDPLAINTEXT',
        'SBD': 'SENDBINARYDATA',
        'SMD': 'SENDMULTIPARTFORMDATA'
]

// Get the list of enabled operations from system property
def enabledOperationCodes = interfacesOperations.split(",")
def enabledOperations = [] as Set

// Convert abbreviated codes to full operation names
if (enabledOperationCodes) {
  enabledOperationCodes.each { codeGroup ->
    // Split by hyphen in case we have hyphenated groups
    def individualCodes = codeGroup.split("-")

    individualCodes.each { code ->
      if (operationsMap.containsKey(code)) {
        enabledOperations.add(operationsMap[code])
      }
    }
  }
}
println "interfacesOperations:  ${interfacesOperations}"
println "enabledOperations:  ${enabledOperations}"

// Loop through all possible operations
for (fullOperation in operationsMap.values()) {
  // Delete the file if the operation is not enabled
  if (enabledOperations.isEmpty() || !enabledOperations.contains(fullOperation)) {

    if(fullOperation.equals("CREATEORDER") && enabledOperations.contains("CREATEORDERSBATCH"))
    {
      continue;
    }

    def formattedOperation = formatFullOperation(fullOperation)

    Files.deleteIfExists(projectPath.resolve("src/main/java/" + packagePath + "/routes/central/Central" + formattedOperation + "Route.java"))
    Files.deleteIfExists(projectPath.resolve("src/integration-test/java/" + packagePath + "/itest/"+ formattedOperation + "IntegrationTest.java"))
    Files.deleteIfExists(projectPath.resolve("src/black-box-test/java/" + packagePath + "/bbtest/"+ formattedOperation + "BlackBoxTest.java"))
    Files.deleteIfExists(projectPath.resolve("src/test/java/" + packagePath + "/routes/central/Central" + formattedOperation + "RouteUnitTest.java"))
    Files.deleteIfExists(projectPath.resolve("src/test/java/" + packagePath + "/utils/testdata/" + formattedOperation + "DomainTestDataProducer.java"))
  }

}


// Define a list of techs
//def techList = ['REST', 'SOAP', 'S3', 'AMQP', 'JMS', 'KAFKA', 'JPA', 'CACHE', 'CASSANDRA', 'EMAIL', 'FILE', 'FTP', 'MONGODB', 'MQTT', 'NETTY', 'RABBITMQ', 'SQL', 'SSE', 'WEBSOCKET', 'SCHEDULAR']
//def techList = ['AMQP', 'CACHE', 'CASSANDRA', 'EMAIL', 'FILE', 'FTP', ', 'JMS', 'JPA', 'KAFKA', 'MONGODB', 'MQTT', 'NETTY', 'RABBITMQ', 'REST', 'S3', 'SCHEDULAR', 'SOAP', 'SQL', 'SSE', 'WEBSOCKET']
// asagidaki sira ayni zamanda backenlerin cagirilma sirasi

def techList = ['REST', 'MCP', 'GRAPHQL', 'SOAP', 'AMQP', 'JMS', 'KAFKA', 'MQTT', 'RABBITMQ', 'AWSSQS', 'AWSSNS', 'WEBSOCKET', 'FILE', 'FTP', 'SFTP', 'AWSS3', 'NETTY', 'SQL', 'JPA', 'CASSANDRA', 'MONGODB', 'AWSDYNAMODB', 'EMAIL', 'SSE', 'SCHEDULAR', 'CACHE', 'GRPC', 'MOCK', 'LANGCHAIN4JAGENT', 'LANGCHAIN4JEMBEDDING']

// please dont waste time with this one this is for later for second release:   these ones for later:  'AWSLAMBDA', 'WHATSUP', 'WEBHOOK'


for (tech in techList) {
  println "The tech is: $tech"

  String folderName = tech.toLowerCase()

  if (interfacesTech == null || !interfacesList.contains(tech)) {

    projectPath.resolve("src/main/java/" + packagePath + "/routes/consumer/" + folderName).toFile().deleteDir()
    projectPath.resolve("src/test/java/" + packagePath + "/routes/consumer/" + folderName).toFile().deleteDir()
    projectPath.resolve("src/integration-test/java/" + packagePath + "/itest/" + folderName).toFile().deleteDir()

    Files.deleteIfExists(projectPath.resolve("src/main/java/" + packagePath + "/exception/response/" + folderName.capitalize() + "ErrorResponseFormatter.java"))

    projectPath.resolve("docs/k6/" + folderName).toFile().deleteDir()
    projectPath.resolve("docs/postman/" + folderName).toFile().deleteDir()
    //only for soap
    projectPath.resolve("docs/" + folderName).toFile().deleteDir()

  }else if (interfacesList.contains(tech)) {
      // if that tech interface exists then leave only available operations

      // Get the operations for this specific tech
      def techOperationCodes = interfaceOperationsMap[tech] ?: []
      def techEnabledOperations = [] as Set

      // Convert abbreviated codes to full operation names for this tech
      techOperationCodes.each { code ->
        if (operationsMap.containsKey(code)) {
          techEnabledOperations.add(operationsMap[code])
        }
      }

      println "Tech ${tech} enabled operations: ${techEnabledOperations}"

      // Get ONLY the integration test directory to scan
      def integrationTestDir = projectPath.resolve("src/integration-test/java/" + packagePath + "/itest/" + folderName).toFile()

      // Process only the integration test directory
      if (integrationTestDir.exists() && integrationTestDir.isDirectory()) {
        println "Scanning integration test directory: ${integrationTestDir.absolutePath}"

        // Get all files in the directory and its subdirectories
        integrationTestDir.eachFileRecurse { file ->
          if (file.isFile()) {
            // Check if the file contains any of the enabled operations for this tech
            boolean containsOperation = false
            println "Scanning integration test directory techEnabledOperations: ${techEnabledOperations}"

            for (String fullOperation : techEnabledOperations) {
              println "Scanning integration test directory fullOperation: ${fullOperation}"
              println "Scanning integration test directory fullOperation: ${file.name}"

              if (file.name.toLowerCase().contains(fullOperation.toLowerCase()+"integration")) {
                containsOperation = true
                break
              }
            }

            // The login test has its own rule, below
            if (file.name.endsWith("InterfaceLoginIntegrationTest.java")) {
              containsOperation = true
            }

            // If the file doesn't contain any enabled operation, delete it
            if (!containsOperation) {

              if(folderName.equals("mcp") && file.name.toLowerCase().contains("protocolintegration"))
              {
                println "Exception for : ${file.absolutePath} should stay for ${tech}"
              }else{
                println "Deleting file: ${file.absolutePath} as it doesn't match any enabled operations for ${tech}"
                file.delete()
              }
            }

          }
        }
      } else {
        println "Integration test directory does not exist: ${integrationTestDir.absolutePath}"
      }
    }

  if (backendsTech == null || !backendsList.contains(tech)) {

    projectPath.resolve("src/main/java/" + packagePath + "/routes/producer/" + folderName).toFile().deleteDir()
    projectPath.resolve("src/test/java/" + packagePath + "/routes/producer/" + folderName).toFile().deleteDir()

  }
  
}

//error response mapper folderini komple sil eger response donen bir interface yoksa
if( !interfacesTech.contains("REST") && !interfacesTech.contains("MCP") && !interfacesTech.contains("GRAPHQL") && !interfacesTech.contains("GRPC") && !interfacesTech.contains("SOAP") && !interfacesTech.contains("WEBSOCKET")) {
  projectPath.resolve("src/main/java/" + packagePath + "/exception/response").toFile().deleteDir()
}

// Remove the different content-type listeners which are not used for that interface type event listeners and file listeners
def interfaceListenerTypes = ["AMQP", "JMS", "KAFKA", "FILE", "FTP", "SFTP", "AWSS3", "MQTT", "RABBITMQ", "AWSSQS"]

interfacesList.eachWithIndex { element, index ->
  if (interfaceListenerTypes.contains(element)) {
    def interfaceDetails = interfacesDetailsList[index]

    println "Deleting in folder: ${element.toLowerCase()}"
    println "interfaceDetails to match: ${interfaceDetails}"

    deleteFilesNotMatchingPatterns(
            projectPath.resolve("src/main/java/${packagePath}/routes/consumer/${element.toLowerCase()}").toFile(),
            interfaceDetails
    )
  }
}

void deleteFilesNotMatchingPatterns(File directory, String patternsString) {
  if (!directory.exists() || !directory.isDirectory()) {
    println "Invalid directory: ${directory}"
    return
  }

  List<String> patterns = (patternsString ?: "").split('-')*.toLowerCase()
  println "Patterns to keep: $patterns"

  if (!patterns) {
    println "No patterns found, skipping deletion."
    return
  }

  // Normalize any pattern containing 'csv' to just 'csv'
  patterns = patterns.collect { it.contains('csv') ? 'csv' : it }
  println "Normalized patterns: $patterns"


  directory.eachFile { File file ->
    if (file.isFile()) {
      String fileNameLower = file.name.toLowerCase()
      println "Checking file: ${file.name}"
      boolean matches = patterns.any { pattern -> fileNameLower.contains(pattern) }
      if (!matches) {
        println "Deleting file: ${file.name}"
        if (!file.delete()) {
          println "Warning: Failed to delete file: ${file.name}"
        }
      } else {
        println "Keeping file: ${file.name}"
      }
    }
  }
}

// Remove the different content-type integration tests which are not used for that interface type event listeners and file listeners
def interfaceListenerTypesForIntTests = ["FILE", "FTP", "SFTP", "AWSS3"]

interfacesList.eachWithIndex { element, index ->
  if (interfaceListenerTypesForIntTests.contains(element)) {
    def interfaceDetails = interfacesDetailsList[index]

    println "Deleting in folder: ${element.toLowerCase()}"
    println "interfaceDetails to match: ${interfaceDetails}"

    // Split the interfaceDetails string by dash
    def formats = interfaceDetails.split("-")

    // Check if all formats start with "CSV"
    boolean onlyCSVFormats = formats.every { format -> format.trim().toUpperCase().startsWith("CSV") }

    // Check if no format starts with "CSV"
    boolean noCSVFormats = !formats.any { format -> format.trim().toUpperCase().startsWith("CSV") }

    deleteFilesBasedOnCSVRequirements(
            projectPath.resolve("src/integration-test/java/${packagePath}/itest/${element.toLowerCase()}").toFile(),
            onlyCSVFormats,
            noCSVFormats
    )
  }
}

def deleteFilesBasedOnCSVRequirements(File directory, boolean onlyCSVFormats, boolean noCSVFormats) {
  if (!directory.exists() || !directory.isDirectory()) {
    println "Directory does not exist: ${directory.path}"
    return
  }

  directory.eachFile { file ->
    if (file.isDirectory()) {
      // Recursively process subdirectories
      deleteFilesBasedOnCSVRequirements(file, onlyCSVFormats, noCSVFormats)
    } else {
      String fileName = file.name.toLowerCase()

      // Case 1: Delete files without "csv" if interfaceDetails only has CSV formats
      if (onlyCSVFormats && !fileName.contains("csv")) {
        println "Deleting file (no 'csv' in name and only CSV formats in interfaceDetails): ${file.path}"
        file.delete()
      }

      // Case 2: Delete files with "csv" if interfaceDetails has no CSV formats
      else if (noCSVFormats && fileName.contains("csv")) {
        println "Deleting file ('csv' in name and no CSV formats in interfaceDetails): ${file.path}"
        file.delete()
      }
    }
  }
}


// HANDLE ROUTE PACKAGES  - END

// HANDLE MODELS - START

// model/api/csv is a FORMAT-keyed package living in a tech-keyed block: its only consumers are
// the Csv{Tech}ConsumerRoute classes, which ship only when the file-ish interface also carries a
// CSV content type. Gating on the tech alone left OrderEventCsv orphaned for e.g.
// -Dinterfaces=AWSS3 -DinterfacesDetails=JSON. "CSV" matches CSVJ/CSVX/CSVP/CSVA and nothing else,
// the same idiom the routes themselves use.
if( (!interfacesTech.contains("FILE") && !interfacesTech.contains("FTP") && !interfacesTech.contains("SFTP") && !interfacesTech.contains("AWSS3")) || !interfacesTechDetails.contains("CSV")) {
  projectPath.resolve("src/main/java/" + packagePath + "/model/api/csv").toFile().deleteDir()
}

// Same on the backend side: the Csv producer routes reference PurchaseEventCsv only under
// #if($backendDetails.contains("CSV")).
if( (!backendsTech.contains("FILE") && !backendsTech.contains("FTP") && !backendsTech.contains("SFTP") && !backendsTech.contains("AWSS3")) || !backendsTechDetails.contains("CSV")) {
  projectPath.resolve("src/main/java/" + packagePath + "/model/infra/csv").toFile().deleteDir()
}

if( !interfacesTech.contains("SQL")) {
  projectPath.resolve("src/main/java/" + packagePath + "/model/api/sql").toFile().deleteDir()
}

if( !backendsTech.contains("SQL")) {
  projectPath.resolve("src/main/java/" + packagePath + "/model/infra/sql").toFile().deleteDir()
}

if( !interfacesTech.contains("JPA")) {
  projectPath.resolve("src/main/java/" + packagePath + "/model/api/jpa").toFile().deleteDir()
}

if( !backendsTech.contains("JPA")) {
  projectPath.resolve("src/main/java/" + packagePath + "/model/infra/jpa").toFile().deleteDir()
}

if( !interfacesTech.contains("SSE")) {
  projectPath.resolve("src/main/java/" + packagePath + "/model/api/sse").toFile().deleteDir()
}

if( !backendsTech.contains("SSE")) {
  projectPath.resolve("src/main/java/" + packagePath + "/model/infra/sse").toFile().deleteDir()
}


if( !interfacesTech.contains("CASSANDRA")) {
  projectPath.resolve("src/main/java/" + packagePath + "/model/api/cassandra").toFile().deleteDir()
}

if( !backendsTech.contains("CASSANDRA")) {
  projectPath.resolve("src/main/java/" + packagePath + "/model/infra/cassandra").toFile().deleteDir()
}


if( !interfacesTech.contains("MONGODB")) {
  projectPath.resolve("src/main/java/" + packagePath + "/model/api/mongodb").toFile().deleteDir()
}

if( !backendsTech.contains("MONGODB")) {
  projectPath.resolve("src/main/java/" + packagePath + "/model/infra/mongodb").toFile().deleteDir()
}

if( !interfacesTech.contains("AWSDYNAMODB")) {
  projectPath.resolve("src/main/java/" + packagePath + "/model/api/awsdynamodb").toFile().deleteDir()
}

if( !backendsTech.contains("AWSDYNAMODB")) {
  projectPath.resolve("src/main/java/" + packagePath + "/model/infra/awsdynamodb").toFile().deleteDir()
}

if( !backendsTech.contains("CACHE")) {
  projectPath.resolve("src/main/java/" + packagePath + "/model/infra/cache").toFile().deleteDir()
}

if( !interfacesTech.contains("GRAPHQL")) {
  projectPath.resolve("src/main/java/" + packagePath + "/model/api/graphql").toFile().deleteDir()
}


// Define a list of techs
def messagingTechList = ['AMQP', 'JMS', 'KAFKA', 'MQTT', 'NETTY', 'RABBITMQ', 'WEBSOCKET']

def messagingTechFound = false

for (tech in messagingTechList) {

  if (interfacesTech == null || interfacesTech.contains(tech)) {
    messagingTechFound = true
    break
  }
}

if( !messagingTechFound)
{
  projectPath.resolve("src/main/java/" + packagePath + "/model/api/messaging").toFile().deleteDir()
}


messagingTechFound = false

for (tech in messagingTechList) {

  if (backendsTech == null || backendsTech.contains(tech)) {
    messagingTechFound = true
    break
  }
}

if( !messagingTechFound)
{
  projectPath.resolve("src/main/java/" + packagePath + "/model/infra/messaging").toFile().deleteDir()
}
// HANDLE MODELS - END


// HANDLE - JPA  - INTEGRATION TESTS START
if( !interfacesTech.contains("SQL") && !backendsTech.contains("SQL") && !interfacesTech.contains("JPA") && !backendsTech.contains("JPA")) {

  Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/config/DataSourceConfig.java")
  Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/config/PersistenceUnitConfig.java")
  Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/config/JpaComponentConfig.java")
  Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/config/JdbcAliasConfigurer.java")

  projectPath.resolve("src/main/resources/backends/sql").toFile().deleteDir()
  projectPath.resolve("src/main/resources/sql").toFile().deleteDir()

  projectPath.resolve("src/integration-test/resources/docker/jdbc").toFile().deleteDir()
  projectPath.resolve("src/integration-test/resources/backend/sql").toFile().deleteDir()

} else  {

// Define a list of database vendors to track
  def dbVendors = ["MARIADB", "ORACLE", "POSTGRESQL", "MYSQL", "MSSQL", "DB2"]

// Create a map to count occurrences of each vendor
  def vendorCounts = dbVendors.collectEntries { vendor -> [(vendor): 0] }

  // Create a map to count occurrences of each JPA vendors only
  def vendorOnlyJpaCounts = dbVendors.collectEntries { vendor -> [(vendor): 0] }

// Original code to find interface and backend details
  def interfaceJdbcType = "SQL"
  def interfaceJdbcDetails = ""

  interfacesList.eachWithIndex { element, index ->
    if (element == interfaceJdbcType) {
      interfaceJdbcDetails = interfacesDetailsList[index]
      return
    }
  }

  def interfaceJpaType = "JPA"
  def interfaceJpaDetails = ""

  interfacesList.eachWithIndex { element, index ->
    if (element == interfaceJpaType) {
      interfaceJpaDetails = interfacesDetailsList[index]
      return
    }
  }

  def backendJdbcType = "SQL"
  def backendJdbcDetails = ""

  backendsList.eachWithIndex { element, index ->
    if (element == backendJdbcType) {
      backendJdbcDetails = backendsDetailsList[index]
      return
    }
  }

  def backendJpaType = "JPA"
  def backendJpaDetails = ""

  backendsList.eachWithIndex { element, index ->
    if (element == backendJpaType) {
      backendJpaDetails = backendsDetailsList[index]
      return
    }
  }

// Original output
  println "Original details:"
  println "Interface JDBC Details: ${interfaceJdbcDetails}"
  println "Backend JDBC Details: ${backendJdbcDetails}"
  println "Interface JPA Details: ${interfaceJpaDetails}"
  println "Backend JPA Details: ${backendJpaDetails}"

// Check for vendor occurrences in all detail variables
  def detailVariables = [
          interfaceJdbcDetails,
          backendJdbcDetails,
          interfaceJpaDetails,
          backendJpaDetails
  ]

// Count occurrences of each vendor in each detail variable
  detailVariables.each { detail ->
    if (detail) {
      dbVendors.each { vendor ->
        if (detail.contains(vendor)) {
          vendorCounts[vendor]++
        }
      }
    }
  }

// Display vendor counts
  println "\nDatabase vendor occurrences:"
  vendorCounts.each { vendor, count ->
    if (count > 0) {
      println "Vendor ${vendor} occurred ${count} times"
    }
  }

// Count unique vendors found
  def uniqueVendorsCount = vendorCounts.count { vendor, count -> count > 0 }
  println "\nTotal unique database vendors found: ${uniqueVendorsCount}"


  // Check for JPA vendor occurrences in all detail variables
  def detailJpaVariables = [
          interfaceJpaDetails,
          backendJpaDetails
  ]

// Count occurrences of each vendor in each detail variable
  detailJpaVariables.each { detail ->
    if (detail) {
      dbVendors.each { vendor ->
        if (detail.contains(vendor)) {
          vendorOnlyJpaCounts[vendor]++
        }
      }
    }
  }

// Display vendor counts
  println "\nDatabase JPA vendor occurrences:"
  vendorOnlyJpaCounts.each { vendor, count ->
    if (count > 0) {
      println "Vendor ${vendor} occurred ${count} times"
    }
  }

// Count unique vendors found
  def uniqueJpaVendorsCount = vendorOnlyJpaCounts.count { vendor, count -> count > 0 }
  println "\nTotal unique database vendors found: ${uniqueJpaVendorsCount}"




// Show which vendors were found in which variables
  println "\nVendors by source:"
  def sources = [
          "Interface JDBC": interfaceJdbcDetails,
          "Backend JDBC": backendJdbcDetails,
          "Interface JPA": interfaceJpaDetails,
          "Backend JPA": backendJpaDetails
  ]

  sources.each { sourceName, detail ->
    if (detail) {
      def foundVendors = dbVendors.findAll { vendor -> detail.contains(vendor) }
      if (foundVendors) {
        println "${sourceName}: ${foundVendors.join(', ')}"
      }
    }
  }


  /* if there is only one db vendor then delete custome datasource and persistenceunit configurations
   because we will use the default setup in the application.yaml
  */
  if( uniqueVendorsCount == 1 ){

    if (framework == null || framework.equals("SPRINGBOOT") ) {
      Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/config/DataSourceConfig.java")
      Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/config/PersistenceUnitConfig.java")
    }
    else if (framework != null && framework.equals("QUARKUS") ) {
      Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/config/JpaComponentConfig.java")
      Files.deleteIfExists projectPath.resolve("src/test/java/" + packagePath + "/config/TestEntityManagerFactoryProducer.java")
    }
  }

  // for Quarkus we only need JpaComponentConfig if there are more then one JPA unit needed.
  if( uniqueJpaVendorsCount <= 1 ){
     if (framework != null && framework.equals("QUARKUS") ) {
      Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/config/JpaComponentConfig.java")
    }
  }


  // handle ORACLE vendor
  if( !interfaceJdbcDetails.contains("ORACLE") && !backendJdbcDetails.contains("ORACLE") && !interfaceJpaDetails.contains("ORACLE") && !backendJpaDetails.contains("ORACLE")){
    Files.deleteIfExists projectPath.resolve("src/integration-test/resources/backend/sql/reset-oracle.sql")
    projectPath.resolve("src/integration-test/resources/docker/jdbc/oracle").toFile().deleteDir()
  }
  if(!interfaceJpaDetails.contains("ORACLE")){
    projectPath.resolve("src/main/java/" + packagePath + "/model/api/jpa/oracle").toFile().deleteDir()
  }
  if(!backendJpaDetails.contains("ORACLE")){
    projectPath.resolve("src/main/java/" + packagePath + "/model/infra/jpa/oracle").toFile().deleteDir()
  }


  // handle POSTGRESSQL vendor
  if( !interfaceJdbcDetails.contains("POSTGRESQL") && !backendJdbcDetails.contains("POSTGRESQL") && !interfaceJpaDetails.contains("POSTGRESQL") && !backendJpaDetails.contains("POSTGRESQL")){
    Files.deleteIfExists projectPath.resolve("src/integration-test/resources/backend/sql/reset-postgresql.sql")
    projectPath.resolve("src/integration-test/resources/docker/jdbc/postgresql").toFile().deleteDir()
  }
  if(!interfaceJpaDetails.contains("POSTGRESQL")){
    projectPath.resolve("src/main/java/" + packagePath + "/model/api/jpa/postgresql").toFile().deleteDir()
  }
  if(!backendJpaDetails.contains("POSTGRESQL")){
    projectPath.resolve("src/main/java/" + packagePath + "/model/infra/jpa/postgresql").toFile().deleteDir()
  }


  // handle MARIADB vendor
  if( !interfaceJdbcDetails.contains("MARIADB") && !backendJdbcDetails.contains("MARIADB") && !interfaceJpaDetails.contains("MARIADB") && !backendJpaDetails.contains("MARIADB")){
    Files.deleteIfExists projectPath.resolve("src/integration-test/resources/backend/sql/reset-mariadb.sql")
    projectPath.resolve("src/integration-test/resources/docker/jdbc/mariadb").toFile().deleteDir()
  }
  if(!interfaceJpaDetails.contains("MARIADB")){
    projectPath.resolve("src/main/java/" + packagePath + "/model/api/jpa/mariadb").toFile().deleteDir()
  }
  if(!backendJpaDetails.contains("MARIADB")){
    projectPath.resolve("src/main/java/" + packagePath + "/model/infra/jpa/mariadb").toFile().deleteDir()
  }

  // handle MYSQL vendor
  if( !interfaceJdbcDetails.contains("MYSQL") && !backendJdbcDetails.contains("MYSQL") && !interfaceJpaDetails.contains("MYSQL") && !backendJpaDetails.contains("MYSQL")){
    Files.deleteIfExists projectPath.resolve("src/integration-test/resources/backend/sql/reset-mysql.sql")
    projectPath.resolve("src/integration-test/resources/docker/jdbc/mysql").toFile().deleteDir()
  }
  if(!interfaceJpaDetails.contains("MYSQL")){
    projectPath.resolve("src/main/java/" + packagePath + "/model/api/jpa/mysql").toFile().deleteDir()
  }
  if(!backendJpaDetails.contains("MYSQL")){
    projectPath.resolve("src/main/java/" + packagePath + "/model/infra/jpa/mysql").toFile().deleteDir()
  }

  // handle MSSQL vendor
  if( !interfaceJdbcDetails.contains("MSSQL") && !backendJdbcDetails.contains("MSSQL") && !interfaceJpaDetails.contains("MSSQL") && !backendJpaDetails.contains("MSSQL")){
    Files.deleteIfExists projectPath.resolve("src/integration-test/resources/backend/sql/reset-mssql.sql")
    projectPath.resolve("src/integration-test/resources/docker/jdbc/mssql").toFile().deleteDir()
  }
  if(!interfaceJpaDetails.contains("MSSQL")){
    projectPath.resolve("src/main/java/" + packagePath + "/model/api/jpa/mssql").toFile().deleteDir()
  }
  if(!backendJpaDetails.contains("MSSQL")){
    projectPath.resolve("src/main/java/" + packagePath + "/model/infra/jpa/mssql").toFile().deleteDir()
  }


  // handle DB2 vendor
  if( !interfaceJdbcDetails.contains("DB2") && !backendJdbcDetails.contains("DB2") && !interfaceJpaDetails.contains("DB2") && !backendJpaDetails.contains("DB2")){
    Files.deleteIfExists projectPath.resolve("src/integration-test/resources/backend/sql/reset-db2.sql")
    projectPath.resolve("src/integration-test/resources/docker/jdbc/db2").toFile().deleteDir()
  }
  if(!interfaceJpaDetails.contains("DB2")){
    projectPath.resolve("src/main/java/" + packagePath + "/model/api/jpa/db2").toFile().deleteDir()
  }
  if(!backendJpaDetails.contains("DB2")){
    projectPath.resolve("src/main/java/" + packagePath + "/model/infra/jpa/db2").toFile().deleteDir()
  }

}
// HANDLE - JPA - INTEGRATION TESTS - END


// HANDLE INTERFACE AND BACKENDS TECH DETAILS  REST,SOAP, JSON/XML/PROTOBUF/AVRO   START

if(!interfacesTechDetails.contains("OAUTH") && !backendsTechDetails.contains("OAUTH")) {
  projectPath.resolve("src/integration-test/resources/docker/keycloak").toFile().deleteDir()
}


// HANDLE BLACK-BOX TEST CLEANUP - START
// The login test of the WebSocket interface is only for a WebSocket that has a login
def webSocketIndex = interfacesList.findIndexOf { it == "WEBSOCKET" }
if (webSocketIndex < 0 || !interfacesDetailsList[webSocketIndex].contains("OAUTH")) {
  Files.deleteIfExists(projectPath.resolve("src/black-box-test/java/" + packagePath + "/bbtest/websocket/WebSocketInterfaceLoginBlackBoxTest.java"))
}

// The login tests of the other interfaces create an order, so they also need that operation
["REST": "rest/Rest", "GRAPHQL": "graphql/Graphql", "MCP": "mcp/Mcp", "WEBSOCKET": "websocket/WebSocket"].each { tech, file ->
  def index = interfacesList.findIndexOf { it == tech }
  if (index < 0 || !interfacesDetailsList[index].contains("OAUTH") || !interfacesOperationsList[index].contains("CRO")) {
    Files.deleteIfExists(projectPath.resolve("src/integration-test/java/" + packagePath + "/itest/" + file + "InterfaceLoginIntegrationTest.java"))
    if (tech != "WEBSOCKET") {
      Files.deleteIfExists(projectPath.resolve("src/black-box-test/java/" + packagePath + "/bbtest/" + file + "InterfaceLoginBlackBoxTest.java"))
    }
  }
}

// The load tests of the WebSocket interface send a JSON order to create
if (webSocketIndex >= 0 && !(interfacesDetailsList[webSocketIndex].contains("JSON") && interfacesOperationsList[webSocketIndex].contains("CRO"))) {
  projectPath.resolve("docs/k6/websocket").toFile().deleteDir()
}

// Remove black-box test directories for interfaces that are not selected
def bbtestInterfaces = [
  "REST": "rest", "SOAP": "soap", "GRAPHQL": "graphql", "MCP": "mcp",
  "WEBSOCKET": "websocket", "GRPC": "grpc", "AMQP": "amqp", "JMS": "jms",
  "KAFKA": "kafka", "MQTT": "mqtt", "RABBITMQ": "rabbitmq", "AWSSQS": "awssqs",
  "SQL": "sql", "JPA": "jpa", "CASSANDRA": "cassandra", "MONGODB": "mongodb",
  "AWSDYNAMODB": "awsdynamodb", "FILE": "file", "FTP": "ftp", "SFTP": "sftp", "AWSS3": "awss3"
]

bbtestInterfaces.each { tech, folder ->
  // exact-token match required: FTP is a substring of SFTP, so a raw
  // interfacesTech.contains("FTP") would wrongly match an SFTP-only project
  if (!interfacesList.contains(tech)) {
    projectPath.resolve("src/black-box-test/java/" + packagePath + "/bbtest/" + folder).toFile().deleteDir()
  } else {
    // Remove operation-specific bbtest files for operations not selected for this interface
    def techOperationCodes = interfaceOperationsMap[tech] ?: []
    def techEnabledBbtestOperations = [] as Set

    techOperationCodes.each { code ->
      if (operationsMap.containsKey(code)) {
        techEnabledBbtestOperations.add(operationsMap[code])
      }
    }

    println "BBTest - Tech ${tech} enabled operations: ${techEnabledBbtestOperations}"

    def bbtestDir = projectPath.resolve("src/black-box-test/java/" + packagePath + "/bbtest/" + folder).toFile()
    if (bbtestDir.exists() && bbtestDir.isDirectory()) {
      bbtestDir.eachFileRecurse { file ->
        if (file.isFile()) {
          // Check if this file is an operation-specific test file
          boolean isOperationFile = false
          boolean matchesEnabledOperation = false

          for (String fullOperation : operationsMap.values()) {
            if (file.name.toLowerCase().contains(fullOperation.toLowerCase() + "blackbox")) {
              isOperationFile = true
              if (techEnabledBbtestOperations.contains(fullOperation)) {
                matchesEnabledOperation = true
              }
              break
            }
          }

          // Only delete operation-specific files that don't match enabled operations
          // Non-operation files (e.g., RestBlackBoxTest.java) are kept
          if (isOperationFile && !matchesEnabledOperation) {
            println "Deleting bbtest file: ${file.absolutePath} as it doesn't match any enabled operations for ${tech}"
            file.delete()
          }
        }
      }
    }
  }
}
// HANDLE BLACK-BOX TEST CLEANUP - END

// HANDLE BLACK-BOX TEST TRIGGER CLIENT CLEANUP - START
// Each client in utils/clients is used only by the bbtest folders deleted above. Without this,
// an unselected interface leaves behind a client that compiles against nothing, and /cb-debug
// plus the AI docs still list it as an available trigger helper.
def bbtestTriggerClients = [
  "DatabaseClient" : ["SQL", "JPA", "CASSANDRA", "MONGODB", "AWSDYNAMODB"],
  "FileClient"     : ["FILE", "FTP", "SFTP", "AWSS3"],
  "GrpcClient"     : ["GRPC"],
  "McpTestClient"  : ["MCP"],
  "MessageClient"  : ["AMQP", "AWSSQS", "JMS", "KAFKA", "MQTT", "RABBITMQ"],
  "WebSocketClient": ["WEBSOCKET"]
]

def bbtestClientsDir = projectPath.resolve("src/black-box-test/java/" + packagePath + "/utils/clients")

bbtestTriggerClients.each { clientName, requiredInterfaces ->
  // exact-token match via interfacesList, mirroring the bbtest folder cleanup above - the two
  // decisions must agree, or a surviving bbtest/<folder> loses the client it imports and the
  // black-box source root stops compiling (FTP is a substring of SFTP, so a raw
  // interfacesTech.contains("FTP") would be wrong here too)
  boolean anyInterfaceSelected = requiredInterfaces.any { tech -> interfacesList.contains(tech) }
  if (!anyInterfaceSelected) {
    println "Deleting bbtest trigger client: ${clientName} - none of ${requiredInterfaces} is a selected interface"
    Files.deleteIfExists(bbtestClientsDir.resolve(clientName + ".java"))
  }
}

// Drop the package directory itself when no interface needs a trigger client at all
def bbtestClientsDirFile = bbtestClientsDir.toFile()
if (bbtestClientsDirFile.exists() && bbtestClientsDirFile.isDirectory() && bbtestClientsDirFile.listFiles().length == 0) {
  println "Deleting empty bbtest clients directory: ${bbtestClientsDirFile.absolutePath}"
  bbtestClientsDirFile.deleteDir()
}
// HANDLE BLACK-BOX TEST TRIGGER CLIENT CLEANUP - END

// handle REST separately to understand if we need to remove resources/openapi and or resources/json folder
if(!interfacesTech.contains("REST")) {

  projectPath.resolve("src/main/resources/openapi").toFile().deleteDir()

  // for all other interfaces if there is no json remove it
  if(!interfacesTechDetails.contains("JSON") && !interfacesTechDetails.contains("CSVJ")) {
    projectPath.resolve("src/main/resources/json").toFile().deleteDir()
    Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/mapper/api/JsonOrderMapper.java")
    Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/mapper/api/JsonErrorMapper.java")
    Files.deleteIfExists projectPath.resolve("src/test/java/" + packagePath + "/mapper/api/JsonOrderMapperTest.java")
    Files.deleteIfExists projectPath.resolve("src/test/java/" + packagePath + "/mapper/api/JsonErrorMapperTest.java")
    Files.deleteIfExists projectPath.resolve("src/integration-test/java/" + packagePath + "/utils/testdata/JsonOrderDataProducerApi.java")
    projectPath.resolve("src/integration-test/resources/data/inttest/api/json").toFile().deleteDir()
  }

}else
{
    projectPath.resolve("src/main/resources/json").toFile().deleteDir()
}

// handle REST separately to understand if we need to remove resources/backends/openapi and or resources/backends/json folder
if(!backendsTech.contains("REST")) {

  // for all other interfaces if there is no json remove it
  if(!backendsTechDetails.contains("JSON")) {
    projectPath.resolve("src/main/resources/backends/json").toFile().deleteDir()
    Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/mapper/infra/JsonPurchaseMapper.java")
    Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/mapper/infra/JsonInfraErrorMapper.java")
    Files.deleteIfExists projectPath.resolve("src/test/java/" + packagePath + "/mapper/infra/JsonPurchaseMapperTest.java")
    Files.deleteIfExists projectPath.resolve("src/test/java/" + packagePath + "/mapper/infra/JsonInfraErrorMapperTest.java")
    Files.deleteIfExists projectPath.resolve("src/integration-test/java/" + packagePath + "/utils/testdata/JsonPurchaseDataProducerInfra.java")
    projectPath.resolve("src/integration-test/resources/data/inttest/infra/json").toFile().deleteDir()
  }

}else
{
  projectPath.resolve("src/main/resources/backends/json").toFile().deleteDir()
}


if(!interfacesTech.contains("REST") && !interfacesTech.contains("GRAPHQL") &&  !interfacesTech.contains("MCP") &&  !interfacesTechDetails.contains("JSON")  && !interfacesTechDetails.contains("CSVJ") && !backendsTech.contains("REST") && !backendsTechDetails.contains("JSON")) {
  Files.deleteIfExists projectPath.resolve("src/integration-test/java/" + packagePath + "/utils/JsonSerDe.java")
}


// handle MCP separately to understand if we need to remove MCP
if(!interfacesTech.contains("MCP")) {

  projectPath.resolve("src/main/resources/mcp").toFile().deleteDir()

  Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/mapper/api/McpOrderMapper.java")
  Files.deleteIfExists projectPath.resolve("src/test/java/" + packagePath + "/mapper/api/McpOrderMapperTest.java")

  Files.deleteIfExists projectPath.resolve("src/integration-test/java/" + packagePath + "/utils/testdata/McpOrderDataProducerApi.java")
  projectPath.resolve("src/integration-test/resources/data/inttest/api/mcp").toFile().deleteDir()
  projectPath.resolve("src/integration-test/java/" + packagePath + "/utils/mcp").toFile().deleteDir()

} else {
  // MCP is selected — remove operation folders for operations not chosen
  def mcpOperationCodes = interfaceOperationsMap["MCP"] ?: []
  operationsMap.each { opCode, opName ->
    if (!mcpOperationCodes.contains(opCode)) {
      def mcpOpFolder = projectPath.resolve("src/integration-test/resources/data/inttest/api/mcp/${opName.toLowerCase()}").toFile()
      if (mcpOpFolder.exists() && mcpOpFolder.isDirectory()) {
        println "Deleting unused MCP test data folder: ${mcpOpFolder.absolutePath}"
        mcpOpFolder.deleteDir()
      }
    }
  }
}

// handle GRAPHQL separately to understand if we need to remove resources/graphql
if(!interfacesTech.contains("GRAPHQL")) {

  projectPath.resolve("src/main/resources/graphql").toFile().deleteDir()

  Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/mapper/api/GraphqlOrderMapper.java")
  Files.deleteIfExists projectPath.resolve("src/test/java/" + packagePath + "/mapper/api/GraphqlOrderMapperTest.java")
  Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/exception/GraphQlErrorException.java")
  Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/exception/GraphQlExceptionResolver.java")

  Files.deleteIfExists projectPath.resolve("src/integration-test/java/" + packagePath + "/utils/testdata/GraphqlOrderDataProducerApi.java")
  projectPath.resolve("src/integration-test/resources/data/inttest/api/graphql").toFile().deleteDir()

}else
{
    if(!interfaceOperationsMap["GRAPHQL"].contains("LSO"))
    {
        Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/model/api/graphql/OrderConnection.java")
        Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/model/api/graphql/PaginationInput.java")
    }

}

// handle SOAP separately to understand if we need to remove resources/openapi and or resources/json folder
if(!interfacesTech.contains("SOAP")) {
  projectPath.resolve("src/main/resources/wsdl").toFile().deleteDir()
  Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/mapper/api/SoapOrderMapper.java")
  Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/mapper/api/SoapErrorMapper.java")
  Files.deleteIfExists projectPath.resolve("src/test/java/" + packagePath + "/mapper/api/SoapOrderMapperTest.java")
  Files.deleteIfExists projectPath.resolve("src/test/java/" + packagePath + "/mapper/api/SoapErrorMapperTest.java")
  projectPath.resolve("src/integration-test/resources/data/inttest/api/soap").toFile().deleteDir()
  Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/config/SoapEndpointConfig.java")
  Files.deleteIfExists projectPath.resolve("src/integration-test/java/" + packagePath + "/utils/testdata/SoapOrderDataProducerApi.java")
}

// handle SOAP separately to understand if we need to remove resources/backends/openapi and or resources/backends/json folder
if(!backendsTech.contains("SOAP")) {
  projectPath.resolve("src/main/resources/backends/wsdl").toFile().deleteDir()
  Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/mapper/infra/SoapPurchaseMapper.java")
  Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/mapper/infra/SoapInfraErrorMapper.java")
  Files.deleteIfExists projectPath.resolve("src/test/java/" + packagePath + "/mapper/infra/SoapPurchaseMapperTest.java")
  Files.deleteIfExists projectPath.resolve("src/test/java/" + packagePath + "/mapper/infra/SoapInfraErrorMapperTest.java")
  projectPath.resolve("src/integration-test/resources/data/inttest/infra/soap").toFile().deleteDir()
  Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/config/SoapBackendConfig.java")
  Files.deleteIfExists projectPath.resolve("src/integration-test/java/" + packagePath + "/utils/testdata/SoapPurchaseDataProducerInfra.java")

}


// no interfaces uses XML
if(!interfacesTechDetails.contains("XML") && !interfacesTechDetails.contains("CSVX")) {
  projectPath.resolve("src/main/resources/xml").toFile().deleteDir()
  Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/mapper/api/XmlOrderMapper.java")
  Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/mapper/api/XmlErrorMapper.java")
  Files.deleteIfExists projectPath.resolve("src/test/java/" + packagePath + "/mapper/api/XmlOrderMapperTest.java")
  Files.deleteIfExists projectPath.resolve("src/test/java/" + packagePath + "/mapper/api/XmlErrorMapperTest.java")
  projectPath.resolve("src/integration-test/resources/data/inttest/api/xml").toFile().deleteDir()
  Files.deleteIfExists projectPath.resolve("src/integration-test/java/" + packagePath + "/utils/testdata/XmlOrderDataProducerApi.java")
}


// no backends uses XML
if(!backendsTechDetails.contains("XML")) {
  projectPath.resolve("src/main/resources/backends/xml").toFile().deleteDir()
  Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/mapper/infra/XmlPurchaseMapper.java")
  Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/mapper/infra/XmlInfraErrorMapper.java")
  Files.deleteIfExists projectPath.resolve("src/test/java/" + packagePath + "/mapper/infra/XmlPurchaseMapperTest.java")
  Files.deleteIfExists projectPath.resolve("src/test/java/" + packagePath + "/mapper/infra/XmlInfraErrorMapperTest.java")
  projectPath.resolve("src/integration-test/resources/data/inttest/infra/xml").toFile().deleteDir()
  Files.deleteIfExists projectPath.resolve("src/integration-test/java/" + packagePath + "/utils/testdata/XmlPurchaseDataProducerInfra.java")
}

if(!interfacesTechDetails.contains("XML")  && !interfacesTechDetails.contains("CSVX") && !backendsTechDetails.contains("XML")) {
  Files.deleteIfExists projectPath.resolve("src/integration-test/java/" + packagePath + "/utils/XmlSerDe.java")
}


// no interfaces uses PROTOBUF
if(!interfacesTechDetails.contains("PROTO") && !interfacesTechDetails.contains("CSVP")) {
  projectPath.resolve("src/main/resources/proto").toFile().deleteDir()
  Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/mapper/api/ProtoOrderMapper.java")
  Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/mapper/api/ProtoErrorMapper.java")
  Files.deleteIfExists projectPath.resolve("src/test/java/" + packagePath + "/mapper/api/ProtoOrderMapperTest.java")
  Files.deleteIfExists projectPath.resolve("src/test/java/" + packagePath + "/mapper/api/ProtoErrorMapperTest.java")
  projectPath.resolve("src/integration-test/resources/data/inttest/api/proto").toFile().deleteDir()
  Files.deleteIfExists projectPath.resolve("src/integration-test/java/" + packagePath + "/utils/testdata/ProtoOrderDataProducerApi.java")
}

// no backends uses PROTOBUF
if(!backendsTechDetails.contains("PROTO")) {
  projectPath.resolve("src/main/resources/backends/proto").toFile().deleteDir()
  Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/mapper/infra/ProtoPurchaseMapper.java")
  Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/mapper/infra/ProtoInfraErrorMapper.java")
  Files.deleteIfExists projectPath.resolve("src/test/java/" + packagePath + "/mapper/infra/ProtoPurchaseMapperTest.java")
  Files.deleteIfExists projectPath.resolve("src/test/java/" + packagePath + "/mapper/infra/ProtoInfraErrorMapperTest.java")
  projectPath.resolve("src/integration-test/resources/data/inttest/infra/proto").toFile().deleteDir()
  Files.deleteIfExists projectPath.resolve("src/integration-test/java/" + packagePath + "/utils/testdata/ProtoPurchaseDataProducerInfra.java")
}

if(!interfacesTech.contains("GRPC") && !interfacesTechDetails.contains("PROTO") && !interfacesTechDetails.contains("CSVP") && !backendsTechDetails.contains("PROTO")) {
  Files.deleteIfExists projectPath.resolve("src/integration-test/java/" + packagePath + "/utils/ProtobufSerDe.java")
}


// no interfaces uses AVRO
if(!interfacesTechDetails.contains("AVRO") && !interfacesTechDetails.contains("CSVA")) {
  projectPath.resolve("src/main/resources/avro").toFile().deleteDir()
  Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/mapper/api/AvroOrderMapper.java")
  Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/mapper/api/AvroErrorMapper.java")
  Files.deleteIfExists projectPath.resolve("src/test/java/" + packagePath + "/mapper/api/AvroOrderMapperTest.java")
  Files.deleteIfExists projectPath.resolve("src/test/java/" + packagePath + "/mapper/api/AvroErrorMapperTest.java")
  projectPath.resolve("src/integration-test/resources/data/inttest/api/avro").toFile().deleteDir()
  Files.deleteIfExists projectPath.resolve("src/integration-test/java/" + packagePath + "/utils/testdata/AvroOrderDataProducerApi.java")
}

// no backends uses AVRO
if(!backendsTechDetails.contains("AVRO")) {
  projectPath.resolve("src/main/resources/backends/avro").toFile().deleteDir()
  Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/mapper/infra/AvroPurchaseMapper.java")
  Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/mapper/infra/AvroInfraErrorMapper.java")
  Files.deleteIfExists projectPath.resolve("src/test/java/" + packagePath + "/mapper/infra/AvroPurchaseMapperTest.java")
  Files.deleteIfExists projectPath.resolve("src/test/java/" + packagePath + "/mapper/infra/AvroInfraErrorMapperTest.java")
  projectPath.resolve("src/integration-test/resources/data/inttest/infra/avro").toFile().deleteDir()
  Files.deleteIfExists projectPath.resolve("src/integration-test/java/" + packagePath + "/utils/testdata/AvroPurchaseDataProducerInfra.java")
}

if(!interfacesTechDetails.contains("AVRO") && !interfacesTechDetails.contains("CSVA") && !backendsTechDetails.contains("AVRO")) {
  Files.deleteIfExists projectPath.resolve("src/integration-test/java/" + packagePath + "/utils/AvroSerDe.java")
}

if(!interfacesTechDetails.contains("CSV")) {
  Files.deleteIfExists projectPath.resolve("src/integration-test/java/" + packagePath + "/utils/testdata/CsvDataProducer.java")
}




// no interfaces uses SQL
if(!interfacesTech.contains("SQL")) {
  projectPath.resolve("src/main/resources/sql").toFile().deleteDir()
}

// no backends uses SQL
if(!backendsTech.contains("SQL")) {
  projectPath.resolve("src/main/resources/backends/sql").toFile().deleteDir()
  Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/mapper/infra/SqlPurchaseMapper.java")
  Files.deleteIfExists projectPath.resolve("src/test/java/" + packagePath + "/mapper/infra/SqlPurchaseMapperTest.java")
}

// no backends uses JPA
if(!backendsTech.contains("JPA")) {
  Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/mapper/infra/JpaPurchaseMapper.java")
  Files.deleteIfExists projectPath.resolve("src/test/java/" + packagePath + "/mapper/infra/JpaPurchaseMapperTest.java")
}

// no backends uses CASSANDRA
if(!backendsTech.contains("CASSANDRA")) {
  Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/mapper/infra/CassandraPurchaseMapper.java")
  Files.deleteIfExists projectPath.resolve("src/test/java/" + packagePath + "/mapper/infra/CassandraPurchaseMapperTest.java")
  projectPath.resolve("src/integration-test/resources/backend/cassandra").toFile().deleteDir()
}

// no backends uses MONGODB
if(!backendsTech.contains("MONGODB")) {
  Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/mapper/infra/MongodbPurchaseMapper.java")
  Files.deleteIfExists projectPath.resolve("src/test/java/" + packagePath + "/mapper/infra/MongodbPurchaseMapperTest.java")
  projectPath.resolve("src/integration-test/resources/backend/mongodb").toFile().deleteDir()
}

// no backends uses AWSDYNAMODB
if(!backendsTech.contains("AWSDYNAMODB")) {
  Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/mapper/infra/AwsDynamoDbPurchaseMapper.java")
  Files.deleteIfExists projectPath.resolve("src/test/java/" + packagePath + "/mapper/infra/AwsDynamoDbPurchaseMapperTest.java")
  projectPath.resolve("src/integration-test/resources/backend/awsdynamodb").toFile().deleteDir()
}

// if no AWSDYNAMODB interface or backend then remove docker init scripts
if(!interfacesTech.contains("AWSDYNAMODB") && !backendsTech.contains("AWSDYNAMODB")) {
  projectPath.resolve("src/integration-test/resources/docker/awsdynamodb").toFile().deleteDir()
}

// no backends uses CACHE
if(!backendsTech.contains("CACHE")) {
  Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/mapper/infra/CachePurchaseMapper.java")
  Files.deleteIfExists projectPath.resolve("src/test/java/" + packagePath + "/mapper/infra/CachePurchaseMapperTest.java")
  Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/config/CacheConfig.java")
  projectPath.resolve("src/integration-test/resources/backend/cache").toFile().deleteDir()
}

// CacheConfig is only needed for Quarkus + Redis/Valkey (produces StringRedisTemplate explicitly).
// Spring Boot auto-configures it; Caffeine/Infinispan Camel components manage their own clients.
boolean needsCacheConfig = backendsTech.contains("CACHE") && (
    (framework != null && framework.equals("QUARKUS")  && (cacheVendor == "REDIS" || cacheVendor == "VALKEY")) ||
    (framework != null && framework.equals("SPRINGBOOT") && cacheVendor == "INFINISPAN")
)
if(backendsTech.contains("CACHE") && !needsCacheConfig) {
  Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/config/CacheConfig.java")
}

// if no CACHE then remove docker init scripts
if(!backendsTech.contains("CACHE")) {
  projectPath.resolve("src/integration-test/resources/docker/cache").toFile().deleteDir()
}

// infinispan.xml is only used when CACHE vendor is INFINISPAN; remove for other vendors
if(cacheVendor != "INFINISPAN") {
  projectPath.resolve("src/integration-test/resources/docker/infinispan").toFile().deleteDir()
}


// no backends uses LANGCHAIN4JAGENT
if(!backendsList.contains("LANGCHAIN4JAGENT")) {
  Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/config/LangChain4jAgentConfig.java")
}

// no backends uses LANGCHAIN4JEMBEDDING
if(!backendsList.contains("LANGCHAIN4JEMBEDDING")) {
  Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/config/LangChain4jEmbeddingConfig.java")
}

// MCP mock docker resources are only needed when the agent's MCP details flag is set
if (langchain4jAgentDetails == null || !langchain4jAgentDetails.contains("MCP")) {
  projectPath.resolve("src/integration-test/resources/docker/mcp").toFile().deleteDir()
}

// LANGCHAIN4JAGENT WireMock mappings are only needed for the cloud providers (OLLAMA is a real container)
boolean lc4jAgentUsesWireMock = langchain4jAgentDetails != null &&
    ["OPENAI", "ANTHROPIC", "MISTRALAI"].any { langchain4jAgentDetails.contains(it) }
if (!lc4jAgentUsesWireMock) {
  projectPath.resolve("src/integration-test/resources/docker/wiremock/mappings/langchain4jagent").toFile().deleteDir()
} else if (!langchain4jAgentDetails.contains("MCP")) {
  // without the MCP flag there is no tool loop — only the fixed completion stub is kept
  Files.deleteIfExists projectPath.resolve("src/integration-test/resources/docker/wiremock/mappings/langchain4jagent/langchain4jagent_toolcall.json")
}

// pgvector init script is only needed for the PGVECTOR embedding vendor
if (langchain4jEmbeddingVendor != "PGVECTOR") {
  projectPath.resolve("src/integration-test/resources/docker/pgvector").toFile().deleteDir()
}

// if no AMQP then remove
if(!interfacesTech.contains("AMQP") && !backendsTech.contains("AMQP") ) {
  Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/config/AmqpConfig.java")
  projectPath.resolve("src/integration-test/resources/docker/qpid").toFile().deleteDir()
}

// if no RABBITMQ or SpringBoot then remove RabbitmqConfig (SpringBoot auto-configures ConnectionFactory)
if((!interfacesTech.contains("RABBITMQ") && !backendsTech.contains("RABBITMQ")) || (framework == null || framework.equals("SPRINGBOOT"))) {
  Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/config/RabbitmqConfig.java")
}

// if no MONGODB or Quarkus then remove MongoConfig (Quarkus uses the quarkus-mongodb-client extension;
// for SpringBoot it produces the explicit mongoBean MongoClient the camel mongodb routes reference)
if((!interfacesTech.contains("MONGODB") && !backendsTech.contains("MONGODB")) || (framework != null && framework.equals("QUARKUS"))) {
  Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/config/MongoConfig.java")
}

// KafkaSchemaRegistryConfig is only needed for Kafka + SR. On Quarkus it programmatically
// configures the Camel Kafka component with apicurio.* additional properties because
// Quarkus YAML can't bind dot-keyed Map entries that Camel parses as OGNL paths. On Spring Boot
// it lets Avro load the generated record classes.
boolean usesKafkaSr = (interfacesTechDetails.contains("SCHEMAREGISTRY") || backendsTechDetails.contains("SCHEMAREGISTRY")) &&
                     (interfacesTech.contains("KAFKA") || backendsTech.contains("KAFKA"))
if(!usesKafkaSr) {
  Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/config/KafkaSchemaRegistryConfig.java")
}


// if no JMS then remove
if(!interfacesTech.contains("JMS") && !backendsTech.contains("JMS") ) {
  projectPath.resolve("src/integration-test/resources/docker/artemis").toFile().deleteDir()
}


// if no CASSANDRA then remove
if(!interfacesTech.contains("CASSANDRA") && !backendsTech.contains("CASSANDRA") ) {
  projectPath.resolve("src/integration-test/resources/docker/cassandra").toFile().deleteDir()
}


// if no MONGODB then remove
if(!interfacesTech.contains("MONGODB") && !backendsTech.contains("MONGODB") ) {
  projectPath.resolve("src/integration-test/resources/docker/mongodb").toFile().deleteDir()
}

// if no AWSDYNAMODB then remove (uses localstack, shared with AWSSQS)
if(!interfacesTech.contains("AWSDYNAMODB") && !backendsTech.contains("AWSDYNAMODB") &&
   !interfacesTech.contains("AWSSQS") && !backendsTech.contains("AWSSQS") &&
   !interfacesTech.contains("AWSSNS") && !backendsTech.contains("AWSSNS") &&
   !interfacesTech.contains("AWSS3") && !backendsTech.contains("AWSS3")) {
  projectPath.resolve("src/integration-test/resources/docker/localstack").toFile().deleteDir()
}

// if no SSE then remove
if(!interfacesTech.contains("SSE") && !backendsTech.contains("SSE") ) {
  projectPath.resolve("src/integration-test/resources/docker/sse").toFile().deleteDir()
}

// if no backend WEBSOCKET then remove
if(!backendsTech.contains("WEBSOCKET") ) {
  projectPath.resolve("src/integration-test/resources/docker/websocket").toFile().deleteDir()
}

// if no MQTT then remove
if(!interfacesTech.contains("MQTT") && !backendsTech.contains("MQTT") ) {
  projectPath.resolve("src/integration-test/resources/docker/mqtt").toFile().deleteDir()
}

// if no REST then remove
if(!backendsTech.contains("REST") ) {
  projectPath.resolve("src/integration-test/resources/docker/wiremock/__files/rest").toFile().deleteDir()
  projectPath.resolve("src/integration-test/resources/docker/wiremock/mappings/rest").toFile().deleteDir()
}

// if no  SOAP then remove
if(!backendsTech.contains("SOAP") ) {
  projectPath.resolve("src/integration-test/resources/docker/wiremock/__files/soap").toFile().deleteDir()
  projectPath.resolve("src/integration-test/resources/docker/wiremock/mappings/soap").toFile().deleteDir()
}


// no interfaces uses GRPC
if(!interfacesTech.contains("GRPC")) {
  projectPath.resolve("src/main/resources/grpc").toFile().deleteDir()
  Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/mapper/api/GrpcOrderMapper.java")
  Files.deleteIfExists projectPath.resolve("src/test/java/" + packagePath + "/mapper/api/GrpcOrderMapperTest.java")

  Files.deleteIfExists projectPath.resolve("src/integration-test/java/" + packagePath + "/utils/testdata/GrpcOrderDataProducerApi.java")
  projectPath.resolve("src/integration-test/resources/data/inttest/api/grpc").toFile().deleteDir()

}

// no backends uses GRPC
if(!backendsTech.contains("GRPC")) {
  projectPath.resolve("src/main/resources/backends/grpc").toFile().deleteDir()
  Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/mapper/infra/GrpcPurchaseMapper.java")
  Files.deleteIfExists projectPath.resolve("src/test/java/" + packagePath + "/mapper/infra/GrpcPurchaseMapperTest.java")
  projectPath.resolve("src/integration-test/resources/docker/wiremock/__files/grpc").toFile().deleteDir()
  projectPath.resolve("src/integration-test/resources/docker/wiremock/mappings/grpc").toFile().deleteDir()
  projectPath.resolve("src/integration-test/resources/docker/wiremock/extensions").toFile().deleteDir()
  projectPath.resolve("src/integration-test/resources/docker/wiremock/grpc").toFile().deleteDir()
  projectPath.resolve("src/integration-test/resources/data/inttest/infra/grpc").toFile().deleteDir()

  Files.deleteIfExists projectPath.resolve("src/integration-test/java/" + packagePath + "/utils/testdata/GrpcPurchaseDataProducerInfra.java")
}



// HANDLE INTERFACE AND BACKENDS TECH DETAILS  JSON/XML/PROTOBUF/AVRO   END




// HANDLE FRAMEWORK - START

if (framework == null || framework.equals("SPRINGBOOT") ) {

  Files.deleteIfExists projectPath.resolve("pom-quarkus.xml")
  Files.deleteIfExists projectPath.resolve("docker-compose-native.yml")
  Files.deleteIfExists projectPath.resolve("src/black-box-test/resources/compose-blackbox-native.yml")
  Files.deleteIfExists projectPath.resolve("README-quarkus.md")
  Files.deleteIfExists projectPath.resolve("src/main/docker/Dockerfile-quarkus.jvm")
  Files.deleteIfExists projectPath.resolve("src/main/docker/Dockerfile-quarkus.native")
  Files.deleteIfExists projectPath.resolve("src/main/docker/Dockerfile-quarkus.native-micro")
  Files.deleteIfExists projectPath.resolve(".gitlab-ci-quarkus.yml")
  Files.deleteIfExists projectPath.resolve("src/main/resources/application-quarkus.yml")
  Files.deleteIfExists projectPath.resolve("src/test/java/" + packagePath + "/routes/UnitTest-quarkus.java")
  Files.deleteIfExists projectPath.resolve("src/test/java/" + packagePath + "/config/TestEntityManagerFactoryProducer.java")
  Files.deleteIfExists projectPath.resolve("src/integration-test/java/" + packagePath + "/itest/IntegrationTest-quarkus.java")
  Files.deleteIfExists projectPath.resolve("src/integration-test/java/" + packagePath + "/itest/IntegrationTestProfile.java")
  Files.deleteIfExists projectPath.resolve("src/integration-test/java/" + packagePath + "/itest/TestContainerConfiguration-quarkus.java")

  // Quarkus-only skill: native image builds don't apply to SpringBoot. Deleting the .claude skill
  // here also prevents the .opencode/command mirror from being generated further below.
  projectPath.resolve(".claude/skills/cb-native-build").toFile().deleteDir()

  // RegisterCustomModuleCustomizer is framework-aware: for SPRINGBOOT it provides the Jackson 2
  // ObjectMapper @Bean that Spring Boot 4 no longer auto-configures (kept), for QUARKUS it is the
  // ObjectMapperCustomizer. Do NOT delete it here.
  Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/config/JpaComponentConfig.java")
  Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/config/JdbcAliasConfigurer.java")
  Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/config/ReflectionConfig.java")
  Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/routes/consumer/graphql/GraphqlControllerQUARKUS.java")
  Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/routes/consumer/mcp/McpToolsQUARKUS.java")
  projectPath.resolve("src/main/resources/META-INF").toFile().deleteDir()

  // rename GraphqlController
  def fileGraphqlController = projectPath.resolve("src/main/java/" + packagePath + "/routes/consumer/graphql/GraphqlControllerSPRINGBOOT.java").toFile()
  def newGraphqlController = projectPath.resolve("src/main/java/" + packagePath + "/routes/consumer/graphql/GraphqlController.java").toFile()
  fileGraphqlController.renameTo(newGraphqlController);

  // rename McpTools
  def fileMcpTools = projectPath.resolve("src/main/java/" + packagePath + "/routes/consumer/mcp/McpToolsSPRINGBOOT.java").toFile()
  def newMcpTools = projectPath.resolve("src/main/java/" + packagePath + "/routes/consumer/mcp/McpTools.java").toFile()
  fileMcpTools.renameTo(newMcpTools);


  // Define paths
  def originalPath = projectPath.resolve("src/main/java/" + packagePath + "/" + serviceName + "Application.java")
  def capitalizedServiceName = serviceName.substring(0, 1).toUpperCase() + serviceName.substring(1)
  def newPath = projectPath.resolve("src/main/java/" + packagePath + "/" + capitalizedServiceName + "Application.java")

  // Debug info
  println "Original path: ${originalPath}"
  println "New path: ${newPath}"
  println "Original exists: ${Files.exists(originalPath)}"

// Attempt rename if original exists
  if (Files.exists(originalPath)) {
    try {
      // Use java.io.File instead since it has a simpler API
      def originalFile = originalPath.toFile()
      def newFile = newPath.toFile()

      boolean success = originalFile.renameTo(newFile)
      println "File renamed successfully: ${success}"
    } catch (Exception e) {
      println "Error during rename: ${e.message}"
      e.printStackTrace()
    }
  } else {
    println "Cannot rename: Original file not found"
  }
}
else if (framework != null && framework.equals("QUARKUS") ) {

  // overwrite springboot  Dockerfile with the quarkus one
  Files.deleteIfExists projectPath.resolve("pom.xml")
  // rename pom
  def filePom = projectPath.resolve("pom-quarkus.xml").toFile()
  def newFilePom = projectPath.resolve("pom.xml").toFile()
  filePom.renameTo(newFilePom);

  // overwrite springboot  README with the quarkus one
  Files.deleteIfExists projectPath.resolve("README.md")
  // rename readme
  def readmeFile = projectPath.resolve("README-quarkus.md").toFile()
  def newReadmeFile = projectPath.resolve("README.md").toFile()
  readmeFile.renameTo(newReadmeFile);

  // overwrite springboot  Dockerfile with the quarkus one
  Files.deleteIfExists projectPath.resolve("src/main/docker/Dockerfile.jvm")

  def fileDockerfileJvm = projectPath.resolve("src/main/docker/Dockerfile-quarkus.jvm").toFile()
  def newFileDockerfileJvm = projectPath.resolve("src/main/docker/Dockerfile.jvm").toFile()
  fileDockerfileJvm.renameTo(newFileDockerfileJvm);

  def fileDockerfileNative = projectPath.resolve("src/main/docker/Dockerfile-quarkus.native").toFile()
  def newFileDockerfileNative = projectPath.resolve("src/main/docker/Dockerfile.native").toFile()
  fileDockerfileNative.renameTo(newFileDockerfileNative);

  def fileDockerfileNativeMicro = projectPath.resolve("src/main/docker/Dockerfile-quarkus.native-micro").toFile()
  def newFileDockerfileNativeMicro = projectPath.resolve("src/main/docker/Dockerfile.native-micro").toFile()
  fileDockerfileNativeMicro.renameTo(newFileDockerfileNativeMicro);


  // overwrite springboot  .gitlab-ci.yml with the quarkus one
  Files.deleteIfExists projectPath.resolve("src/main/resources/application.yml")
  Files.deleteIfExists projectPath.resolve("src/main/resources/logback-spring.xml")

  // rename IntegrationTest
  def fileApplication = projectPath.resolve("src/main/resources/application-quarkus.yml").toFile()
  def newFileApplication = projectPath.resolve("src/main/resources/application.yml").toFile()
  fileApplication.renameTo(newFileApplication);


  // delete SpringBoot Main Class
  Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/" + serviceName + "Application.java")

  // overwrite springboot  UnitTest with the quarkus one
  Files.deleteIfExists projectPath.resolve("src/test/java/" + packagePath + "/routes/UnitTest.java")

  // rename UnitTest
  def fileUnitTest = projectPath.resolve("src/test/java/" + packagePath + "/routes/UnitTest-quarkus.java").toFile()
  def newUnitTest = projectPath.resolve("src/test/java/" + packagePath + "/routes/UnitTest.java").toFile()
  fileUnitTest.renameTo(newUnitTest);


  // overwrite springboot  IntegrationTest with the quarkus one
  Files.deleteIfExists projectPath.resolve("src/integration-test/java/" + packagePath + "/itest/IntegrationTest.java")

  // rename IntegrationTest
  def fileIntegrationTest = projectPath.resolve("src/integration-test/java/" + packagePath + "/itest/IntegrationTest-quarkus.java").toFile()
  def newIntegrationTest = projectPath.resolve("src/integration-test/java/" + packagePath + "/itest/IntegrationTest.java").toFile()
  fileIntegrationTest.renameTo(newIntegrationTest)

  // overwrite springboot  TestContainerConfiguration with the quarkus one
  Files.deleteIfExists projectPath.resolve("src/integration-test/java/" + packagePath + "/itest/TestContainerConfiguration.java")

  // rename TestContainerConfiguration quarkus
  def fileTestContainerConfiguration = projectPath.resolve("src/integration-test/java/" + packagePath + "/itest/TestContainerConfiguration-quarkus.java").toFile()
  def newTestContainerConfiguration = projectPath.resolve("src/integration-test/java/" + packagePath + "/itest/TestContainerConfiguration.java").toFile()
  fileTestContainerConfiguration.renameTo(newTestContainerConfiguration);

  Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/config/MonitoringConfig.java")

  Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/config/DataSourceConfig.java")
  Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/config/PersistenceUnitConfig.java")

  // rename PersistenceUnitConfig
  //def filePersistenceUnitConfig = projectPath.resolve("src/main/java/" + packagePath + "/config/PersistenceUnitConfig-quarkus.java").toFile()
  //def newPersistenceUnitConfig = projectPath.resolve("src/main/java/" + packagePath + "/config/PersistenceUnitConfig.java").toFile()
  //filePersistenceUnitConfig.renameTo(newPersistenceUnitConfig);

  Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/routes/consumer/graphql/GraphqlControllerSPRINGBOOT.java")
  Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/exception/GraphQlExceptionResolver.java")

  // rename GraphqlController
  def fileGraphqlController = projectPath.resolve("src/main/java/" + packagePath + "/routes/consumer/graphql/GraphqlControllerQUARKUS.java").toFile()
  def newGraphqlController = projectPath.resolve("src/main/java/" + packagePath + "/routes/consumer/graphql/GraphqlController.java").toFile()
  fileGraphqlController.renameTo(newGraphqlController);

    Files.deleteIfExists projectPath.resolve("src/main/java/" + packagePath + "/routes/consumer/mcp/McpToolsSPRINGBOOT.java")

    // rename McpTools
    def fileMcpTools = projectPath.resolve("src/main/java/" + packagePath + "/routes/consumer/mcp/McpToolsQUARKUS.java").toFile()
    def newMcpTools = projectPath.resolve("src/main/java/" + packagePath + "/routes/consumer/mcp/McpTools.java").toFile()
    fileMcpTools.renameTo(newMcpTools);



}
// HANDLE FRAMEWORK - END

// HANDLE TESTCONTAINERS - START
if (!hasAnyService) {
    Files.deleteIfExists projectPath.resolve("src/integration-test/java/" + packagePath + "/itest/TestContainerConfiguration.java")
    Files.deleteIfExists projectPath.resolve("src/integration-test/resources/compose-backends.yml")
    projectPath.resolve("src/integration-test/resources/docker").toFile().deleteDir()
}
// HANDLE TESTCONTAINERS - END



//REMOVE BELOW AFTER::::
//projectPath.resolve("src/integration-test").toFile().deleteDir()
//projectPath.resolve("src/test").toFile().deleteDir()

//HANDLE INTEGRATION TEST DATA FOLDER
/**
 * Cleans up unused format and operation folders
 *
 * @param techDetails String containing comma-separated format types per interface
 * @param operations String containing comma-separated operation codes per interface
 * @param operationsMap Map of operation codes to their full names
 * @param projectPath Path object representing the project root
 * @param path String containing the relative path to the API folders
 */
def cleanupUnusedFormatOperationFolders(boolean isApi, String techs, String techDetails, String operations, Map operationsMap, Path projectPath, String path) {
  // Define a list of formats to track
  def formatsList = ["AVRO", "BINARY", "CSV", "JSON", "MULTIFORMDATA", "PLAINTEXT", "PROTO", "SOAP", "XML"]

  // Split the input strings into lists
  def techDetailsList = techDetails.split(",")
  def operationsList = operations.split(",")
  def techsList = techs.split(",")

  // Loop through each format
  for (int i = 0; i < formatsList.size(); i++) {
    def format = formatsList[i]
    def formatLower = format.toLowerCase()

    // Check each operation for this format other than OrderEvent
    operationsMap.each { opCode, opName ->
      def foundOperation = false
      def foundOrderEventOperation = false
      def techItem  = ""
      // Check across all interfaces
      for (int j = 0; j < techDetailsList.size(); j++) {
        techItem  = techsList[j].trim()
        if (!techItem.equals("WEBSOCKET") && !techItem.equals("SSE") && !techItem.equals("NETTY")) {
          def techDetailsItem = techDetailsList[j].trim()
          def operationsItem = operationsList[j].trim()
          // If this backend uses both this format and this operation, mark it as found
          if (techDetailsItem.contains(format) && operationsItem.contains(opCode)) {
            foundOperation = true
            break  // No need to check other backends once found
          }
          // This backend does NOT use this (format, op) combo — clean up its WireMock stubs now,
          // while techItem still refers to this specific backend (before it gets overwritten)
          if (!isApi) {
            if (techItem == "REST") {
              // REST WireMock: format is part of the path — delete when this (format, op) is unused
              def wmFilesFolder = projectPath.resolve("src/integration-test/resources/docker/wiremock/__files/rest/${formatLower}/${opName.toLowerCase()}").toFile()
              if (wmFilesFolder.exists() && wmFilesFolder.isDirectory()) {
                println "Deleting unused folder: ${wmFilesFolder.absolutePath}"
                wmFilesFolder.deleteDir()
              }
              def wmMappingsFolder = projectPath.resolve("src/integration-test/resources/docker/wiremock/mappings/rest/${formatLower}/${opName.toLowerCase()}").toFile()
              if (wmMappingsFolder.exists() && wmMappingsFolder.isDirectory()) {
                println "Deleting unused folder: ${wmMappingsFolder.absolutePath}"
                wmMappingsFolder.deleteDir()
              }
            } else if (techItem == "SOAP" && !operationsItem.contains(opCode)) {
              // SOAP WireMock: operation-only path (no format subdir — always SOAP format).
              // techDetailsItem="SOAP" never matches any format-loop item, so the format check above
              // never fires for SOAP; guard with !operationsItem instead. deleteDir is idempotent.
              def wmFilesFolder = projectPath.resolve("src/integration-test/resources/docker/wiremock/__files/soap/${opName.toLowerCase()}").toFile()
              if (wmFilesFolder.exists() && wmFilesFolder.isDirectory()) {
                println "Deleting unused folder: ${wmFilesFolder.absolutePath}"
                wmFilesFolder.deleteDir()
              }
              def wmMappingsFolder = projectPath.resolve("src/integration-test/resources/docker/wiremock/mappings/soap/${opName.toLowerCase()}").toFile()
              if (wmMappingsFolder.exists() && wmMappingsFolder.isDirectory()) {
                println "Deleting unused folder: ${wmMappingsFolder.absolutePath}"
                wmMappingsFolder.deleteDir()
              }
            } else if (techItem == "GRPC" && !operationsItem.contains(opCode)) {
              // GRPC WireMock: operation-only path (no format subdir — always proto).
              // techDetailsItem="OAUTH" never matches any format-loop item, so the format check above
              // never fires for GRPC; guard with !operationsItem instead. deleteDir is idempotent.
              def wmFilesFolder = projectPath.resolve("src/integration-test/resources/docker/wiremock/__files/grpc/${opName.toLowerCase()}").toFile()
              if (wmFilesFolder.exists() && wmFilesFolder.isDirectory()) {
                println "Deleting unused folder: ${wmFilesFolder.absolutePath}"
                wmFilesFolder.deleteDir()
              }
              def wmMappingsFolder = projectPath.resolve("src/integration-test/resources/docker/wiremock/mappings/grpc/${opName.toLowerCase()}").toFile()
              if (wmMappingsFolder.exists() && wmMappingsFolder.isDirectory()) {
                println "Deleting unused folder: ${wmMappingsFolder.absolutePath}"
                wmMappingsFolder.deleteDir()
              }
            }
          }
        }
      }


      // Check across all only OrderEvent Interfaces
      for (int j = 0; j < techDetailsList.size(); j++) {
        techItem  = techsList[j].trim()
        if (techItem.equals("WEBSOCKET") || techItem.equals("SSE") || techItem.equals("NETTY") || techItem.equals("AWSSQS"))
        {
            def techDetailsItem = techDetailsList[j].trim()
            def operationsItem = operationsList[j].trim()

            // If this interface uses both this format and this operation, mark it as found
            if (techDetailsItem.contains(format) && operationsItem.contains(opCode)) {
              foundOrderEventOperation = true
              break  // No need to check other interfaces once found
            }
          }
      }

        // Delete the folder if the operation under OrderEvents is not used with this format
        if (!foundOrderEventOperation) {
          def folderPath = "${path}/${formatLower}/orderevents/${opName.toLowerCase()}"
          def folderFile = projectPath.resolve(folderPath).toFile()
          if (folderFile.exists() && folderFile.isDirectory()) {
            println "Deleting unused folder: ${folderFile.absolutePath}"
            folderFile.deleteDir()
          }
        }


      // Special case handling for specific operations - moved outside the inner loop
      if (!foundOperation) {
        // Check special cases across all operations entries
        if ((opCode == 'SPT' && operations.contains('SPT') && format == 'PLAINTEXT') ||
                (opCode == 'SBD' && operations.contains('SBD') && format == 'BINARY') ||
                (opCode == 'SMD' && operations.contains('SMD') && format == 'MULTIFORMDATA')) {
          foundOperation = true
        }
      }

      // Delete the folder if the operation is not used with this format by any backend
      if (!foundOperation) {
        def folderPath = "${path}/${formatLower}/${opName.toLowerCase()}"
        def folderFile = projectPath.resolve(folderPath).toFile()
        if (folderFile.exists() && folderFile.isDirectory()) {
          println "Deleting unused folder: ${folderFile.absolutePath}"
          folderFile.deleteDir()
        }

      } else {
        def folderPath = "${path}/${formatLower}/${opName.toLowerCase()}"
        def folderFile = projectPath.resolve(folderPath).toFile()
        if (folderFile.exists()) {
          println "Keeping folder: ${folderFile.absolutePath}"
        }
      }
    }
  }

  println "Cleanup complete."
}



// Define a list of operations with their abbreviations
def operationsMapBackends = [
        'LSO': 'LISTPURCHASES',
        'CRO': 'CREATEPURCHASE',
        'CRB': 'CREATEPURCHASESBATCH',
        'GEO': 'GETPURCHASE',
        'REO': 'REPLACEPURCHASE',
        'UPO': 'UPDATEPURCHASE',
        'DEO': 'DELETEPURCHASE',
        'SPT': 'SENDPLAINTEXT',
        'SBD': 'SENDBINARYDATA',
        'SMD': 'SENDMULTIPARTFORMDATA'
]

cleanupUnusedFormatOperationFolders(true, interfacesTech, interfacesTechDetails, interfacesOperations, operationsMap, projectPath,  "src/integration-test/resources/data/inttest/api")
cleanupUnusedFormatOperationFolders(false, backendsTech, backendsTechDetails, backendsOperations, operationsMapBackends, projectPath ,"src/integration-test/resources/data/inttest/infra")




//finally delete all the empty folders:


/**
 * Recursively deletes all empty folders starting from a given directory
 * @param rootPath - The root directory to start searching from
 * @return Number of folders deleted
 */
def deleteEmptyFolders(String rootPath) {
  def root = new File(rootPath)

  if (!root.exists() || !root.isDirectory()) {
    println "Error: '${rootPath}' is not a valid directory"
    return 0
  }

  println "Scanning directory: ${root.absolutePath}"
  def deletedCount = deleteEmptyFoldersRecursive(root)
  println "\nTotal folders deleted: ${deletedCount}"

  return deletedCount
}

/**
 * Recursive helper function to delete empty folders
 * @param dir - Current directory to check
 * @return Number of folders deleted
 */
def deleteEmptyFoldersRecursive(File dir) {
  def deletedCount = 0

  // Get all subdirectories
  def subDirs = dir.listFiles()?.findAll { it.isDirectory() } ?: []

  // Recursively process subdirectories first (bottom-up approach)
  subDirs.each { subDir ->
    deletedCount += deleteEmptyFoldersRecursive(subDir)
  }

  // After processing subdirectories, check if current directory is empty
  def contents = dir.listFiles()

  if (contents == null || contents.length == 0) {
    println "Deleting empty folder: ${dir.absolutePath}"
    if (dir.delete()) {
      deletedCount++
    } else {
      println "Warning: Failed to delete ${dir.absolutePath}"
    }
  }

  return deletedCount
}


// ---------------------------------------------------------------------------
// Drop skills that rendered to a no-op for this interface/backend/framework mix.
// A skill opts in by collapsing its body to a line containing the exact phrase
// "so this skill is a no-op" for the mixes it does not apply to (currently only
// cb-add-migration, when there is no SQL/JPA backend). Shipping those makes a
// slash command the developer can invoke that does nothing, so remove them here -
// before the Cursor/OpenCode transforms below, so the no-ops do not propagate.
// (Skills deleted earlier by an explicit rule - e.g. cb-native-build, removed in
// the SPRINGBOOT branch above - never reach this pass.)
// ---------------------------------------------------------------------------
def skillsDirForPrune = projectPath.resolve(".claude/skills").toFile()
if (skillsDirForPrune.exists() && skillsDirForPrune.isDirectory()) {
  skillsDirForPrune.listFiles({ f -> f.isDirectory() } as FileFilter).each { skillDir ->
    def skillFile = new File(skillDir, "SKILL.md")
    if (!skillFile.exists()) { return }
    // Body = everything after the closing "---" of the frontmatter.
    def parts = skillFile.text.split("---\r?\n", 3)
    def body = (parts.length >= 3 ? parts[2] : skillFile.text)
    if (body =~ /(?i)so this skill is a no-op/) {
      skillDir.deleteDir()
      println "Removed no-op skill for this generation: ${skillDir.name}"
    }
  }
}


// ---------------------------------------------------------------------------
// Drop db-migration-patterns when this generation has no data store it applies
// to. Its body would render to headers with no content, and the root-doc rule
// list already omits it for these mixes - so shipping the file would contradict
// "a path not listed does not exist".
// Runs before the Cursor transform so no .mdc is derived from it.
// ---------------------------------------------------------------------------
def hasDataStoreForRules = ['SQL', 'JPA', 'CASSANDRA', 'MONGODB', 'AWSDYNAMODB', 'AWSS3'].any { t ->
  interfacesList.contains(t) || backendsList.contains(t)
}
if (!hasDataStoreForRules) {
  if (Files.deleteIfExists(projectPath.resolve(".claude/rules/db-migration-patterns.md"))) {
    println "Removed db-migration-patterns.md - no SQL/JPA/Cassandra/MongoDB/DynamoDB/S3 in this generation"
  }
}


// ---------------------------------------------------------------------------
// aiTools parsing. Declared here (rather than next to the filtering block below)
// because the Cursor/OpenCode transforms need to know which tools this
// generation actually ships in order to re-point cross-tool path references.
// ---------------------------------------------------------------------------
String aiToolsRaw = (properties.get("aiTools") ?: "all").toString().trim().toLowerCase()
def aiTools = aiToolsRaw.split(",").collect { it.trim() }.findAll { it }
def wantAll  = aiTools.contains("all")
def wantNone = aiTools.contains("none")
def wants = { String tool -> wantAll || aiTools.contains(tool) }

// ---------------------------------------------------------------------------
// The .mdc and .opencode bodies are derived verbatim from the .claude/ sources,
// so every ".claude/rules/X.md" / ".claude/skills/Y/SKILL.md" path they inherit
// has to be re-pointed at whatever this generation ships - .claude/ itself is
// deleted further down when Claude Code is not among the selected tools, which
// would otherwise leave the derived file citing a path that does not exist.
// Order: the reading tool's own copy, then any other tool's copy, then the repo
// README (which always ships and documents the same material in full).
// ---------------------------------------------------------------------------
def rulesRefFor = { String name, String preferred ->
  if (preferred == "cursor" && wants("cursor")) { return ".cursor/rules/${name}.mdc" }
  if (wants("claude")) { return ".claude/rules/${name}.md" }
  if (wants("cursor")) { return ".cursor/rules/${name}.mdc" }
  return "README.md"
}
def skillRefFor = { String name, String preferred ->
  if (preferred == "cursor" && wants("cursor")) { return ".cursor/commands/${name}.md" }
  if (preferred == "opencode" && wants("opencode")) { return ".opencode/command/${name}.md" }
  if (wants("claude")) { return ".claude/skills/${name}/SKILL.md" }
  if (wants("cursor")) { return ".cursor/commands/${name}.md" }
  if (wants("opencode")) { return ".opencode/command/${name}.md" }
  return "README.md"
}
// The MCP registration file is per-tool too: Claude Code reads the root `.mcp.json`, OpenCode
// `opencode.json` and Cursor `.cursor/mcp.json`, and the aiTools filter below deletes the files
// of the tools that are not selected. A Cursor copy inheriting the literal
// `.mcp.json` from a Claude source therefore cites a file that generation removed.
def mcpRefFor = { String preferred ->
  if (preferred == "cursor" && wants("cursor")) { return ".cursor/mcp.json" }
  if (preferred == "opencode" && wants("opencode")) { return "opencode.json" }
  if (wants("claude")) { return ".mcp.json" }
  if (wants("opencode")) { return "opencode.json" }
  if (wants("cursor")) { return ".cursor/mcp.json" }
  return ".mcp.json"
}
def retargetCrossToolRefs = { String body, String preferred ->
  def out = body.replaceAll(/\.claude\/rules\/([A-Za-z0-9_-]+)\.md/) { all, n -> rulesRefFor(n, preferred) }
  out = out.replaceAll(/\.claude\/skills\/([A-Za-z0-9_-]+)\/SKILL\.md/) { all, n -> skillRefFor(n, preferred) }
  // Matches the root file only: `.cursor/mcp.json` has a "/" before "mcp", not a ".", so a
  // rewritten reference is never rewritten again.
  out = out.replaceAll(/\.mcp\.json/) { all -> mcpRefFor(preferred) }
  return out
}


// ---------------------------------------------------------------------------
// Generate Cursor path-scoped rules (.cursor/rules/*.mdc) from the Claude
// path-scoped rules (.claude/rules/*.md). Both tools want the same body
// content, but the frontmatter formats differ:
//   Claude: ---\npaths: [ "glob", ... ]\n---
//   Cursor: ---\ndescription: ...\nglobs: "glob"\nalwaysApply: false\n---
// We transform at generation time so there's exactly one source of truth for
// the rule body. If you want to add tool-specific rules later, drop a hand-
// written .mdc into .cursor/rules/ and it will coexist with the generated ones.
// ---------------------------------------------------------------------------
def claudeRulesDir = projectPath.resolve(".claude/rules").toFile()
def cursorRulesDir = projectPath.resolve(".cursor/rules").toFile()
if (claudeRulesDir.exists() && claudeRulesDir.isDirectory()) {
  cursorRulesDir.mkdirs()
  claudeRulesDir.listFiles({ f -> f.isFile() && f.name.endsWith(".md") } as FileFilter).each { mdFile ->
    def content = mdFile.text
    // Split into [leading whitespace][frontmatter body][rest-of-file]. The first
    // "---\n" opens frontmatter, the second closes it; the rule body may contain
    // more "---" (section separators) but those stay intact in parts[2].
    def parts = content.split("---\r?\n", 3)
    if (parts.length < 3) {
      println "Skipping ${mdFile.name}: expected Claude-style frontmatter (--- ... ---) was not found"
      return
    }
    def frontmatterBody = parts[1]
    def ruleBody = retargetCrossToolRefs(parts[2], "cursor")

    // Pull `paths:` list entries ("  - "glob"")
    def globs = []
    frontmatterBody.eachLine { line ->
      def m = line =~ /^\s*-\s*"([^"]+)"\s*$/
      if (m.find()) {
        globs.add(m.group(1))
      }
    }
    def globsValue
    if (globs.size() == 0) {
      globsValue = '""'
    } else if (globs.size() == 1) {
      globsValue = globs[0]
    } else {
      globsValue = globs.join(',')
    }

    // Description = first H1 heading in the body, fallback to filename
    def description = mdFile.name.replaceAll(/\.md$/, '').replace('-', ' ')
    def hMatch = ruleBody =~ /(?m)^#\s+(.+)$/
    if (hMatch.find()) {
      description = hMatch.group(1).trim()
    }

    // Quote the description: rule titles contain colons ("Security: OAuth2 / JWT / Keycloak"),
    // and an unquoted YAML scalar containing ": " is a parse error — Cursor then fails to
    // read the whole frontmatter block and the rule loses its globs.
    def yamlQuote = { String v -> '"' + v.replace('\\', '\\\\').replace('"', '\\"') + '"' }

    def mdcContent = """---
description: ${yamlQuote(description)}
globs: ${globsValue}
alwaysApply: false
---
${ruleBody}"""

    def mdcFile = new File(cursorRulesDir, mdFile.name.replaceAll(/\.md$/, '.mdc'))
    mdcFile.text = mdcContent
    println "Generated Cursor rule from Claude rule: ${mdcFile.name}"
  }
}

// ---------------------------------------------------------------------------
// Generate flat slash commands from the Claude skills (.claude/skills/{name}/SKILL.md)
// for the tools whose arg-taking surface is a command file, not a skill:
//   OpenCode -> .opencode/command/*.md
//   Cursor   -> .cursor/commands/*.md
// Neither tool passes arguments to a model-invoked *skill*, so a verbatim
// SKILL.md copy would ship a `$ARGUMENTS` token that never resolves. Their
// *command* surfaces DO substitute `$ARGUMENTS`, and commands are also what the
// generated docs tell the developer to invoke, keeping these mutating workflows
// explicitly user-triggered. The body is compatible as-is; the only frontmatter
// change is dropping Claude's `argument-hint:` key, which neither tool reads.
// Output is flat: cb-run-tests.md, etc.
// ---------------------------------------------------------------------------
def claudeSkillsDir = projectPath.resolve(".claude/skills").toFile()

def generateFlatCommands = { File commandDir, String preferred, String label ->
  if (!(claudeSkillsDir.exists() && claudeSkillsDir.isDirectory())) { return }
  commandDir.mkdirs()
  claudeSkillsDir.listFiles({ f -> f.isDirectory() } as FileFilter).each { skillDir ->
    def skillFile = new File(skillDir, "SKILL.md")
    if (!skillFile.exists()) {
      println "Skipping ${skillDir.name}: no SKILL.md found"
      return
    }
    def content = skillFile.text
    // Split into [leading ws][frontmatter body][command body]
    def parts = content.split("---\r?\n", 3)
    if (parts.length < 3) {
      // No frontmatter — just copy the body verbatim under a minimal frontmatter
      def fallback = """---
description: ${skillDir.name}
---
${retargetCrossToolRefs(content, preferred)}"""
      new File(commandDir, "${skillDir.name}.md").text = fallback
      println "Generated ${label} command (no frontmatter): ${skillDir.name}.md"
      return
    }
    def fmBody = parts[1]
    def commandBody = retargetCrossToolRefs(parts[2], preferred)

    // Strip any `argument-hint:` lines (not read by OpenCode/Cursor commands); keep the rest
    def cleanedFm = new StringBuilder()
    fmBody.eachLine { line ->
      if (!(line ==~ /^\s*argument-hint:.*$/)) {
        cleanedFm.append(line).append('\n')
      }
    }

    def cmdContent = """---
${cleanedFm.toString().trim()}
---
${commandBody}"""

    def cmdFile = new File(commandDir, "${skillDir.name}.md")
    cmdFile.text = cmdContent
    println "Generated ${label} command from Claude skill: ${cmdFile.name}"
  }
}

// Both run unconditionally here (guarded only by the source skills existing); the
// aiTools filter below deletes .opencode / .cursor wholesale when the tool is not selected.
generateFlatCommands(projectPath.resolve(".opencode/command").toFile(), "opencode", "OpenCode")
generateFlatCommands(projectPath.resolve(".cursor/commands").toFile(), "cursor", "Cursor")

// Codex has skills, but does not fill in $ARGUMENTS, so it only gets the one that works without.
def connectSkill = claudeSkillsDir.toPath().resolve("cb-connect/SKILL.md")
if (Files.exists(connectSkill)) {
  def codexSkill = projectPath.resolve(".agents/skills/cb-connect/SKILL.md")
  Files.createDirectories(codexSkill.getParent())
  codexSkill.toFile().text = connectSkill.toFile().text
      .replaceAll(/(?m)^argument-hint:.*\r?\n/, "")
      .replace('CamelBee Connect: $ARGUMENTS', 'CamelBee Connect')
      .replace('With the argument `tutorial` or `review`,', 'When they asked for a tutorial or a review,')
}

// ---------------------------------------------------------------------------
// Filter AI-assistant files based on the `aiTools` property.
// Default "all" = keep everything. "none" = strip everything. Otherwise,
// accept a comma-separated subset of: claude, cursor, codex, opencode, copilot.
// This runs AFTER the Cursor/OpenCode transforms above, so filtering to e.g.
// "cursor" correctly yields a project that has .cursor/ (with generated rules)
// and no .claude/.
// ---------------------------------------------------------------------------
// aiTools / wants() are parsed above, before the Cursor and OpenCode transforms.

def deleteIfExists = { Path p ->
  def f = p.toFile()
  if (f.exists()) {
    if (f.isDirectory()) { f.deleteDir() } else { f.delete() }
  }
}

if (wantNone) {
  println "aiTools=none → removing all AI assistant files"
  deleteIfExists(projectPath.resolve(".claude"))
  deleteIfExists(projectPath.resolve(".cursor"))
  deleteIfExists(projectPath.resolve(".opencode"))
  deleteIfExists(projectPath.resolve("opencode.json"))
  deleteIfExists(projectPath.resolve(".codex"))
  deleteIfExists(projectPath.resolve(".agents"))
  deleteIfExists(projectPath.resolve(".camelbee"))
  deleteIfExists(projectPath.resolve(".github/copilot-instructions.md"))
  deleteIfExists(projectPath.resolve("CLAUDE.md"))
  deleteIfExists(projectPath.resolve("AGENTS.md"))
  deleteIfExists(projectPath.resolve(".mcp.json"))
} else if (!wantAll) {
  println "aiTools=${aiToolsRaw} → filtering AI assistant files"

  // Claude Code — CLAUDE.md + .claude/ + .mcp.json (Claude Code's MCP config)
  if (!wants("claude")) {
    deleteIfExists(projectPath.resolve(".claude"))
    deleteIfExists(projectPath.resolve("CLAUDE.md"))
    deleteIfExists(projectPath.resolve(".mcp.json"))
  }

  // Cursor — .cursor/ (rules + mcp.json)
  if (!wants("cursor")) {
    deleteIfExists(projectPath.resolve(".cursor"))
  }

  // OpenCode — .opencode/ commands + opencode.json (it does not read .mcp.json)
  if (!wants("opencode")) {
    deleteIfExists(projectPath.resolve(".opencode"))
    deleteIfExists(projectPath.resolve("opencode.json"))
  }

  // Codex — .codex/config.toml + .agents/skills
  if (!wants("codex")) {
    deleteIfExists(projectPath.resolve(".codex"))
    deleteIfExists(projectPath.resolve(".agents"))
  }

  // GitHub Copilot — .github/copilot-instructions.md
  if (!wants("copilot")) {
    deleteIfExists(projectPath.resolve(".github/copilot-instructions.md"))
  }

  // AGENTS.md is read by Codex, OpenCode, and Cursor, and .github/copilot-instructions.md
  // tells Copilot to read it too — keep if any of those is selected
  if (!wants("codex") && !wants("opencode") && !wants("cursor") && !wants("copilot")) {
    deleteIfExists(projectPath.resolve("AGENTS.md"))
  }
}

// ---------------------------------------------------------------------------
// Filter CI/CD pipeline files based on the `pipelines` property.
// Default "none" = strip everything. "all" = keep every provider. Otherwise,
// accept a comma-separated subset of: github, gitlab, jenkins, azure.
//
// Note the .github directory is shared with Copilot's instructions file, so only
// .github/workflows is removed here — never the whole directory. An empty
// .github is cleaned up by deleteEmptyFolders() at the end of this script.
// ---------------------------------------------------------------------------
String pipelinesRaw = (properties.get("pipelines") ?: "none").toString().trim().toLowerCase()
def pipelines = pipelinesRaw.split(",").collect { it.trim() }.findAll { it }
def wantAllPipelines  = pipelines.contains("all")
def wantNoPipelines   = pipelines.isEmpty() || pipelines.contains("none")
def wantsPipeline = { String provider -> wantAllPipelines || pipelines.contains(provider) }

def pipelineFiles = [
    github : ".github/workflows",
    gitlab : ".gitlab-ci.yml",
    jenkins: "Jenkinsfile",
    azure  : "azure-pipelines.yml"
]

if (wantNoPipelines) {
  println "pipelines=none → removing all CI/CD pipeline files"
  pipelineFiles.each { provider, relativePath ->
    deleteIfExists(projectPath.resolve(relativePath))
  }
} else if (wantAllPipelines) {
  println "pipelines=all → keeping CI/CD pipeline files for every provider"
} else {
  println "pipelines=${pipelinesRaw} → filtering CI/CD pipeline files"
  pipelineFiles.each { provider, relativePath ->
    if (!wantsPipeline(provider)) {
      deleteIfExists(projectPath.resolve(relativePath))
    }
  }
}


// ---------------------------------------------------------------------------
// Filter deployment manifests based on the `deployment` property.
// Default "none" = strip the k8s directory. "kubernetes" (or "all") keeps it.
// ---------------------------------------------------------------------------
String deploymentRaw = (properties.get("deployment") ?: "none").toString().trim().toLowerCase()
def deploymentTargets = deploymentRaw.split(",").collect { it.trim() }.findAll { it }
def wantAllDeployments = deploymentTargets.contains("all")
def wantNoDeployments  = deploymentTargets.isEmpty() || deploymentTargets.contains("none")

if (wantNoDeployments) {
  println "deployment=none → removing deployment manifests"
  deleteIfExists(projectPath.resolve("k8s"))
} else if (wantAllDeployments || deploymentTargets.contains("kubernetes")) {
  println "deployment=${deploymentRaw} → keeping the k8s manifests"
} else {
  println "deployment=${deploymentRaw} → unrecognised target, removing deployment manifests"
  deleteIfExists(projectPath.resolve("k8s"))
}


deleteEmptyFolders(projectPath.toString())



println ".............."
println "done!"

