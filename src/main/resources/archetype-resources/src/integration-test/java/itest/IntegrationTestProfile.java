#parse("/__docker_compose_helper.vm")
#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.itest;

import io.quarkus.test.junit.QuarkusTestProfile;
import java.util.Collections;
import java.util.List;

public class IntegrationTestProfile implements QuarkusTestProfile {
  @Override
  public String getConfigProfile() {
    return "itest";
  }

#if($hasAnyTestContainerDockerService)
  @Override
  public List<TestResourceEntry> testResources() {
    return Collections.singletonList(new TestResourceEntry(TestContainerConfiguration.class));
  }
#end
}