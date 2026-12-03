#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.constants;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Modifier;
import org.junit.jupiter.api.Test;

/**
 * Unit test for {@link Constants}.
 *
 * <p>The constant values themselves are compile-time inlined at every use site, so the class is
 * never loaded at runtime and coverage tools report it as entirely uncovered. This test loads the
 * class and pins its one piece of behaviour: the guard that forbids instantiation.
 *
 * @author camelbee
 */
class ConstantsTest {

  @Test
  void cannotBeInstantiated() throws NoSuchMethodException {
    Constructor<Constants> constructor = Constants.class.getDeclaredConstructor();
    assertTrue(Modifier.isPrivate(constructor.getModifiers()));
    constructor.setAccessible(true);

    InvocationTargetException thrown =
        assertThrows(InvocationTargetException.class, constructor::newInstance);

    assertInstanceOf(IllegalStateException.class, thrown.getCause());
    assertEquals("Utility class", thrown.getCause().getMessage());
  }
}
