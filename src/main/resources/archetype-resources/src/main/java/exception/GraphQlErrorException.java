#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.exception;

import graphql.language.SourceLocation;
import java.util.List;

/**
 * Custom exception that implements GraphQLError to expose errorCode properly.
 */
public class GraphQlErrorException extends RuntimeException implements graphql.GraphQLError {

  private final String errorCode;

  public GraphQlErrorException(String message, String errorCode) {
    super(message);
    this.errorCode = errorCode;
  }

  public String getErrorCode() {
    return errorCode;
  }

  @Override
  public List<SourceLocation> getLocations() {
    return null;
  }

  @Override
  public graphql.ErrorClassification getErrorType() {
    return graphql.ErrorType.DataFetchingException;
  }

  @Override
  public java.util.Map<String, Object> getExtensions() {
    java.util.Map<String, Object> extensions = new java.util.HashMap<>();
    extensions.put("errorCode", errorCode);
    extensions.put("timestamp", java.time.Instant.now().toString());
    return extensions;
  }
}