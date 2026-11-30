package com.researchpilot.researchpilot.conversation.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.researchpilot.researchpilot.conversation.entity.Message;

public interface MessageRepository extends JpaRepository<Message, Long> {
    List<Message> findAllByConversationIdOrderByCreatedAtAsc(Long conversationId);
}