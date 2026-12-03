#parse("/__dbvendor_variables.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.config;

import io.quarkus.arc.properties.IfBuildProperty;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceUnit;
import org.mockito.Mockito;

@ApplicationScoped
@IfBuildProperty(name = "test.mock.entitymanager", stringValue = "true")
public class TestEntityManagerFactoryProducer {

#if( $uniqueVendorsCount && $uniqueVendorsCount > 1  )
#if($defaultDatasourceVendor != "MARIADB" && ($interfaceJpaDetails.contains("MARIADB") || $backendJpaDetails.contains("MARIADB")))

  @Produces
  @PersistenceUnit(unitName = "mariadb")
  public EntityManagerFactory produceEntityManagerFactory() {
    return Mockito.mock(EntityManagerFactory.class);
  }

#end
#if($defaultDatasourceVendor != "POSTGRESQL" && ($interfaceJpaDetails.contains("POSTGRESQL") || $backendJpaDetails.contains("POSTGRESQL")))

  @Produces
  @PersistenceUnit(unitName = "postgresql")
  public EntityManagerFactory produceEntityManagerFactory() {
    return Mockito.mock(EntityManagerFactory.class);
  }

#end
#if($defaultDatasourceVendor != "ORACLE" && ($interfaceJpaDetails.contains("ORACLE") || $backendJpaDetails.contains("ORACLE")))

  @Produces
  @PersistenceUnit(unitName = "oracle")
  public EntityManagerFactory produceEntityManagerFactory() {
    return Mockito.mock(EntityManagerFactory.class);
  }

#end
#if($defaultDatasourceVendor != "MYSQL" && ($interfaceJpaDetails.contains("MYSQL") || $backendJpaDetails.contains("MYSQL")))

  @Produces
  @PersistenceUnit(unitName = "mysql")
  public EntityManagerFactory produceEntityManagerFactory() {
    return Mockito.mock(EntityManagerFactory.class);
  }

#end
#if($defaultDatasourceVendor != "MSSQL" && ($interfaceJpaDetails.contains("MSSQL") || $backendJpaDetails.contains("MSSQL")))

  @Produces
  @PersistenceUnit(unitName = "mssql")
  public EntityManagerFactory produceEntityManagerFactory() {
    return Mockito.mock(EntityManagerFactory.class);
  }

#end
#if($defaultDatasourceVendor != "DB2" && ($interfaceJpaDetails.contains("DB2") || $backendJpaDetails.contains("DB2")))

  @Produces
  @PersistenceUnit(unitName = "db2")
  public EntityManagerFactory produceEntityManagerFactory() {
    return Mockito.mock(EntityManagerFactory.class);
  }
#end
#end

}