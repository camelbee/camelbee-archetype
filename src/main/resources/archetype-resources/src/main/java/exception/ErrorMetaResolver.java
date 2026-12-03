package ${package}.exception;

#if( $interfacesDetails.contains("JSON") || $backendsDetails.contains("JSON") || $interfaces.contains("MCP"))
import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import com.fasterxml.jackson.databind.exc.MismatchedInputException;
import com.fasterxml.jackson.databind.exc.ValueInstantiationException;
import com.fasterxml.jackson.databind.JsonMappingException;
#end
#if( $backends.contains("GRPC"))
import io.grpc.Status;
import io.grpc.StatusException;
import io.grpc.StatusRuntimeException;
#end
#if( $backends.contains("JPA"))
import org.hibernate.exception.GenericJDBCException;
import org.hibernate.exception.SQLGrammarException;
import org.hibernate.exception.DataException;
import jakarta.persistence.NoResultException;
#end
#if( $interfacesDetails.contains("XML"))
import jakarta.xml.bind.UnmarshalException;
#end
#if( $backends.contains("SOAP"))
import jakarta.xml.ws.soap.SOAPFaultException;
import ${package}.model.infra.soap.Error_Exception;
#end
#if( $backends.contains("SQL"))
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.BadSqlGrammarException;
import org.springframework.jdbc.UncategorizedSQLException;
#end
#if( $interfacesDetails.contains("OAUTH"))
import org.camelbee.security.routes.exception.AuthenticationFailedException;
import org.camelbee.security.routes.exception.InvalidTokenException;
import org.camelbee.security.routes.exception.TokenExpiredException;
import org.camelbee.security.routes.exception.TokenValidationException;
import org.camelbee.security.routes.exception.InsufficientPrivilegesException;
#end
import java.io.IOException;
import java.util.Map;
import org.apache.camel.ValidationException;
#if( $interfaces.contains("SOAP") || $backends.contains("SOAP"))
import org.apache.cxf.interceptor.Fault;
#end
#if( $backends.contains("REST") || $interfacesDetails.contains("OAUTH"))
import org.apache.hc.client5.http.HttpHostConnectException;
import org.apache.camel.http.base.HttpOperationFailedException;
#end

/**
 * Resolves exception types to ErrorMeta objects using Java 17 pattern matching.
 *
 * <p>IMPORTANT: All error messages returned to clients are sanitized and generic
 * to prevent exposing internal system details, sensitive data, or security information.
 * Actual exception details are logged server-side for debugging purposes.
 */
public class ErrorMetaResolver {

