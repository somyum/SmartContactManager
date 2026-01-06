package com.smartcontact.manager.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.smartcontact.manager.dto.ContactCreateRequest;
import com.smartcontact.manager.dto.ContactResponse;
import com.smartcontact.manager.dto.ContactUpdateRequest;
import com.smartcontact.manager.service.ContactService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/contacts")
@CrossOrigin(origins = "*") 
public class ContactController {

    private final ContactService contactService;

    public ContactController(ContactService contactService) {
        this.contactService = contactService;
    }

    /**
     * Create a new contact
     */
    @PostMapping
    public ResponseEntity<ContactResponse> createContact(
            @Valid @RequestBody ContactCreateRequest request) {
        ContactResponse response = contactService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Get a contact by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<ContactResponse> getContact(@PathVariable Long id) {
        ContactResponse response = contactService.get(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Get all contacts with pagination
     */
    @GetMapping
    public ResponseEntity<Page<ContactResponse>> getAllContacts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "ASC") String sortDirection) {
        
        Sort.Direction direction = Sort.Direction.fromString(sortDirection);
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));
        
        Page<ContactResponse> contacts = contactService.getAll(pageable);
        return ResponseEntity.ok(contacts);
    }

    /**
     * Search contacts
     */
    @GetMapping("/search")
    public ResponseEntity<Page<ContactResponse>> searchContacts(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "name"));
        Page<ContactResponse> contacts = contactService.search(query, pageable);
        return ResponseEntity.ok(contacts);
    }

    /**
     * Get favorite contacts
     */
    @GetMapping("/favorites")
    public ResponseEntity<Page<ContactResponse>> getFavoriteContacts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "name"));
        Page<ContactResponse> contacts = contactService.getFavorites(pageable);
        return ResponseEntity.ok(contacts);
    }

    /**
     * Update a contact
     */
    @PutMapping("/{id}")
    public ResponseEntity<ContactResponse> updateContact(
            @PathVariable Long id,
            @Valid @RequestBody ContactUpdateRequest request) {
        ContactResponse response = contactService.update(id, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Delete a contact
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteContact(@PathVariable Long id) {
        contactService.delete(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Toggle favorite status
     */
    @PatchMapping("/{id}/favorite")
    public ResponseEntity<ContactResponse> toggleFavorite(@PathVariable Long id) {
        ContactResponse response = contactService.toggleFavorite(id);
        return ResponseEntity.ok(response);
    }
}