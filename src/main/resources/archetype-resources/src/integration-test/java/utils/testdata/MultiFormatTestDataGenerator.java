#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.utils.testdata;

import java.io.IOException;

public class MultiFormatTestDataGenerator {

  public static void main(String[] args) {

#if( $interfacesDetails.contains("AVRO") )
    new AvroOrderDataProducerApi().generateAllFiles();
#end
#if($backendsDetails.contains("AVRO"))
    new AvroPurchaseDataProducerInfra().generateAllFiles();
#end

#if( $interfaces.contains("REST") || $interfacesDetails.contains("JSON"))
    new JsonOrderDataProducerApi().generateAllFiles();
#end
#if( $backends.contains("REST") || $backendsDetails.contains("JSON"))
    new JsonPurchaseDataProducerInfra().generateAllFiles();
#end

#if( $interfaces.contains("MCP"))
      new McpOrderDataProducerApi().generateAllFiles();
#end

#if( $interfaces.contains("GRAPHQL"))
      new GraphqlOrderDataProducerApi().generateAllFiles();
#end

#if( $interfacesDetails.contains("PROTO"))
    new ProtoOrderDataProducerApi().generateAllFiles();
#end
#if( $backendsDetails.contains("PROTO"))
    new ProtoPurchaseDataProducerInfra().generateAllFiles();
#end

#if( $interfacesDetails.contains("XML"))
    new XmlOrderDataProducerApi().generateAllFiles();
#end
#if( $backendsDetails.contains("XML"))
    new XmlPurchaseDataProducerInfra().generateAllFiles();
#end

#if( $interfacesDetails.contains("SOAP"))
    new SoapOrderDataProducerApi().generateAllFiles();
#end
#if( $backendsDetails.contains("SOAP"))
    new SoapPurchaseDataProducerInfra().generateAllFiles();
#end

#if( $interfaces.contains("GRPC"))
    new GrpcOrderDataProducerApi().generateAllFiles();
#end
#if( $backends.contains("GRPC"))
    new GrpcPurchaseDataProducerInfra().generateAllFiles();
#end

#if( $interfacesDetails.contains("CSV"))
    try {
      new CsvDataProducer().processDirectories();
    } catch (IOException e) {
      e.printStackTrace();
    }
#end



    System.out.println("created and places all test data!");
  }

}
