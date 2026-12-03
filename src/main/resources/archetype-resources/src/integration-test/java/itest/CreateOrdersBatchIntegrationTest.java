#parse("/__dbvendor_variables.vm")
#parse("/__backend_details_operations.vm")
#parse("/__backend_details_operations_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
#set($backendsList = $backends.split(","))
#set($backendsDetailsList = $backendsDetails.split(","))
package ${package}.itest;


import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;

#if($backendJpaOperations.contains("CRO"))
import ${package}.model.infra.jpa.${backendJpaVendor.toLowerCase()}.Purchase;
#end
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import ${package}.utils.JsonSerDe;
import jakarta.inject.Inject;
import java.util.List;
import org.apache.camel.Exchange;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.builder.ExchangeBuilder;
import org.apache.camel.model.ModelCamelContext;
import org.apache.camel.model.RouteDefinition;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.http.HttpStatus;
#if( $backendRestOperations.contains("CRO") || $backendSoapOperations.contains("CRO") || $backendGrpcOperations.contains("CRO"))
import org.springframework.beans.factory.annotation.Value;
import static com.github.tomakehurst.wiremock.client.WireMock.binaryEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.equalToJson;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.equalToXml;
#end

import org.apache.camel.FluentProducerTemplate;
import org.apache.camel.builder.AdviceWith;
import org.apache.camel.EndpointInject;
import org.apache.camel.component.mock.MockEndpoint;

/**
 * Integration test for REST interface CreateOrder operation.
 */

public class CreateOrdersBatchIntegrationTest extends CreateOrderIntegrationTest {

  protected static final String CREATEORDERSBATCH_BASE_PATH_API = BASE_PATH_API + "%s/createordersbatch/";

  protected void setupCreateOrdersBatchSuccessScenario() throws Exception {

    resetAllMockedEndpoints();

    captureError.expectedMessageCount(0);

#if($backendRestOperations.contains("CRO"))
    captureCreateOrderRest.expectedMessageCount(3);
#end

#if($backendSoapOperations.contains("CRO"))
    captureCreateOrderSoap.expectedMessageCount(3);
#end

#if($backendGrpcOperations.contains("CRO"))
    captureCreateOrderGrpc.expectedMessageCount(3);
#end

#if($backendSqlOperations.contains("CRO"))
    captureCreateOrderSql.expectedMessageCount(3);

  clearSqlTables();

#end

#if($backendJpaOperations.contains("CRO"))
   captureCreateOrderJpa.expectedMessageCount(3);

  clearJpaTables();
#end

#if($backendAmqpOperations.contains("CRO"))
#set($backend = "AMQP")
#set($backendDetails = "")
#foreach($element in $backendsList)
#if($element == $backend)
#set($index = $foreach.index)
#set($backendDetails = $backendsDetailsList.get($index))
#break
#end
#end

    captureCreateOrderAmqp.expectedMessageCount(3);
    verifyCreateOrderAmqp.expectedMessageCount(3);

#end


#if($backendJmsOperations.contains("CRO"))
#set($backend = "JMS")
#set($backendDetails = "")
#foreach($element in $backendsList)
#if($element == $backend)
#set($index = $foreach.index)
#set($backendDetails = $backendsDetailsList.get($index))
#break
#end
#end

    captureCreateOrderJms.expectedMessageCount(3);
    verifyCreateOrderJms.expectedMessageCount(3);
#end

#if($backendKafkaOperations.contains("CRO"))
#set($backend = "KAFKA")
#set($backendDetails = "")
#foreach($element in $backendsList)
#if($element == $backend)
#set($index = $foreach.index)
#set($backendDetails = $backendsDetailsList.get($index))
#break
#end
#end

    captureCreateOrderKafka.expectedMessageCount(3);
    verifyCreateOrderKafka.expectedMessageCount(3);
#end

        
#if($backendFileOperations.contains("CRO"))
#set($backend = "FILE")
#set($backendDetails = "")
#foreach($element in $backendsList)
#if($element == $backend)
#set($index = $foreach.index)
#set($backendDetails = $backendsDetailsList.get($index))
#break
#end
#end

    captureCreateOrderFile.expectedMessageCount(3);
    verifyCreateOrderFile.expectedMessageCount(3);

#end

#if($backendCassandraOperations.contains("CRO"))
    captureCreateOrderCassandra.expectedMessageCount(3);

    clearCassandraTables();
#end

#if($backendMongoDbOperations.contains("CRO"))
    captureCreateOrderMongoDb.expectedMessageCount(3);

    clearMongoDbTables();
#end

#if($backendAwsDynamoDbOperations.contains("CRO"))
    captureCreateOrderAwsDynamoDb.expectedMessageCount(3);

    clearAwsDynamodbTables();
#end

#if($backendMqttOperations.contains("CRO"))
    captureCreateOrderMqtt.expectedMessageCount(3);
    verifyCreateOrderMqtt.expectedMessageCount(3);
#end

#if($backendRabbitMqOperations.contains("CRO"))
    captureCreateOrderRabbitMq.expectedMessageCount(3);
    verifyCreateOrderRabbitMq.expectedMessageCount(3);
#end

#if($backendAwsSqsOperations.contains("CRO"))
    captureCreateOrderAwsSqs.expectedMessageCount(3);
    verifyCreateOrderAwsSqs.expectedMessageCount(3);
#end

#if($backendAwsSnsOperations.contains("CRO"))
    captureCreateOrderAwsSns.expectedMessageCount(3);
#end

#if($backendAwsS3Operations.contains("CRO"))
    captureCreateOrderAwsS3.expectedMessageCount(3);
    verifyCreateOrderAwsS3.expectedMessageCount(3);
#end

#if($backendMockOperations.contains("CRO"))
      captureCreateOrderMock.expectedMessageCount(3);
#end

#if($backendLangChain4jAgentOperations.contains("CRO"))
    captureCreateOrderLangChain4jAgent.expectedMessageCount(3);
#end

#if($backendLangChain4jEmbeddingOperations.contains("CRO"))
    captureCreateOrderLangChain4jEmbedding.expectedMessageCount(3);

    clearLangChain4jEmbeddingStore();
#end

#if($backendCacheOperations.contains("CRO"))
    captureCreateOrderCache.expectedMessageCount(3);

    clearCacheTables();
#end

}


