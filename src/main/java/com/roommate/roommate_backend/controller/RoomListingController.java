package com.roommate.roommate_backend.controller;

import com.roommate.roommate_backend.dto.RoomListingResponse;
import com.roommate.roommate_backend.exception.NotOwnerException;
import com.roommate.roommate_backend.exception.ResourceNotFoundException;
import com.roommate.roommate_backend.model.RoomListing;
import com.roommate.roommate_backend.model.User;
import com.roommate.roommate_backend.repository.RoomListingRepository;
import com.roommate.roommate_backend.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/roomListings")
public class RoomListingController {

    @Autowired
    private RoomListingRepository roomListingRepository;

    @Autowired
    private UserRepository userRepository;

    @PostMapping
    public RoomListingResponse createRoomListing(@Valid @RequestBody RoomListing roomListing) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepository.findByEmail(email);
        roomListing.setUser(currentUser);
        RoomListing saved = roomListingRepository.save(roomListing);
        return toResponse(saved);
    }

    @GetMapping
    public List<RoomListingResponse> getAllRoomListings() {
        return toResponseList(roomListingRepository.findAll());
    }

    @GetMapping("/search/location")
    public List<RoomListingResponse> searchByLocation(@RequestParam String location) {
        return toResponseList(roomListingRepository.findByLocationContainingIgnoreCase(location));
    }

    @GetMapping("/search/rent")
    public List<RoomListingResponse> searchByMaxRent(@RequestParam Double maxRent) {
        return toResponseList(roomListingRepository.findByRentLessThanEqual(maxRent));
    }

    @DeleteMapping("/{id}")
    public String deleteRoomListing(@PathVariable Long id) {
        Optional<RoomListing> optionalListing = roomListingRepository.findById(id);

        if (optionalListing.isEmpty()) {
            throw new ResourceNotFoundException("Listing not found");
        }

        RoomListing listing = optionalListing.get();

        if (listing.getUser() == null) {
            throw new NotOwnerException("This listing has no owner on record and cannot be deleted this way");
        }

        String email = SecurityContextHolder.getContext().getAuthentication().getName();

        if (!listing.getUser().getEmail().equals(email)) {
            throw new NotOwnerException("You are not allowed to delete this listing");
        }

        roomListingRepository.deleteById(id);
        return "Listing deleted successfully";
    }

    @PutMapping("/{id}")
    public String updateRoomListing(@PathVariable Long id, @Valid @RequestBody RoomListing updatedListing) {
        Optional<RoomListing> optionalListing = roomListingRepository.findById(id);

        if (optionalListing.isEmpty()) {
            throw new ResourceNotFoundException("Listing not found");
        }

        RoomListing listing = optionalListing.get();

        if (listing.getUser() == null) {
            throw new NotOwnerException("This listing has no owner on record and cannot be updated this way");
        }

        String email = SecurityContextHolder.getContext().getAuthentication().getName();

        if (!listing.getUser().getEmail().equals(email)) {
            throw new NotOwnerException("You are not allowed to update this listing");
        }

        listing.setLocation(updatedListing.getLocation());
        listing.setRent(updatedListing.getRent());
        listing.setDescription(updatedListing.getDescription());
        listing.setTitle(updatedListing.getTitle());

        roomListingRepository.save(listing);
        return "Listing updated successfully";
    }

    // Converts one full record into a "passbook" (no password, only safe fields)
    private RoomListingResponse toResponse(RoomListing listing) {
        RoomListingResponse response = new RoomListingResponse();
        response.setId(listing.getId());
        response.setTitle(listing.getTitle());
        response.setLocation(listing.getLocation());
        response.setRent(listing.getRent());
        response.setDescription(listing.getDescription());

        if (listing.getUser() != null) {
            response.setOwnerName(listing.getUser().getName());
            response.setOwnerEmail(listing.getUser().getEmail());
        }

        return response;
    }

    // Converts a whole list of full records into a list of passbooks
    private List<RoomListingResponse> toResponseList(List<RoomListing> listings) {
        List<RoomListingResponse> result = new ArrayList<>();
        for (RoomListing listing : listings) {
            result.add(toResponse(listing));
        }
        return result;
    }
}