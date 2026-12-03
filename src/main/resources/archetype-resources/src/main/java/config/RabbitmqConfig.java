#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.config;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import io.quarkus.runtime.Startup;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;

/**
 * RabbitMQ ConnectionFactory configuration for Quarkus.
 */
@ApplicationScoped
public class RabbitmqConfig {

  @ConfigProperty(name = "rabbitmq.hostname", defaultValue = "localhost")
  String hostname;

  @ConfigProperty(name = "rabbitmq.port", defaultValue = "5674")
  int port;

  @ConfigProperty(name = "rabbitmq.username", defaultValue = "guest")
  String username;

  @ConfigProperty(name = "rabbitmq.password", defaultValue = "guest")
  String password;

  @Produces
  @ApplicationScoped
  @Startup
  ConnectionFactory connectionFactory() {
    com.rabbitmq.client.ConnectionFactory rabbitFactory = new com.rabbitmq.client.ConnectionFactory();
    rabbitFactory.setHost(hostname);
    rabbitFactory.setPort(port);
    rabbitFactory.setUsername(username);
    rabbitFactory.setPassword(password);
    return new CachingConnectionFactory(rabbitFactory);
  }

}
