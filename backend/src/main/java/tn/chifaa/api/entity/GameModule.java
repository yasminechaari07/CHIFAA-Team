package tn.chifaa.api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Table game_modules : modules éducatifs (jeux / quiz). */
@Entity
@Table(name = "game_modules")
public class GameModule {

    /** Format 'GM-01', attribué par l'application. */
    @Id
    @Column(name = "module_id")
    private String moduleId;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "topic", nullable = false)
    private String topic;

    @Column(name = "active", nullable = false)
    private Boolean active = true;

    public String getModuleId() { return moduleId; }
    public void setModuleId(String moduleId) { this.moduleId = moduleId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }

    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
}
