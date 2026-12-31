package in.negi.inventoryservice.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import in.negi.inventoryservice.model.Inventory;
import in.negi.inventoryservice.model.dto.InventoryRequest;
import in.negi.inventoryservice.repository.InventoryRepository;


@Service
public class InventoryService {
    
    private final InventoryRepository inventoryRepository;
    public InventoryService(InventoryRepository inventoryRepository){
        this.inventoryRepository=inventoryRepository;
    }


    @Transactional(readOnly =true)
    public Boolean isInStock(String skuCode){

        return inventoryRepository.existsBySkuCode(skuCode);

    }

    //CRUD For inventory

    public void create(InventoryRequest request){

        Inventory inventory = Inventory.builder()
        .skuCode(request.getSkuCode())
        .quantity(request.getQuantity())
        .build();
        inventoryRepository.save(inventory);
    }

    public void read(Inventory inventory){
        inventoryRepository.findAll();
    }

    public void update(Long id, Inventory inventory) throws Exception{
        Inventory existingInventory = inventoryRepository.findById(id).orElseThrow(
            ()-> new Exception("inventory not found")
        );

        existingInventory.setSkuCode(inventory.getSkuCode());
        existingInventory.setQuantity(inventory.getQuantity());

        inventoryRepository.save(existingInventory);
    }

    public void delete(Long id){
        inventoryRepository.deleteById(id);
    }
}
