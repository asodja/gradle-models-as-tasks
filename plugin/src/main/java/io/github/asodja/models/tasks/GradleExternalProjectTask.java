package io.github.asodja.models.tasks;

import org.gradle.api.DefaultTask;
import org.gradle.api.file.ProjectLayout;
import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.provider.Property;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.Internal;
import org.gradle.api.tasks.OutputFile;
import org.gradle.api.tasks.TaskAction;

import javax.inject.Inject;
import java.io.*;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A task version of <a href="https://github.com/JetBrains/intellij-community/blob/7ea3644a3e0a1532e53032ec66ae7563903dbef3/plugins/gradle/tooling-extension-impl/src/com/intellij/gradle/toolingExtension/impl/model/projectModel/GradleExternalProjectModelBuilder.java#L23">...</a>
 */
public abstract class GradleExternalProjectTask extends DefaultTask {

    @Input
    public abstract Property<String> getProjectName();

    @Internal
    public abstract Property<String> getProjectPath();

    @Input
    public abstract Property<String> getProjectDescription();

    @Internal
    public abstract Property<String> getProjectIdentityPath();

    @Internal
    public abstract Property<String> getIdeaModuleName();

    @Input
    public abstract Property<String> getProjectVersion();

    @Internal
    public abstract RegularFileProperty getBuildFile();

    @Input
    public abstract Property<String> getProjectGroup();

    @Inject
    public abstract ProjectLayout getProjectLayout();

    @OutputFile
    public abstract RegularFileProperty getOutput();

    @TaskAction
    public void run() {
        File output = getOutput().get().getAsFile();
        String qName = ":".equals(getProjectPath().get()) ? getProjectName().get() : getProjectPath().get();
        String id = ":".equals(getProjectIdentityPath().get()) ? getIdeaModuleName().get() : getProjectIdentityPath().get();
        Map<String, Object> externalProjectMap = new LinkedHashMap<>();
        externalProjectMap.put("externalSystemId", "GRADLE");
        externalProjectMap.put("name", getProjectName().get());
        externalProjectMap.put("qName", qName);
        externalProjectMap.put("id", id);
        externalProjectMap.put("path", getProjectPath().get());
        externalProjectMap.put("identityPath", getProjectIdentityPath().get());
        externalProjectMap.put("version", getProjectVersion().get());
        externalProjectMap.put("description", getProjectDescription().get());
        externalProjectMap.put("buildDir", getProjectLayout().getBuildDirectory().getAsFile().get().getAbsolutePath());
        externalProjectMap.put("buildFile", getBuildFile().get().getAsFile().getAbsolutePath());
        externalProjectMap.put("group", getProjectGroup().get());
        externalProjectMap.put("projectDir", getProjectLayout().getProjectDirectory().getAsFile().getAbsolutePath());
        try (PrintWriter writer = new PrintWriter(output)) {
            externalProjectMap.forEach((key, value) -> writer.println(key + "=" + value));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
