package com.hcl.jfs27.ticket.controller;

import java.util.Set;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

final class ListOptions {
    private static final Set<String> FIELDS = Set.of("id", "title", "status", "priority", "createdAt");

    static Pageable parse(Integer page, Integer size, String sort) {
        int index = page == null ? 0 : page;
        int limit = size == null ? 20 : size;
        if (index < 0 || limit < 1 || limit > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Page must be non-negative and size must be 1 to 100");
        }
        String[] parts = sort.split(",", -1);
        if (!FIELDS.contains(parts[0]) || parts.length > 2 ||
                (parts.length == 2 && Sort.Direction.fromOptionalString(parts[1]).isEmpty())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid sort field or direction");
        }
        Sort.Direction direction = parts.length == 2 ? Sort.Direction.fromString(parts[1]) : Sort.Direction.ASC;
        Sort order = Sort.by(direction, parts[0]);
        if (!parts[0].equals("id")) order = order.and(Sort.by("id"));
        return page == null && size == null ? Pageable.unpaged(order) : PageRequest.of(index, limit, order);
    }
}
