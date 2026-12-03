#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.utils;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;
import jakarta.xml.bind.Unmarshaller;
import java.io.StringReader;
import java.io.StringWriter;

/**
 * XmlSerDe.
 * @param <T> Class
 */
public class XmlSerDe<T> {

  private final Class<T> targetClass;

  /**
   * Constructs a utility for XML serialization and deserialization.
   *
   * @param targetClass The target class for deserialization.
   */
  public XmlSerDe(Class<T> targetClass) {
    if (targetClass == null) {
      throw new IllegalArgumentException("Target class cannot be null");
    }
    this.targetClass = targetClass;
  }

  /**
   * Serializes an object to an XML string.
   *
   * @param object The object to serialize.
   * @return An XML string.
   * @throws JAXBException if serialization fails.
   */
  public String serialize(T object) throws JAXBException {
    if (object == null) {
      throw new IllegalArgumentException("Object to serialize cannot be null");
    }

    JAXBContext context = JAXBContext.newInstance(targetClass);
    Marshaller marshaller = context.createMarshaller();
    marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE); // Enable pretty-printing

    StringWriter writer = new StringWriter();
    marshaller.marshal(object, writer);
    return writer.toString();
  }

  /**
   * Deserializes an XML string into an object.
   *
   * @param xmlData The XML string to deserialize.
   * @return The deserialized object.
   * @throws JAXBException if deserialization fails.
   */
  public T deserialize(String xmlData) throws JAXBException {
    if (xmlData == null || xmlData.isEmpty()) {
      throw new IllegalArgumentException("XML data cannot be null or empty");
    }

    JAXBContext context = JAXBContext.newInstance(targetClass);
    Unmarshaller unmarshaller = context.createUnmarshaller();
    StringReader reader = new StringReader(xmlData);
    return (T) unmarshaller.unmarshal(reader);
  }
}
