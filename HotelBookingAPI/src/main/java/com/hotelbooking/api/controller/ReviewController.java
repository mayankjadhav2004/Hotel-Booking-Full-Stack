package com.hotelbooking.api.controller;

import com.hotelbooking.api.dto.ReviewRequest;
import com.hotelbooking.api.dto.ReviewResponse;
import com.hotelbooking.api.security.AppUserPrincipal;
import com.hotelbooking.api.service.ReviewService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
public class ReviewController {
    private final ReviewService reviews;

    public ReviewController(ReviewService reviews) { this.reviews = reviews; }

    @GetMapping("/api/hotels/{hotelId}/reviews")
    public List<ReviewResponse> list(@PathVariable Long hotelId) { return reviews.list(hotelId); }

    @GetMapping("/api/reviews/my")
    public List<ReviewResponse> listForCurrentUser(@AuthenticationPrincipal AppUserPrincipal user) {
        return reviews.listByUser(user.getId());
    }

    @PostMapping("/api/reviews")
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewResponse create(@AuthenticationPrincipal AppUserPrincipal user,
                                 @Valid @RequestBody ReviewRequest request) {
        return reviews.create(user, request);
    }

}
