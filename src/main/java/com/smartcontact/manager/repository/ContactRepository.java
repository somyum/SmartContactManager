package com.smartcontact.manager.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.smartcontact.manager.domain.entity.Contact;

@Repository
public interface ContactRepository extends JpaRepository<Contact, Long> {
    
    
    Optional<Contact> findByIdAndOwnerId(Long id, Long ownerId);
    
    
    Page<Contact> findByOwnerId(Long ownerId, Pageable pageable);
    
    
    Page<Contact> findByOwnerIdAndFavoriteTrue(Long ownerId, Pageable pageable);
    
    
    Page<Contact> findByOwnerIdAndNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
        Long ownerId, String name, String email, Pageable pageable);
    
    
    boolean existsByEmailAndOwnerId(String email, Long ownerId);
    
    
    boolean existsByEmailAndOwnerIdAndIdNot(String email, Long ownerId, Long excludeId);
    
    
    long countByOwnerId(Long ownerId);
}