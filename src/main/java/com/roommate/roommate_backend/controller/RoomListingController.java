package com.roommate.roommate_backend.controller;

import com.roommate.roommate_backend.model.RoomListing;
import com.roommate.roommate_backend.repository.RoomListingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.roommate.roommate_backend.model.User;
import com.roommate.roommate_backend.repository.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Optional;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/roomListings")
public class RoomListingController {

    @Autowired
    private RoomListingRepository roomListingRepository;

    @Autowired
    private UserRepository userRepository;

   @PostMapping
public RoomListing createRoomListing(@Valid @RequestBody RoomListing roomListing) {
    String email = SecurityContextHolder.getContext().getAuthentication().getName();
    User currentUser = userRepository.findByEmail(email);
    roomListing.setUser(currentUser);
    return roomListingRepository.save(roomListing);
}


    @GetMapping
    public List<RoomListing> getAllRoomListings() {
        return roomListingRepository.findAll();
    }

    @GetMapping("/search/location")
public List<RoomListing> searchByLocation(@RequestParam String location) {
    return roomListingRepository.findByLocationContainingIgnoreCase(location);
}

@GetMapping("/search/rent")
public List<RoomListing> searchByMaxRent(@RequestParam Double maxRent) {
    return roomListingRepository.findByRentLessThanEqual(maxRent); 
}

@DeleteMapping("/{id}")
public String deleteRoomListing(@PathVariable Long id) {
    Optional<RoomListing> optionalListing = roomListingRepository.findById(id);

    if (optionalListing.isEmpty()) {
        return "Listing not found";
    }

    RoomListing listing = optionalListing.get();

    if (listing.getUser() == null) {
        return "This listing has no owner on record and cannot be deleted this way";
    }

    String email = SecurityContextHolder.getContext().getAuthentication().getName();

    if (!listing.getUser().getEmail().equals(email)) {
        return "You are not allowed to delete this listing";
    }

    roomListingRepository.deleteById(id);
    return "Listing deleted successfully";
}

@PutMapping("/{id}")
public String updateRoomListing(@PathVariable Long id, @Valid @RequestBody RoomListing updatedListing) {
    Optional<RoomListing> optionalListing = roomListingRepository.findById(id);

    if (optionalListing.isEmpty()) {
        return "Listing not found";
    }

    RoomListing listing = optionalListing.get();

    if (listing.getUser() == null) {
        return "This listing has no owner on record and cannot be updated this way";
    }

    String email = SecurityContextHolder.getContext().getAuthentication().getName();

    if (!listing.getUser().getEmail().equals(email)) {
        return "You are not allowed to update this listing";
    }

    // Update the listing with the new values
    listing.setLocation(updatedListing.getLocation());
    listing.setRent(updatedListing.getRent());
    listing.setDescription(updatedListing.getDescription());
    listing.setTitle(updatedListing.getTitle());

    roomListingRepository.save(listing);
    return "Listing updated successfully";
}


}