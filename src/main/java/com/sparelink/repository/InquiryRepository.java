package com.sparelink.repository;

import com.sparelink.model.InquiryMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InquiryRepository extends JpaRepository<InquiryMessage, Long> {

    List<InquiryMessage> findByRecipientIdOrderByCreatedAtDesc(Long recipientId);

    List<InquiryMessage> findBySenderIdOrderByCreatedAtDesc(Long senderId);

    List<InquiryMessage> findByProductIdOrderByCreatedAtAsc(Long productId);

    @Query("SELECT m FROM InquiryMessage m WHERE " +
           "(m.sender.id = :userId1 AND m.recipient.id = :userId2) OR " +
           "(m.sender.id = :userId2 AND m.recipient.id = :userId1) " +
           "ORDER BY m.createdAt ASC")
    List<InquiryMessage> findConversation(@Param("userId1") Long userId1, @Param("userId2") Long userId2);

    long countByRecipientIdAndIsReadFalse(Long recipientId);
}
