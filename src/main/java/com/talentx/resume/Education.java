
package com.talentx.resume;

public class Education {

    private String degree;
    private String university;
    private String passingYear;
    private String cgpa;

    public Education(String degree, String university,
                     String passingYear, String cgpa) {
        this.degree = degree;
        this.university = university;
        this.passingYear = passingYear;
        this.cgpa = cgpa;
    }

    public String getDegree() {
        return degree;
    }

    public String getUniversity() {
        return university;
    }

    public String getPassingYear() {
        return passingYear;
    }

    public String getCgpa() {
        return cgpa;
    }
}
