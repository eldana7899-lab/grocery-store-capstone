package org.yearup.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.ShoppingCart;
import org.yearup.models.ShoppingCartItem;
import org.yearup.models.User;
import org.yearup.service.ShoppingCartService;
import org.yearup.service.UserService;

import java.security.Principal;

@RestController
@RequestMapping("cart")
@CrossOrigin
@PreAuthorize("isAuthenticated()")
public class ShoppingCartController
{
    // a shopping cart controller depends on the service layer
    private final ShoppingCartService shoppingCartService;
    private final UserService userService;

    public ShoppingCartController(ShoppingCartService shoppingCartService, UserService userService)
    {
        this.shoppingCartService = shoppingCartService;
        this.userService = userService;
    }

    // GET https://localhost:8080/cart
    @GetMapping("")
    public ShoppingCart getCart(Principal principal)
    {
        int userId = getUserId(principal);
        return shoppingCartService.getByUserId(userId);
    }

    // POST https://localhost:8080/cart/products/15
    @PostMapping("products/{productId}")
    public ResponseEntity<ShoppingCart> addProduct(@PathVariable int productId, Principal principal)
    {
        int userId = getUserId(principal);

        boolean added = shoppingCartService.addProduct(userId, productId);
        if (!added)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found.");

        return ResponseEntity.status(HttpStatus.CREATED).body(shoppingCartService.getByUserId(userId));
    }

    // PUT https://localhost:8080/cart/products/15   body: { "quantity": 3 }
    @PutMapping("products/{productId}")
    public ShoppingCart updateProduct(@PathVariable int productId, @RequestBody ShoppingCartItem item, Principal principal)
    {
        int userId = getUserId(principal);

        if (item.getQuantity() < 1)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantity must be at least 1.");

        boolean updated = shoppingCartService.updateQuantity(userId, productId, item.getQuantity());
        if (!updated)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product is not in your cart.");

        return shoppingCartService.getByUserId(userId);
    }

    // DELETE https://localhost:8080/cart
    @DeleteMapping("")
    public ShoppingCart clearCart(Principal principal)
    {
        int userId = getUserId(principal);
        shoppingCartService.clearCart(userId);
        return shoppingCartService.getByUserId(userId);
    }

    private int getUserId(Principal principal)
    {
        // get the currently logged in username and find the database user
        String userName = principal.getName();
        User user = userService.getByUserName(userName);
        if (user == null)
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);

        return user.getId();
    }
}
