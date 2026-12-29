/*
 * The MIT License
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is furnished
 * to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 */

package jenkins.plugins.linkedjobs.actions;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import hudson.model.FreeStyleProject;
import hudson.model.Label;
import hudson.model.ParametersDefinitionProperty;
import hudson.plugins.parameterizedtrigger.BlockableBuildTriggerConfig;
import hudson.plugins.parameterizedtrigger.TriggerBuilder;
import hudson.slaves.DumbSlave;
import java.util.List;
import jenkins.plugins.linkedjobs.model.JobsGroup;
import org.junit.jupiter.api.Test;
import org.jvnet.hudson.test.JenkinsRule;
import org.jvnet.hudson.test.junit.jupiter.WithJenkins;
import org.jvnet.jenkins.plugins.nodelabelparameter.LabelParameterDefinition;
import org.jvnet.jenkins.plugins.nodelabelparameter.parameterizedtrigger.NodeLabelBuildParameter;

@WithJenkins
public class ComputerLinkedJobsActionTest {

    @Test
    void selectingExclusiveGroupsDoesNotModifyTheOriginalList(JenkinsRule j) throws Exception {
        j.jenkins.setNumExecutors(0);
        var agent = j.createSlave("first", "unique shared", null);
        j.createSlave("second", "shared", null);
        JobsGroup unique = new JobsGroup(Label.get("unique"));
        JobsGroup shared = new JobsGroup(Label.get("shared"));
        var groups = List.of(unique, shared);

        var action = new ComputerLinkedJobsAction(agent.toComputer());
        assertEquals(List.of(unique), action.getExclusiveJobs(groups));
        assertEquals(List.of(unique, shared), groups);
    }

    @Test
    void agentLinkedJobsPageHasAnAgentSpecificTitle(JenkinsRule j) throws Exception {
        DumbSlave agent = j.createSlave("agent", "linux", null);
        try (var client = j.createWebClient()) {
            var page = client.getPage(agent, "linkedjobs");
            assertTrue(page.getTitleText().contains("agent Linked Jobs"));
        }
    }

    @Test
    void linkedJobsIsEmptyOnceTheAgentIsDeleted(JenkinsRule j) throws Exception {
        DumbSlave agent = j.createSlave("agent", "linux", null);
        FreeStyleProject job = j.createFreeStyleProject();
        job.setAssignedLabel(Label.get("linux"));
        ComputerLinkedJobsAction action = new ComputerLinkedJobsAction(agent.toComputer());
        assertEquals(1, action.getLinkedJobs().size(), "the job should be linked while the agent exists");

        j.jenkins.removeNode(agent);

        assertNull(action.getNode(), "the computer should have lost its node");
        assertTrue(action.getLinkedJobs().isEmpty(), "a deleted agent should have no linked jobs");
    }

    @Test
    void enabledOnlyLinkedJobsHideDisabledTriggerSources(JenkinsRule j) throws Exception {
        DumbSlave agent = j.createSlave("agent", "linux", null);
        FreeStyleProject target = j.createFreeStyleProject("target");
        target.addProperty(new ParametersDefinitionProperty(new LabelParameterDefinition("NODE", "", "other")));
        FreeStyleProject source = j.createFreeStyleProject("disabled-source");
        source.getBuildersList()
                .add(new TriggerBuilder(new BlockableBuildTriggerConfig(
                        target.getName(), null, List.of(new NodeLabelBuildParameter("NODE", "linux")))));
        source.disable();

        try (var client = j.createWebClient()) {
            String page = client.getPage(agent, "linkedjobs/?enabledOnly=true").asNormalizedText();
            assertTrue(page.contains("target"));
            assertFalse(page.contains("disabled-source"));
        }
    }
}
