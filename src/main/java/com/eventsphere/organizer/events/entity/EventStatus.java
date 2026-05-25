package com.eventsphere.organizer.events.entity;

/**
 * Lifecycle states of a published event.
 * <ul>
 *   <li>DRAFT            — organizer is still editing</li>
 *   <li>PENDING_APPROVAL — submitted to Tenant Admin for review</li>
 *   <li>PUBLISHED        — approved and visible to attendees</li>
 *   <li>REJECTED         — rejected by Tenant Admin</li>
 * </ul>
 */
public enum EventStatus {
    DRAFT,
    PENDING_APPROVAL,
    PUBLISHED,
    REJECTED
}
