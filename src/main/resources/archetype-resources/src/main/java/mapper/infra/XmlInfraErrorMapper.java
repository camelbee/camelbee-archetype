package ${package}.mapper.infra;

import ${package}.config.SharedMapperConfig;
import ${package}.model.domain.Error;
import org.mapstruct.CollectionMappingStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Mapper for converting Domain Error/ErrorItem to Infra Xml Error/ErrorItem and vice versa.
 *
 * @author camelbee
 */
@Mapper(config = SharedMapperConfig.class, collectionMappingStrategy = CollectionMappingStrategy.ADDER_PREFERRED,
    nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS)
public interface XmlInfraErrorMapper {

  // Xml Error to Domain Error
  // Avro Error to Domain Error
  @Mapping(source = "code", target = "code")
  @Mapping(source = "message", target = "message")
  Error xmlErrorToDomainError(${package}.model.infra.xml.Error error);

  // Domain Error to Xml Error
  // Avro Error to Domain Error
  @Mapping(source = "code", target = "code")
  @Mapping(source = "message", target = "message")
  ${package}.model.infra.xml.Error domainErrorToXmlError(Error order);

}
