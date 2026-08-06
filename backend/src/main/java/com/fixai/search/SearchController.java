package com.fixai.search;

import com.fixai.dto.common.ApiResponse;
import com.fixai.search.dto.SessionSearchRequest;
import com.fixai.search.dto.SessionSearchResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
public class SearchController {

    private final SearchService searchService;

    @GetMapping
    public ResponseEntity<ApiResponse<SessionSearchResponse>> searchSessions(@ModelAttribute SessionSearchRequest request) {
        SessionSearchResponse response = searchService.searchSessions(request);
        return ResponseEntity.ok(ApiResponse.ok("Search results fetched successfully", response));
    }
}
