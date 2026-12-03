#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.routes.producer.websocket;

#if( $interfaces.contains("REST"))
  import org.apache.camel.Exchange;
#end
  import org.apache.camel.builder.RouteBuilder;
#if( $interfaces.contains("JMS")  || $interfaces.contains("KAFKA"))
  import org.apache.camel.model.dataformat.JsonLibrary;
#end

#if( $framework.equals("SPRINGBOOT"))
  import org.springframework.stereotype.Component;
#elseif( $framework.equals("QUARKUS"))
  import jakarta.enterprise.context.ApplicationScoped;
  import org.apache.camel.component.jackson.JacksonDataFormat;
#end

import com.fasterxml.jackson.databind.ObjectMapper;

{package}.constants.Constants;
{package}.exception.GenericExceptionHandler;
#if( $interfaces.contains("SOAP"))
  {package}.mapper.CxfSoapInputExchangeMapper;
#end
#if( $interfaces.contains("JMS") || $interfaces.contains("KAFKA") || $interfaces.contains("S3") || $backends.contains("S3"))
  import ${package}.domain.model.Order;
#end
#if( $interfaces.contains("S3") || $backends.contains("S3"))
import org.apache.camel.dataformat.bindy.csv.BindyCsvDataFormat;
#end
#if( $backends.contains("SQL"))
  {package}.mapper.DbOrderExchangeMapper;
#end
#if( $backends.contains("SOAP"))
 {package}.mapper.NptmNumberPortingExchangeMapper;
#end
#if( $backends.contains("REST"))
  {package}.mapper.UbuyPsimOrderExchangeMapper;
  {package}.processor.UbuyHeaderProcessor;
#end


#if( $backends.contains("S3"))
import org.apache.camel.builder.AggregationStrategies;
import org.apache.camel.component.aws2.s3.AWS2S3Constants;
{package}.mapper.S3BucketOrderExchangeMapper;
#if( $framework.equals("SPRINGBOOT"))
import org.springframework.beans.factory.annotation.Value;
#elseif( $framework.equals("QUARKUS"))
import org.eclipse.microprofile.config.inject.ConfigProperty;
#end
#end
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Order Route.
 *
 * @author camelbee
 */
#if( $framework.equals("SPRINGBOOT"))
  @Component
#elseif( $framework.equals("QUARKUS"))
  @ApplicationScoped
#end
@RequiredArgsConstructor
@Slf4j
public class WebSocketProducerRoute extends RouteBuilder {

  final GenericExceptionHandler genericExceptionHandler;

  final ObjectMapper objectMapper;

#if( $backends.contains("REST"))
    final UbuyHeaderProcessor ubuyHeaderProcessor;
#end

#if( $backends.contains("S3"))
#if( $framework.equals("SPRINGBOOT"))
    @Value("${symbol_dollar}{${serviceName.toLowerCase()}-southbound-bucket-accumulate-time}")
#elseif( $framework.equals("QUARKUS"))
   @ConfigProperty(name = "${serviceName.toLowerCase()}-southbound-bucket-accumulate-time")
#end
  Long bucketAccumulateTime;
#end


  @Override
  public void configure() throws Exception {

    

    errorHandler(genericExceptionHandler.appErrorHandler());

#if($framework.equals("QUARKUS"))
    JacksonDataFormat dataFormat = new JacksonDataFormat();
    dataFormat.setObjectMapper(objectMapper);
#end
#if( $interfaces.contains("S3") || $backends.contains("S3"))
    final var bindy = new BindyCsvDataFormat(Order.class);
#end

#if( $backends.contains("SQL"))

    from("direct:invokeDb").routeId("invokeDbRoute")
        .bean(DbOrderExchangeMapper.BEAN, DbOrderExchangeMapper.TO_INFRA_ORDER)
        .toD("sql:classpath:sql/insert-order.sql")
        .id("orderInsertDbEndpoint")
        .toD(
            "sql:classpath:sql/select-orders.sql?outputType=SelectList"
                + "&outputClass=${package}.infra.model.Order")
        .id("orderSelectDbEndpoint")
        .bean(DbOrderExchangeMapper.BEAN, DbOrderExchangeMapper.TO_DOMAIN_RESPONSE);
#end

  }
}
