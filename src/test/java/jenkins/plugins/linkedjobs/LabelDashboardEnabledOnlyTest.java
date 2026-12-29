package jenkins.plugins.linkedjobs;

import static org.junit.jupiter.api.Assertions.assertEquals;

import hudson.model.FreeStyleProject;
import hudson.plugins.parameterizedtrigger.BlockableBuildTriggerConfig;
import hudson.plugins.parameterizedtrigger.TriggerBuilder;
import java.util.List;
import org.htmlunit.html.HtmlPage;
import org.junit.jupiter.api.Test;
import org.jvnet.hudson.test.JenkinsRule;
import org.jvnet.hudson.test.junit.jupiter.WithJenkins;
import org.jvnet.jenkins.plugins.nodelabelparameter.parameterizedtrigger.NodeLabelBuildParameter;

@WithJenkins
class LabelDashboardEnabledOnlyTest {

    @Test
    void enabledOnlyOmitsDisabledTriggerSources(JenkinsRule j) throws Exception {
        FreeStyleProject target = j.createFreeStyleProject("target");
        FreeStyleProject source = j.createFreeStyleProject("disabled-trigger");
        source.getBuildersList()
                .add(new TriggerBuilder(new BlockableBuildTriggerConfig(
                        target.getName(), null, List.of(new NodeLabelBuildParameter("NODE", "linux")))));
        source.disable();

        JenkinsRule.WebClient wc = j.createWebClient();
        wc.getOptions().setJavaScriptEnabled(false);
        HtmlPage all = wc.goTo("labelsdashboard/");
        HtmlPage enabled = wc.goTo("labelsdashboard/?enabledOnly=true");
        String row = "//tr[td[@class='label']/a='linux']";
        assertEquals("1", all.getFirstByXPath(row + "/td[3]").asNormalizedText());
        assertEquals("0", enabled.getFirstByXPath(row + "/td[3]").asNormalizedText());
    }
}