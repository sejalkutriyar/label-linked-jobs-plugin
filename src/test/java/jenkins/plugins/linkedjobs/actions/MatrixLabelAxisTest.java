package jenkins.plugins.linkedjobs.actions;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import hudson.matrix.AxisList;
import hudson.matrix.LabelAxis;
import hudson.matrix.MatrixProject;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.jvnet.hudson.test.JenkinsRule;
import org.jvnet.hudson.test.junit.jupiter.WithJenkins;

@WithJenkins
class MatrixLabelAxisTest {

    @Test
    void matrixLabelAxisIsVisibleOnDashboardAndLabelPage(JenkinsRule j) throws Exception {
        MatrixProject matrix = j.createProject(MatrixProject.class, "matrix");
        matrix.setAxes(new AxisList(new LabelAxis("agent", List.of("missing-label"))));

        LabelDashboardAction dashboard = new LabelDashboardAction();
        dashboard.getRefresh();

        assertEquals(List.of(matrix), dashboard.getOrphanedJobs());
        assertEquals(
                List.of("missing-label"),
                dashboard.getLabelsData().stream().map(label -> label.getLabel()).toList());

        LabelLinkedJobsAction labelPage = new LabelLinkedJobsAction(j.jenkins.getLabelAtom("missing-label"));
        var groups = labelPage.getJobsGroups();
        assertEquals(1, groups.size());
        assertSame(matrix, groups.get(0).getJobs().get(0));
        assertEquals("missing-label", groups.get(0).getLabel());
    }
}
