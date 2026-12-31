package in.negi.productservice.service;

import java.util.List;

import org.springframework.stereotype.Service;

import in.negi.productservice.model.Product;
import in.negi.productservice.model.dto.ProductDto;
import in.negi.productservice.model.dto.ProductRequest;
import in.negi.productservice.repository.ProductRepository;

@Service
public class ProductService {
    
    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository){
        this.productRepository=productRepository;
    }

    public ProductDto createProduct(ProductRequest request){

        Product product = Product.builder()
            .name(request.getName())
            .description(request.getDescription())
            .price(request.getPrice())
            .build();

        Product savedProduct = productRepository.save(product);
        return ProductDto.builder()
            .id(savedProduct.getId())
            .name(savedProduct.getName())
            .description(savedProduct.getDescription())
            .price(savedProduct.getPrice())
            .build();
    }

    public ProductDto editProduct(String id,ProductRequest updateProduct) throws Exception{
        Product existingProduct = productRepository.findById(id)
                .orElseThrow( ()-> new Exception("There is no such product found")
        );

        updateProduct(existingProduct, updateProduct);

        Product savedProduct = productRepository.save(existingProduct);

        return ProductDto.builder()
            .id(savedProduct.getId())
            .name(savedProduct.getName())
            .description(savedProduct.getDescription())
            .price(savedProduct.getPrice())
            .build();
    }

    public List<ProductDto> readProducts(){
    
        return productRepository.findAll()
                .stream()
                .map(product->
                    ProductDto.builder()
                            .id(product.getId())
                            .name(product.getName())
                            .description(product.getDescription())
                            .price(product.getPrice())    
                            .build())
                .toList();
    }

    public void deleteProduct(String id){
        productRepository.deleteById(id);
    }

    private void updateProduct(Product existingProduct, ProductRequest updateProduct){
        if (updateProduct.getName() != null && !updateProduct.getName().isBlank()) {
            existingProduct.setName(updateProduct.getName());
        }
        if (updateProduct.getDescription() != null && !updateProduct.getDescription().isBlank()) {
            existingProduct.setDescription(updateProduct.getDescription());
        }
        if (updateProduct.getPrice() != null) {
            existingProduct.setPrice(updateProduct.getPrice());
        }
    }
}
