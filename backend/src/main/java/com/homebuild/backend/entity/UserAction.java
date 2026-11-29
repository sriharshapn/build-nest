package com.homebuild.backend.entity;

import jakarta.persistence.*;

@Entity
@Table(
    name = "user_actions",
    uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "design_id", "kind"})
)
public class UserAction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "design_id", nullable = false)
    private Long designId;

    @Column(nullable = false, length = 20)
    private String kind; // "save" or "like"

    public UserAction() {}

    public UserAction(Long userId, Long designId, String kind) {
        this.userId = userId;
        this.designId = designId;
        this.kind = kind;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getDesignId() { return designId; }
    public void setDesignId(Long designId) { this.designId = designId; }
    public String getKind() { return kind; }
    public void setKind(String kind) { this.kind = kind; }
}
