
package com.talentx.resume;

import java.util.ArrayList;
import java.util.List;

public class Resume {

    private int resumeId;
    private int userId;

    private String fullName;
    private String email;
    private String phone;
    private String city;
    private String linkedin;
    private String github;
    private String objective;

    private String templateName;

    private List<String> skills;
    private List<Education> educationList;
    private List<Project> projectList;

    public Resume() {
        skills = new ArrayList<>();
        educationList = new ArrayList<>();
        projectList = new ArrayList<>();
    }

    // Getters and Setters

    public int getResumeId() {
        return resumeId;
    }

    public void setResumeId(int resumeId) {
        this.resumeId = resumeId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getLinkedin() {
        return linkedin;
    }

    public void setLinkedin(String linkedin) {
        this.linkedin = linkedin;
    }

    public String getGithub() {
        return github;
    }

    public void setGithub(String github) {
        this.github = github;
    }

    public String getObjective() {
        return objective;
    }

    public void setObjective(String objective) {
        this.objective = objective;
    }

    public String getTemplateName() {
        return templateName;
    }

    public void setTemplateName(String templateName) {
        this.templateName = templateName;
    }

    public List<String> getSkills() {
        return skills;
    }

    public List<Education> getEducationList() {
        return educationList;
    }

    public List<Project> getProjectList() {
        return projectList;
    }
}
