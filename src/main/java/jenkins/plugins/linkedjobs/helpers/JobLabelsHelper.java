package jenkins.plugins.linkedjobs.helpers;

import hudson.matrix.MatrixProject;
import hudson.model.AbstractProject;
import hudson.model.Label;
import java.util.Collections;
import java.util.Set;
import jenkins.model.Jenkins;

/** Finds the labels that a project can use to run. */
public final class JobLabelsHelper {

    private JobLabelsHelper() {}

    /**
     * Returns all labels relevant to a project, including labels from matrix job axes.
     * Matrix configurations are not top-level jobs, so callers inspect the matrix parent.
     */
    public static Set<Label> getRelevantLabels(AbstractProject<?, ?> job) {
        if (Jenkins.get().getPlugin("matrix-project") != null && job instanceof MatrixProject matrixProject) {
            return matrixProject.getRelevantLabels();
        }

        Label label = job.getAssignedLabel();
        return label == null ? Collections.emptySet() : Set.of(label);
    }
}