  protected void validateCreateOrdersBatchSuccessScenario() throws Exception {

    captureError.assertIsSatisfied();

#if($backendRestOperations.contains("CRO"))
#set($backend = "REST")
#set($backendDetails = "")
#foreach($element in $backendsList)
#if($element == $backend)
#set($index = $foreach.index)
#set($backendDetails = $backendsDetailsList.get($index))
#break
#end
#end
    captureCreateOrderRest.assertIsSatisfied();

    wireMock.verify(3, postRequestedFor(urlEqualTo(purchaseRestApiUri)));
#end


#if($backendSoapOperations.contains("CRO"))
      captureCreateOrderSoap.assertIsSatisfied();
      wireMock.verify(3,postRequestedFor(urlEqualTo(purchaseSoapApiUri)));
#end


#if($backendGrpcOperations.contains("CRO"))
    captureCreateOrderGrpc.assertIsSatisfied();
    wireMock.verify(3,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/CreatePurchase")));
#end


#if($backendSqlOperations.contains("CRO"))

      captureCreateOrderSql.assertIsSatisfied();
    assertThat(querySqlPurchases()).hasSize(3);
    assertThat(querySqlPurchaseItems()).hasSize(30);
#end

#if($backendJpaOperations.contains("CRO"))

      captureCreateOrderJpa.assertIsSatisfied();
    var jpaResult = queryJpaPurchases();
    assertThat(jpaResult).hasSize(3);
    assertThat(((List<Purchase>) jpaResult).get(0).getItems()).hasSize(10);
#end

#if($backendAmqpOperations.contains("CRO"))
      captureCreateOrderAmqp.assertIsSatisfied();
      verifyCreateOrderAmqp.assertIsSatisfied();
#end

#if($backendJmsOperations.contains("CRO"))
      captureCreateOrderJms.assertIsSatisfied();
      verifyCreateOrderJms.assertIsSatisfied();
#end

#if($backendKafkaOperations.contains("CRO"))
    captureCreateOrderKafka.assertIsSatisfied();
    verifyCreateOrderKafka.assertIsSatisfied();
#end


#if($backendFileOperations.contains("CRO"))
    captureCreateOrderFile.assertIsSatisfied();
    verifyCreateOrderFile.assertIsSatisfied();
#end

#if($backendCassandraOperations.contains("CRO"))
    captureCreateOrderCassandra.assertIsSatisfied();

    assertThat(countCassandraTable("camelbee_purchases_table")).isEqualTo(3);
    assertThat(countCassandraTable("camelbee_purchaseitems_table")).isEqualTo(30);
#end

#if($backendMongoDbOperations.contains("CRO"))
    captureCreateOrderMongoDb.assertIsSatisfied();

    String mongoDbPurchasesColValidate = "camelbee_purchases";
    assertThat(countMongodbCollection(mongoDbPurchasesColValidate)).isEqualTo(3);
    assertThat(countMongodbItems(mongoDbPurchasesColValidate)).isEqualTo(30);
#end

#if($backendAwsDynamoDbOperations.contains("CRO"))
    captureCreateOrderAwsDynamoDb.assertIsSatisfied();

    String dynamoDbPurchasesTableValidate = "camelbee_purchases";
    assertThat(countDynamoDbTable(dynamoDbPurchasesTableValidate)).isEqualTo(3);
    assertThat(countAllDynamoDbEmbeddedItems(dynamoDbPurchasesTableValidate)).isEqualTo(30);
#end

#if($backendMqttOperations.contains("CRO"))
    captureCreateOrderMqtt.assertIsSatisfied();
    verifyCreateOrderMqtt.assertIsSatisfied();
#end

#if($backendRabbitMqOperations.contains("CRO"))
    captureCreateOrderRabbitMq.assertIsSatisfied();
    verifyCreateOrderRabbitMq.assertIsSatisfied();
#end

#if($backendAwsSqsOperations.contains("CRO"))
    captureCreateOrderAwsSqs.assertIsSatisfied();
    verifyCreateOrderAwsSqs.assertIsSatisfied();
#end

#if($backendAwsSnsOperations.contains("CRO"))
    captureCreateOrderAwsSns.assertIsSatisfied();
#end

#if($backendAwsS3Operations.contains("CRO"))
    captureCreateOrderAwsS3.assertIsSatisfied();
    verifyCreateOrderAwsS3.assertIsSatisfied();
#end

#if($backendMockOperations.contains("CRO"))
      captureCreateOrderMock.assertIsSatisfied();
#end

#if($backendLangChain4jAgentOperations.contains("CRO"))
    captureCreateOrderLangChain4jAgent.assertIsSatisfied();
#end
#if($backendLangChain4jEmbeddingOperations.contains("CRO"))
    captureCreateOrderLangChain4jEmbedding.assertIsSatisfied();
#end
#if($backendCacheOperations.contains("CRO"))
    captureCreateOrderCache.assertIsSatisfied();
    // Verify write-through: each batch order should be readable straight from the cache.
    for (org.apache.camel.Exchange cachedExchange : captureCreateOrderCache.getReceivedExchanges()) {
      ${package}.model.domain.Order cachedOrder =
          (${package}.model.domain.Order) cachedExchange.getIn().getBody();
      String cachedJson = getCachedPurchaseJson(cachedOrder.getId());
      assertThat(cachedJson).as("Cache should contain the purchase after CRB write-through").isNotNull();
      assertThat(cachedJson).contains(cachedOrder.getId());
    }
#end
}


protected void setupCreateOrdersBatchBadRequestFromTheInterfaceScenario(int interfaceRetryCount, boolean globalErrorHandlerUsed) throws Exception {

  resetAllMockedEndpoints();

  captureError.expectedMessageCount(globalErrorHandlerUsed ? interfaceRetryCount : 0);

#if($backendRestOperations.contains("CRO"))
    captureCreateOrderRest.expectedMessageCount(0);
#end

#if($backendSoapOperations.contains("CRO"))
    captureCreateOrderSoap.expectedMessageCount(0);
#end

#if($backendGrpcOperations.contains("CRO"))
    captureCreateOrderGrpc.expectedMessageCount(0);
#end

#if($backendSqlOperations.contains("CRO"))
    captureCreateOrderSql.expectedMessageCount(0);

    clearSqlTables();
#end

#if($backendJpaOperations.contains("CRO"))
    captureCreateOrderJpa.expectedMessageCount(0);

    clearJpaTables();
#end

#if($backendAmqpOperations.contains("CRO"))
#set($backend = "AMQP")
#set($backendDetails = "")
#foreach($element in $backendsList)
#if($element == $backend)
#set($index = $foreach.index)
#set($backendDetails = $backendsDetailsList.get($index))
#break
#end
#end
    captureCreateOrderAmqp.expectedMessageCount(0);
    verifyCreateOrderAmqp.expectedMessageCount(0);
#end




#if($backendJmsOperations.contains("CRO"))
#set($backend = "JMS")
#set($backendDetails = "")
#foreach($element in $backendsList)
#if($element == $backend)
#set($index = $foreach.index)
#set($backendDetails = $backendsDetailsList.get($index))
#break
#end
#end
  captureCreateOrderJms.expectedMessageCount(0);
  verifyCreateOrderJms.expectedMessageCount(0);
#end

    
#if($backendKafkaOperations.contains("CRO"))
#set($backend = "KAFKA")
#set($backendDetails = "")
#foreach($element in $backendsList)
#if($element == $backend)
#set($index = $foreach.index)
#set($backendDetails = $backendsDetailsList.get($index))
#break
#end
#end
  captureCreateOrderKafka.expectedMessageCount(0);
  verifyCreateOrderKafka.expectedMessageCount(0);
#end


#if($backendFileOperations.contains("CRO"))
#set($backend = "FILE")
#set($backendDetails = "")
#foreach($element in $backendsList)
#if($element == $backend)
#set($index = $foreach.index)
#set($backendDetails = $backendsDetailsList.get($index))
#break
#end
#end
  captureCreateOrderFile.expectedMessageCount(0);
  verifyCreateOrderFile.expectedMessageCount(0);
#end

#if($backendCassandraOperations.contains("CRO"))
    captureCreateOrderCassandra.expectedMessageCount(0);

    clearCassandraTables();
#end

#if($backendMongoDbOperations.contains("CRO"))
    captureCreateOrderMongoDb.expectedMessageCount(0);

    clearMongoDbTables();
#end

#if($backendAwsDynamoDbOperations.contains("CRO"))
    captureCreateOrderAwsDynamoDb.expectedMessageCount(0);

    clearAwsDynamodbTables();
#end

#if($backendMqttOperations.contains("CRO"))
    captureCreateOrderMqtt.expectedMessageCount(0);
    verifyCreateOrderMqtt.expectedMessageCount(0);
#end

#if($backendRabbitMqOperations.contains("CRO"))
    captureCreateOrderRabbitMq.expectedMessageCount(0);
    verifyCreateOrderRabbitMq.expectedMessageCount(0);
#end

#if($backendAwsSqsOperations.contains("CRO"))
    captureCreateOrderAwsSqs.expectedMessageCount(0);
    verifyCreateOrderAwsSqs.expectedMessageCount(0);
#end

#if($backendAwsSnsOperations.contains("CRO"))
    captureCreateOrderAwsSns.expectedMessageCount(0);
#end

#if($backendAwsS3Operations.contains("CRO"))
    captureCreateOrderAwsS3.expectedMessageCount(0);
    verifyCreateOrderAwsS3.expectedMessageCount(0);
#end

#if($backendMockOperations.contains("CRO"))
    captureCreateOrderMock.expectedMessageCount(0);
#end

#if($backendLangChain4jAgentOperations.contains("CRO"))
    captureCreateOrderLangChain4jAgent.expectedMessageCount(0);
#end
#if($backendLangChain4jEmbeddingOperations.contains("CRO"))
    captureCreateOrderLangChain4jEmbedding.expectedMessageCount(0);
#end
#if($backendCacheOperations.contains("CRO"))
    captureCreateOrderCache.expectedMessageCount(0);
#end
}

  protected void validateCreateOrdersBatchBadRequestFromTheInterfaceScenario() throws Exception {

  /*
    check if the captureError satisfied
    you can even go further to check the error captured via captureError.getReceivedExhanges(0).getError to check the type of error
   */
  captureError.assertIsSatisfied();

#if($backendRestOperations.contains("CRO"))
  captureCreateOrderRest.assertIsSatisfied();
  wireMock.verify(0, postRequestedFor(urlEqualTo(purchaseRestApiUri)));
#end


#if($backendSoapOperations.contains("CRO"))
    captureCreateOrderSoap.assertIsSatisfied();
    wireMock.verify(0, postRequestedFor(urlEqualTo(purchaseSoapApiUri)));
#end

#if($backendGrpcOperations.contains("CRO"))
    captureCreateOrderGrpc.assertIsSatisfied();
    wireMock.verify(0,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/CreatePurchase")));
#end

#if($backendSqlOperations.contains("CRO"))

    captureCreateOrderSql.assertIsSatisfied();
    assertThat(querySqlPurchases()).hasSize(0);
    assertThat(querySqlPurchaseItems()).hasSize(0);

#end

#if($backendJpaOperations.contains("CRO"))

    captureCreateOrderJpa.assertIsSatisfied();
    assertThat(queryJpaPurchases()).hasSize(0);

#end

#if($backendAmqpOperations.contains("CRO"))
    captureCreateOrderAmqp.assertIsSatisfied();
    verifyCreateOrderAmqp.assertIsSatisfied();
#end

#if($backendJmsOperations.contains("CRO"))
    captureCreateOrderJms.assertIsSatisfied();
    verifyCreateOrderJms.assertIsSatisfied();
#end

#if($backendKafkaOperations.contains("CRO"))
    captureCreateOrderKafka.assertIsSatisfied();
    verifyCreateOrderKafka.assertIsSatisfied();
#end

#if($backendFileOperations.contains("CRO"))
    captureCreateOrderFile.assertIsSatisfied();
    verifyCreateOrderFile.assertIsSatisfied();
#end

#if($backendCassandraOperations.contains("CRO"))
    captureCreateOrderCassandra.assertIsSatisfied();

    assertThat(countCassandraTable("camelbee_purchases_table")).isEqualTo(0);
    assertThat(countCassandraTable("camelbee_purchaseitems_table")).isEqualTo(0);
#end

#if($backendMongoDbOperations.contains("CRO"))
    captureCreateOrderMongoDb.assertIsSatisfied();

    assertThat(countMongodbCollection("camelbee_purchases")).isEqualTo(0);
#end

#if($backendAwsDynamoDbOperations.contains("CRO"))
    captureCreateOrderAwsDynamoDb.assertIsSatisfied();

    assertThat(countDynamoDbTable("camelbee_purchases")).isEqualTo(0);
#end

#if($backendMqttOperations.contains("CRO"))
    captureCreateOrderMqtt.assertIsSatisfied();
    verifyCreateOrderMqtt.assertIsSatisfied();
#end

#if($backendRabbitMqOperations.contains("CRO"))
    captureCreateOrderRabbitMq.assertIsSatisfied();
    verifyCreateOrderRabbitMq.assertIsSatisfied();
#end

#if($backendAwsSqsOperations.contains("CRO"))
    captureCreateOrderAwsSqs.assertIsSatisfied();
    verifyCreateOrderAwsSqs.assertIsSatisfied();
#end

#if($backendAwsSnsOperations.contains("CRO"))
    captureCreateOrderAwsSns.assertIsSatisfied();
#end

#if($backendAwsS3Operations.contains("CRO"))
    captureCreateOrderAwsS3.assertIsSatisfied();
    verifyCreateOrderAwsS3.assertIsSatisfied();
#end

#if($backendMockOperations.contains("CRO"))
    captureCreateOrderMock.assertIsSatisfied();
#end

#if($backendLangChain4jAgentOperations.contains("CRO"))
    captureCreateOrderLangChain4jAgent.assertIsSatisfied();
#end
#if($backendLangChain4jEmbeddingOperations.contains("CRO"))
    captureCreateOrderLangChain4jEmbedding.assertIsSatisfied();
#end
#if($backendCacheOperations.contains("CRO"))
    captureCreateOrderCache.assertIsSatisfied();
#end
}

#if($backendRestOperations.contains("CRO"))
  protected void setupCreateOrdersBatchErrorFromTheRestBackendScenario(int interfaceRetryCount, boolean globalErrorHandlerUsed) throws Exception {

    resetAllMockedEndpoints();

    captureError.expectedMessageCount(globalErrorHandlerUsed ? interfaceRetryCount : 0);

#if($backendRestOperations.contains("CRO"))
    captureCreateOrderRest.expectedMessageCount(0);
#end

#if($backendSoapOperations.contains("CRO"))
    captureCreateOrderSoap.expectedMessageCount(0);
#end

#if($backendGrpcOperations.contains("CRO"))
    captureCreateOrderGrpc.expectedMessageCount(0);
#end

#if($backendSqlOperations.contains("CRO"))
    captureCreateOrderSql.expectedMessageCount(0);

    clearSqlTables();
#end

#if($backendJpaOperations.contains("CRO"))
    captureCreateOrderJpa.expectedMessageCount(0);

    clearJpaTables();
#end


#if($backendAmqpOperations.contains("CRO"))
#set($backend = "AMQP")
#set($backendDetails = "")
#foreach($element in $backendsList)
#if($element == $backend)
#set($index = $foreach.index)
#set($backendDetails = $backendsDetailsList.get($index))
#break
#end
#end
    captureCreateOrderAmqp.expectedMessageCount(0);
    verifyCreateOrderAmqp.expectedMessageCount(0);
#end




#if($backendJmsOperations.contains("CRO"))
#set($backend = "JMS")
#set($backendDetails = "")
#foreach($element in $backendsList)
#if($element == $backend)
#set($index = $foreach.index)
#set($backendDetails = $backendsDetailsList.get($index))
#break
#end
#end
    captureCreateOrderJms.expectedMessageCount(0);
    verifyCreateOrderJms.expectedMessageCount(0);
#end
        
        
#if($backendKafkaOperations.contains("CRO"))
#set($backend = "KAFKA")
#set($backendDetails = "")
#foreach($element in $backendsList)
#if($element == $backend)
#set($index = $foreach.index)
#set($backendDetails = $backendsDetailsList.get($index))
#break
#end
#end
    captureCreateOrderKafka.expectedMessageCount(0);
    verifyCreateOrderKafka.expectedMessageCount(0);
#end




#if($backendFileOperations.contains("CRO"))
#set($backend = "FILE")
#set($backendDetails = "")
#foreach($element in $backendsList)
#if($element == $backend)
#set($index = $foreach.index)
#set($backendDetails = $backendsDetailsList.get($index))
#break
#end
#end
    captureCreateOrderFile.expectedMessageCount(0);
    verifyCreateOrderFile.expectedMessageCount(0);
#end

#if($backendCassandraOperations.contains("CRO"))
    captureCreateOrderCassandra.expectedMessageCount(0);

    clearCassandraTables();
#end

#if($backendMongoDbOperations.contains("CRO"))
    captureCreateOrderMongoDb.expectedMessageCount(0);

    clearMongoDbTables();
#end

#if($backendAwsDynamoDbOperations.contains("CRO"))
    captureCreateOrderAwsDynamoDb.expectedMessageCount(0);

    clearAwsDynamodbTables();
#end

#if($backendMqttOperations.contains("CRO"))
    captureCreateOrderMqtt.expectedMessageCount(0);
    verifyCreateOrderMqtt.expectedMessageCount(0);
#end

#if($backendRabbitMqOperations.contains("CRO"))
    captureCreateOrderRabbitMq.expectedMessageCount(0);
    verifyCreateOrderRabbitMq.expectedMessageCount(0);
#end

#if($backendAwsSqsOperations.contains("CRO"))
    captureCreateOrderAwsSqs.expectedMessageCount(0);
    verifyCreateOrderAwsSqs.expectedMessageCount(0);
#end

#if($backendAwsSnsOperations.contains("CRO"))
    captureCreateOrderAwsSns.expectedMessageCount(0);
#end

#if($backendAwsS3Operations.contains("CRO"))
    captureCreateOrderAwsS3.expectedMessageCount(0);
    verifyCreateOrderAwsS3.expectedMessageCount(0);
#end

#if($backendMockOperations.contains("CRO"))
      captureCreateOrderMock.expectedMessageCount(0);
#end

#if($backendLangChain4jAgentOperations.contains("CRO"))
    captureCreateOrderLangChain4jAgent.expectedMessageCount(0);
#end
#if($backendLangChain4jEmbeddingOperations.contains("CRO"))
    captureCreateOrderLangChain4jEmbedding.expectedMessageCount(0);
#end
#if($backendCacheOperations.contains("CRO"))
    captureCreateOrderCache.expectedMessageCount(0);
#end
  }


  protected void validateCreateOrdersBatchErrorFromTheRestBackendScenario(int interfaceRetryCount) throws Exception {
   /*
    check if the captureError is satisfied.
    you can even go further to check the error captured via captureError.getReceivedExhanges(0).getError to check the type of error.
   */
    captureError.assertIsSatisfied();

#if($backendRestOperations.contains("CRO"))
#set($backend = "REST")
#set($backendDetails = "")
#foreach($element in $backendsList)
#if($element == $backend)
#set($index = $foreach.index)
#set($backendDetails = $backendsDetailsList.get($index))
#break
#end
#end
    captureCreateOrderRest.assertIsSatisfied();
    wireMock.verify(interfaceRetryCount, postRequestedFor(urlEqualTo(purchaseRestApiUri)));
#end

#if($backendSoapOperations.contains("CRO"))
    captureCreateOrderSoap.assertIsSatisfied();
    wireMock.verify(0, postRequestedFor(urlEqualTo(purchaseSoapApiUri)));
#end

#if($backendGrpcOperations.contains("CRO"))
    captureCreateOrderGrpc.assertIsSatisfied();
    wireMock.verify(0,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/CreatePurchase")));
#end

#if($backendSqlOperations.contains("CRO"))

      captureCreateOrderSql.assertIsSatisfied();
    assertThat(querySqlPurchases()).hasSize(0);
    assertThat(querySqlPurchaseItems()).hasSize(0);
#end

#if($backendJpaOperations.contains("CRO"))

      captureCreateOrderJpa.assertIsSatisfied();
    assertThat(queryJpaPurchases()).hasSize(0);

#end

#if($backendAmqpOperations.contains("CRO"))
    captureCreateOrderAmqp.assertIsSatisfied();
    verifyCreateOrderAmqp.assertIsSatisfied();
#end

#if($backendJmsOperations.contains("CRO"))
    captureCreateOrderJms.assertIsSatisfied();
    verifyCreateOrderJms.assertIsSatisfied();
#end

#if($backendKafkaOperations.contains("CRO"))
    captureCreateOrderKafka.assertIsSatisfied();
    verifyCreateOrderKafka.assertIsSatisfied();
#end

#if($backendFileOperations.contains("CRO"))
    captureCreateOrderFile.assertIsSatisfied();
    verifyCreateOrderFile.assertIsSatisfied();
#end

#if($backendCassandraOperations.contains("CRO"))
    captureCreateOrderCassandra.assertIsSatisfied();

    assertThat(countCassandraTable("camelbee_purchases_table")).isEqualTo(0);
    assertThat(countCassandraTable("camelbee_purchaseitems_table")).isEqualTo(0);
#end

#if($backendMongoDbOperations.contains("CRO"))
    captureCreateOrderMongoDb.assertIsSatisfied();

    assertThat(countMongodbCollection("camelbee_purchases")).isEqualTo(0);
#end

#if($backendAwsDynamoDbOperations.contains("CRO"))
    captureCreateOrderAwsDynamoDb.assertIsSatisfied();

    assertThat(countDynamoDbTable("camelbee_purchases")).isEqualTo(0);
#end

#if($backendMqttOperations.contains("CRO"))
    captureCreateOrderMqtt.assertIsSatisfied();
    verifyCreateOrderMqtt.assertIsSatisfied();
#end

#if($backendRabbitMqOperations.contains("CRO"))
    captureCreateOrderRabbitMq.assertIsSatisfied();
    verifyCreateOrderRabbitMq.assertIsSatisfied();
#end

#if($backendAwsSqsOperations.contains("CRO"))
    captureCreateOrderAwsSqs.assertIsSatisfied();
    verifyCreateOrderAwsSqs.assertIsSatisfied();
#end

#if($backendAwsSnsOperations.contains("CRO"))
    captureCreateOrderAwsSns.assertIsSatisfied();
#end

#if($backendAwsS3Operations.contains("CRO"))
    captureCreateOrderAwsS3.assertIsSatisfied();
    verifyCreateOrderAwsS3.assertIsSatisfied();
#end

#if($backendMockOperations.contains("CRO"))
    captureCreateOrderMock.assertIsSatisfied();
#end

#if($backendLangChain4jAgentOperations.contains("CRO"))
    captureCreateOrderLangChain4jAgent.assertIsSatisfied();
#end
#if($backendLangChain4jEmbeddingOperations.contains("CRO"))
    captureCreateOrderLangChain4jEmbedding.assertIsSatisfied();
#end
#if($backendCacheOperations.contains("CRO"))
    captureCreateOrderCache.assertIsSatisfied();
#end
  }
#end

#if($backendSoapOperations.contains("CRO"))
  protected void setupCreateOrdersBatchSoapFaultFromTheSoapBackendScenario(int interfaceRetryCount, boolean globalErrorHandlerUsed) throws Exception {

  resetAllMockedEndpoints();

  captureError.expectedMessageCount(globalErrorHandlerUsed ? interfaceRetryCount : 0);

#if($backendRestOperations.contains("CRO"))
  captureCreateOrderRest.expectedMessageCount(interfaceRetryCount);
#end

#if($backendSoapOperations.contains("CRO"))
  captureCreateOrderSoap.expectedMessageCount(0);
#end

#if($backendGrpcOperations.contains("CRO"))
      captureCreateOrderGrpc.expectedMessageCount(0);
#end

#if($backendSqlOperations.contains("CRO"))

    clearSqlTables();
#end

#if($backendJpaOperations.contains("CRO"))

    clearJpaTables();
#end


#if($backendAmqpOperations.contains("CRO"))
#set($backend = "AMQP")
#set($backendDetails = "")
#foreach($element in $backendsList)
#if($element == $backend)
#set($index = $foreach.index)
#set($backendDetails = $backendsDetailsList.get($index))
#break
#end
#end
    captureCreateOrderAmqp.expectedMessageCount(0);
    verifyCreateOrderAmqp.expectedMessageCount(0);
#end


#if($backendJmsOperations.contains("CRO"))
#set($backend = "JMS")
#set($backendDetails = "")
#foreach($element in $backendsList)
#if($element == $backend)
#set($index = $foreach.index)
#set($backendDetails = $backendsDetailsList.get($index))
#break
#end
#end
  captureCreateOrderJms.expectedMessageCount(0);
  verifyCreateOrderJms.expectedMessageCount(0);
#end


#if($backendKafkaOperations.contains("CRO"))
#set($backend = "KAFKA")
#set($backendDetails = "")
#foreach($element in $backendsList)
#if($element == $backend)
#set($index = $foreach.index)
#set($backendDetails = $backendsDetailsList.get($index))
#break
#end
#end
    captureCreateOrderKafka.expectedMessageCount(0);
    verifyCreateOrderKafka.expectedMessageCount(0);
#end


#if($backendFileOperations.contains("CRO"))
#set($backend = "FILE")
#set($backendDetails = "")
#foreach($element in $backendsList)
#if($element == $backend)
#set($index = $foreach.index)
#set($backendDetails = $backendsDetailsList.get($index))
#break
#end
#end
  captureCreateOrderFile.expectedMessageCount(0);
  verifyCreateOrderFile.expectedMessageCount(0);
#end

#if($backendCassandraOperations.contains("CRO"))
    captureCreateOrderCassandra.expectedMessageCount(0);

    clearCassandraTables();
#end

#if($backendMongoDbOperations.contains("CRO"))
    captureCreateOrderMongoDb.expectedMessageCount(0);

    clearMongoDbTables();
#end

#if($backendAwsDynamoDbOperations.contains("CRO"))
    captureCreateOrderAwsDynamoDb.expectedMessageCount(0);

    clearAwsDynamodbTables();
#end

#if($backendMqttOperations.contains("CRO"))
    captureCreateOrderMqtt.expectedMessageCount(0);
    verifyCreateOrderMqtt.expectedMessageCount(0);
#end

#if($backendRabbitMqOperations.contains("CRO"))
    captureCreateOrderRabbitMq.expectedMessageCount(0);
    verifyCreateOrderRabbitMq.expectedMessageCount(0);
#end

#if($backendAwsSqsOperations.contains("CRO"))
    captureCreateOrderAwsSqs.expectedMessageCount(0);
    verifyCreateOrderAwsSqs.expectedMessageCount(0);
#end

#if($backendAwsSnsOperations.contains("CRO"))
    captureCreateOrderAwsSns.expectedMessageCount(0);
#end

#if($backendAwsS3Operations.contains("CRO"))
    captureCreateOrderAwsS3.expectedMessageCount(0);
    verifyCreateOrderAwsS3.expectedMessageCount(0);
#end

#if($backendMockOperations.contains("CRO"))
    captureCreateOrderMock.expectedMessageCount(0);
#end

#if($backendLangChain4jAgentOperations.contains("CRO"))
    captureCreateOrderLangChain4jAgent.expectedMessageCount(0);
#end
#if($backendLangChain4jEmbeddingOperations.contains("CRO"))
    captureCreateOrderLangChain4jEmbedding.expectedMessageCount(0);
#end
#if($backendCacheOperations.contains("CRO"))
    captureCreateOrderCache.expectedMessageCount(0);
#end
}

protected void validateCreateOrdersBatchSoapFaultFromTheSoapBackendScenario(int interfaceRetryCount) throws Exception {

    /*
    check if the captureError satisfied
    you can even go further to check the error captured via captureError.getReceivedExhanges(0).getError to check the type of error
   */
  captureError.assertIsSatisfied();

#if($backendRestOperations.contains("CRO"))
#set($backend = "REST")
#set($backendDetails = "")
#foreach($element in $backendsList)
#if($element == $backend)
#set($index = $foreach.index)
#set($backendDetails = $backendsDetailsList.get($index))
#break
#end
#end

    captureCreateOrderRest.assertIsSatisfied();
    wireMock.verify(interfaceRetryCount, postRequestedFor(urlEqualTo(purchaseRestApiUri)));
#end

#if($backendSoapOperations.contains("CRO"))
    captureCreateOrderSoap.assertIsSatisfied();
    wireMock.verify(interfaceRetryCount, postRequestedFor(urlEqualTo(purchaseSoapApiUri)));
#end

#if($backendGrpcOperations.contains("CRO"))
    captureCreateOrderGrpc.assertIsSatisfied();
    wireMock.verify(0,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/CreatePurchase")));
#end

#if($backendSqlOperations.contains("CRO"))

    captureCreateOrderSql.assertIsSatisfied();
    assertThat(querySqlPurchases()).hasSize(0);
    assertThat(querySqlPurchaseItems()).hasSize(0);
#end

#if($backendJpaOperations.contains("CRO"))
    captureCreateOrderJpa.assertIsSatisfied();
    assertThat(queryJpaPurchases()).hasSize(0);

#end

#if($backendAmqpOperations.contains("CRO"))
    captureCreateOrderAmqp.assertIsSatisfied();
    verifyCreateOrderAmqp.assertIsSatisfied();
#end

#if($backendJmsOperations.contains("CRO"))
    captureCreateOrderJms.assertIsSatisfied();
    verifyCreateOrderJms.assertIsSatisfied();
#end

#if($backendKafkaOperations.contains("CRO"))
    captureCreateOrderKafka.assertIsSatisfied();
    verifyCreateOrderKafka.assertIsSatisfied();
#end

#if($backendFileOperations.contains("CRO"))
    captureCreateOrderFile.assertIsSatisfied();
    verifyCreateOrderFile.assertIsSatisfied();
#end

#if($backendCassandraOperations.contains("CRO"))
    captureCreateOrderCassandra.assertIsSatisfied();

    assertThat(countCassandraTable("camelbee_purchases_table")).isEqualTo(0);
    assertThat(countCassandraTable("camelbee_purchaseitems_table")).isEqualTo(0);
#end

#if($backendMongoDbOperations.contains("CRO"))
    captureCreateOrderMongoDb.assertIsSatisfied();

    assertThat(countMongodbCollection("camelbee_purchases")).isEqualTo(0);
#end

#if($backendAwsDynamoDbOperations.contains("CRO"))
    captureCreateOrderAwsDynamoDb.assertIsSatisfied();

    assertThat(countDynamoDbTable("camelbee_purchases")).isEqualTo(0);
#end

#if($backendMqttOperations.contains("CRO"))
    captureCreateOrderMqtt.assertIsSatisfied();
    verifyCreateOrderMqtt.assertIsSatisfied();
#end

#if($backendRabbitMqOperations.contains("CRO"))
    captureCreateOrderRabbitMq.assertIsSatisfied();
    verifyCreateOrderRabbitMq.assertIsSatisfied();
#end

#if($backendAwsSqsOperations.contains("CRO"))
    captureCreateOrderAwsSqs.assertIsSatisfied();
    verifyCreateOrderAwsSqs.assertIsSatisfied();
#end

#if($backendAwsSnsOperations.contains("CRO"))
    captureCreateOrderAwsSns.assertIsSatisfied();
#end

#if($backendAwsS3Operations.contains("CRO"))
    captureCreateOrderAwsS3.assertIsSatisfied();
    verifyCreateOrderAwsS3.assertIsSatisfied();
#end

#if($backendMockOperations.contains("CRO"))
    captureCreateOrderMock.assertIsSatisfied();
#end

#if($backendLangChain4jAgentOperations.contains("CRO"))
    captureCreateOrderLangChain4jAgent.assertIsSatisfied();
#end
#if($backendLangChain4jEmbeddingOperations.contains("CRO"))
    captureCreateOrderLangChain4jEmbedding.assertIsSatisfied();
#end
#if($backendCacheOperations.contains("CRO"))
    captureCreateOrderCache.assertIsSatisfied();
#end
}
#end


#if($backendGrpcOperations.contains("CRO"))
protected void setupCreateOrdersBatchErrorFromTheGrpcBackendScenario(int interfaceRetryCount, boolean globalErrorHandlerUsed) throws Exception {

    resetAllMockedEndpoints();

    captureError.expectedMessageCount(globalErrorHandlerUsed ? interfaceRetryCount : 0);

#if($backendRestOperations.contains("CRO"))
      captureCreateOrderRest.expectedMessageCount(interfaceRetryCount);
#end

#if($backendSoapOperations.contains("CRO"))
      captureCreateOrderSoap.expectedMessageCount(interfaceRetryCount);
#end

#if($backendGrpcOperations.contains("CRO"))
      captureCreateOrderGrpc.expectedMessageCount(0);
#end

#if($backendSqlOperations.contains("CRO"))

    clearSqlTables();
#end

#if($backendJpaOperations.contains("CRO"))

    clearJpaTables();
#end


#if($backendAmqpOperations.contains("CRO"))
#set($backend = "AMQP")
#set($backendDetails = "")
#foreach($element in $backendsList)
#if($element == $backend)
#set($index = $foreach.index)
#set($backendDetails = $backendsDetailsList.get($index))
#break
#end
#end
    captureCreateOrderAmqp.expectedMessageCount(0);
    verifyCreateOrderAmqp.expectedMessageCount(0);
#end


#if($backendJmsOperations.contains("CRO"))
#set($backend = "JMS")
#set($backendDetails = "")
#foreach($element in $backendsList)
#if($element == $backend)
#set($index = $foreach.index)
#set($backendDetails = $backendsDetailsList.get($index))
#break
#end
#end
    captureCreateOrderJms.expectedMessageCount(0);
    verifyCreateOrderJms.expectedMessageCount(0);
#end


#if($backendKafkaOperations.contains("CRO"))
#set($backend = "KAFKA")
#set($backendDetails = "")
#foreach($element in $backendsList)
#if($element == $backend)
#set($index = $foreach.index)
#set($backendDetails = $backendsDetailsList.get($index))
#break
#end
#end
    captureCreateOrderKafka.expectedMessageCount(0);
    verifyCreateOrderKafka.expectedMessageCount(0);
#end


#if($backendFileOperations.contains("CRO"))
#set($backend = "FILE")
#set($backendDetails = "")
#foreach($element in $backendsList)
#if($element == $backend)
#set($index = $foreach.index)
#set($backendDetails = $backendsDetailsList.get($index))
#break
#end
#end
    captureCreateOrderFile.expectedMessageCount(0);
    verifyCreateOrderFile.expectedMessageCount(0);
#end

#if($backendCassandraOperations.contains("CRO"))
    captureCreateOrderCassandra.expectedMessageCount(0);

    clearCassandraTables();
#end

#if($backendMongoDbOperations.contains("CRO"))
    captureCreateOrderMongoDb.expectedMessageCount(0);

    clearMongoDbTables();
#end

#if($backendAwsDynamoDbOperations.contains("CRO"))
    captureCreateOrderAwsDynamoDb.expectedMessageCount(0);

    clearAwsDynamodbTables();
#end

#if($backendMqttOperations.contains("CRO"))
    captureCreateOrderMqtt.expectedMessageCount(0);
    verifyCreateOrderMqtt.expectedMessageCount(0);
#end

#if($backendRabbitMqOperations.contains("CRO"))
    captureCreateOrderRabbitMq.expectedMessageCount(0);
    verifyCreateOrderRabbitMq.expectedMessageCount(0);
#end

#if($backendAwsSqsOperations.contains("CRO"))
    captureCreateOrderAwsSqs.expectedMessageCount(0);
    verifyCreateOrderAwsSqs.expectedMessageCount(0);
#end

#if($backendAwsSnsOperations.contains("CRO"))
    captureCreateOrderAwsSns.expectedMessageCount(0);
#end

#if($backendAwsS3Operations.contains("CRO"))
    captureCreateOrderAwsS3.expectedMessageCount(0);
    verifyCreateOrderAwsS3.expectedMessageCount(0);
#end

#if($backendMockOperations.contains("CRO"))
    captureCreateOrderMock.expectedMessageCount(0);
#end

#if($backendLangChain4jAgentOperations.contains("CRO"))
    captureCreateOrderLangChain4jAgent.expectedMessageCount(0);
#end
#if($backendLangChain4jEmbeddingOperations.contains("CRO"))
    captureCreateOrderLangChain4jEmbedding.expectedMessageCount(0);
#end
#if($backendCacheOperations.contains("CRO"))
    captureCreateOrderCache.expectedMessageCount(0);
#end
  }

protected void validateCreateOrdersBatchErrorFromTheGrpcBackendScenario(int interfaceRetryCount) throws Exception {

    /*
    check if the captureError satisfied
    you can even go further to check the error captured via captureError.getReceivedExhanges(0).getError to check the type of error
   */
    captureError.assertIsSatisfied();

#if($backendRestOperations.contains("CRO"))
#set($backend = "REST")
#set($backendDetails = "")
#foreach($element in $backendsList)
#if($element == $backend)
#set($index = $foreach.index)
#set($backendDetails = $backendsDetailsList.get($index))
#break
#end
#end

    captureCreateOrderRest.assertIsSatisfied();
    wireMock.verify(interfaceRetryCount, postRequestedFor(urlEqualTo(purchaseRestApiUri)));
#end

#if($backendSoapOperations.contains("CRO"))
      captureCreateOrderSoap.assertIsSatisfied();
    wireMock.verify(interfaceRetryCount, postRequestedFor(urlEqualTo(purchaseSoapApiUri)));
#end

#if($backendGrpcOperations.contains("CRO"))
      captureCreateOrderGrpc.assertIsSatisfied();
    wireMock.verify(interfaceRetryCount,
        postRequestedFor(urlEqualTo("/${package}.purchase.grpc.PurchaseService/CreatePurchase")));
#end

#if($backendSqlOperations.contains("CRO"))

      captureCreateOrderSql.assertIsSatisfied();
    assertThat(querySqlPurchases()).hasSize(0);
    assertThat(querySqlPurchaseItems()).hasSize(0);
#end

#if($backendJpaOperations.contains("CRO"))
      captureCreateOrderJpa.assertIsSatisfied();
    assertThat(queryJpaPurchases()).hasSize(0);

#end

#if($backendAmqpOperations.contains("CRO"))
    captureCreateOrderAmqp.assertIsSatisfied();
    verifyCreateOrderAmqp.assertIsSatisfied();
#end

#if($backendJmsOperations.contains("CRO"))
    captureCreateOrderJms.assertIsSatisfied();
    verifyCreateOrderJms.assertIsSatisfied();
#end

#if($backendKafkaOperations.contains("CRO"))
    captureCreateOrderKafka.assertIsSatisfied();
    verifyCreateOrderKafka.assertIsSatisfied();
#end

#if($backendFileOperations.contains("CRO"))
    captureCreateOrderFile.assertIsSatisfied();
    verifyCreateOrderFile.assertIsSatisfied();
#end

#if($backendCassandraOperations.contains("CRO"))
    captureCreateOrderCassandra.assertIsSatisfied();

    assertThat(countCassandraTable("camelbee_purchases_table")).isEqualTo(0);
    assertThat(countCassandraTable("camelbee_purchaseitems_table")).isEqualTo(0);
#end

#if($backendMongoDbOperations.contains("CRO"))
    captureCreateOrderMongoDb.assertIsSatisfied();

    assertThat(countMongodbCollection("camelbee_purchases")).isEqualTo(0);
#end

#if($backendAwsDynamoDbOperations.contains("CRO"))
    captureCreateOrderAwsDynamoDb.assertIsSatisfied();

    assertThat(countDynamoDbTable("camelbee_purchases")).isEqualTo(0);
#end

#if($backendMqttOperations.contains("CRO"))
    captureCreateOrderMqtt.assertIsSatisfied();
    verifyCreateOrderMqtt.assertIsSatisfied();
#end

#if($backendRabbitMqOperations.contains("CRO"))
    captureCreateOrderRabbitMq.assertIsSatisfied();
    verifyCreateOrderRabbitMq.assertIsSatisfied();
#end

#if($backendAwsSqsOperations.contains("CRO"))
    captureCreateOrderAwsSqs.assertIsSatisfied();
    verifyCreateOrderAwsSqs.assertIsSatisfied();
#end

#if($backendAwsSnsOperations.contains("CRO"))
    captureCreateOrderAwsSns.assertIsSatisfied();
#end

#if($backendAwsS3Operations.contains("CRO"))
    captureCreateOrderAwsS3.assertIsSatisfied();
    verifyCreateOrderAwsS3.assertIsSatisfied();
#end

#if($backendMockOperations.contains("CRO"))
    captureCreateOrderMock.assertIsSatisfied();
#end

#if($backendLangChain4jAgentOperations.contains("CRO"))
    captureCreateOrderLangChain4jAgent.assertIsSatisfied();
#end
#if($backendLangChain4jEmbeddingOperations.contains("CRO"))
    captureCreateOrderLangChain4jEmbedding.assertIsSatisfied();
#end
#if($backendCacheOperations.contains("CRO"))
    captureCreateOrderCache.assertIsSatisfied();
#end
  }
#end


}

