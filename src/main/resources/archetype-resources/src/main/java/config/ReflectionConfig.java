#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.config;

import io.quarkus.runtime.annotations.RegisterForReflection;

/**
 * ReflectionConfig.
 */
@RegisterForReflection(classNames = {

#if( $interfaces.contains("GRPC") || $backends.contains("GRPC") ||  $interfacesDetails.contains("PROTO") || $interfacesDetails.contains("CSVP") ||  $backendsDetails.contains("PROTO"))
    // Google Type Date
    "com.google.type.Date",
    "com.google.type.Date$Builder",
    "com.google.type.DateOrBuilder",

    // Google Protobuf Common Types
    "com.google.protobuf.Timestamp",
    "com.google.protobuf.Timestamp$Builder",
    "com.google.protobuf.TimestampOrBuilder",

#if( $interfaces.contains("GRPC"))
    // Your gRPC generated classes
    "${package}.order.grpc.Order",
    "${package}.order.grpc.Order$Builder",
    "${package}.order.grpc.OrderOrBuilder",

    "${package}.order.grpc.CreateOrderRequest",
    "${package}.order.grpc.CreateOrderRequest$Builder",
    "${package}.order.grpc.CreateOrderRequestOrBuilder",

    "${package}.order.grpc.CreateOrderResponse",
    "${package}.order.grpc.CreateOrderResponse$Builder",
    "${package}.order.grpc.CreateOrderResponseOrBuilder",

    // OrderService gRPC service classes
    "${package}.order.grpc.OrderServiceGrpc",
    "${package}.order.grpc.OrderServiceGrpc$OrderServiceImplBase",
    "${package}.order.grpc.OrderServiceGrpc$OrderServiceStub",
    "${package}.order.grpc.OrderServiceGrpc$OrderServiceBlockingStub",
    "${package}.order.grpc.OrderServiceGrpc$OrderServiceFutureStub",
#end

    // Add other gRPC message types you have
    // "${package}.order.grpc.UpdateOrderRequest",
    // "${package}.order.grpc.UpdateOrderRequest$Builder",
    // "${package}.order.grpc.UpdateOrderRequestOrBuilder",

    // Protobuf base classes
    "com.google.protobuf.GeneratedMessageV3",
    "com.google.protobuf.GeneratedMessageV3$Builder",
    "com.google.protobuf.GeneratedMessageV3$FieldAccessorTable",
    "com.google.protobuf.GeneratedMessageV3$FieldAccessorTable$SingularMessageFieldAccessor",
    "com.google.protobuf.AbstractMessage",
    "com.google.protobuf.AbstractMessage$Builder"

#end
    
})
public class ReflectionConfig {
  // Native-image reflection hints for classes Quarkus cannot infer on its own.
  // The generated model.api.* / model.infra.* POJOs are compiled into this module, indexed
  // by Jandex and reachable from the routes, so Quarkus registers them automatically - they
  // do NOT belong here. Add a fully-qualified class name to the array above only when a
  // native build actually reports one missing: usually a type from a dependency jar (a
  // shared model jar, a generated backend client), occasionally a JAXB/SOAP class reached
  // only via JAXBContext. Dependency-jar classes also need quarkus.index-dependency.<name>
  // in application.yml - quarkus.native.reflection.include-patterns alone silently matches
  // nothing for them.
}