package com.wearabouts.place;

import jakarta.validation.constraints.NotNull;

public record ChangeStatusRequest(@NotNull PlaceStatus status) {
}
