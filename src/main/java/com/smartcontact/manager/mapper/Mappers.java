package com.smartcontact.manager.mapper;

import java.time.format.DateTimeFormatter;

import com.smartcontact.manager.domain.entity.Contact;
import com.smartcontact.manager.domain.entity.User;
import com.smartcontact.manager.dto.ContactResponse;
import com.smartcontact.manager.dto.UserResponse;

public class Mappers {
    
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
    
    public static ContactResponse toContactResponse(Contact contact) {
        ContactResponse response = new ContactResponse();
        response.setId(contact.getId());
        response.setName(contact.getName());
        response.setEmail(contact.getEmail());
        response.setPhone(contact.getPhone());
        response.setDescription(contact.getDescription());
        response.setAddress(contact.getAddress());
        response.setProfileImage(contact.getProfileImage());
        response.setFavorite(contact.isFavorite());
        response.setCreatedAt(contact.getCreatedAt() != null ? 
            contact.getCreatedAt().format(FORMATTER) : null);
        response.setUpdatedAt(contact.getUpdatedAt() != null ? 
            contact.getUpdatedAt().format(FORMATTER) : null);
        return response;
    }
    
    public static UserResponse toUserResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setName(user.getFullName()); // User has getFullName()
        response.setEmail(user.getEmail());
        response.setEnabled(user.isEnabled());
        
        
        return response;
    }
}