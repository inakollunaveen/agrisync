package com.agrisync.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "districts", uniqueConstraints = @UniqueConstraint(columnNames = {"state_id", "name"}))
public class District extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "state_id", nullable = false)
    private State state;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public State getState() { return state; }
    public void setState(State state) { this.state = state; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
