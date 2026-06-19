package com.narasimha.ai.chat.repository;

import com.narasimha.ai.chat.entity.ConversationContext;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ConversationContextRepository extends JpaRepository<ConversationContext, UUID> {
}
