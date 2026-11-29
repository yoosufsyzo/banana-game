/*
 * Banana Game – SessionService.java
 * SESSION MANAGEMENT (VIRTUAL IDENTITY).
 *
 * How it works:
 *  1. After a correct login we create a server-side session and store the player's id in it.
 *  2. The server sends the browser a cookie, BANANA_SESSION, holding only a random session ID.
 *     It is HttpOnly (JavaScript can't read it) and SameSite=Lax (see application.properties).
 *  3. The browser sends the cookie back with every request, so we know who it is.
 *  4. Logout (or 30 minutes without activity) destroys the session.
 *
 * CIS046-3 Software for Enterprise
 * Code written with help from Claude (AI assistant, Anthropic) and reviewed by the student.
 */
package com.bananagame.auth;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.bananagame.common.ApiException;
import com.bananagame.user.User;
import com.bananagame.user.UserRepository;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Service
public class SessionService {

    private static final String USER_ID = "userId";

    private final UserRepository users;

    public SessionService(UserRepository users) {
        this.users = users;
    }

    // Log the player in. We always throw away any old session and make a NEW one,
    // so the session ID changes at login. This stops "session fixation" attacks,
    // where an attacker plants a session ID in your browser before you log in.
    public void start(HttpServletRequest request, User user) {
        HttpSession oldSession = request.getSession(false);
        if (oldSession != null) {
            oldSession.invalidate();
        }
        HttpSession session = request.getSession(true);
        session.setAttribute(USER_ID, user.getId());
    }

    public void end(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }

    // Who is logged in? Throws 401 if nobody (or the session expired).
    public User requireUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        Object userId = (session == null) ? null : session.getAttribute(USER_ID);
        if (!(userId instanceof Long id)) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Your session has expired. Please log in again.");
        }
        return users.findById(id).orElseThrow(() ->
                new ApiException(HttpStatus.UNAUTHORIZED, "Your session has expired. Please log in again."));
    }

    // Only for admin pages. 401 if not logged in, 403 if logged in but not an admin.
    public User requireAdmin(HttpServletRequest request) {
        User user = requireUser(request);
        if (!user.isAdmin()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Only admins can do that.");
        }
        return user;
    }
}
