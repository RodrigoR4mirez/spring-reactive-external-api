package com.example.externalapi.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Domain User Model.
 * Agnostic of external JSON structure.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {
    private Long id;
    private String name;
    private String email;
    // We add 'source' to demonstrate data enrichment from headers
    private String source;
}