  /**
   * Resolves an exception to its corresponding ErrorMeta.
   *
   * @param cause the exception to resolve
   * @return the corresponding ErrorMeta, or a default error if no mapping found
   */
  public static ErrorMeta resolve(Throwable cause) {
    if (cause == null) {
      return ErrorMeta.defaultError();
    }

    // Validation Errors (400)
    if (cause instanceof ValidationException) {
      return ErrorMeta.of("ERROR-VALIDATION-001", "Request validation failed", ErrorMeta.BAD_REQUEST);
    }

#if( $interfacesDetails.contains("JSON") || $backendsDetails.contains("JSON") || $interfaces.contains("MCP"))
    if (cause instanceof ValueInstantiationException) {
      return ErrorMeta.of("ERROR-VALIDATION-002", "Invalid input data format", ErrorMeta.BAD_REQUEST);
    }

    // JSON Parsing Errors (400)
    if (cause instanceof JsonParseException) {
      return ErrorMeta.of("ERROR-JSON-001", "Invalid JSON format in request", ErrorMeta.BAD_REQUEST);
    }

    if (cause instanceof InvalidFormatException) {
      return ErrorMeta.of("ERROR-JSON-002", "Invalid data format in request", ErrorMeta.BAD_REQUEST);
    }

    if (cause instanceof MismatchedInputException) {
      return ErrorMeta.of("ERROR-JSON-003", "Request data does not match expected format", ErrorMeta.BAD_REQUEST);
    }

    if (cause instanceof JsonMappingException) {
      return ErrorMeta.of("ERROR-JSON-004", "Invalid data format in request\"", ErrorMeta.BAD_REQUEST);
    }

#end

#if( $interfacesDetails.contains("XML"))
    // XML Errors (400)
    if (cause instanceof UnmarshalException) {
      return ErrorMeta.of("ERROR-XML-001", "Invalid XML format in request", ErrorMeta.BAD_REQUEST);
    }
#end

#if( $backends.contains("REST") || $interfacesDetails.contains("OAUTH"))
    // HTTP Operation Failures (use status from exception)
    if (cause instanceof HttpOperationFailedException hofe) {
      int statusCode = hofe.getStatusCode();
      return ErrorMeta.of("ERROR-HTTP-001", "External service request failed", statusCode);
    }

    // Connection Errors (500)
    if (cause instanceof HttpHostConnectException) {
      return ErrorMeta.of("ERROR-HTTP-002", "Service temporarily unavailable", ErrorMeta.INTERNAL_SERVER_ERROR);
    }
#end

#if( $interfacesDetails.contains("OAUTH"))
    // Authentication Errors (401)
    if (cause instanceof InvalidTokenException) {
      return ErrorMeta.of("ERROR-JWT-001", "Invalid authentication token", ErrorMeta.UNAUTHORIZED);
    }
    if (cause instanceof TokenValidationException) {
      return ErrorMeta.of("ERROR-JWT-002", "Authentication token validation failed", ErrorMeta.UNAUTHORIZED);
    }
    if (cause instanceof TokenExpiredException) {
      return ErrorMeta.of("ERROR-JWT-003", "Authentication token has expired", ErrorMeta.UNAUTHORIZED);
    }
    if (cause instanceof AuthenticationFailedException) {
      return ErrorMeta.of("ERROR-JWT-004", "Authentication failed", ErrorMeta.UNAUTHORIZED);
    }

    // Authorization Errors (403)
    if (cause instanceof InsufficientPrivilegesException) {
      return ErrorMeta.of("ERROR-JWT-005", "Access denied - insufficient privileges", ErrorMeta.FORBIDDEN);
    }
#end

    // Not Found Errors (404)
    if (cause instanceof DataNotFoundException) {
      return ErrorMeta.of("ERROR-NOT-FOUND-001", "Requested resource not found", ErrorMeta.NOT_FOUND);
    }

#if( $backends.contains("JPA"))
    if (cause instanceof DataException) {
      return ErrorMeta.of("ERROR-JPA-001", "Invalid data value provided", ErrorMeta.BAD_REQUEST);
    }

    if (cause instanceof NoResultException) {
      return ErrorMeta.of("ERROR-JPA-002", "Requested data not found", ErrorMeta.NOT_FOUND);
    }

    if (cause instanceof SQLGrammarException) {
      return ErrorMeta.of("ERROR-JPA-003", "SQL grammar error", ErrorMeta.NOT_FOUND);
    }

    if (cause instanceof GenericJDBCException) {
      return ErrorMeta.of("ERROR-JPA-004", "Generic JDBC error", ErrorMeta.NOT_FOUND);
    }
#end

#if( $backends.contains("SQL"))
    if (cause instanceof BadSqlGrammarException) {
        return ErrorMeta.of("ERROR-SQL-001", "Bad SQL grammar", ErrorMeta.BAD_REQUEST);
    }

    if (cause instanceof UncategorizedSQLException) {
      return ErrorMeta.of("ERROR-SQL-002", "Uncategorized SQL error", ErrorMeta.BAD_REQUEST);
    }

    if (cause instanceof DataIntegrityViolationException) {
      return ErrorMeta.of("ERROR-SQL-003", "Data integrity error", ErrorMeta.BAD_REQUEST);
    }
#end

#if( $backends.contains("GRPC"))
    // gRPC Errors (map from gRPC status)
    if (cause instanceof StatusRuntimeException sre) {
      return resolveGrpcStatusException(sre);
    }
    if (cause instanceof StatusException se) {
      return resolveGrpcStatusException(se);
    }
#end

#if( $backends.contains("SOAP"))
    // SOAP-specific exception: check Error_Exception FIRST to detect "not found" (404)
    // before falling through to generic Fault/SOAPFaultException handlers (500).
    // The exception's getMessage() returns the SOAP <faultstring>, but the inner
    // <message> is in getFaultInfo().getMessage() — that's where the actual error text lives.
    if (cause instanceof Error_Exception errorException) {
      String detailMessage = errorException.getFaultInfo() != null
          ? errorException.getFaultInfo().getMessage() : null;
      if ((detailMessage != null && detailMessage.contains("not found"))
          || (errorException.getMessage() != null && errorException.getMessage().contains("not found"))) {
        return ErrorMeta.of("ERROR-SOAP-004", "Service not found error occurred", ErrorMeta.NOT_FOUND);
      } else {
        return ErrorMeta.of("ERROR-SOAP-003", "Service error occurred", ErrorMeta.INTERNAL_SERVER_ERROR);
      }
    }

    if (cause instanceof SOAPFaultException) {
      return ErrorMeta.of("ERROR-SOAP-002", "SOAP service error occurred", ErrorMeta.INTERNAL_SERVER_ERROR);
    }
#end

#if( $interfaces.contains("SOAP") || $backends.contains("SOAP"))
      if (cause instanceof Fault) {
        return ErrorMeta.of("ERROR-SOAP-001", "Service error occurred", ErrorMeta.INTERNAL_SERVER_ERROR);
      }
#end

    // IO Errors (500)
    if (cause instanceof IOException) {
      return ErrorMeta.of("ERROR-IO-001", "Error processing request", ErrorMeta.INTERNAL_SERVER_ERROR);
    }

    // Default for unknown errors
    return ErrorMeta.defaultError();
  }

#if( $backends.contains("GRPC"))
  /**
   * Resolves gRPC exceptions to ErrorMeta.
   */
  private static ErrorMeta resolveGrpcStatusException(Exception grpcEx) {
    Status status;
    if (grpcEx instanceof StatusRuntimeException sre) {
      status = sre.getStatus();
    } else if (grpcEx instanceof StatusException se) {
      status = se.getStatus();
    } else {
      return ErrorMeta.of("ERROR-GRPC-001", "Service request failed", ErrorMeta.INTERNAL_SERVER_ERROR);
    }

    int httpStatus = mapGrpcStatusToHttp(status);
    String errorCode = mapGrpcStatusToErrorCode(status);
    String message = getGenericGrpcMessage(status.getCode());

    return ErrorMeta.of(errorCode, message, httpStatus);
  }

