
package com.talentx.resume;

public class Project {

    private String projectName;
    private String description;
    private String technologies;

    public Project(String projectName, String description,
                   String technologies) {
        this.projectName = projectName;
        this.description = description;
        this.technologies = technologies;
    }

    public String getProjectName() {
        return projectName;
    }

    public String getDescription() {
        return description;
    }

    public String getTechnologies() {
        return technologies;
    }
}
