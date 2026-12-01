
package model;

import java.util.Objects;
import java.util.Optional;

public class SupportGroup extends BaseEntity {

    private Long groupId;
    private String groupName;
    private String description;
    private String category;
    private String teamLead;

    public SupportGroup() {
        super();
    }

    public SupportGroup(Long groupId, String groupName,
                        String description, String category,
                        String teamLead) {

        super();

        this.groupId = groupId;
        this.groupName = groupName;
        this.description = description;
        this.category = category;
        this.teamLead = teamLead;
    }

    public Long getGroupId() {
        return Objects.requireNonNull(groupId, "Group ID is required.");
    }

    public void setGroupId(Long groupId) {
        this.groupId = groupId;
        updateTimestamp();
    }

    public String getGroupName() {
       return Objects.requireNonNull(groupName, "Group name is required.");
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
        updateTimestamp();
    }

    public String getDescription() {
       return Optional.ofNullable(description).orElse("");
    }

    public void setDescription(String description) {
        this.description = description;
        updateTimestamp();
    }

    public String getCategory() {
        return Objects.requireNonNull(category, "Category is required.");
    }


    public void setCategory(String category) {
        this.category = category;
        updateTimestamp();
    }

    public String getTeamLead() {
       return Optional.ofNullable(teamLead).orElse("");
    }

    public void setTeamLead(String teamLead) {
        this.teamLead = teamLead;
        updateTimestamp();
    }

    @Override
    public String toString() {
        return "SupportGroup{" +
                "groupId=" + groupId +
                ", groupName='" + groupName + '\'' +
                ", category='" + category + '\'' +
                ", teamLead='" + teamLead + '\'' +
                '}';
    }
}
