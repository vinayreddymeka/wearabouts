package com.wearabouts.place;

// The JSON body of POST /places: {"name": "...", "category": "CAFE", "city": "..."}.
// A separate record (a DTO) so clients can't send an id or a status: the server sets those.
// Validation (@NotBlank, @NotNull) comes on Day 5.
public record CreatePlaceRequest(String name, Category category, String city) {
}
