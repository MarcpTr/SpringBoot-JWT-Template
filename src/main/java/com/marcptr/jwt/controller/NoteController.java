package com.marcptr.jwt.controller;


import com.marcptr.jwt.dto.common.ApiResponse;
import com.marcptr.jwt.dto.request.NoteRequest;
import com.marcptr.jwt.dto.response.NoteResponse;
import com.marcptr.jwt.model.User;
import com.marcptr.jwt.service.NoteService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/notes")
@RequiredArgsConstructor
@CrossOrigin
public class NoteController {

    private final NoteService noteService;

    @PostMapping
    public ResponseEntity<ApiResponse<NoteResponse>> createNote(@Valid @RequestBody NoteRequest request,
                                           @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ApiResponse.ok(noteService.createNote(request, user)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<NoteResponse>>> getUserNotes(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ApiResponse.ok(noteService.getUserNotes(user)));
    }
}