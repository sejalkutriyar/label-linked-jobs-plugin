package jenkins.plugins.linkedjobs.actions;

import static org.junit.jupiter.api.Assertions.assertTrue;

import hudson.model.FreeStyleProject;
import hudson.model.ParametersDefinitionProperty;
import hudson.plugins.parameterizedtrigger.BlockableBuildTriggerConfig;
import hudson.plugins.parameterizedtrigger.TriggerBuilder;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.jvnet.hudson.test.JenkinsRule;
import org.jvnet.hudson.test.junit.jupiter.WithJenkins;
import org.jvnet.jenkins.plugins.nodelabelparameter.LabelParameterDefinition;
import org.jvnet.jenkins.plugins.nodelabelparameter.parameterizedtrigger.NodeLabelBuildParameter;

@WithJenkins
class TriggeredJobApiTest {

    @Test
    void dashboardApiExportsTriggeredJobDetails(JenkinsRule j) throws Exception {
        FreeStyleProject target = j.createFreeStyleProject("target");
        target.addProperty(new ParametersDefinitionProperty(new LabelParameterDefinition("NODE", "", "linux")));
        FreeStyleProject source = j.createFreeStyleProject("source");
        source.getBuildersList()
                .add(new TriggerBuilder(new BlockableBuildTriggerConfig(
                        target.getName(), null, List.of(new NodeLabelBuildParameter("NODE", "linux")))));

        try (var client = j.createWebClient()) {
            String response = client.goTo("labelsdashboard/api/json").getWebResponse().getContentAsString();
            assertTrue(response.contains("\"triggeredJob\":{\"fullDisplayName\":\"target\""), response);
            assertTrue(response.contains("\"triggeringJobs\":[{\"fullDisplayName\":\"source\"}]"), response);
        }
    }
}
