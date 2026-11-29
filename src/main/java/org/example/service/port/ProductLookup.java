package org.example.service.port;

import org.example.model.Product;

/** Read access to one product; this is all the cart needs from the product use cases. */
public interface ProductLookup {

    /** Throws NotFoundException when the product does not exist. */
    Product findById(Long productId);
}
