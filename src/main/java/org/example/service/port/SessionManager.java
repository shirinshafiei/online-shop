package org.example.service.port;

import org.example.model.User;

/** What only the login / logout use cases (and the data seeder) may do with the session. */
public interface SessionManager {

    void login(User user);

    void logout();
}
