package in.negi.inventoryservice.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import in.negi.inventoryservice.model.dto.InventoryRequest;
import in.negi.inventoryservice.service.InventoryService;

@RestController
@RequestMapping("/api/inventory/")
public class InventoryController {
    

    private final InventoryService inventoryService;
    public InventoryController(InventoryService inventoryService){
        this.inventoryService = inventoryService;
    }

    @GetMapping("{id}")
    public ResponseEntity<Boolean> isInStock(@PathVariable String skuCode ){
        return ResponseEntity.ok(inventoryService.isInStock(skuCode));
    }

    @PostMapping
    public ResponseEntity<String> create(@RequestBody InventoryRequest request ){
        inventoryService.create(request);
        return ResponseEntity.ok("inventory created");
    }

}
