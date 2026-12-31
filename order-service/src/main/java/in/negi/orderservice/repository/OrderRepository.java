package in.negi.orderservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import in.negi.orderservice.models.Order;

public interface OrderRepository extends JpaRepository<Order,Long>{
    
}
