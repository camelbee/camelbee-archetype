#parse("/__dbvendor_variables.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.config;

import com.zaxxer.hikari.HikariDataSource;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.boot.jdbc.health.DataSourceHealthIndicator;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;

/**
 * DataSourceConfig.
 */
@Configuration
public class DataSourceConfig {

#if($interfaceJpaDetails.contains("MARIADB") || $interfaceJdbcDetails.contains("MARIADB") || $backendJpaDetails.contains("MARIADB") || $backendJdbcDetails.contains("MARIADB"))
  /**
   * MariaDb HikariDataSource.
   */
  @Bean(name = "mariadbDataSource")
  @ConfigurationProperties("spring.datasource.mariadb.hikari")
  public HikariDataSource mariadbDataSource() {

    HikariDataSource dataSource = new HikariDataSource();

    return dataSource;
  }

  /**
   * MariaDb DataSourceTransactionManager.
   */
  @Bean(name = "mariadbTransactionManager")
  public DataSourceTransactionManager mariadbTransactionManager() {
    return new DataSourceTransactionManager(mariadbDataSource());
  }

  /**
   * MariaDb HealthIndicator.
   */
  @Bean(name = "mariadbHealthIndicator")
  public HealthIndicator mariadbHealthIndicator(
      @Qualifier("mariadbDataSource") DataSource dataSource) {
    return new DataSourceHealthIndicator(dataSource, "SELECT 1");
  }
#end

  
#if($interfaceJpaDetails.contains("POSTGRESQL") || $interfaceJdbcDetails.contains("POSTGRESQL") || $backendJpaDetails.contains("POSTGRESQL") || $backendJdbcDetails.contains("POSTGRESQL"))
  /**
   * PostgreSql HikariDataSource.
   */
  @Bean(name = "postgresqlDataSource")
  @ConfigurationProperties("spring.datasource.postgresql.hikari")
  public HikariDataSource postgresqlDataSource() {

    HikariDataSource dataSource = new HikariDataSource();

    return dataSource;
  }

  /**
   * PostgreSql DataSourceTransactionManager.
   */
  @Bean(name = "postgresqlTransactionManager")
  public DataSourceTransactionManager postgresqlTransactionManager() {
    return new DataSourceTransactionManager(postgresqlDataSource());
  }

  /**
   * PostgreSql HealthIndicator.
   */
  @Bean(name = "postgresqlHealthIndicator")
  public HealthIndicator postgresqlHealthIndicator(
      @Qualifier("postgresqlDataSource") DataSource dataSource) {
    return new DataSourceHealthIndicator(dataSource, "SELECT 1");
  }
#end


#if($interfaceJpaDetails.contains("ORACLE") || $interfaceJdbcDetails.contains("ORACLE") || $backendJpaDetails.contains("ORACLE") || $backendJdbcDetails.contains("ORACLE"))
  /**
   * Oracle HikariDataSource.
   */
  @Bean(name = "oracleDataSource")
  @ConfigurationProperties("spring.datasource.oracle.hikari")
  public HikariDataSource oracleDataSource() {

    HikariDataSource dataSource = new HikariDataSource();

    return dataSource;
  }

  /**
   * Oracle DataSourceTransactionManager.
   */
  @Bean(name = "oracleTransactionManager")
  public DataSourceTransactionManager oracleTransactionManager() {
    return new DataSourceTransactionManager(oracleDataSource());
  }

  /**
   * Oracle HealthIndicator.
   */
  @Bean(name = "oracleHealthIndicator")
  public HealthIndicator oracleHealthIndicator(
      @Qualifier("oracleDataSource") DataSource dataSource) {
    // Oracle has no bare SELECT without a FROM clause -- SYS.DUAL is the standard no-op table.
    return new DataSourceHealthIndicator(dataSource, "SELECT 1 FROM DUAL");
  }
#end

  
#if($interfaceJpaDetails.contains("MYSQL") || $interfaceJdbcDetails.contains("MYSQL") || $backendJpaDetails.contains("MYSQL") || $backendJdbcDetails.contains("MYSQL"))
  /**
   * MySql HikariDataSource.
   */
  @Bean(name = "mysqlDataSource")
  @ConfigurationProperties("spring.datasource.mysql.hikari")
  public HikariDataSource mysqlDataSource() {

    HikariDataSource dataSource = new HikariDataSource();

    return dataSource;
  }

  /**
   * MySql DataSourceTransactionManager.
   */
  @Bean(name = "mysqlTransactionManager")
  public DataSourceTransactionManager mysqlTransactionManager() {
    return new DataSourceTransactionManager(mysqlDataSource());
  }

  /**
   * MySql HealthIndicator.
   */
  @Bean(name = "mysqlHealthIndicator")
  public HealthIndicator mysqlHealthIndicator(
      @Qualifier("mysqlDataSource") DataSource dataSource) {
    return new DataSourceHealthIndicator(dataSource, "SELECT 1");
  }
#end

  
#if($interfaceJpaDetails.contains("MSSQL") || $interfaceJdbcDetails.contains("MSSQL") || $backendJpaDetails.contains("MSSQL") || $backendJdbcDetails.contains("MSSQL"))
  /**
   * MsSql HikariDataSource.
   */
  @Bean(name = "mssqlDataSource")
  @ConfigurationProperties("spring.datasource.mssql.hikari")
  public HikariDataSource mssqlDataSource() {

    HikariDataSource dataSource = new HikariDataSource();

    return dataSource;
  }

  /**
   * MsSql DataSourceTransactionManager.
   */
  @Bean(name = "mssqlTransactionManager")
  public DataSourceTransactionManager mssqlTransactionManager() {
    return new DataSourceTransactionManager(mssqlDataSource());
  }

  /**
   * MsSql HealthIndicator.
   */
  @Bean(name = "mssqlHealthIndicator")
  public HealthIndicator mssqlHealthIndicator(
      @Qualifier("mssqlDataSource") DataSource dataSource) {
    return new DataSourceHealthIndicator(dataSource, "SELECT 1");
  }
#end



#if($interfaceJpaDetails.contains("DB2") || $interfaceJdbcDetails.contains("DB2") || $backendJpaDetails.contains("DB2") || $backendJdbcDetails.contains("DB2"))
  /**
   * Db2 HikariDataSource.
   */
  @Bean(name = "db2DataSource")
  @ConfigurationProperties("spring.datasource.db2.hikari")
  public HikariDataSource db2DataSource() {

    HikariDataSource dataSource = new HikariDataSource();

    return dataSource;
  }

  /**
   * Db2 DataSourceTransactionManager.
   */
  @Bean(name = "db2TransactionManager")
  public DataSourceTransactionManager db2TransactionManager() {
    return new DataSourceTransactionManager(db2DataSource());
  }

  /**
   * Db2 HealthIndicator.
   */
  @Bean(name = "db2HealthIndicator")
  public HealthIndicator db2HealthIndicator(
      @Qualifier("db2DataSource") DataSource dataSource) {
    // DB2 has no bare SELECT without a FROM clause -- SYSIBM.SYSDUMMY1 is the standard no-op
    // table (same query already used for the HikariCP connectionTestQuery in application.yml).
    return new DataSourceHealthIndicator(dataSource, "SELECT 1 FROM SYSIBM.SYSDUMMY1");
  }
#end


}