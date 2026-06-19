package com.narasimha.ai.chat.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "conversation_contexts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConversationContext {

    @Id
    private UUID id; // shares the conversation ID

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "conversation_id")
    private Conversation conversation;

    @Column(name = "last_intent")
    private String lastIntent;

    @Column(name = "current_filters", columnDefinition = "TEXT")
    private String currentFilters;

    @Column(name = "previous_filters", columnDefinition = "TEXT")
    private String previousFilters;

    @Column(name = "recent_search_results", columnDefinition = "TEXT")
    private String recentSearchResults;

    @Column(name = "comparison_targets", columnDefinition = "TEXT")
    private String comparisonTargets;

    @Column(name = "selected_property", columnDefinition = "TEXT")
    private String selectedProperty;

    @Column(name = "follow_up_state")
    private String followUpState;

    @Column(name = "summary", columnDefinition = "TEXT")
    private String summary;

    @Column(name = "last_updated", nullable = false)
    private LocalDateTime lastUpdated;

    @PrePersist
    @PreUpdate
    protected void onUpdate() {
        this.lastUpdated = LocalDateTime.now();
    }
}
