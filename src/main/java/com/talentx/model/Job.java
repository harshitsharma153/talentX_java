package com.talentx.model;

public class Job {

    private int jobId;
    private String title;
    private String company;
    private String location;
    private String description;
    private String requiredSkills;
    private String applyLink;

    public Job(int jobId, String title, String company, String location,
               String description, String requiredSkills, String applyLink) {
        this.jobId = jobId;
        this.title = title;
        this.company = company;
        this.location = location;
        this.description = description;
        this.requiredSkills = requiredSkills;
        this.applyLink = applyLink;
    }



    public int getJobId() {
    return jobId;
}

public String getTitle() {
    return title;
}

public String getCompany() {
    return company;
}

public String getLocation() {
    return location;
}

public String getDescription() {
    return description;
}

public String getRequiredSkills() {
    return requiredSkills;
}

public String getApplyLink() {
    return applyLink;
}


public void setJobId(int jobId) {
    this.jobId = jobId;
}

public void setTitle(String title) {
    this.title = title;
}

public void setCompany(String company) {
    this.company = company;
}

public void setLocation(String location) {
    this.location = location;
}

public void setDescription(String description) {
    this.description = description;
}

public void setRequiredSkills(String requiredSkills) {
    this.requiredSkills = requiredSkills;
}

public void setApplyLink(String applyLink) {
    this.applyLink = applyLink;
}
}

//this file was changed