/*
 * Banana Game – UserRole.java
 * ROLES: what a player is allowed to do. USER = normal player. ADMIN = can see the admin pages.
 * The server always gives new accounts USER. ADMIN is only set by hand in the database
 * (see the README/report), so nobody can make themselves an admin through the website.
 *
 * CIS046-3 Software for Enterprise
 * Code written with help from Claude (AI assistant, Anthropic) and reviewed by the student.
 */
package com.bananagame.user;

public enum UserRole {
    USER,
    ADMIN
}
