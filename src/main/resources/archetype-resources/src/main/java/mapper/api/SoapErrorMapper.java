package ${package}.mapper.api;

import ${package}.config.SharedMapperConfig;
import ${package}.model.domain.Error;
import org.mapstruct.CollectionMappingStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Mapper for converting Api Soap Error/ErrorItem To Domain Error/ErrorItem to and vice versa.
 *
 * @author camelbee
 */
@Mapper(config = SharedMapperConfig.class, collectionMappingStrategy = CollectionMappingStrategy.ADDER_PREFERRED,
    nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS)
public interface SoapErrorMapper {

  // CPD-OFF
  // Soap Error to Domain Error
  @Mapping(source = "code", target = "code")
  @Mapping(source = "message", target = "message")
  Error soapToDomainError(${package}.model.api.soap.Error order);

  // Domain Error to Soap Error
  @Mapping(source = "code", target = "code")
  @Mapping(source = "message", target = "message")
  ${package}.model.api.soap.Error domainToSoapError(Error order);

}
