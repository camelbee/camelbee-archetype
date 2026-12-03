package ${package}.mapper.infra;

import ${package}.config.SharedMapperConfig;
import ${package}.model.domain.Error;
import org.mapstruct.CollectionMappingStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Mapper for converting Domain Order/OrderItem to Infra Soap Error/ErrorItem and vice versa.
 *
 * @author camelbee
 */
@Mapper(config = SharedMapperConfig.class, collectionMappingStrategy = CollectionMappingStrategy.ADDER_PREFERRED,
    nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS)
public interface SoapInfraErrorMapper {

  // Soap Error to Domain Order
  // Avro Error to Domain Order
  @Mapping(source = "code", target = "code")
  @Mapping(source = "message", target = "message")
  Error soapErrorToDomainOrder(${package}.model.infra.soap.Error error);

  // Domain Order to Soap Error
  // Avro Error to Domain Order
  @Mapping(source = "code", target = "code")
  @Mapping(source = "message", target = "message")
  ${package}.model.infra.soap.Error domainOrderToSoapError(Error order);

}
