package com.service.service;

import com.service.dto.ReviewRequest;
import com.service.dto.ReviewResponse;
import com.service.entity.Customer;
import com.service.entity.Review;
import com.service.entity.ServiceOrder;
import com.service.exception.ResourceNotFoundException;
import com.service.repository.CustomerRepository;
import com.service.repository.ReviewRepository;
import com.service.repository.ServiceOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ServiceOrderRepository orderRepository;
    private final CustomerRepository customerRepository;

    public List<ReviewResponse> findAll() {
        return reviewRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    public ReviewResponse findById(Long id) {
        return toResponse(reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Atsiliepimas nerastas: " + id)));
    }

    public ReviewResponse create(ReviewRequest req) {
        ServiceOrder order = orderRepository.findById(req.getOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Užsakymas nerastas: " + req.getOrderId()));
        Customer customer = customerRepository.findByIdAndDeletedAtIsNull(req.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Klientas nerastas: " + req.getCustomerId()));

        Review review = Review.builder()
                .order(order)
                .customer(customer)
                .rating(req.getRating())
                .comment(req.getComment())
                .build();
        return toResponse(reviewRepository.save(review));
    }

    public void delete(Long id) {
        if (!reviewRepository.existsById(id)) {
            throw new ResourceNotFoundException("Atsiliepimas nerastas: " + id);
        }
        reviewRepository.deleteById(id);
    }

    private ReviewResponse toResponse(Review r) {
        return ReviewResponse.builder()
                .id(r.getId())
                .orderId(r.getOrder().getId())
                .orderNumber(r.getOrder().getOrderNumber())
                .customerId(r.getCustomer().getId())
                .customerName(r.getCustomer().getFirstName() + " " + r.getCustomer().getLastName())
                .rating(r.getRating())
                .comment(r.getComment())
                .createdAt(r.getCreatedAt())
                .build();
    }
}