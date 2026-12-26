package com.hotelbooking.api.service.impl;

import com.hotelbooking.api.dto.ReviewRequest;
import com.hotelbooking.api.dto.ReviewResponse;
import com.hotelbooking.api.entity.Hotel;
import com.hotelbooking.api.entity.Review;
import com.hotelbooking.api.exception.ResourceNotFoundException;
import com.hotelbooking.api.exception.UnauthorizedException;
import com.hotelbooking.api.repository.HotelRepository;
import com.hotelbooking.api.repository.ReviewRepository;
import com.hotelbooking.api.repository.UserRepository;
import com.hotelbooking.api.security.AppUserPrincipal;
import com.hotelbooking.api.service.ReviewService;
import java.util.List;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReviewServiceImpl implements ReviewService {
    private final ReviewRepository reviews;
    private final HotelRepository hotels;
    private final UserRepository users;
    private final ModelMapper mapper;

    public ReviewServiceImpl(ReviewRepository reviews, HotelRepository hotels, UserRepository users,
                             ModelMapper mapper) {
        this.reviews = reviews;
        this.hotels = hotels;
        this.users = users;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReviewResponse> list(Long hotelId) {
        if (!hotels.existsById(hotelId)) throw new ResourceNotFoundException("Hotel not found");
        return reviews.findByHotelIdOrderByCreatedAtDesc(hotelId).stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReviewResponse> listByUser(Long userId) {
        return reviews.findByUserIdOrderByCreatedAtDesc(userId).stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional
    public ReviewResponse create(AppUserPrincipal principal, ReviewRequest request) {
        Hotel hotel = hotels.findById(request.hotelId())
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found"));
        Review review = mapper.map(request, Review.class);
        review.setHotel(hotel);
        review.setUser(users.findById(principal.getId())
                .orElseThrow(() -> new UnauthorizedException("Authenticated user no longer exists")));
        return toResponse(reviews.save(review));
    }

    private ReviewResponse toResponse(Review review) {
        return new ReviewResponse(review.getId(), review.getHotel().getId(), review.getUser().getId(),
                review.getUser().getName(), review.getRating(), review.getComment(), review.getCreatedAt());
    }
}
