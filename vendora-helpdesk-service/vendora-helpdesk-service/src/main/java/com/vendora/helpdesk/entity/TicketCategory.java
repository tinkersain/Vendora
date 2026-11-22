package com.vendora.helpdesk.entity;

/**
 * ============================================================================
 * TICKET CATEGORY ENUM
 * ============================================================================
 * 
 * ROLE & PURPOSE:
 * ----------------------------------------------------------------------------
 * Categorizes campus facility issues into distinct technical domains so they
 * can be filtered and routed to appropriate maintenance technicians.
 * ============================================================================
 */
public enum TicketCategory {
    // Electrical issues (switchboards, lights, fans, power sockets)
    ELECTRICAL,

    // Water, drainage, pipes, taps, and washroom fixtures
    PLUMBING,

    // Desks, chairs, podiums, cupboards, doors, and classroom furniture
    FURNITURE,

    // Campus Wi-Fi connectivity, LAN ports, and network equipment
    INTERNET_WIFI,

    // Projectors, science lab devices, computers, sensors, oscilloscopes
    LAB_EQUIPMENT,

    // Waste disposal, cleanliness, pest control, and campus sanitation
    SANITATION,

    // Air conditioners, ventilation systems, and central cooling units
    AC_COOLING,

    // General maintenance issues not covered by above categories
    OTHER
}
