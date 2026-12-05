package org.example.service.port;

import org.example.model.User;

/** What the use-case services need to know about the person who is using the program. */
public interface CurrentUserProvider {

    boolean isLoggedIn();

    /** Returns the logged-in user, or null when nobody is logged in. */
    User getCurrentUser();

    /** Throws AuthenticationException when nobody is logged in. */
    User requireLogin();

    /** Throws AuthenticationException / AccessDeniedException unless an admin is logged in. */
    User requireAdmin();
}
