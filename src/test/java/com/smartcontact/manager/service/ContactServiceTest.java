package com.smartcontact.manager.service;

import com.smartcontact.manager.domain.entity.Contact;
import com.smartcontact.manager.domain.entity.User;
import com.smartcontact.manager.dto.Dtos;
import com.smartcontact.manager.exception.Exceptions;
import com.smartcontact.manager.mapper.Mappers;
import com.smartcontact.manager.repository.ContactRepository;
import org.junit.jupiter.api.*;
import org.mockito.*;
import org.mockito.stubbing.Answer;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ContactServiceTest {

    @Captor
    private ArgumentCaptor<Contact> contactCaptor;

    @Mock
    private ContactRepository contactRepository;

    @InjectMocks
    private ContactService contactService;

    private AutoCloseable mocks;

    private User userPrincipal;

    @BeforeEach
    void setUp() {
        mocks = MockitoAnnotations.openMocks(this);
        userPrincipal = new User();
        userPrincipal.setId(42L);
        Authentication authentication = mock(Authentication.class);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(userPrincipal);
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
    }

    @AfterEach
    void tearDown() throws Exception {
        SecurityContextHolder.clearContext();
        mocks.close();
    }

    @Test
    void shouldThrowUnauthorized_whenNoAuthenticationPresent() {
        SecurityContextHolder.clearContext();
        assertThrows(Exceptions.UnauthorizedException.class, () -> contactService.get(1L));
    }

    @Test
    void shouldThrowUnauthorized_whenPrincipalIsNotUser() {
        Authentication authentication = mock(Authentication.class);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn("not-a-user");
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);

        assertThrows(Exceptions.UnauthorizedException.class, () -> contactService.delete(1L));
    }

    @Test
    void shouldCreateContact_forAuthenticatedUser_andReturnResponse() {
        Dtos.ContactCreateRequest req = new Dtos.ContactCreateRequest(
                "John Doe", "john@example.com", "1234567890", "123 St", "notes", true
        );

        Contact toSave = new Contact();
        toSave.setId(null);
        toSave.setOwner(userPrincipal);

        Contact saved = new Contact();
        saved.setId(100L);
        saved.setOwner(userPrincipal);

        Dtos.ContactResponse resp = new Dtos.ContactResponse(
                100L, "John Doe", "john@example.com", "1234567890", "123 St", "notes", true,
                LocalDateTime.now(), LocalDateTime.now()
        );

        try (MockedStatic<Mappers> m = mockStatic(Mappers.class)) {
            // applyCreate mutates entity; we don't need to validate fields here beyond being called
            m.when(() -> Mappers.applyCreate(any(Contact.class), eq(req))).thenAnswer((Answer<Void>) invocation -> null);
            when(contactRepository.save(any(Contact.class))).thenReturn(saved);
            m.when(() -> Mappers.toContactResponse(saved)).thenReturn(resp);

            Dtos.ContactResponse out = contactService.create(req);

            assertNotNull(out);
            assertEquals(100L, out.id());
            // Verify owner was set and repository save invoked
            ArgumentCaptor<Contact> captor = ArgumentCaptor.forClass(Contact.class);
            verify(contactRepository).save(captor.capture());
            assertSame(userPrincipal, captor.getValue().getOwner());

            m.verify(() -> Mappers.applyCreate(any(Contact.class), eq(req)));
            m.verify(() -> Mappers.toContactResponse(saved));
        }
    }

    @Test
    void shouldGetContact_forOwner() {
        Contact found = new Contact();
        found.setId(200L);
        found.setOwner(userPrincipal);
        when(contactRepository.findByIdAndOwner(200L, userPrincipal)).thenReturn(Optional.of(found));

        Dtos.ContactResponse resp = new Dtos.ContactResponse(
                200L, "Jane", null, null, null, null, false,
                LocalDateTime.now(), LocalDateTime.now()
        );

        try (MockedStatic<Mappers> m = mockStatic(Mappers.class)) {
            m.when(() -> Mappers.toContactResponse(found)).thenReturn(resp);

            Dtos.ContactResponse out = contactService.get(200L);
            assertEquals(200L, out.id());
            verify(contactRepository).findByIdAndOwner(200L, userPrincipal);
            m.verify(() -> Mappers.toContactResponse(found));
        }
    }

    @Test
    void shouldThrowNotFound_whenGetContactMissingOrNotOwned() {
        when(contactRepository.findByIdAndOwner(999L, userPrincipal)).thenReturn(Optional.empty());
        assertThrows(Exceptions.NotFoundException.class, () -> contactService.get(999L));
    }

    @Test
    void shouldUpdateContact_forOwner_andReturnResponse() {
        Dtos.ContactUpdateRequest req = new Dtos.ContactUpdateRequest(
                "New Name", "new@example.com", null, null, null, false
        );

        Contact existing = new Contact();
        existing.setId(300L);
        existing.setOwner(userPrincipal);

        when(contactRepository.findByIdAndOwner(300L, userPrincipal)).thenReturn(Optional.of(existing));

        Contact saved = new Contact();
        saved.setId(300L);
        saved.setOwner(userPrincipal);

        Dtos.ContactResponse resp = new Dtos.ContactResponse(
                300L, "New Name", "new@example.com", null, null, null, false,
                LocalDateTime.now(), LocalDateTime.now()
        );

        try (MockedStatic<Mappers> m = mockStatic(Mappers.class)) {
            m.when(() -> Mappers.applyUpdate(existing, req)).thenAnswer((Answer<Void>) invocation -> null);
            when(contactRepository.save(existing)).thenReturn(saved);
            m.when(() -> Mappers.toContactResponse(saved)).thenReturn(resp);

            Dtos.ContactResponse out = contactService.update(300L, req);
            assertEquals(300L, out.id());
            assertSame(userPrincipal, existing.getOwner());
            verify(contactRepository).findByIdAndOwner(300L, userPrincipal);
            verify(contactRepository).save(existing);
            m.verify(() -> Mappers.applyUpdate(existing, req));
            m.verify(() -> Mappers.toContactResponse(saved));
        }
    }

    @Test
    void shouldThrowNotFound_whenUpdateMissing() {
        Dtos.ContactUpdateRequest req = new Dtos.ContactUpdateRequest(
                "New Name", null, null, null, null, null
        );
        when(contactRepository.findByIdAndOwner(123L, userPrincipal)).thenReturn(Optional.empty());
        assertThrows(Exceptions.NotFoundException.class, () -> contactService.update(123L, req));
    }

    @Test
    void shouldDeleteContact_forOwner() {
        Contact existing = new Contact();
        existing.setId(400L);
        existing.setOwner(userPrincipal);
        when(contactRepository.findByIdAndOwner(400L, userPrincipal)).thenReturn(Optional.of(existing));

        contactService.delete(400L);

        verify(contactRepository).findByIdAndOwner(400L, userPrincipal);
        verify(contactRepository).delete(existing);
    }

    @Test
    void shouldThrowNotFound_whenDeleteMissing() {
        when(contactRepository.findByIdAndOwner(401L, userPrincipal)).thenReturn(Optional.empty());
        assertThrows(Exceptions.NotFoundException.class, () -> contactService.delete(401L));
    }

    @Test
    void shouldValidateNonNullArguments() {
        assertThrows(NullPointerException.class, () -> contactService.get(null));
        assertThrows(NullPointerException.class, () -> contactService.create(null));
        assertThrows(NullPointerException.class, () -> contactService.update(1L, null));
        assertThrows(NullPointerException.class, () -> contactService.update(null, new Dtos.ContactUpdateRequest("n", null, null, null, null, null)));
        assertThrows(NullPointerException.class, () -> contactService.delete(null));
    }

    @Test
    void shouldSetOwnerOnlyOnce_onCreate_evenIfMapperMutatesOwner() {
        Dtos.ContactCreateRequest req = new Dtos.ContactCreateRequest(
                "A", null, null, null, null, false
        );

        Contact saved = new Contact();
        saved.setId(77L);
        saved.setOwner(userPrincipal);

        try (MockedStatic<Mappers> m = mockStatic(Mappers.class)) {
            m.when(() -> Mappers.applyCreate(any(Contact.class), eq(req))).thenAnswer(inv -> {
                Contact c = inv.getArgument(0);
                // Simulate accidental override by mapper
                c.setOwner(new User());
                return null;
            });
            when(contactRepository.save(any(Contact.class))).thenAnswer(inv -> inv.getArgument(0));
            m.when(() -> Mappers.toContactResponse(any(Contact.class))).thenReturn(new Dtos.ContactResponse(
                    77L, "A", null, null, null, null, false, LocalDateTime.now(), LocalDateTime.now()
            ));

            Dtos.ContactResponse out = contactService.create(req);
            assertNotNull(out);

            ArgumentCaptor<Contact> captor = ArgumentCaptor.forClass(Contact.class);
            verify(contactRepository).save(captor.capture());
            // Service sets owner after applyCreate; ensure it's the authenticated user
            assertSame(userPrincipal, captor.getValue().getOwner());
        }
    }

    @Test
    void shouldResetOwner_onUpdate_evenIfMapperMutatesOwner() {
        Dtos.ContactUpdateRequest req = new Dtos.ContactUpdateRequest("B", null, null, null, null, null);

        Contact existing = new Contact();
        existing.setId(88L);
        existing.setOwner(userPrincipal);

        when(contactRepository.findByIdAndOwner(88L, userPrincipal)).thenReturn(Optional.of(existing));
        when(contactRepository.save(any(Contact.class))).thenAnswer(inv -> inv.getArgument(0));

        try (MockedStatic<Mappers> m = mockStatic(Mappers.class)) {
            m.when(() -> Mappers.applyUpdate(eq(existing), eq(req))).thenAnswer(inv -> {
                // Simulate mapper accidentally changing owner
                existing.setOwner(new User());
                return null;
            });
            m.when(() -> Mappers.toContactResponse(any(Contact.class))).thenReturn(new Dtos.ContactResponse(
                    88L, "B", null, null, null, null, false, LocalDateTime.now(), LocalDateTime.now()
            ));

            Dtos.ContactResponse out = contactService.update(88L, req);
            assertNotNull(out);

            ArgumentCaptor<Contact> captor = ArgumentCaptor.forClass(Contact.class);
            verify(contactRepository).save(captor.capture());
            assertSame(userPrincipal, captor.getValue().getOwner());
        }
    }

    @Test
    void shouldLogOnCreate_update_andDelete() {
        // We cannot easily assert logger output without a logging appender; instead ensure flow reaches save/delete
        Dtos.ContactCreateRequest createReq = new Dtos.ContactCreateRequest("n", null, null, null, null, null);
        Dtos.ContactUpdateRequest updateReq = new Dtos.ContactUpdateRequest("n2", null, null, null, null, null);

        try (MockedStatic<Mappers> m = mockStatic(Mappers.class)) {
            // create
            m.when(() -> Mappers.applyCreate(any(Contact.class), eq(createReq))).thenAnswer((Answer<Void>) inv -> null);
            when(contactRepository.save(any(Contact.class))).thenAnswer(inv -> {
                Contact c = inv.getArgument(0);
                c.setId(501L);
                return c;
            });
            m.when(() -> Mappers.toContactResponse(any(Contact.class))).thenReturn(new Dtos.ContactResponse(
                    501L, "n", null, null, null, null, false, LocalDateTime.now(), LocalDateTime.now()
            ));
            contactService.create(createReq);
            verify(contactRepository, atLeastOnce()).save(any(Contact.class));

            // update
            Contact existing = new Contact();
            existing.setId(601L);
            existing.setOwner(userPrincipal);
            when(contactRepository.findByIdAndOwner(601L, userPrincipal)).thenReturn(Optional.of(existing));
            m.when(() -> Mappers.applyUpdate(existing, updateReq)).thenAnswer((Answer<Void>) inv -> null);
            m.when(() -> Mappers.toContactResponse(existing)).thenReturn(new Dtos.ContactResponse(
                    601L, "n2", null, null, null, null, false, LocalDateTime.now(), LocalDateTime.now()
            ));
            contactService.update(601L, updateReq);
            verify(contactRepository, atLeast(2)).save(any(Contact.class));

            // delete
            Contact toDelete = new Contact();
            toDelete.setId(701L);
            toDelete.setOwner(userPrincipal);
            when(contactRepository.findByIdAndOwner(701L, userPrincipal)).thenReturn(Optional.of(toDelete));
            contactService.delete(701L);
            verify(contactRepository).delete(toDelete);
        }
    }

    @Test
    void shouldThrowUnauthorized_whenAuthenticationIsUnauthenticated() {
        Authentication authentication = mock(Authentication.class);
        when(authentication.isAuthenticated()).thenReturn(false);
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);

        assertThrows(Exceptions.UnauthorizedException.class, () -> contactService.create(new Dtos.ContactCreateRequest("x", null, null, null, null, null)));
    }

    @Test
    void shouldPropagateRepositoryDelete_ofFoundEntity() {
        Contact existing = new Contact();
        existing.setId(901L);
        existing.setOwner(userPrincipal);
        when(contactRepository.findByIdAndOwner(901L, userPrincipal)).thenReturn(Optional.of(existing));

        contactService.delete(901L);

        verify(contactRepository).delete(existing);
        verify(contactRepository, never()).deleteById(anyLong());
    }
}
