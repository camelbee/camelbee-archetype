#parse("/__dbvendor_variables.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.config;

import jakarta.persistence.EntityManagerFactory;
import java.util.Properties;
import javax.sql.DataSource;
import org.apache.camel.CamelContext;
import org.apache.camel.component.jpa.JpaComponent;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;
import org.springframework.context.annotation.Primary;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;

/**
 * JpaComponentConfig.
 */
@Configuration
public class PersistenceUnitConfig {

#if($interfaceJpaDetails.contains("MARIADB") || $backendJpaDetails.contains("MARIADB"))
  // MariaDb
  @Value("${symbol_dollar}{spring.jpa.mariadb.hibernate.ddl-auto}")
  private String mariadbDdlAuto;

  @Value("${symbol_dollar}{spring.jpa.mariadb.database-platform}")
  private String mariadbDatabasePlatform;

  @Value("${symbol_dollar}{spring.jpa.mariadb.packages}")
  private String mariadbPackagesToScan;

  /**
   * MariaDb LocalContainerEntityManagerFactoryBean.
   */
  @Bean(name = "mariadbEntityManagerFactory")
  @DependsOn("mariadbDataSource")
  public LocalContainerEntityManagerFactoryBean mariadbEntityManagerFactory(@Qualifier("mariadbDataSource") DataSource mariadbDataSource) {

    LocalContainerEntityManagerFactoryBean em = new LocalContainerEntityManagerFactoryBean();
    em.setDataSource(mariadbDataSource);
    em.setPackagesToScan(mariadbPackagesToScan.split(","));  // Change this to your entity package
    em.setPersistenceUnitName("mariadb");

    HibernateJpaVendorAdapter vendorAdapter = new HibernateJpaVendorAdapter();
    vendorAdapter.setGenerateDdl(false);  // Since you're using ddl-auto: none
    vendorAdapter.setDatabasePlatform(mariadbDatabasePlatform);
    em.setJpaVendorAdapter(vendorAdapter);

    Properties properties = new Properties();
    properties.setProperty("hibernate.hbm2ddl.auto", mariadbDdlAuto);
    properties.setProperty("hibernate.dialect", mariadbDatabasePlatform);
    em.setJpaProperties(properties);

    return em;
  }


  /**
   * MariaDb JpaTransactionManager.
   */
  @Bean(name = "mariadbTransactionManager")
  @DependsOn("mariadbEntityManagerFactory")
  public JpaTransactionManager mariadbTransactionManager(@Qualifier("mariadbEntityManagerFactory") EntityManagerFactory mariadbEntityManagerFactory) {
    return new JpaTransactionManager(mariadbEntityManagerFactory);
  }

#end

#if($interfaceJpaDetails.contains("POSTGRESQL") || $backendJpaDetails.contains("POSTGRESQL"))
  // PostgreSql
  @Value("${symbol_dollar}{spring.jpa.postgresql.hibernate.ddl-auto}")
  private String postgresqlDdlAuto;

  @Value("${symbol_dollar}{spring.jpa.postgresql.database-platform}")
  private String postgresqlDatabasePlatform;

  @Value("${symbol_dollar}{spring.jpa.postgresql.packages}")
  private String postgresqlPackagesToScan;

  /**
   * PostgreSql LocalContainerEntityManagerFactoryBean.
   */
  @Bean(name = "postgresqlEntityManagerFactory")
  @DependsOn("postgresqlDataSource")
  public LocalContainerEntityManagerFactoryBean postgresqlEntityManagerFactory(@Qualifier("postgresqlDataSource") DataSource postgresqlDataSource) {

    LocalContainerEntityManagerFactoryBean em = new LocalContainerEntityManagerFactoryBean();
    em.setDataSource(postgresqlDataSource);
    em.setPackagesToScan(postgresqlPackagesToScan.split(","));  // Change this to your entity package
    em.setPersistenceUnitName("postgresqlPU");

    HibernateJpaVendorAdapter vendorAdapter = new HibernateJpaVendorAdapter();
    vendorAdapter.setGenerateDdl(false);  // Since you're using ddl-auto: none
    vendorAdapter.setDatabasePlatform(postgresqlDatabasePlatform);
    em.setJpaVendorAdapter(vendorAdapter);

    Properties properties = new Properties();
    properties.setProperty("hibernate.hbm2ddl.auto", postgresqlDdlAuto);
    properties.setProperty("hibernate.dialect", postgresqlDatabasePlatform);
    em.setJpaProperties(properties);

    return em;
  }


