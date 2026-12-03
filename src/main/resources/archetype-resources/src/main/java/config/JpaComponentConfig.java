#parse("/__dbvendor_variables.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.config;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceUnit;
import org.apache.camel.component.jpa.JpaComponent;
import org.apache.camel.quarkus.component.jpa.QuarkusTransactionStrategy;

/**
 * JpaComponentConfig.
 */
@ApplicationScoped
public class JpaComponentConfig {

#if( $uniqueVendorsCount && $uniqueVendorsCount > 1  )
#if($defaultDatasourceVendor != "MARIADB" && ($interfaceJpaDetails.contains("MARIADB") || $backendJpaDetails.contains("MARIADB")))
  @Inject
  @PersistenceUnit(unitName = "mariadb")
  EntityManagerFactory emf;

  @Produces
  @Named("jpa-mariadb")
  JpaComponent configureJpaPostgres() {
    JpaComponent component = new JpaComponent();
    component.setEntityManagerFactory(emf);
    component.setTransactionStrategy(new QuarkusTransactionStrategy()); // required
    return component;
  }

#end
#if($defaultDatasourceVendor != "POSTGRESQL" && ($interfaceJpaDetails.contains("POSTGRESQL") || $backendJpaDetails.contains("POSTGRESQL")))
  @Inject
  @PersistenceUnit(unitName = "postgresql")
  EntityManagerFactory emf;

  @Produces
  @Named("jpa-postgresql")
  JpaComponent configureJpaPostgres() {
    JpaComponent component = new JpaComponent();
    component.setEntityManagerFactory(emf);
    component.setTransactionStrategy(new QuarkusTransactionStrategy()); // required
    return component;
  }


#end
#if($defaultDatasourceVendor != "ORACLE" && ($interfaceJpaDetails.contains("ORACLE") || $backendJpaDetails.contains("ORACLE")))
  @Inject
  @PersistenceUnit(unitName = "oracle")
  EntityManagerFactory emf;

  @Produces
  @Named("jpa-oracle")
  JpaComponent configureJpaPostgres() {
    JpaComponent component = new JpaComponent();
    component.setEntityManagerFactory(emf);
    component.setTransactionStrategy(new QuarkusTransactionStrategy()); // required
    return component;
  }


#end
#if($defaultDatasourceVendor != "MYSQL" && ($interfaceJpaDetails.contains("MYSQL") || $backendJpaDetails.contains("MYSQL")))
  @Inject
  @PersistenceUnit(unitName = "mysql")
  EntityManagerFactory emf;

  @Produces
  @Named("jpa-mysql")
  JpaComponent configureJpaPostgres() {
    JpaComponent component = new JpaComponent();
    component.setEntityManagerFactory(emf);
    component.setTransactionStrategy(new QuarkusTransactionStrategy()); // required
    return component;
  }


#end
#if($defaultDatasourceVendor != "MSSQL" && ($interfaceJpaDetails.contains("MSSQL") || $backendJpaDetails.contains("MSSQL")))
  @Inject
  @PersistenceUnit(unitName = "mssql")
  EntityManagerFactory emf;

  @Produces
  @Named("jpa-mssql")
  JpaComponent configureJpaPostgres() {
    JpaComponent component = new JpaComponent();
    component.setEntityManagerFactory(emf);
    component.setTransactionStrategy(new QuarkusTransactionStrategy()); // required
    return component;
  }


#end
#if($defaultDatasourceVendor != "DB2" && ($interfaceJpaDetails.contains("DB2") || $backendJpaDetails.contains("DB2")))
  @Inject
  @PersistenceUnit(unitName = "db2")
  EntityManagerFactory emf;

  @Produces
  @Named("jpa-db2")
  JpaComponent configureJpaPostgres() {
    JpaComponent component = new JpaComponent();
    component.setEntityManagerFactory(emf);
    component.setTransactionStrategy(new QuarkusTransactionStrategy()); // required
    return component;
  }

#end
#end

}