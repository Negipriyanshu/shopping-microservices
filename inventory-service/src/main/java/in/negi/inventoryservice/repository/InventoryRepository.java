package in.negi.inventoryservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import in.negi.inventoryservice.model.Inventory;

public interface InventoryRepository extends JpaRepository<Inventory,Long>{

    Boolean existsBySkuCode(String skuCode);
    
}