  /**
   * PostgreSql JpaTransactionManager.
   */
  @Bean(name = "postgresqlTransactionManager")
  @DependsOn("postgresqlEntityManagerFactory")
  public JpaTransactionManager postgresqlTransactionManager(@Qualifier("postgresqlEntityManagerFactory") EntityManagerFactory postgresqlEntityManagerFactory) {
    return new JpaTransactionManager(postgresqlEntityManagerFactory);
  }

#end

#if($interfaceJpaDetails.contains("ORACLE") || $backendJpaDetails.contains("ORACLE"))
  // Oracle
  @Value("${symbol_dollar}{spring.jpa.oracle.hibernate.ddl-auto}")
  private String oracleDdlAuto;

  @Value("${symbol_dollar}{spring.jpa.oracle.database-platform}")
  private String oracleDatabasePlatform;

  @Value("${symbol_dollar}{spring.jpa.oracle.packages}")
  private String oraclePackagesToScan;

  /**
   * Oracle LocalContainerEntityManagerFactoryBean.
   */
  @Bean(name = "oracleEntityManagerFactory")
  @DependsOn("oracleDataSource")
  public LocalContainerEntityManagerFactoryBean oracleEntityManagerFactory(@Qualifier("oracleDataSource") DataSource oracleDataSource) {

    LocalContainerEntityManagerFactoryBean em = new LocalContainerEntityManagerFactoryBean();
    em.setDataSource(oracleDataSource);
    em.setPackagesToScan(oraclePackagesToScan.split(","));  // Change this to your entity package
    em.setPersistenceUnitName("oraclePU");

    HibernateJpaVendorAdapter vendorAdapter = new HibernateJpaVendorAdapter();
    vendorAdapter.setGenerateDdl(false);  // Since you're using ddl-auto: none
    vendorAdapter.setDatabasePlatform(oracleDatabasePlatform);
    em.setJpaVendorAdapter(vendorAdapter);

    Properties properties = new Properties();
    properties.setProperty("hibernate.hbm2ddl.auto", oracleDdlAuto);
    properties.setProperty("hibernate.dialect", oracleDatabasePlatform);
    em.setJpaProperties(properties);

    return em;
  }


  /**
   * Oracle JpaTransactionManager.
   */
  @Bean(name = "oracleTransactionManager")
  @DependsOn("oracleEntityManagerFactory")
  public JpaTransactionManager oracleTransactionManager(@Qualifier("oracleEntityManagerFactory") EntityManagerFactory oracleEntityManagerFactory) {
    return new JpaTransactionManager(oracleEntityManagerFactory);
  }

#end

#if($interfaceJpaDetails.contains("MYSQL") || $backendJpaDetails.contains("MYSQL"))
  // MySql
  @Value("${symbol_dollar}{spring.jpa.mysql.hibernate.ddl-auto}")
  private String mysqlDdlAuto;

  @Value("${symbol_dollar}{spring.jpa.mysql.database-platform}")
  private String mysqlDatabasePlatform;

  @Value("${symbol_dollar}{spring.jpa.mysql.packages}")
  private String mysqlPackagesToScan;

  /**
   * MySql LocalContainerEntityManagerFactoryBean.
   */
  @Bean(name = "mysqlEntityManagerFactory")
  @DependsOn("mysqlDataSource")
  public LocalContainerEntityManagerFactoryBean mysqlEntityManagerFactory(@Qualifier("mysqlDataSource") DataSource mysqlDataSource) {

    LocalContainerEntityManagerFactoryBean em = new LocalContainerEntityManagerFactoryBean();
    em.setDataSource(mysqlDataSource);
    em.setPackagesToScan(mysqlPackagesToScan.split(","));  // Change this to your entity package
    em.setPersistenceUnitName("mysqlPU");

    HibernateJpaVendorAdapter vendorAdapter = new HibernateJpaVendorAdapter();
    vendorAdapter.setGenerateDdl(false);  // Since you're using ddl-auto: none
    vendorAdapter.setDatabasePlatform(mysqlDatabasePlatform);
    em.setJpaVendorAdapter(vendorAdapter);

    Properties properties = new Properties();
    properties.setProperty("hibernate.hbm2ddl.auto", mysqlDdlAuto);
    properties.setProperty("hibernate.dialect", mysqlDatabasePlatform);
    em.setJpaProperties(properties);

    return em;
  }


