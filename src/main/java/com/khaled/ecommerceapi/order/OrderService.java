package com.khaled.ecommerceapi.order; // Paket für Order-Services

import com.khaled.ecommerceapi.product.Product; // Produkt-Entity
import com.khaled.ecommerceapi.product.ProductRepository; // Repository für Produkte
import lombok.RequiredArgsConstructor; // Constructor Injection
import org.springframework.stereotype.Service; // Markiert Service
import org.springframework.transaction.annotation.Transactional; // DB-Transaktion

import java.math.BigDecimal; // Für Geldwerte
import java.time.LocalDateTime; // Zeitstempel

@Service // Service-Schicht für Business-Logik
@RequiredArgsConstructor // Dependencies werden automatisch injiziert
public class OrderService {

    private final OrderRepository orderRepository; // Zugriff auf Orders in der DB
    private final ProductRepository productRepository; // Zugriff auf Products in der DB

    @Transactional // Alles läuft in einer Transaktion (wichtig für Konsistenz)
    public Order createOrder(CreateOrderRequest request) { // Erstellt eine neue Bestellung

        Order order = new Order(); // Neue Order erstellen
        order.setCreatedAt(LocalDateTime.now()); // Erstellzeit setzen
        order.setStatus(OrderStatus.PENDING); // Status initial auf PENDING setzen
        order.setTotalPrice(BigDecimal.ZERO); // Total initial auf 0 setzen

        BigDecimal total = BigDecimal.ZERO; // Variable für Gesamtpreis

        for (CreateOrderItemRequest itemReq : request.getItems()) { // Alle Items aus Request durchgehen

            Product product = productRepository.findById(itemReq.getProductId()) // Produkt anhand ID holen
                    .orElseThrow(() -> new RuntimeException("Produkt nicht gefunden: " + itemReq.getProductId()));
            // Wenn Produkt nicht existiert -> Fehler

            Integer requestedQty = itemReq.getQuantity(); // Gewünschte Menge
            Integer availableQty = product.getQuantity(); // Bestand im Lager

            if (availableQty == null) { // Schutz, falls quantity null ist
                throw new RuntimeException("Lagerbestand ist nicht gesetzt für Produkt: " + product.getId());
            }

            if (requestedQty > availableQty) { // Prüfen ob genug Bestand vorhanden ist
                throw new RuntimeException("Nicht genug Lagerbestand für Produkt " + product.getId()
                        + " (verfügbar=" + availableQty + ", angefragt=" + requestedQty + ")");
            }

            // Lagerbestand reduzieren
            product.setQuantity(availableQty - requestedQty); // Bestand aktualisieren
            productRepository.save(product); // Update speichern

            // OrderItem erstellen
            OrderItem item = new OrderItem(); // Neues Item erstellen
            item.setProduct(product); // Produkt setzen
            item.setQuantity(requestedQty); // Menge setzen
            item.setPriceAtPurchase(product.getPrice()); // Preis zum Kaufzeitpunkt speichern

            order.addItem(item); // Item zur Order hinzufügen (setzt auch order automatisch)

            // Positionssumme berechnen: price * quantity
            BigDecimal itemTotal = product.getPrice().multiply(BigDecimal.valueOf(requestedQty)); // Summe pro Item
            total = total.add(itemTotal); // Zum Gesamtpreis addieren
        }

        order.setTotalPrice(total); // Gesamtpreis setzen

        return orderRepository.save(order); // Order + Items speichern (Cascade)
    }
}