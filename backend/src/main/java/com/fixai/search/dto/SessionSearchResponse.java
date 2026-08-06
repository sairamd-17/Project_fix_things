package com.fixai.search.dto;

import com.fixai.session.dto.SessionResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SessionSearchResponse {
    private List<SessionResponse> sessions;
    private Integer totalResults;
}
