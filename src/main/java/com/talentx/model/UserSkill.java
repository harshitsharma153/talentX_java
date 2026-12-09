
package com.talentx.model;

public class UserSkill {

    private int skillId;
    private int userId;
    private String skill;

    public UserSkill(int skillId, int userId, String skill) {
        this.skillId = skillId;
        this.userId = userId;
        this.skill = skill;
    }

    public int getSkillId() {
        return skillId;
    }

    public int getUserId() {
        return userId;
    }

    public String getSkill() {
        return skill;
    }
}
