package com.smartcontact.manager.service;

import com.smartcontact.manager.domain.entity.Contact;
import com.smartcontact.manager.domain.entity.User;
import com.smartcontact.manager.dto.*;
import com.smartcontact.manager.exception.*;
import com.smartcontact.manager.mapper.Mappers;
import com.smartcontact.manager.repository.ContactRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@Service
@Transactional(readOnly = true)
public class ContactService {

    private static final Logger log = LoggerFactory.getLogger(ContactService.class);
    
    private final ContactRepository contactRepository;

    public ContactService(ContactRepository contactRepository) {
        this.contactRepository = contactRepository;
    }

    /**
     * Get the current authenticated user
     */
    private User currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        
        if (auth == null || !auth.isAuthenticated()) {
            throw new UnauthorizedException("User not authenticated");
        }
        
        Object principal = auth.getPrincipal();
        
        if (principal instanceof User) {
            return (User) principal;
        }
        
        throw new UnauthorizedException("Invalid authentication principal type");
    }

    /**
     * Verify that the contact belongs to the current user
     */
    private void verifyOwnership(Contact contact) {
        User currentUser = currentUser();
        
        if (!Objects.equals(contact.getOwner().getId(), currentUser.getId())) {
            log.warn("User {} attempted to access contact {} owned by user {}", 
                currentUser.getId(), contact.getId(), contact.getOwner().getId());
            throw new UnauthorizedException("You don't have permission to access this contact");
        }
    }

    /**
     * Create a new contact
     */
    @PreAuthorize("isAuthenticated()")
    @Transactional
    public ContactResponse create(ContactCreateRequest req) {
        User owner = currentUser();
        
        // Check for duplicate email for this user
        if (contactRepository.existsByEmailAndOwnerId(req.getEmail(), owner.getId())) {
            throw new DuplicateContactException("A contact with this email already exists");
        }
        
        Contact contact = new Contact();
        contact.setName(req.getName());
        contact.setEmail(req.getEmail());
        contact.setPhone(req.getPhone());
        contact.setDescription(req.getDescription());
        contact.setAddress(req.getAddress());
        contact.setProfileImage(req.getProfileImage());
        contact.setFavorite(req.isFavorite());
        contact.setOwner(owner);
        
        contact = contactRepository.save(contact);
        
        log.info("User {} created contact id={}, email={}", 
            owner.getId(), contact.getId(), contact.getEmail());
        
        return Mappers.toContactResponse(contact);
    }

    /**
     * Get a single contact by ID
     */
    @PreAuthorize("isAuthenticated()")
    public ContactResponse get(Long id) {
        Objects.requireNonNull(id, "Contact ID must not be null");
        
        User owner = currentUser();
        
        Contact contact = contactRepository.findByIdAndOwnerId(id, owner.getId())
            .orElseThrow(() -> new ContactNotFoundException(id));
        
        return Mappers.toContactResponse(contact);
    }

    /**
     * Get all contacts for the current user with pagination
     */
    @PreAuthorize("isAuthenticated()")
    public Page<ContactResponse> getAll(Pageable pageable) {
        User owner = currentUser();
        
        return contactRepository.findByOwnerId(owner.getId(), pageable)
            .map(Mappers::toContactResponse);
    }

    /**
     * Search contacts by name or email
     */
    @PreAuthorize("isAuthenticated()")
    public Page<ContactResponse> search(String query, Pageable pageable) {
        User owner = currentUser();
        
        return contactRepository.findByOwnerIdAndNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
            owner.getId(), query, query, pageable)
            .map(Mappers::toContactResponse);
    }

    /**
     * Get favorite contacts
     */
    @PreAuthorize("isAuthenticated()")
    public Page<ContactResponse> getFavorites(Pageable pageable) {
        User owner = currentUser();
        
        return contactRepository.findByOwnerIdAndFavoriteTrue(owner.getId(), pageable)
            .map(Mappers::toContactResponse);
    }

    /**
     * Update a contact
     */
    @PreAuthorize("isAuthenticated()")
    @Transactional
    public ContactResponse update(Long id, ContactUpdateRequest req) {
        Objects.requireNonNull(id, "Contact ID must not be null");
        
        User owner = currentUser();
        
        Contact contact = contactRepository.findByIdAndOwnerId(id, owner.getId())
            .orElseThrow(() -> new ContactNotFoundException(id));
        
        // Check for duplicate email if email is being changed
        if (req.getEmail() != null && !req.getEmail().equals(contact.getEmail())) {
            if (contactRepository.existsByEmailAndOwnerIdAndIdNot(req.getEmail(), owner.getId(), id)) {
                throw new DuplicateContactException("A contact with this email already exists");
            }
            contact.setEmail(req.getEmail());
        }
        
        // Update only provided fields
        if (req.getName() != null) {
            contact.setName(req.getName());
        }
        if (req.getPhone() != null) {
            contact.setPhone(req.getPhone());
        }
        if (req.getDescription() != null) {
            contact.setDescription(req.getDescription());
        }
        if (req.getAddress() != null) {
            contact.setAddress(req.getAddress());
        }
        if (req.getProfileImage() != null) {
            contact.setProfileImage(req.getProfileImage());
        }
        if (req.getFavorite() != null) {
            contact.setFavorite(req.getFavorite());
        }
        
        contact = contactRepository.save(contact);
        
        log.info("User {} updated contact id={}", owner.getId(), contact.getId());
        
        return Mappers.toContactResponse(contact);
    }

    /**
     * Delete a contact
     */
    @PreAuthorize("isAuthenticated()")
    @Transactional
    public void delete(Long id) {
        Objects.requireNonNull(id, "Contact ID must not be null");
        
        User owner = currentUser();
        
        Contact contact = contactRepository.findByIdAndOwnerId(id, owner.getId())
            .orElseThrow(() -> new ContactNotFoundException(id));
        
        contactRepository.delete(contact);
        
        log.info("User {} deleted contact id={}", owner.getId(), contact.getId());
    }

    /**
     * Toggle favorite status
     */
    @PreAuthorize("isAuthenticated()")
    @Transactional
    public ContactResponse toggleFavorite(Long id) {
        Objects.requireNonNull(id, "Contact ID must not be null");
        
        User owner = currentUser();
        
        Contact contact = contactRepository.findByIdAndOwnerId(id, owner.getId())
            .orElseThrow(() -> new ContactNotFoundException(id));
        
        contact.setFavorite(!contact.isFavorite());
        contact = contactRepository.save(contact);
        
        log.info("User {} toggled favorite for contact id={} to {}", 
            owner.getId(), contact.getId(), contact.isFavorite());
        
        return Mappers.toContactResponse(contact);
    }
}