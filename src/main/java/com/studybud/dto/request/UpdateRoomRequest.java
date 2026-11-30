
package com.studybud.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.List;

public class UpdateRoomRequest {

    private String name;
    private String description;
    private List<Long> topics;

    private boolean nameProvided;
    private boolean descriptionProvided;
    private boolean topicsProvided;

    @JsonProperty("name")
    public void setName(String name) {
        this.nameProvided = true;
        this.name = name;
    }

    @JsonProperty("description")
    public void setDescription(String description) {
        this.descriptionProvided = true;
        this.description = description;
    }

    @JsonProperty("topics")
    public void setTopics(List<Long> topics) {
        this.topicsProvided = true;
        this.topics = topics;
    }

    @JsonIgnore
    public String getName() {
        return name;
    }

    @JsonIgnore
    public String getDescription() {
        return description;
    }

    @JsonIgnore
    public List<Long> getTopics() {
        return topics;
    }

    @JsonIgnore
    public boolean isNameProvided() {
        return nameProvided;
    }

    @JsonIgnore
    public boolean isDescriptionProvided() {
        return descriptionProvided;
    }

    @JsonIgnore
    public boolean isTopicsProvided() {
        return topicsProvided;
    }
}
