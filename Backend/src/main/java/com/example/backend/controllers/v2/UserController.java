package com.example.backend.controllers.v2;

import com.example.backend.dtos.OrderRequestDto;
import com.example.backend.dtos.UserUpdateDto;
import com.example.backend.security.AuthHelpers;
import com.example.backend.services.OrderDetailService;
import com.example.backend.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/itb-mshop/v2/users")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private OrderDetailService orderDetailService;

    @GetMapping
    public ResponseEntity<List<Object>> getAllUsers() {
        List<Object> result = userService.getAllUsers()
                .stream()
                .map(userService::mapToResponseDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    @DeleteMapping
    public ResponseEntity<Object> deleteUserByEmail(@RequestParam("email") String email) {
        var deletedUser = userService.deleteUser(email);
        if (deletedUser == null) return ResponseEntity.notFound().build();

        return ResponseEntity.ok(userService.mapToResponseDto(deletedUser));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Object> getUserById(@PathVariable Integer id) {
        AuthHelpers.requireAuthenticatedUser();

        var user = userService.getUserById(id);
        return ResponseEntity.ok(userService.mapToResponseDto(user));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> updateProfile(@PathVariable Integer id, @RequestBody @Valid UserUpdateDto dto) {
        AuthHelpers.requireAuthenticatedUser();

        userService.updateProfile(id, dto);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/orders")
    public ResponseEntity<Page<OrderRequestDto>> getAllBuyerOrders(
            @PathVariable Integer id,
            @RequestParam int page,
            @RequestParam int size) {

        AuthHelpers.requireAuthenticatedUser();

        var orders = orderDetailService.getAllBuyerOrders(id, page, size);
        return ResponseEntity.ok(orders);
    }
}