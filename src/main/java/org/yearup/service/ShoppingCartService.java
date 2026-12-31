package org.yearup.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.yearup.models.CartItem;
import org.yearup.models.Product;
import org.yearup.models.ShoppingCart;
import org.yearup.models.ShoppingCartItem;
import org.yearup.repository.ShoppingCartRepository;

import java.util.List;

@Service
public class ShoppingCartService
{
    // a shopping cart is built from cart rows plus a product lookup for each row
    private final ShoppingCartRepository shoppingCartRepository;
    private final ProductService productService;

    public ShoppingCartService(ShoppingCartRepository shoppingCartRepository, ProductService productService)
    {
        this.shoppingCartRepository = shoppingCartRepository;
        this.productService = productService;
    }

    public ShoppingCart getByUserId(int userId)
    {
        ShoppingCart cart = new ShoppingCart();
        List<CartItem> rows = shoppingCartRepository.findByUserId(userId);

        for (CartItem row : rows)
        {
            Product product = productService.getById(row.getProductId());
            if (product == null)
                continue;

            ShoppingCartItem item = new ShoppingCartItem();
            item.setProduct(product);
            item.setQuantity(row.getQuantity());
            cart.add(item);
        }

        return cart;
    }

    // POST: add 1 of the product, or bump the quantity if it is already in the cart
    // returns false if the product does not exist
    public boolean addProduct(int userId, int productId)
    {
        if (productService.getById(productId) == null)
            return false;

        CartItem existing = shoppingCartRepository.findByUserIdAndProductId(userId, productId);
        if (existing == null)
        {
            CartItem row = new CartItem();
            row.setUserId(userId);
            row.setProductId(productId);
            row.setQuantity(1);
            shoppingCartRepository.save(row);
        }
        else
        {
            existing.setQuantity(existing.getQuantity() + 1);
            shoppingCartRepository.save(existing);
        }

        return true;
    }

    // PUT: only update a product that is already in the cart
    // returns false if the product is not in the user's cart
    public boolean updateQuantity(int userId, int productId, int quantity)
    {
        CartItem existing = shoppingCartRepository.findByUserIdAndProductId(userId, productId);
        if (existing == null)
            return false;

        existing.setQuantity(quantity);
        shoppingCartRepository.save(existing);
        return true;
    }

    // DELETE: Spring Data needs a transaction to run a delete
    @Transactional
    public void clearCart(int userId)
    {
        shoppingCartRepository.deleteByUserId(userId);
    }
}