  /**
   * Gets a generic, user-friendly message for gRPC status codes.
   */
  private static String getGenericGrpcMessage(Status.Code code) {
    if (code == Status.Code.INVALID_ARGUMENT || code == Status.Code.OUT_OF_RANGE) {
      return "Invalid request parameters";
    }
    if (code == Status.Code.NOT_FOUND) {
      return "Requested resource not found";
    }
    if (code == Status.Code.ALREADY_EXISTS) {
      return "Resource already exists";
    }
    if (code == Status.Code.PERMISSION_DENIED) {
      return "Access denied - insufficient privileges";
    }
    if (code == Status.Code.UNAUTHENTICATED) {
      return "Authentication required";
    }
    if (code == Status.Code.RESOURCE_EXHAUSTED) {
      return "Too many requests - please try again later";
    }
    if (code == Status.Code.FAILED_PRECONDITION) {
      return "Request cannot be processed in current state";
    }
    if (code == Status.Code.ABORTED) {
      return "Request was aborted";
    }
    if (code == Status.Code.UNIMPLEMENTED) {
      return "Requested operation is not supported";
    }
    if (code == Status.Code.UNAVAILABLE) {
      return "Service temporarily unavailable";
    }
    if (code == Status.Code.DEADLINE_EXCEEDED) {
      return "Request timeout - please try again";
    }
    if (code == Status.Code.CANCELLED) {
      return "Request was cancelled";
    }

    // For INTERNAL, DATA_LOSS, UNKNOWN, and others
    return "Service request failed";
  }

