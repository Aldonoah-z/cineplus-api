package pe.cineplus.api.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.cineplus.api.dto.ProductRequest;
import pe.cineplus.api.dto.ProductResponse;
import pe.cineplus.api.entity.Product;
import pe.cineplus.api.exception.ApiException;
import pe.cineplus.api.mapper.ApiMapper;
import pe.cineplus.api.repository.ProductRepository;

import java.util.List;

@Service
public class ProductService {
    private final ProductRepository products;

    public ProductService(ProductRepository products) { this.products = products; }

    @Transactional(readOnly = true)
    public List<ProductResponse> list() { return products.findAll().stream().map(ApiMapper::toResponse).toList(); }

    @Transactional
    public ProductResponse create(ProductRequest r) {
        if (products.existsByNameIgnoreCase(r.name().trim())) throw ApiException.conflict("Ya existe un producto con ese nombre");
        Product p = new Product();
        fill(p, r);
        return ApiMapper.toResponse(products.save(p));
    }

    @Transactional
    public ProductResponse update(Long id, ProductRequest r) {
        Product p = find(id);
        if (products.existsByNameIgnoreCaseAndIdNot(r.name().trim(), id)) throw ApiException.conflict("Ya existe un producto con ese nombre");
        fill(p, r);
        return ApiMapper.toResponse(p);
    }

    @Transactional
    public void deactivate(Long id) { find(id).setActive(false); }

    private void fill(Product p, ProductRequest r) {
        p.setName(r.name().trim()); p.setDescription(r.description()); p.setCategory(r.category().trim());
        p.setPrice(r.price()); p.setStock(r.stock()); p.setActive(r.active());
    }

    private Product find(Long id) { return products.findById(id).orElseThrow(() -> ApiException.notFound("Producto no encontrado")); }
}