  /**
   * MySql JpaTransactionManager.
   */
  @Bean(name = "mysqlTransactionManager")
  @DependsOn("mysqlEntityManagerFactory")
  public JpaTransactionManager mysqlTransactionManager(@Qualifier("mysqlEntityManagerFactory") EntityManagerFactory mysqlEntityManagerFactory) {
    return new JpaTransactionManager(mysqlEntityManagerFactory);
  }

#end

#if($interfaceJpaDetails.contains("MSSQL") || $backendJpaDetails.contains("MSSQL"))
  // MsSql
  @Value("${symbol_dollar}{spring.jpa.mssql.hibernate.ddl-auto}")
  private String mssqlDdlAuto;

  @Value("${symbol_dollar}{spring.jpa.mssql.database-platform}")
  private String mssqlDatabasePlatform;

  @Value("${symbol_dollar}{spring.jpa.mssql.packages}")
  private String mssqlPackagesToScan;

  /**
   * MsSql LocalContainerEntityManagerFactoryBean.
   */
  @Bean(name = "mssqlEntityManagerFactory")
  @DependsOn("mssqlDataSource")
  public LocalContainerEntityManagerFactoryBean mssqlEntityManagerFactory(@Qualifier("mssqlDataSource") DataSource mssqlDataSource) {

    LocalContainerEntityManagerFactoryBean em = new LocalContainerEntityManagerFactoryBean();
    em.setDataSource(mssqlDataSource);
    em.setPackagesToScan(mssqlPackagesToScan.split(","));  // Change this to your entity package
    em.setPersistenceUnitName("mssqlPU");

    HibernateJpaVendorAdapter vendorAdapter = new HibernateJpaVendorAdapter();
    vendorAdapter.setGenerateDdl(false);  // Since you're using ddl-auto: none
    vendorAdapter.setDatabasePlatform(mssqlDatabasePlatform);
    em.setJpaVendorAdapter(vendorAdapter);

    Properties properties = new Properties();
    properties.setProperty("hibernate.hbm2ddl.auto", mssqlDdlAuto);
    properties.setProperty("hibernate.dialect", mssqlDatabasePlatform);
    em.setJpaProperties(properties);

    return em;
  }


  /**
   * MsSql JpaTransactionManager.
   */
  @Bean(name = "mssqlTransactionManager")
  @DependsOn("mssqlEntityManagerFactory")
  public JpaTransactionManager mssqlTransactionManager(@Qualifier("mssqlEntityManagerFactory") EntityManagerFactory mssqlEntityManagerFactory) {
    return new JpaTransactionManager(mssqlEntityManagerFactory);
  }

#end


#if($interfaceJpaDetails.contains("DB2") || $backendJpaDetails.contains("DB2"))
  // Db2
  @Value("${symbol_dollar}{spring.jpa.db2.hibernate.ddl-auto}")
  private String db2DdlAuto;

  @Value("${symbol_dollar}{spring.jpa.db2.database-platform}")
  private String db2DatabasePlatform;

  @Value("${symbol_dollar}{spring.jpa.db2.packages}")
  private String db2PackagesToScan;

  /**
   * Db2 LocalContainerEntityManagerFactoryBean.
   */
  @Bean(name = "db2EntityManagerFactory")
  @DependsOn("db2DataSource")
  public LocalContainerEntityManagerFactoryBean db2EntityManagerFactory(@Qualifier("db2DataSource") DataSource db2DataSource) {

    LocalContainerEntityManagerFactoryBean em = new LocalContainerEntityManagerFactoryBean();
    em.setDataSource(db2DataSource);
    em.setPackagesToScan(db2PackagesToScan.split(","));  // Change this to your entity package
    em.setPersistenceUnitName("db2PU");

    HibernateJpaVendorAdapter vendorAdapter = new HibernateJpaVendorAdapter();
    vendorAdapter.setGenerateDdl(false);  // Since you're using ddl-auto: none
    vendorAdapter.setDatabasePlatform(db2DatabasePlatform);
    em.setJpaVendorAdapter(vendorAdapter);

    Properties properties = new Properties();
    properties.setProperty("hibernate.hbm2ddl.auto", db2DdlAuto);
    properties.setProperty("hibernate.dialect", db2DatabasePlatform);
    em.setJpaProperties(properties);

    return em;
  }


  /**
   * Db2 JpaTransactionManager.
   */
  @Bean(name = "db2TransactionManager")
  @DependsOn("db2EntityManagerFactory")
  public JpaTransactionManager db2TransactionManager(@Qualifier("db2EntityManagerFactory") EntityManagerFactory db2EntityManagerFactory) {
    return new JpaTransactionManager(db2EntityManagerFactory);
  }

#end

}