  /**
   * Maps gRPC Status codes to HTTP status codes.
   */
  private static int mapGrpcStatusToHttp(Status status) {
    Status.Code code = status.getCode();

    if (code == Status.Code.OK) {
      return 200;
    } else if (code == Status.Code.CANCELLED) {
      return 499;
    } else if (code == Status.Code.INVALID_ARGUMENT || code == Status.Code.OUT_OF_RANGE) {
      return 400;
    } else if (code == Status.Code.DEADLINE_EXCEEDED) {
      return 504;
    } else if (code == Status.Code.NOT_FOUND) {
      return 404;
    } else if (code == Status.Code.ALREADY_EXISTS) {
      return 409;
    } else if (code == Status.Code.PERMISSION_DENIED) {
      return 403;
    } else if (code == Status.Code.RESOURCE_EXHAUSTED) {
      return 429;
    } else if (code == Status.Code.FAILED_PRECONDITION) {
      return 412;
    } else if (code == Status.Code.ABORTED) {
      return 409;
    } else if (code == Status.Code.UNIMPLEMENTED) {
      return 501;
    } else if (code == Status.Code.UNAVAILABLE) {
      return 503;
    } else if (code == Status.Code.UNAUTHENTICATED) {
      return 401;
    } else if (code == Status.Code.INTERNAL || code == Status.Code.DATA_LOSS || code == Status.Code.UNKNOWN) {
      return 500;
    }

    return 500;
  }


  /**
   * Maps gRPC Status codes to error codes.
   */
  private static String mapGrpcStatusToErrorCode(Status status) {
    Status.Code code = status.getCode();

    if (code == Status.Code.INVALID_ARGUMENT) {
      return "ERROR-GRPC-INVALID-400";
    } else if (code == Status.Code.NOT_FOUND) {
      return "ERROR-GRPC-NOTFOUND-404";
    } else if (code == Status.Code.ALREADY_EXISTS) {
      return "ERROR-GRPC-EXISTS-409";
    } else if (code == Status.Code.PERMISSION_DENIED) {
      return "ERROR-GRPC-DENIED-403";
    } else if (code == Status.Code.UNAUTHENTICATED) {
      return "ERROR-GRPC-UNAUTH-401";
    } else if (code == Status.Code.RESOURCE_EXHAUSTED) {
      return "ERROR-GRPC-EXHAUSTED-429";
    } else if (code == Status.Code.FAILED_PRECONDITION) {
      return "ERROR-GRPC-PRECONDITION-412";
    } else if (code == Status.Code.ABORTED) {
      return "ERROR-GRPC-ABORTED-409";
    } else if (code == Status.Code.OUT_OF_RANGE) {
      return "ERROR-GRPC-RANGE-400";
    } else if (code == Status.Code.UNIMPLEMENTED) {
      return "ERROR-GRPC-UNIMPLEMENTED-501";
    } else if (code == Status.Code.INTERNAL) {
      return "ERROR-GRPC-INTERNAL-500";
    } else if (code == Status.Code.UNAVAILABLE) {
      return "ERROR-GRPC-UNAVAILABLE-503";
    } else if (code == Status.Code.DATA_LOSS) {
      return "ERROR-GRPC-DATALOSS-500";
    } else if (code == Status.Code.DEADLINE_EXCEEDED) {
      return "ERROR-GRPC-DEADLINE-504";
    } else if (code == Status.Code.CANCELLED) {
      return "ERROR-GRPC-CANCELLED-499";
    } else if (code == Status.Code.UNKNOWN) {
      return "ERROR-GRPC-UNKNOWN-500";
    }

    return "ERROR-GRPC-001";
  }
#end

}
