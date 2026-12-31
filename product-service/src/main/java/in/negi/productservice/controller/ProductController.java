package in.negi.productservice.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import in.negi.productservice.model.dto.ProductDto;
import in.negi.productservice.model.dto.ProductRequest;
import in.negi.productservice.service.ProductService;

@RestController
@RequestMapping("api/prod/")
public class ProductController {
    
    private final ProductService productService;
       public ProductController(ProductService productService){
        this.productService=productService;
    }

    @GetMapping
    public ResponseEntity<List<ProductDto>> readProducts(){
        return ResponseEntity.ok(productService.readProducts());
    }

    @PostMapping
    public ResponseEntity<ProductDto> createProduct(@RequestBody ProductRequest request){
        return ResponseEntity.ok(productService.createProduct(request));
    }

    @PutMapping("{id}")
    public ResponseEntity<ProductDto> editProduct(@PathVariable String id, @RequestBody ProductRequest request) throws Exception{
        

        return ResponseEntity.ok(productService.editProduct(id, request));
    }

    @DeleteMapping("{id}")
    public ResponseEntity<String> deleteProduct(@PathVariable String id){
        productService.deleteProduct(id);
        
        return ResponseEntity.ok("product has been deleted");
    }

}
