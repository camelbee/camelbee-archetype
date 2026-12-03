#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.config;

import org.mapstruct.MapperConfig;

#if( $framework.equals("SPRINGBOOT"))
import org.mapstruct.InjectionStrategy;
#elseif( $framework.equals("QUARKUS"))
import org.mapstruct.NullValuePropertyMappingStrategy;
#end
/**
 * Shared mapStruct mapper configuration.
 */
#if( $framework.equals("SPRINGBOOT"))
@MapperConfig(componentModel = "spring", injectionStrategy = InjectionStrategy.CONSTRUCTOR)
#elseif( $framework.equals("QUARKUS"))
@MapperConfig(componentModel = "cdi", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
#end
public interface SharedMapperConfig {

}
