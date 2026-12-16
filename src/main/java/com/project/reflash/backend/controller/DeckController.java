package com.project.reflash.backend.controller;


import com.project.reflash.backend.auth.user_details.StudentUserDetails;
import com.project.reflash.backend.auth.user_details.TeacherUserDetails;
import com.project.reflash.backend.dto.*;
import com.project.reflash.backend.response.ApiResponse;
import com.project.reflash.backend.service.DeckService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Slf4j
@RequestMapping("/api")
public class DeckController {

    private DeckService deckService;

    DeckController(DeckService deckService) {
        this.deckService = deckService;
    }


    @PreAuthorize("hasRole('STUDENT')")
    @GetMapping("/student/decks")
    public ResponseEntity<ApiResponse> getDecksOfStudent(@AuthenticationPrincipal StudentUserDetails student, @RequestParam Integer courseId) {
        List<DeckStudentDto> decks = deckService.getDecksofStudent(student.getId(), courseId);
        return new ResponseEntity<ApiResponse>(new ApiResponse(decks), HttpStatus.OK);
    }


    @PreAuthorize("hasRole('TEACHER')")
    @GetMapping("/teacher/decks")
    public ResponseEntity<ApiResponse> getTeacherDecks(@AuthenticationPrincipal TeacherUserDetails teacher, @RequestParam Integer courseId) {
        DecksTeacherDto decks = deckService.getDecksOfTeacher(teacher.getId(), courseId);
        return new ResponseEntity<ApiResponse>(new ApiResponse(decks), HttpStatus.OK);
    }


    @PreAuthorize("hasRole('TEACHER')")
    @PostMapping("/teacher/empty-deck")
    public ResponseEntity<ApiResponse> createDeck(@RequestBody DeckCreationDto deckCreationDto, @AuthenticationPrincipal TeacherUserDetails teacher) {
        deckService.createDeck(deckCreationDto, teacher.getId());
        return new ResponseEntity<ApiResponse>(new ApiResponse("Deck Created Successfully"), HttpStatus.OK);
    }

    @PreAuthorize("hasRole('TEACHER')")
    @GetMapping("/teacher/deck-full")
    public ResponseEntity<ApiResponse> getDeckForEdit(@RequestParam Integer deckId, @AuthenticationPrincipal TeacherUserDetails teacher) {
        DeckEditDto deckEditDto = deckService.getDeckForEdit(deckId, teacher.getId());
        return ResponseEntity.ok(new ApiResponse(deckEditDto));
    }


    @PreAuthorize("hasRole('TEACHER')")
    @PutMapping("/teacher/edit-deck")
    public ResponseEntity<ApiResponse> resaveDeckWithNewData(@RequestBody DeckEditDto deckEditDto, @AuthenticationPrincipal TeacherUserDetails teacher) {
        deckService.resaveDeckWithNewData(deckEditDto, teacher.getId());
        return ResponseEntity.ok(new ApiResponse("Edit Successful"));
    }

    @PreAuthorize("hasRole('STUDENT')")
    @PostMapping("/student/reset-deck")
    public ResponseEntity<ApiResponse> resetDeck(@RequestParam Integer deckId, @AuthenticationPrincipal StudentUserDetails student) {
        deckService.resetDeck(deckId, student.getId());
        return ResponseEntity.ok(new ApiResponse("Deck Reset Successful"));
    }

    @PreAuthorize("hasRole('STUDENT')")
    @GetMapping("/student/deck-notes")
    public ResponseEntity<ApiResponse> getNotesOfDeck(@RequestParam Integer deckId, @AuthenticationPrincipal StudentUserDetails student) {
        return ResponseEntity.ok(new ApiResponse(deckService.getNotesOfDeckForStudent(deckId, student.getId())));
    }
}
