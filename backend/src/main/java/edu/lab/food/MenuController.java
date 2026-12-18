package edu.lab.food;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import jakarta.annotation.PostConstruct;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class MenuController {
  private final JdbcTemplate jdbcTemplate;
  private final List<Map<String,Object>> menu = new CopyOnWriteArrayList<>(List.of(
    Map.of("id",1,"name","Margherita Pizza","price",249),
    Map.of("id",2,"name","Veg Burger","price",129),
    Map.of("id",3,"name","Pasta Alfredo","price",199)));

  public MenuController(JdbcTemplate jdbcTemplate) {
    this.jdbcTemplate = jdbcTemplate;
  }

  @PostConstruct
  public void initDb() {
    ensureOrdersTable();
  }

  private void ensureOrdersTable() {
    try {
      jdbcTemplate.execute(
        "CREATE TABLE IF NOT EXISTS orders (" +
        "id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
        "order_id VARCHAR(64) NOT NULL, " +
        "items_json TEXT NOT NULL, " +
        "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)"
      );
    } catch (Exception e) {
      System.err.println("Warning: could not initialize orders table: " + e.getMessage());
    }
  }

  @GetMapping("/menu")
  public List<Map<String,Object>> menu(@RequestParam(required = false, defaultValue = "0") long delayMs) throws InterruptedException {
    if (delayMs > 0) {
      Thread.sleep(Math.min(delayMs, 10000));
    }
    return menu;
  }

  @PostMapping("/orders")
  public Map<String,Object> order(@RequestBody Map<String,Object> body) {
    String orderId = "FOOD-" + System.currentTimeMillis();
    Object items = body.getOrDefault("items", List.of());
    ensureOrdersTable();
    jdbcTemplate.update(
      "INSERT INTO orders (order_id, items_json) VALUES (?, ?)",
      orderId,
      String.valueOf(items)
    );
    return Map.of("message", "Demo order received", "orderId", orderId, "items", items);
  }

  @GetMapping("/orders")
  public List<Map<String,Object>> listOrders() {
    ensureOrdersTable();
    return jdbcTemplate.queryForList("SELECT id, order_id, items_json, created_at FROM orders ORDER BY id DESC LIMIT 50");
  }

  @GetMapping("/health") public Map<String,String> health() { return Map.of("status","ok"); }
}

@RestController
class HealthController {
  @GetMapping("/health") public Map<String,String> health() { return Map.of("status","ok"); }
}
