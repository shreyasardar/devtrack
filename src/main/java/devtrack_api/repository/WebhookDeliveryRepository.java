
package devtrack_api.repository;

import devtrack_api.entity.WebhookDelivery;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WebhookDeliveryRepository
        extends JpaRepository<WebhookDelivery, Long> {

    boolean existsByDeliveryId(String deliveryId);
}
